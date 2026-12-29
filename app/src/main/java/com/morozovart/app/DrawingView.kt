package com.morozovart.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.view.View
import kotlin.math.max

class DrawingView(context: Context) : View(context) {
    private data class Stroke(val path: Path, val width: Float)
    private val strokes = mutableListOf<Stroke>()
    private var currentPath: Path? = null
    private var currentWidth = 5f
    var template: Int = 0
        set(value) { field = value; invalidate() }
    var showTemplate: Boolean = true
        set(value) { field = value; invalidate() }

    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF253B35.toInt()
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val guide = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFDAE4DF.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 4f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xFFFFFFFF.toInt())
        if (showTemplate) drawGuide(canvas)
        strokes.forEach { s -> ink.strokeWidth = s.width; canvas.drawPath(s.path, ink) }
        currentPath?.let { ink.strokeWidth = currentWidth; canvas.drawPath(it, ink) }
    }

    private fun drawGuide(c: Canvas) {
        val save = c.save()
        val side = minOf(width, height) * 0.72f
        c.translate((width - side) / 2f, (height - side) / 2f)
        c.scale(side / 300f, side / 300f)
        when (template) {
            0 -> { // flower
                for (i in 0 until 8) {
                    c.save(); c.rotate(i * 45f, 150f, 130f)
                    c.drawOval(132f, 55f, 168f, 132f, guide); c.restore()
                }
                c.drawCircle(150f, 130f, 23f, guide)
                c.drawPath(Path().apply { moveTo(150f,153f); lineTo(150f,270f); moveTo(150f,220f); quadTo(95f,180f,85f,230f); quadTo(120f,250f,150f,220f) }, guide)
            }
            1 -> { // house
                c.drawPath(Path().apply { moveTo(45f,145f); lineTo(150f,55f); lineTo(255f,145f); lineTo(235f,145f); lineTo(235f,260f); lineTo(65f,260f); lineTo(65f,145f); close() }, guide)
                c.drawRect(130f,185f,175f,260f,guide); c.drawRect(85f,160f,115f,190f,guide)
            }
            else -> { // fish
                c.drawOval(55f,95f,235f,205f,guide)
                c.drawPath(Path().apply { moveTo(225f,150f); lineTo(275f,105f); lineTo(275f,195f); close() }, guide)
                c.drawCircle(95f,135f,7f,guide)
            }
        }
        c.restoreToCount(save)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val index = event.actionIndex
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.getToolType(index) == MotionEvent.TOOL_TYPE_ERASER) return true
                currentPath = Path().apply { moveTo(event.getX(index), event.getY(index)) }
                currentWidth = pressureWidth(event, index)
                invalidate(); return true
            }
            MotionEvent.ACTION_MOVE -> {
                val p = currentPath ?: return true
                val i = event.findPointerIndex(event.getPointerId(0))
                if (i >= 0) { p.lineTo(event.getX(i), event.getY(i)); currentWidth = pressureWidth(event, i) }
                invalidate(); return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                currentPath?.let { strokes.add(Stroke(it, currentWidth)) }
                currentPath = null
                performClick(); invalidate(); return true
            }
            MotionEvent.ACTION_CANCEL -> { currentPath = null; invalidate(); return true }
        }
        return true
    }

    private fun pressureWidth(e: MotionEvent, i: Int): Float {
        val pressure = if (e.getToolType(i) == MotionEvent.TOOL_TYPE_STYLUS) e.getPressure(i).coerceIn(0.15f, 1f) else 0.65f
        return max(2.5f, 2.5f + pressure * 7f)
    }
    override fun performClick(): Boolean { super.performClick(); return true }
}
