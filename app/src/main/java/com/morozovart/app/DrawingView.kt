package com.morozovart.app

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.*
import kotlin.random.Random

enum class BrushStyle(val title: String) {
    LINER("Линер"), PENCIL("Карандаш"), CHARCOAL("Уголь / Пастель"),
    WATERCOLOR("Акварель"), MARKER("Маркер"), SPRAY("Шум / Брызги"),
    STAMP_STAR("Штамп: Звёзды"), STAMP_LEAF("Штамп: Листья"),
    CALLIGRAPHY("Каллиграфия"), NEON("Неон"), SMUDGE("Растушёвка"), ERASER("Ластик")
}

data class DrawingStrokeSnapshot(
    val path: Path, val color: Int, val width: Float, val style: BrushStyle, val points: List<PointF>
)

class DrawingView(context: Context) : View(context) {
    private data class Stroke(val path: Path, val color: Int, val width: Float, val style: BrushStyle, val points: List<PointF>)

    private val strokes = mutableListOf<Stroke>()
    private val stageFillPoints = mutableListOf<Pair<PointF, Float>>()
    private var currentPath: Path? = null
    private val currentPoints = mutableListOf<PointF>()
    private val currentPressures = mutableListOf<Float>()
    private var currentIsStylus = false
    private var currentColor = 0xFF263238.toInt()
    private var currentWidth = 5f
    private var currentStyle = BrushStyle.LINER
    private var activePointerId: Int = MotionEvent.INVALID_POINTER_ID

    private var errorPath: Path? = null
    private val evaluator = StrokeProgressEvaluator()

    private var scaleFactor = 1f
    private var rotationDegrees = 0f
    private var translateX = 0f
    private var translateY = 0f
    private var lastFocusX = 0f
    private var lastFocusY = 0f
    private var lastSpan = 0f
    private var lastAngle = 0f

    var brushWidth: Float = 5f
    var brushColor: Int = 0xFF263238.toInt()
    var brushStyle: BrushStyle = BrushStyle.LINER
    var autoSnapToGuide: Boolean = true

    var onStepEvaluated: ((StrokeVerdict, Int) -> Unit)? = null

    var template: Int = 0
        set(value) {
            if (field != value) {
                field = value
                stageFillPoints.clear()
                invalidate()
            }
        }
    var guideStage: Int = 0
        set(value) {
            if (field != value) {
                field = value
                errorPath = null
                stageFillPoints.clear()
                invalidate()
            }
        }
    var activeStepIndexInStage: Int = 0
        set(value) {
            if (field != value) {
                field = value
                errorPath = null
                stageFillPoints.clear()
                invalidate()
            }
        }
    var showTemplate: Boolean = true
        set(value) { field = value; invalidate() }

    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private val activeGuidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE45757.toInt(); style = Paint.Style.STROKE
        strokeWidth = 3.0f; strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(9f, 7f), 0f)
    }
    private val fillZonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x22477BD1.toInt(); style = Paint.Style.FILL
    }
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE45757.toInt(); style = Paint.Style.FILL
    }
    private val errorStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x55E45757.toInt(); style = Paint.Style.STROKE
        strokeWidth = 6f; strokeCap = Paint.Cap.ROUND
    }

    fun exportStrokes(): List<DrawingStrokeSnapshot> {
        val result = strokes.map { DrawingStrokeSnapshot(Path(it.path), it.color, it.width, it.style, it.points.toList()) }.toMutableList()
        currentPath?.let { result.add(DrawingStrokeSnapshot(Path(it), currentColor, currentWidth, currentStyle, currentPoints.toList())) }
        return result
    }

    fun importStrokes(saved: List<DrawingStrokeSnapshot>) {
        strokes.clear()
        saved.forEach { strokes.add(Stroke(Path(it.path), it.color, it.width, it.style, it.points.toList())) }
        currentPath = null; currentPoints.clear(); errorPath = null; stageFillPoints.clear()
        activePointerId = MotionEvent.INVALID_POINTER_ID; invalidate()
    }

    fun undoLastStroke() {
        if (strokes.isNotEmpty()) {
            strokes.removeAt(strokes.lastIndex)
            invalidate()
        }
    }

    fun clearStrokes() {
        strokes.clear(); currentPath = null; currentPoints.clear(); errorPath = null; stageFillPoints.clear()
        activePointerId = MotionEvent.INVALID_POINTER_ID; invalidate()
    }

    fun resetViewport() {
        scaleFactor = 1f
        rotationDegrees = 0f
        translateX = 0f
        translateY = 0f
        invalidate()
    }

    private fun buildViewportMatrix(): Matrix {
        val cx = width / 2f
        val cy = height / 2f
        return Matrix().apply {
            postTranslate(-cx, -cy)
            postScale(scaleFactor, scaleFactor)
            postRotate(rotationDegrees)
            postTranslate(cx + translateX, cy + translateY)
        }
    }

    private fun viewToCanvas(vx: Float, vy: Float): PointF {
        val inv = Matrix()
        buildViewportMatrix().invert(inv)
        val pts = floatArrayOf(vx, vy)
        inv.mapPoints(pts)
        return PointF(pts[0], pts[1])
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.WHITE)
        val viewportSave = canvas.save()
        canvas.concat(buildViewportMatrix())

        val side = min(width, height) * 0.88f
        val offsetX = (width - side) / 2f
        val offsetY = (height - side) / 2f
        val scale = side / 320f

        if (showTemplate) {
            val save = canvas.save()
            canvas.translate(offsetX, offsetY)
            canvas.scale(scale, scale)
            TemplateArtRenderer.draw(canvas, template, guideStage)

            val stageSteps = TemplateArtRenderer.buildPaths(template).steps.filter { it.stage == guideStage }
            if (activeStepIndexInStage in stageSteps.indices) {
                val activeStep = stageSteps[activeStepIndexInStage]
                if (activeStep.isFillZone) {
                    canvas.drawPath(activeStep.path, fillZonePaint)
                    activeGuidePaint.color = 0xFF477BD1.toInt()
                    canvas.drawPath(activeStep.path, activeGuidePaint)
                } else {
                    activeGuidePaint.color = 0xFFE45757.toInt()
                    arrowPaint.color = activeGuidePaint.color
                    canvas.drawPath(activeStep.path, activeGuidePaint)
                    drawDirectionArrows(canvas, activeStep.path)
                }
            }
            canvas.restoreToCount(save)
        }

        strokes.forEach { s -> drawStyledStroke(canvas, s.path, s.color, s.width, s.style, s.points) }
        errorPath?.let { canvas.drawPath(it, errorStrokePaint) }
        currentPath?.let { drawStyledStroke(canvas, it, currentColor, currentWidth, currentStyle, currentPoints) }
        canvas.restoreToCount(viewportSave)
    }

    private fun drawDirectionArrows(canvas: Canvas, path: Path) {
        val pm = PathMeasure(path, false)
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        if (pm.length > 10f) {
            if (pm.getPosTan(0f, pos, tan)) canvas.drawCircle(pos[0], pos[1], 4.2f, arrowPaint)
            for (frac in listOf(0.55f, 0.96f)) {
                if (pm.getPosTan(pm.length * frac, pos, tan)) {
                    val angle = Math.toDegrees(atan2(tan[1].toDouble(), tan[0].toDouble())).toFloat()
                    canvas.save()
                    canvas.translate(pos[0], pos[1])
                    canvas.rotate(angle)
                    val arrow = Path().apply {
                        moveTo(7f, 0f); lineTo(-5f, -4.5f); lineTo(-3f, 0f); lineTo(-5f, 4.5f); close()
                    }
                    canvas.drawPath(arrow, arrowPaint)
                    canvas.restore()
                }
            }
        }
    }

    private fun drawStyledStroke(canvas: Canvas, path: Path, color: Int, width: Float, style: BrushStyle, points: List<PointF>) {
        ink.maskFilter = null; ink.pathEffect = null; ink.alpha = 255; ink.strokeCap = Paint.Cap.ROUND
        when (style) {
            BrushStyle.LINER -> { ink.color = color; ink.strokeWidth = width; canvas.drawPath(path, ink) }
            BrushStyle.PENCIL -> {
                ink.color = color; ink.alpha = 185; ink.strokeWidth = max(1f, width * 0.75f)
                ink.pathEffect = DashPathEffect(floatArrayOf(3f, 2f), 0f); canvas.drawPath(path, ink)
            }
            BrushStyle.CHARCOAL -> {
                ink.color = color; ink.alpha = 140; ink.strokeWidth = width * 1.4f
                ink.maskFilter = BlurMaskFilter(max(1f, width * 0.45f), BlurMaskFilter.Blur.NORMAL); canvas.drawPath(path, ink)
                ink.maskFilter = null; ink.alpha = 210; ink.pathEffect = DashPathEffect(floatArrayOf(2f, 4f), 1f); canvas.drawPath(path, ink)
            }
            BrushStyle.WATERCOLOR -> {
                ink.color = color; ink.alpha = 55; ink.strokeWidth = width * 2.2f
                ink.maskFilter = BlurMaskFilter(max(2f, width * 0.9f), BlurMaskFilter.Blur.NORMAL); canvas.drawPath(path, ink)
                ink.alpha = 85; ink.strokeWidth = width * 1.3f; canvas.drawPath(path, ink)
            }
            BrushStyle.MARKER -> { ink.color = color; ink.alpha = 110; ink.strokeCap = Paint.Cap.SQUARE; ink.strokeWidth = width * 1.6f; canvas.drawPath(path, ink) }
            BrushStyle.SPRAY -> {
                fillPaint.color = color; fillPaint.alpha = 170
                val rnd = Random(points.size * 31 + color); val radius = width * 1.8f
                for (pt in points) repeat(5) {
                    val a = rnd.nextFloat() * 2f * PI.toFloat(); val d = rnd.nextFloat() * radius
                    canvas.drawCircle(pt.x + cos(a) * d, pt.y + sin(a) * d, max(0.8f, width * 0.16f), fillPaint)
                }
            }
            BrushStyle.STAMP_STAR -> {
                fillPaint.color = color; fillPaint.alpha = 220; var lastPt: PointF? = null; val step = max(18f, width * 3.2f)
                for (pt in points) if (lastPt == null || hypot(pt.x - lastPt.x, pt.y - lastPt.y) >= step) {
                    drawStar(canvas, pt.x, pt.y, width * 1.4f, fillPaint); lastPt = pt
                }
            }
            BrushStyle.STAMP_LEAF -> {
                fillPaint.color = color; fillPaint.alpha = 210; var lastPt: PointF? = null; val step = max(20f, width * 3.4f)
                for (i in points.indices) {
                    val pt = points[i]
                    if (lastPt == null || hypot(pt.x - lastPt.x, pt.y - lastPt.y) >= step) {
                        canvas.save(); canvas.translate(pt.x, pt.y); canvas.rotate((i * 37) % 360f)
                        val r = width * 1.5f
                        canvas.drawPath(Path().apply { moveTo(0f, -r); quadTo(r * 0.9f, 0f, 0f, r); quadTo(-r * 0.9f, 0f, 0f, -r) }, fillPaint)
                        canvas.restore(); lastPt = pt
                    }
                }
            }
            BrushStyle.CALLIGRAPHY -> { ink.color = color; ink.strokeCap = Paint.Cap.BUTT; ink.strokeWidth = width * 1.35f; canvas.drawPath(path, ink) }
            BrushStyle.NEON -> {
                ink.color = color; ink.alpha = 110; ink.strokeWidth = width * 2.4f
                ink.maskFilter = BlurMaskFilter(max(3f, width * 1.1f), BlurMaskFilter.Blur.NORMAL); canvas.drawPath(path, ink)
                ink.maskFilter = null; ink.color = Color.WHITE; ink.alpha = 240; ink.strokeWidth = max(1.2f, width * 0.55f); canvas.drawPath(path, ink)
            }
            BrushStyle.SMUDGE -> {
                ink.color = Color.WHITE; ink.alpha = 95; ink.strokeWidth = width * 2.0f
                ink.maskFilter = BlurMaskFilter(max(3f, width * 1.2f), BlurMaskFilter.Blur.NORMAL); canvas.drawPath(path, ink)
            }
            BrushStyle.ERASER -> { ink.color = Color.WHITE; ink.alpha = 255; ink.strokeWidth = width * 1.8f; canvas.drawPath(path, ink) }
        }
        ink.maskFilter = null; ink.pathEffect = null
    }

    private fun drawStar(c: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val star = Path()
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) r else r * 0.42f
            val angle = Math.toRadians((i * 36 - 90).toDouble())
            val x = cx + (cos(angle) * radius).toFloat(); val y = cy + (sin(angle) * radius).toFloat()
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close(); c.drawPath(star, paint)
    }

    private fun finishAndEvaluateStroke() {
        val rawPath = currentPath ?: return
        val stageSteps = TemplateArtRenderer.buildPaths(template).steps.filter { it.stage == guideStage }

        if (currentStyle == BrushStyle.ERASER || activeStepIndexInStage !in stageSteps.indices) {
            strokes.add(Stroke(Path(rawPath), currentColor, currentWidth, currentStyle, currentPoints.toList()))
            currentPath = null; currentPoints.clear(); currentPressures.clear()
            activePointerId = MotionEvent.INVALID_POINTER_ID; invalidate(); return
        }

        val activeStep = stageSteps[activeStepIndexInStage]

        if (activeStep.isFillZone) {
            strokes.add(Stroke(Path(rawPath), currentColor, currentWidth, currentStyle, currentPoints.toList()))
            val rad = max(18f, currentWidth * 1.4f)
            for (pt in currentPoints) stageFillPoints.add(pt to rad)

            val verdict = evaluator.evaluateFillZone(
                allStageFillPointsView = stageFillPoints,
                viewWidth = width, viewHeight = height, step = activeStep,
                completedStepsInStage = activeStepIndexInStage, totalStepsInStage = stageSteps.size
            )
            if (verdict.accepted) {
                stageFillPoints.clear()
                val nextIdx = activeStepIndexInStage + 1
                activeStepIndexInStage = nextIdx
                onStepEvaluated?.invoke(verdict, nextIdx)
            } else {
                onStepEvaluated?.invoke(verdict, activeStepIndexInStage)
            }
        } else {
            val verdict = evaluator.evaluateStrokeAgainstStep(
                userPointsView = currentPoints, pressures = currentPressures, isStylus = currentIsStylus,
                viewWidth = width, viewHeight = height, step = activeStep,
                completedStepsInStage = activeStepIndexInStage, totalStepsInStage = stageSteps.size
            )

            if (verdict.accepted) {
                errorPath = null
                val finalPath = if (autoSnapToGuide) {
                    val side = min(width, height) * 0.88f
                    val m = Matrix().apply {
                        postScale(side / 320f, side / 320f)
                        postTranslate((width - side) / 2f, (height - side) / 2f)
                    }
                    Path(activeStep.path).apply { transform(m) }
                } else {
                    Path(rawPath)
                }
                strokes.add(Stroke(finalPath, currentColor, currentWidth, currentStyle, currentPoints.toList()))
                val nextIdx = activeStepIndexInStage + 1
                activeStepIndexInStage = nextIdx
                onStepEvaluated?.invoke(verdict, nextIdx)
            } else {
                errorPath = Path(rawPath)
                onStepEvaluated?.invoke(verdict, activeStepIndexInStage)
            }
        }

        currentPath = null; currentPoints.clear(); currentPressures.clear()
        activePointerId = MotionEvent.INVALID_POINTER_ID; invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                errorPath = null
                activePointerId = event.getPointerId(event.actionIndex)
                currentColor = brushColor; currentStyle = brushStyle
                currentIsStylus = event.getToolType(event.actionIndex) == MotionEvent.TOOL_TYPE_STYLUS
                currentWidth = pressureWidth(event, event.actionIndex)
                val pt = viewToCanvas(event.getX(event.actionIndex), event.getY(event.actionIndex))
                currentPoints.clear(); currentPressures.clear()
                currentPoints.add(pt); currentPressures.add(event.getPressure(event.actionIndex))
                currentPath = Path().apply { moveTo(pt.x, pt.y) }
                invalidate(); return true
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                currentPath = null; currentPoints.clear(); currentPressures.clear()
                activePointerId = MotionEvent.INVALID_POINTER_ID
                lastFocusX = (event.getX(0) + event.getX(1)) / 2f
                lastFocusY = (event.getY(0) + event.getY(1)) / 2f
                lastSpan = pointerSpan(event)
                lastAngle = pointerAngle(event)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    val focusX = (event.getX(0) + event.getX(1)) / 2f
                    val focusY = (event.getY(0) + event.getY(1)) / 2f
                    val span = pointerSpan(event)
                    val angle = pointerAngle(event)

                    if (lastSpan > 0f && span > 0f) {
                        val factor = (span / lastSpan).coerceIn(0.85f, 1.18f)
                        scaleFactor = (scaleFactor * factor).coerceIn(0.6f, 5f)
                    }
                    var deltaAngle = angle - lastAngle
                    while (deltaAngle > 180f) deltaAngle -= 360f
                    while (deltaAngle < -180f) deltaAngle += 360f
                    rotationDegrees = (rotationDegrees + deltaAngle) % 360f

                    translateX += focusX - lastFocusX
                    translateY += focusY - lastFocusY
                    lastFocusX = focusX; lastFocusY = focusY
                    lastSpan = span; lastAngle = angle
                    invalidate(); return true
                }
                val path = currentPath ?: return true
                val pointerIndex = event.findPointerIndex(activePointerId)
                if (pointerIndex == -1) return true
                for (h in 0 until event.historySize) {
                    val hpt = viewToCanvas(event.getHistoricalX(pointerIndex, h), event.getHistoricalY(pointerIndex, h))
                    path.lineTo(hpt.x, hpt.y); currentPoints.add(hpt); currentPressures.add(event.getHistoricalPressure(pointerIndex, h))
                }
                val pt = viewToCanvas(event.getX(pointerIndex), event.getY(pointerIndex))
                path.lineTo(pt.x, pt.y); currentPoints.add(pt); currentPressures.add(event.getPressure(pointerIndex))
                currentWidth = pressureWidth(event, pointerIndex)
                invalidate(); return true
            }
            MotionEvent.ACTION_POINTER_UP -> { lastSpan = 0f; activePointerId = MotionEvent.INVALID_POINTER_ID; return true }
            MotionEvent.ACTION_UP -> {
                if (currentPath != null) finishAndEvaluateStroke()
                activePointerId = MotionEvent.INVALID_POINTER_ID; parent?.requestDisallowInterceptTouchEvent(false); performClick(); return true
            }
            MotionEvent.ACTION_CANCEL -> {
                currentPath = null; currentPoints.clear(); currentPressures.clear()
                activePointerId = MotionEvent.INVALID_POINTER_ID; lastSpan = 0f
                parent?.requestDisallowInterceptTouchEvent(false); invalidate(); return true
            }
        }
        return true
    }

    private fun pointerSpan(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f
        val dx = event.getX(0) - event.getX(1); val dy = event.getY(0) - event.getY(1)
        return sqrt(dx * dx + dy * dy)
    }

    private fun pointerAngle(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f
        val dx = event.getX(1) - event.getX(0)
        val dy = event.getY(1) - event.getY(0)
        return Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
    }

    private fun pressureWidth(event: MotionEvent, index: Int): Float {
        val isStylus = event.getToolType(index) == MotionEvent.TOOL_TYPE_STYLUS
        val pressure = if (isStylus) event.getPressure(index).coerceIn(0.15f, 1.5f) else 0.65f
        val tilt = if (isStylus) event.getAxisValue(MotionEvent.AXIS_TILT, index).coerceIn(0f, 1.2f) else 0f
        val tiltBoost = if (brushStyle == BrushStyle.PENCIL || brushStyle == BrushStyle.CHARCOAL) 1f + tilt * 0.8f else 1f
        val calligBoost = if (brushStyle == BrushStyle.CALLIGRAPHY) 0.35f + pressure * 1.15f else 0.55f + pressure * 0.65f
        return max(0.8f, brushWidth * calligBoost * tiltBoost)
    }

    override fun performClick(): Boolean { super.performClick(); return true }
}
