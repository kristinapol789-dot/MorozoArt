package com.morozovart.app

import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.Region
import kotlin.math.*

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

    fun evaluateFillZone(
        allStageFillPointsView: List<Pair<PointF, Float>>,
        viewWidth: Int,
        viewHeight: Int,
        step: GuidedStep,
        completedStepsInStage: Int,
        totalStepsInStage: Int
    ): StrokeVerdict {
        val baseStagePct = if (totalStepsInStage == 0) 100
        else ((completedStepsInStage.toFloat() / totalStepsInStage) * 100f).toInt()

        if (viewWidth <= 0 || viewHeight <= 0 || allStageFillPointsView.isEmpty()) {
            return StrokeVerdict(false, 0, "Закрасьте выделенную область внутри контура", baseStagePct)
        }

        val zonePts = sampleFillZone(step.path)
        if (zonePts.isEmpty()) {
            val nextPct = (((completedStepsInStage + 1).toFloat() / totalStepsInStage) * 100f).toInt().coerceIn(0, 100)
            return StrokeVerdict(true, 100, "Зона закрашена на 100%!", nextPct)
        }

        val side = min(viewWidth, viewHeight) * 0.88f
        val offsetX = (viewWidth - side) / 2f
        val offsetY = (viewHeight - side) / 2f
        val scale = side / 320f

        var hit = 0
        for (z in zonePts) {
            val zx = offsetX + z.x * scale
            val zy = offsetY + z.y * scale
            for ((pt, rad) in allStageFillPointsView) {
                if (hypot(pt.x - zx, pt.y - zy) <= rad) {
                    hit++
                    break
                }
            }
        }

        val zonePct = ((hit.toFloat() / zonePts.size.toFloat()) / 0.82f * 100f).toInt().coerceIn(0, 100)
        return if (zonePct >= 100) {
            val nextPct = (((completedStepsInStage + 1).toFloat() / totalStepsInStage) * 100f).toInt().coerceIn(0, 100)
            StrokeVerdict(true, 100, "Зона закрашена! Переходим дальше", nextPct)
        } else {
            val partialStagePct = (((completedStepsInStage + zonePct / 100f) / totalStepsInStage) * 100f).toInt().coerceIn(0, 99)
            StrokeVerdict(false, zonePct, "Закрашено $zonePct% зоны — продолжайте штриховку", partialStagePct)
        }
    }

    fun evaluateStrokeAgainstStep(
        userPointsView: List<PointF>,
        pressures: List<Float>,
        isStylus: Boolean,
        viewWidth: Int,
        viewHeight: Int,
        step: GuidedStep,
        completedStepsInStage: Int,
        totalStepsInStage: Int
    ): StrokeVerdict {
        val baseStagePct = if (totalStepsInStage == 0) 100
        else ((completedStepsInStage.toFloat() / totalStepsInStage) * 100f).toInt()

        if (userPointsView.size < 2 || viewWidth <= 0 || viewHeight <= 0) {
            return StrokeVerdict(false, 0, "Проведите линию по пунктирной подсказке", baseStagePct)
        }

        val side = min(viewWidth, viewHeight) * 0.88f
        val offsetX = (viewWidth - side) / 2f
        val offsetY = (viewHeight - side) / 2f
        val scale = side / 320f

        val userNorm = userPointsView.map {
            PointF((it.x - offsetX) / scale, (it.y - offsetY) / scale)
        }

        val targetPts = samplePath(step.path, step = 6f)
        if (targetPts.size < 2) {
            val nextPct = (((completedStepsInStage + 1).toFloat() / totalStepsInStage) * 100f).toInt().coerceIn(0, 100)
            return StrokeVerdict(true, 100, "Точность 100%", nextPct)
        }

        // 1. Позиционная точность: строгий допуск (20 ед.), чтобы нельзя было зацепить чужие линии
        val tolerance = 20f
        var closeCount = 0
        for (u in userNorm) {
            var minDist = Float.MAX_VALUE
            for (t in targetPts) {
                val d = hypot(u.x - t.x, u.y - t.y)
                if (d < minDist) minDist = d
            }
            if (minDist <= tolerance) closeCount++
        }
        val userPrecision = closeCount.toFloat() / userNorm.size.toFloat()

        var targetCovered = 0
        for (t in targetPts) {
            var minDist = Float.MAX_VALUE
            for (u in userNorm) {
                val d = hypot(u.x - t.x, u.y - t.y)
                if (d < minDist) minDist = d
            }
            if (minDist <= tolerance) targetCovered++
        }
        val targetCoverage = targetCovered.toFloat() / targetPts.size.toFloat()

        if (targetCoverage < 0.72f) {
            return StrokeVerdict(
                accepted = false,
                scorePercent = (targetCoverage * 100f).toInt(),
                message = "Доведите линию от начала до конца стрелки (${(targetCoverage * 100f).toInt()}%)",
                stagePercent = baseStagePct
            )
        }

        val posScore = (userPrecision * 0.45f + targetCoverage * 0.55f).coerceIn(0f, 1f)

        // 2. Угол и направление движения (25%)
        val tStart = targetPts.first()
        val tEnd = targetPts.last()
        val tDx = tEnd.x - tStart.x
        val tDy = tEnd.y - tStart.y
        val tLen = hypot(tDx, tDy)

        val uStart = userNorm.first()
        val uEnd = userNorm.last()
        val uDx = uEnd.x - uStart.x
        val uDy = uEnd.y - uStart.y
        val uLen = hypot(uDx, uDy)

        val dirScore = if (tLen < 12f || uLen < 8f) {
            1.0f
        } else {
            val dot = (tDx * uDx + tDy * uDy) / (tLen * uLen)
            if (dot < -0.15f) {
                return StrokeVerdict(false, 35, "Неверное направление! Ведите линию по стрелке", baseStagePct)
            }
            ((dot + 0.2f) / 1.2f).coerceIn(0f, 1f)
        }

        // 3. Плавность и кривизна (15%)
        var sharpTurns = 0
        if (userNorm.size >= 4) {
            for (i in 1 until userNorm.size - 1) {
                val v1x = userNorm[i].x - userNorm[i - 1].x
                val v1y = userNorm[i].y - userNorm[i - 1].y
                val v2x = userNorm[i + 1].x - userNorm[i].x
                val v2y = userNorm[i + 1].y - userNorm[i].y
                val l1 = hypot(v1x, v1y)
                val l2 = hypot(v2x, v2y)
                if (l1 > 2f && l2 > 2f) {
                    val cosA = (v1x * v2x + v1y * v2y) / (l1 * l2)
                    if (cosA < -0.3f) sharpTurns++
                }
            }
        }
        val smoothnessScore = (1f - (sharpTurns.toFloat() / max(4, userNorm.size / 3))).coerceIn(0.3f, 1f)

        // 4. Сила нажима стилуса (15%)
        val pressureScore = if (!isStylus || pressures.isEmpty()) {
            0.95f
        } else {
            val avgP = pressures.average().toFloat()
            when {
                avgP < step.expectedPressure.start -> (0.7f + (avgP / step.expectedPressure.start) * 0.3f).coerceIn(0.5f, 1f)
                avgP > step.expectedPressure.endInclusive -> 0.78f
                else -> 1.0f
            }
        }

        val totalScore = ((posScore * 0.45f + dirScore * 0.25f + smoothnessScore * 0.15f + pressureScore * 0.15f) * 100f)
            .toInt().coerceIn(0, 100)

        return if (totalScore >= 75) {
            val nextPct = (((completedStepsInStage + 1).toFloat() / totalStepsInStage) * 100f).toInt().coerceIn(0, 100)
            StrokeVerdict(true, totalScore, "Точность $totalScore% — линия принята!", nextPct)
        } else {
            val reason = when {
                userPrecision < 0.5f -> "Линия ушла в сторону от контура ($totalScore%)"
                smoothnessScore < 0.6f -> "Линия дрожит — проведите плавнее ($totalScore%)"
                else -> "Точность $totalScore% (нужно от 75%) — повторите попытку"
            }
            StrokeVerdict(false, totalScore, reason, baseStagePct)
        }
    }
}
