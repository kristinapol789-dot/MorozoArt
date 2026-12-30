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
    val path: Path, val color: Int, val width: Float, val style: BrushStyle, val points: List<PointF>,
    val stage: Int = -1, val step: Int = -1
)

class DrawingView(context: Context) : View(context) {

    var brushWidth = 5f
    var brushColor = 0xFF263238.toInt()
    var brushStyle = BrushStyle.LINER

    var onStepEvaluated: ((StrokeVerdict, Int) -> Unit)? = null
    var onStepUndone: ((StrokeVerdict, Int) -> Unit)? = null
    var onStrokesChanged: (() -> Unit)? = null
    var onProgress: ((Float) -> Unit)? = null // 0..1 для текущего шага

    var practiceMode = PracticeMode.LESSONS
        set(value) { if (field != value) { field = value; reloadTemplate() } }
    var template = 0
        set(value) { if (field != value) { field = value; reloadTemplate() } }
    var guideStage = 0
        set(value) { if (field != value) { field = value; reloadStep() } }
    var activeStepIndexInStage = 0
        set(value) { if (field != value) { field = value; reloadStep() } }
    var showTemplate = true
        set(value) { field = value; invalidate() }

    private val strokes = mutableListOf<DrawingStrokeSnapshot>()
    private val stepPoints = mutableListOf<Pair<PointF, Float>>()
    private val undone = mutableListOf<DrawingStrokeSnapshot>()
    private val evaluator = StrokeProgressEvaluator()
    private var allSteps: List<GuidedStep>? = null

    // Текущий штрих
    private var path: Path? = null
    private val points = mutableListOf<PointF>()
    private var color = brushColor
    private var strokeSize = brushWidth
    private var style = brushStyle
    private var pointerId = MotionEvent.INVALID_POINTER_ID

    // Масштаб и поворот холста
    private val viewport = Matrix()
    private var lastX = 0f
    private var lastY = 0f
    private var lastSpan = 0f
    private var lastAngle = 0f

    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
    }
    private val dots = Paint(Paint.ANTI_ALIAS_FLAG)
    // Клетчатая маска участка в цвете, которым его нужно нарисовать
    private val mask = Paint().apply {
        isAntiAlias = true
        isFilterBitmap = false
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val shaders = HashMap<Int, Shader>()
    private val overlay = Paint(Paint.ANTI_ALIAS_FLAG)
    private var total = 0
    private var remaining = mutableListOf<PointF>() // не закрашено законченными штрихами
    private var live = mutableListOf<PointF>()      // с учётом штриха, который ведут сейчас

    private fun checker(color: Int): Shader = shaders.getOrPut(color) {
        val pale = Color.rgb(
            (Color.red(color) + 255) / 2, (Color.green(color) + 255) / 2, (Color.blue(color) + 255) / 2
        )
        val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888).apply {
            setPixel(0, 0, color); setPixel(1, 1, color)
            setPixel(1, 0, pale); setPixel(0, 1, pale)
        }
        BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply {
            setLocalMatrix(Matrix().apply { setScale(4f, 4f) })
        }
    }

    /** Тонкие границы готовых участков. Цвет ваших штрихов не меняется. */
    private fun drawFinished(canvas: Canvas) {
        val current = activeStep()
        overlay.shader = null
        overlay.style = Paint.Style.STROKE
        overlay.strokeWidth = 1.2f
        overlay.color = 0xCC241438.toInt()
        allSteps?.filter {
            !it.isFillZone && (it.stage < guideStage ||
                (it.stage == guideStage && (current == null || it.id < current.id)))
        }?.forEach { canvas.drawPath(it.path, overlay) }
    }

    private fun radius(step: GuidedStep, w: Float): Float {
        val scale = min(width, height) * 0.88f / 320f
        return max(w / 2f, (if (step.isFillZone) 2.5f else 4f) * scale)
    }

    fun emitProgress() {
        val step = activeStep()
        val percent = if (step == null || width == 0) 0
        else evaluator.percent(total, live.size, step.isFillZone)
        onProgress?.invoke(percent / 100f)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        reloadStep()
    }

    // ---------- Шаги урока ----------

    private fun stageSteps(): List<GuidedStep> {
        val steps = allSteps
            ?: TemplateArtRenderer.buildPaths(practiceMode, template).steps.also { allSteps = it }
        return steps.filter { it.stage == guideStage }
    }

    private fun activeStep() = stageSteps().getOrNull(activeStepIndexInStage)

    private fun reloadTemplate() {
        allSteps = null
        reloadStep()
    }

    private fun reloadStep() {
        stepPoints.clear()
        strokes.filter { it.stage == guideStage && it.step == activeStepIndexInStage }
            .forEach { s -> s.points.forEach { stepPoints.add(it to s.width) } }
        val step = activeStep()
        val targets = if (step == null || width == 0) emptyList() else evaluator.targets(step, width, height)
        total = targets.size
        remaining = targets.toMutableList()
        if (step != null) stepPoints.forEach { (p, w) -> evaluator.cover(remaining, p, radius(step, w)) }
        live = remaining.toMutableList()
        emitProgress()
        invalidate()
    }

    private fun evaluate(step: GuidedStep): StrokeVerdict {
        val count = stageSteps().size.coerceAtLeast(1)
        val percent = if (width == 0) 0 else evaluator.percent(total, remaining.size, step.isFillZone)
        val done = percent >= 100
        val stagePercent = ((activeStepIndexInStage + percent / 100f) / count * 100f).toInt()
        val message = if (done) "Готово! Следующий участок"
        else "Готово $percent%: дорисуйте там, где точки"
        return StrokeVerdict(done, percent, message, stagePercent.coerceIn(0, 100))
    }

    /** Двигает процент прямо во время движения кисти. */
    private fun coverLive(from: Int) {
        val step = activeStep() ?: return
        if (style == BrushStyle.ERASER) return
        val r = radius(step, strokeSize)
        for (i in from until points.size) evaluator.cover(live, points[i], r)
        emitProgress()
    }

    /** Не меньше 60% точек штриха должны лежать рядом с выделенным участком. */
    private fun isOnTarget(step: GuidedStep): Boolean {
        if (points.isEmpty()) return false
        val side = min(width, height) * 0.88f
        if (side <= 0f) return false
        val scale = side / 320f
        val toTemplate = { p: PointF ->
            PointF((p.x - (width - side) / 2f) / scale, (p.y - (height - side) / 2f) / scale)
        }
        val tolerance = max(strokeSize / 2f / scale, 12f)

        val region = Region().apply { setPath(step.path, Region(0, 0, 320, 320)) }
        val contour = mutableListOf<PointF>()
        val measure = PathMeasure(step.path, false)
        val pos = FloatArray(2)
        do {
            var d = 0f
            while (d <= measure.length) {
                if (measure.getPosTan(d, pos, null)) contour.add(PointF(pos[0], pos[1]))
                d += 6f
            }
        } while (measure.nextContour())

        val near = points.count { raw ->
            val p = toTemplate(raw)
            (step.isFillZone && region.contains(p.x.toInt(), p.y.toInt())) ||
                contour.any { hypot(p.x - it.x, p.y - it.y) <= tolerance }
        }
        return near >= points.size * 0.6f
    }

    // ---------- Управление из интерфейса ----------

    fun exportStrokes(): List<DrawingStrokeSnapshot> =
        strokes.map { it.copy(path = Path(it.path), points = it.points.toList()) }

    fun importStrokes(saved: List<DrawingStrokeSnapshot>) {
        strokes.clear()
        strokes.addAll(saved.map { it.copy(path = Path(it.path), points = it.points.toList()) })
        cancelStroke()
        reloadStep()
    }

    fun undoLastStroke() {
        val removed = strokes.removeLastOrNull2() ?: return
        undone.add(removed)
        if (removed.stage >= 0) {
            // возвращаемся к этапу и шагу отменённого штриха
            guideStage = removed.stage
            activeStepIndexInStage = removed.step
            reloadStep()
            activeStep()?.let { onStepUndone?.invoke(evaluate(it), removed.step) }
        }
        invalidate()
        onStrokesChanged?.invoke()
    }

    fun redoStroke() {
        val stroke = undone.removeLastOrNull2() ?: return
        strokes.add(stroke)
        if (stroke.stage == guideStage && stroke.step == activeStepIndexInStage) {
            reloadStep()
            activeStep()?.let {
                val verdict = evaluate(it)
                if (verdict.accepted) activeStepIndexInStage += 1
                onStepEvaluated?.invoke(verdict, activeStepIndexInStage)
            }
        }
        invalidate()
        onStrokesChanged?.invoke()
    }

    // removeLast() из Java падает на Android ниже 15, поэтому своя функция
    private fun <T> MutableList<T>.removeLastOrNull2(): T? =
        if (isEmpty()) null else removeAt(lastIndex)

    fun clearStrokes() {
        strokes.clear()
        undone.clear()
        stepPoints.clear()
        cancelStroke()
        reloadStep()
    }

    fun resetViewport() {
        viewport.reset()
        invalidate()
    }

    // ---------- Отрисовка ----------

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.WHITE)
        canvas.save()
        canvas.concat(viewport)

        strokes.forEach { drawStroke(canvas, it.path, it.color, it.width, it.style, it.points) }
        path?.let { drawStroke(canvas, it, color, strokeSize, style, points) }

        val side = min(width, height) * 0.88f
        canvas.save()
        canvas.translate((width - side) / 2f, (height - side) / 2f)
        canvas.scale(side / 320f, side / 320f)
        drawFinished(canvas)
        val step = activeStep()
        if (showTemplate && step != null) {
            val tint = if (step.color != 0) step.color else 0xFF5B7CF5.toInt()
            mask.shader = checker(tint)
            mask.alpha = 105
            mask.style = if (step.isFillZone) Paint.Style.FILL else Paint.Style.STROKE
            canvas.drawPath(step.path, mask)
            overlay.shader = null
            overlay.style = Paint.Style.STROKE
            overlay.strokeWidth = 1.2f
            overlay.color = 0xFF241438.toInt()
            canvas.drawPath(step.path, overlay)
            // точки там, где ещё нужно дорисовать
            overlay.style = Paint.Style.FILL
            live.forEach {
                overlay.color = Color.WHITE
                canvas.drawCircle(it.x, it.y, 2.2f, overlay)
                overlay.color = 0xFF241438.toInt()
                canvas.drawCircle(it.x, it.y, 1.2f, overlay)
            }
        }
        canvas.restore()
        canvas.restore()
    }

    private fun line(
        canvas: Canvas, p: Path, c: Int, w: Float, alpha: Int = 255,
        blur: Float = 0f, cap: Paint.Cap = Paint.Cap.ROUND, effect: PathEffect? = null
    ) {
        ink.color = c
        ink.alpha = alpha
        ink.strokeWidth = w
        ink.strokeCap = cap
        ink.pathEffect = effect
        ink.maskFilter = if (blur > 0f) BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL) else null
        canvas.drawPath(p, ink)
    }

    private fun drawStroke(canvas: Canvas, p: Path, c: Int, w: Float, s: BrushStyle, pts: List<PointF>) {
        when (s) {
            BrushStyle.LINER -> line(canvas, p, c, w)
            BrushStyle.PENCIL -> line(canvas, p, c, max(1f, w * 0.75f), 185,
                effect = DashPathEffect(floatArrayOf(3f, 2f), 0f))
            BrushStyle.CHARCOAL -> {
                line(canvas, p, c, w * 1.4f, 140, blur = max(1f, w * 0.45f))
                line(canvas, p, c, w * 1.4f, 210, effect = DashPathEffect(floatArrayOf(2f, 4f), 1f))
            }
            BrushStyle.WATERCOLOR -> {
                line(canvas, p, c, w * 2.2f, 55, blur = max(2f, w * 0.9f))
                line(canvas, p, c, w * 1.3f, 85, blur = max(2f, w * 0.9f))
            }
            BrushStyle.MARKER -> line(canvas, p, c, w * 1.6f, 110, cap = Paint.Cap.SQUARE)
            BrushStyle.CALLIGRAPHY -> line(canvas, p, c, w * 1.35f, cap = Paint.Cap.BUTT)
            BrushStyle.NEON -> {
                line(canvas, p, c, w * 2.4f, 110, blur = max(3f, w * 1.1f))
                line(canvas, p, Color.WHITE, max(1.2f, w * 0.55f), 240)
            }
            BrushStyle.SMUDGE -> line(canvas, p, Color.WHITE, w * 2f, 95, blur = max(3f, w * 1.2f))
            BrushStyle.ERASER -> line(canvas, p, Color.WHITE, w * 1.8f)
            BrushStyle.SPRAY -> {
                dots.color = c
                dots.alpha = 170
                val random = Random(c)
                for (pt in pts.filterIndexed { i, _ -> i % 3 == 0 }) repeat(5) {
                    val a = random.nextFloat() * 2f * PI.toFloat()
                    val d = random.nextFloat() * w * 1.8f
                    canvas.drawCircle(pt.x + cos(a) * d, pt.y + sin(a) * d, max(0.8f, w * 0.16f), dots)
                }
            }
            BrushStyle.STAMP_STAR -> stamps(canvas, pts, c, max(18f, w * 3.2f)) { _ -> star(w * 1.4f) }
            BrushStyle.STAMP_LEAF -> stamps(canvas, pts, c, max(20f, w * 3.4f)) { i ->
                val r = w * 1.5f
                val leaf = Path().apply {
                    moveTo(0f, -r); quadTo(r * 0.9f, 0f, 0f, r); quadTo(-r * 0.9f, 0f, 0f, -r)
                }
                leaf.transform(Matrix().apply { setRotate((i * 37) % 360f) })
                leaf
            }
        }
    }

    private fun stamps(canvas: Canvas, pts: List<PointF>, c: Int, gap: Float, shape: (Int) -> Path) {
        dots.color = c
        dots.alpha = 215
        var last: PointF? = null
        pts.forEachIndexed { i, pt ->
            val prev = last
            if (prev == null || hypot(pt.x - prev.x, pt.y - prev.y) >= gap) {
                canvas.save()
                canvas.translate(pt.x, pt.y)
                canvas.drawPath(shape(i), dots)
                canvas.restore()
                last = pt
            }
        }
    }

    private fun star(r: Float) = Path().apply {
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) r else r * 0.42f
            val a = Math.toRadians(i * 36.0 - 90.0)
            val x = (cos(a) * radius).toFloat()
            val y = (sin(a) * radius).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    // ---------- Касания ----------

    private fun toCanvas(x: Float, y: Float): PointF {
        val inverse = Matrix()
        viewport.invert(inverse)
        val p = floatArrayOf(x, y)
        inverse.mapPoints(p)
        return PointF(p[0], p[1])
    }

    private fun addPoint(x: Float, y: Float) {
        val p = toCanvas(x, y)
        path?.lineTo(p.x, p.y)
        points.lastOrNull()?.let { last ->
            val parts = (hypot(p.x - last.x, p.y - last.y) / 4f).toInt()
            for (i in 1 until parts) {
                val t = i.toFloat() / parts
                points.add(PointF(last.x + (p.x - last.x) * t, last.y + (p.y - last.y) * t))
            }
        }
        points.add(p)
    }

    private fun widthFor(e: MotionEvent, i: Int): Float {
        val stylus = e.getToolType(i) == MotionEvent.TOOL_TYPE_STYLUS
        val pressure = if (stylus) e.getPressure(i).coerceIn(0.15f, 1.5f) else 0.65f
        val tilt = if (stylus) e.getAxisValue(MotionEvent.AXIS_TILT, i).coerceIn(0f, 1.2f) else 0f
        val soft = brushStyle == BrushStyle.PENCIL || brushStyle == BrushStyle.CHARCOAL
        val base = if (brushStyle == BrushStyle.CALLIGRAPHY) 0.35f + pressure * 1.15f
        else 0.55f + pressure * 0.65f
        return max(0.8f, brushWidth * base * if (soft) 1f + tilt * 0.8f else 1f)
    }

    private fun cancelStroke() {
        path = null
        points.clear()
        pointerId = MotionEvent.INVALID_POINTER_ID
    }

    private fun rememberFingers(e: MotionEvent) {
        val dx = e.getX(1) - e.getX(0)
        val dy = e.getY(1) - e.getY(0)
        lastX = (e.getX(0) + e.getX(1)) / 2f
        lastY = (e.getY(0) + e.getY(1)) / 2f
        lastSpan = hypot(dx, dy)
        lastAngle = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
    }

    private fun moveViewport(e: MotionEvent) {
        val oldX = lastX
        val oldY = lastY
        val oldSpan = lastSpan
        val oldAngle = lastAngle
        rememberFingers(e)
        if (oldSpan <= 0f) return

        val values = FloatArray(9)
        viewport.getValues(values)
        val current = hypot(values[Matrix.MSCALE_X], values[Matrix.MSKEW_Y])
        val target = (current * lastSpan / oldSpan).coerceIn(0.6f, 5f)
        var turn = lastAngle - oldAngle
        if (turn > 180f) turn -= 360f
        if (turn < -180f) turn += 360f

        viewport.postTranslate(lastX - oldX, lastY - oldY)
        viewport.postScale(target / current, target / current, lastX, lastY)
        viewport.postRotate(turn, lastX, lastY)
        invalidate()
    }

    private fun finishStroke() {
        val drawn = path ?: return
        if (points.size == 1) drawn.lineTo(points[0].x + 0.1f, points[0].y)

        val active = activeStep()
        var stage = -1
        var step = -1
        var verdict: StrokeVerdict? = null

        if (style != BrushStyle.ERASER && active != null) {
            if (isOnTarget(active)) {
                stage = guideStage
                step = activeStepIndexInStage
                points.forEach { stepPoints.add(it to strokeSize) }
                remaining = live.toMutableList()
                verdict = evaluate(active)
            } else {
                live = remaining.toMutableList()
                emitProgress()
                verdict = evaluate(active).copy(accepted = false, message = "Мимо: ведите по выделенному участку")
            }
        }

        undone.clear()
        strokes.add(DrawingStrokeSnapshot(Path(drawn), color, strokeSize, style, points.toList(), stage, step))
        cancelStroke()

        verdict?.let {
            if (it.accepted) activeStepIndexInStage += 1
            onStepEvaluated?.invoke(it, activeStepIndexInStage)
        }
        onStrokesChanged?.invoke()
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                pointerId = event.getPointerId(0)
                val given = activeStep()?.color ?: 0
                color = if (given != 0) given else brushColor
                style = brushStyle
                strokeSize = widthFor(event, 0)
                val p = toCanvas(event.x, event.y)
                points.clear()
                points.add(p)
                path = Path().apply { moveTo(p.x, p.y) }
                coverLive(0)
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                cancelStroke()
                live = remaining.toMutableList()
                emitProgress()
                rememberFingers(event)
            }
            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    moveViewport(event)
                } else if (path != null) {
                    val i = event.findPointerIndex(pointerId)
                    if (i >= 0) {
                        val before = points.size
                        strokeSize = widthFor(event, i)
                        for (h in 0 until event.historySize) {
                            addPoint(event.getHistoricalX(i, h), event.getHistoricalY(i, h))
                        }
                        addPoint(event.getX(i), event.getY(i))
                        coverLive(before)
                    }
                }
            }
            MotionEvent.ACTION_POINTER_UP -> lastSpan = 0f
            MotionEvent.ACTION_UP -> {
                finishStroke()
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
            }
            MotionEvent.ACTION_CANCEL -> {
                cancelStroke()
                live = remaining.toMutableList()
                emitProgress()
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        invalidate()
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
