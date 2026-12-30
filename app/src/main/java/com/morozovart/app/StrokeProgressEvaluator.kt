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

/** Считает, какая часть выделенного участка уже обведена или закрашена. */
class StrokeProgressEvaluator {

    fun evaluateStepAccumulated(
        accumulatedPointsView: List<Pair<PointF, Float>>,
        viewWidth: Int,
        viewHeight: Int,
        step: GuidedStep,
        completedStepsInStage: Int,
        totalStepsInStage: Int
    ): StrokeVerdict {
        val total = totalStepsInStage.coerceAtLeast(1)
        fun stagePercent(done: Float) = (done / total * 100f).toInt().coerceIn(0, 100)
        val before = stagePercent(completedStepsInStage.toFloat())

        if (viewWidth <= 0 || viewHeight <= 0 || accumulatedPointsView.isEmpty()) {
            return StrokeVerdict(false, 0, "Зарисуйте выделенный участок в удобном темпе", before)
        }

        val targets = if (step.isFillZone) fillPoints(step.path) else contourPoints(step.path)
        val side = min(viewWidth, viewHeight) * 0.88f
        val scale = side / 320f
        val left = (viewWidth - side) / 2f
        val top = (viewHeight - side) / 2f

        val hits = targets.count { target ->
            val x = left + target.x * scale
            val y = top + target.y * scale
            accumulatedPointsView.any { (point, radius) -> hypot(point.x - x, point.y - y) <= radius }
        }

        val needed = if (step.isFillZone) 0.96f else 0.93f
        val percent = if (targets.isEmpty()) 100
        else (hits.toFloat() / targets.size / needed * 100f).toInt().coerceIn(0, 100)

        if (percent >= 100) {
            return StrokeVerdict(
                true, 100, "Готово! Переходим к следующему участку",
                stagePercent(completedStepsInStage + 1f)
            )
        }

        val message = if (step.isFillZone) "Закрашено $percent% — продолжайте заполнять область"
        else "Обведено $percent% контура — доведите оставшиеся линии"
        return StrokeVerdict(
            false, percent, message,
            stagePercent(completedStepsInStage + percent / 100f).coerceAtMost(99)
        )
    }

    /** Места (в координатах шаблона), которые ещё не закрашены. */
    fun missing(
        painted: List<Pair<PointF, Float>>, viewWidth: Int, viewHeight: Int, step: GuidedStep
    ): List<PointF> {
        val side = min(viewWidth, viewHeight) * 0.88f
        val scale = side / 320f
        val left = (viewWidth - side) / 2f
        val top = (viewHeight - side) / 2f
        val targets = if (step.isFillZone) fillPoints(step.path) else contourPoints(step.path)
        return targets.filter { t ->
            painted.none { (p, r) -> hypot(p.x - (left + t.x * scale), p.y - (top + t.y * scale)) <= r }
        }
    }

    /** Точки вдоль всех линий контура. */
    private fun contourPoints(path: Path, gap: Float = 6f): List<PointF> {
        val result = mutableListOf<PointF>()
        val measure = PathMeasure(path, false)
        val position = FloatArray(2)
        do {
            var distance = 0f
            while (distance <= measure.length) {
                if (measure.getPosTan(distance, position, null)) {
                    result.add(PointF(position[0], position[1]))
                }
                distance += gap
            }
        } while (measure.nextContour())
        return result
    }

    /** Сетка точек внутри области заливки. Мелкие детали получают более частую сетку. */
    private fun fillPoints(path: Path): List<PointF> {
        val bounds = RectF()
        path.computeBounds(bounds, true)
        val region = Region().apply { setPath(path, Region(0, 0, 320, 320)) }
        val gap = (min(bounds.width(), bounds.height()) / 8f).toInt().coerceIn(3, 12)

        val result = mutableListOf<PointF>()
        for (y in floor(bounds.top).toInt()..ceil(bounds.bottom).toInt() step gap) {
            for (x in floor(bounds.left).toInt()..ceil(bounds.right).toInt() step gap) {
                if (region.contains(x, y)) result.add(PointF(x.toFloat(), y.toFloat()))
            }
        }
        return result
    }
}
