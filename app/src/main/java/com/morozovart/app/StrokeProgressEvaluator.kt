package com.morozovart.app

import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.Region
import kotlin.math.hypot
import kotlin.math.min

data class StrokeVerdict(
    val accepted: Boolean,
    val scorePercent: Int,
    val message: String,
    val stagePercent: Int
)

class StrokeProgressEvaluator {

    private fun samplePath(path: Path, step: Float = 8f): List<PointF> {
        val result = mutableListOf<PointF>()
        val pm = PathMeasure(path, false)
        val pos = FloatArray(2)
        do {
            val len = pm.length
            var d = 0f
            while (d <= len) {
                if (pm.getPosTan(d, pos, null)) {
                    result.add(PointF(pos[0], pos[1]))
                }
                d += step
            }
        } while (pm.nextContour())
        return result
    }

    private fun sampleFillZone(path: Path): List<PointF> {
        val region = Region()
        val clip = Region(0, 0, 320, 320)
        region.setPath(path, clip)
        val pts = mutableListOf<PointF>()
        for (y in 20..300 step 14) {
            for (x in 20..300 step 14) {
                if (region.contains(x, y)) pts.add(PointF(x.toFloat(), y.toFloat()))
            }
        }
        return pts
    }

    fun evaluateStepAccumulated(
        accumulatedPointsView: List<Pair<PointF, Float>>,
        viewWidth: Int,
        viewHeight: Int,
        step: GuidedStep,
        completedStepsInStage: Int,
        totalStepsInStage: Int
    ): StrokeVerdict {
        val baseStagePct = if (totalStepsInStage == 0) 100
        else ((completedStepsInStage.toFloat() / totalStepsInStage) * 100f).toInt()

        if (viewWidth <= 0 || viewHeight <= 0 || accumulatedPointsView.isEmpty()) {
            return StrokeVerdict(false, 0, "Зарисуйте выделенную область в удобном для вас темпе", baseStagePct)
        }

        val targetPts = if (step.isFillZone) sampleFillZone(step.path) else samplePath(step.path, step = 8f)
        if (targetPts.isEmpty()) {
            val nextPct = (((completedStepsInStage + 1).toFloat() / totalStepsInStage) * 100f).toInt().coerceIn(0, 100)
            return StrokeVerdict(true, 100, "Участок завершён на 100%!", nextPct)
        }

        val side = min(viewWidth, viewHeight) * 0.88f
        val offsetX = (viewWidth - side) / 2f
        val offsetY = (viewHeight - side) / 2f
        val scale = side / 320f

        var hit = 0
        for (t in targetPts) {
            val tx = offsetX + t.x * scale
            val ty = offsetY + t.y * scale
            for ((pt, rad) in accumulatedPointsView) {
                if (hypot(pt.x - tx, pt.y - ty) <= rad) {
                    hit++
                    break
                }
            }
        }

        val threshold = if (step.isFillZone) 0.82f else 0.85f
        val stepPct = ((hit.toFloat() / targetPts.size.toFloat()) / threshold * 100f).toInt().coerceIn(0, 100)

        return if (stepPct >= 100) {
            val nextPct = (((completedStepsInStage + 1).toFloat() / totalStepsInStage) * 100f).toInt().coerceIn(0, 100)
            StrokeVerdict(true, 100, "Готово! Переходим к следующему участку", nextPct)
        } else {
            val partialStagePct = (((completedStepsInStage + stepPct / 100f) / totalStepsInStage) * 100f).toInt().coerceIn(0, 99)
            val hint = if (step.isFillZone) "Закрашено $stepPct% — продолжайте заполнять область"
            else "Обведено $stepPct% контура — доведите оставшиеся штрихи"
            StrokeVerdict(false, stepPct, hint, partialStagePct)
        }
    }
}
