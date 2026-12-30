package com.morozovart.app

import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Region
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.min

data class StrokeVerdict(
    val accepted: Boolean,
    val scorePercent: Int,
    val message: String,
    val stagePercent: Int
)

/** Проверочные точки участка и процент их покрытия. */
class StrokeProgressEvaluator {

    /** Точки, которые нужно закрыть кистью (в координатах экрана). */
    fun targets(step: GuidedStep, viewWidth: Int, viewHeight: Int): List<PointF> {
        val side = min(viewWidth, viewHeight) * 0.88f
        val left = (viewWidth - side) / 2f
        val top = (viewHeight - side) / 2f
        val points = if (step.isFillZone) fillPoints(step.path) else contourPoints(step.path)
        return points.map { PointF(left + it.x * side / 320f, top + it.y * side / 320f) }
    }

    /** Убирает из списка точки, накрытые кистью. */
    fun cover(remaining: MutableList<PointF>, brush: PointF, radius: Float) {
        remaining.removeAll { hypot(it.x - brush.x, it.y - brush.y) <= radius }
    }

    fun percent(total: Int, left: Int, fill: Boolean): Int {
        if (total == 0) return 100
        val needed = if (fill) 0.96f else 0.93f
        return ((total - left).toFloat() / total / needed * 100f).toInt().coerceIn(0, 100)
    }

    private fun contourPoints(path: Path): List<PointF> {
        val result = mutableListOf<PointF>()
        val measure = PathMeasure(path, false)
        val position = FloatArray(2)
        do {
            var distance = 0f
            while (distance <= measure.length) {
                if (measure.getPosTan(distance, position, null)) result.add(PointF(position[0], position[1]))
                distance += 4f
            }
        } while (measure.nextContour())
        return result
    }

    private fun fillPoints(path: Path): List<PointF> {
        val bounds = RectF()
        path.computeBounds(bounds, true)
        val region = Region().apply { setPath(path, Region(0, 0, 320, 320)) }
        val gap = (min(bounds.width(), bounds.height()) / 10f).toInt().coerceIn(2, 8)
        val result = mutableListOf<PointF>()
        for (y in floor(bounds.top).toInt()..ceil(bounds.bottom).toInt() step gap) {
            for (x in floor(bounds.left).toInt()..ceil(bounds.right).toInt() step gap) {
                if (region.contains(x, y)) result.add(PointF(x.toFloat(), y.toFloat()))
            }
        }
        return result
    }
}
