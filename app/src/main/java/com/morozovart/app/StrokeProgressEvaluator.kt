package com.morozovart.app

import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.Region
import kotlin.math.hypot
import kotlin.math.min

data class StageEvaluationResult(
    val percent: Int,
    val remainingCanvasPoints: List<PointF>
)

class StrokeProgressEvaluator {
    private var cachedTemplateIndex = -1
    private var outlineTargets: List<PointF> = emptyList()
    private var fillTargets: List<PointF> = emptyList()
    private var detailTargets: List<PointF> = emptyList()

    fun invalidateCache() {
        cachedTemplateIndex = -1
    }

    private fun ensureTargets(template: Int) {
        if (cachedTemplateIndex == template && outlineTargets.isNotEmpty()) return
        cachedTemplateIndex = template
        val paths = TemplateArtRenderer.buildPaths(template)
        outlineTargets = samplePathPoints(paths.outline, step = 12f)
        detailTargets = samplePathPoints(paths.details, step = 12f)

        val region = Region()
        val clip = Region(0, 0, 320, 320)
        region.setPath(paths.fillArea, clip)
        val grid = mutableListOf<PointF>()
        for (y in 24..296 step 18) {
            for (x in 24..296 step 18) {
                if (region.contains(x, y)) grid.add(PointF(x.toFloat(), y.toFloat()))
            }
        }
        fillTargets = grid
    }

    private fun samplePathPoints(path: Path, step: Float): List<PointF> {
        val list = mutableListOf<PointF>()
        val pm = PathMeasure(path, false)
        val pos = FloatArray(2)
        do {
            val len = pm.length
            var dist = 0f
            while (dist <= len) {
                if (pm.getPosTan(dist, pos, null)) {
                    list.add(PointF(pos[0], pos[1]))
                }
                dist += step
            }
        } while (pm.nextContour())
        return list
    }

    fun evaluate(
        viewWidth: Int,
        viewHeight: Int,
        template: Int,
        guideStage: Int,
        strokePointsWithRadius: List<Pair<PointF, Float>>
    ): StageEvaluationResult {
        if (viewWidth <= 0 || viewHeight <= 0) return StageEvaluationResult(0, emptyList())
        ensureTargets(template)

        val targets = when (guideStage) {
            0 -> outlineTargets
            1 -> fillTargets
            else -> detailTargets
        }
        if (targets.isEmpty()) return StageEvaluationResult(100, emptyList())

        val side = min(viewWidth, viewHeight) * 0.88f
        val offsetX = (viewWidth - side) / 2f
        val offsetY = (viewHeight - side) / 2f
        val scale = side / 320f

        val remaining = mutableListOf<PointF>()
        var hitCount = 0

        for (t in targets) {
            val tx = offsetX + t.x * scale
            val ty = offsetY + t.y * scale
            var hit = false
            for ((pt, rad) in strokePointsWithRadius) {
                if (hypot(pt.x - tx, pt.y - ty) <= rad) {
                    hit = true
                    break
                }
            }
            if (hit) {
                hitCount++
            } else {
                remaining.add(PointF(tx, ty))
            }
        }

        val rawRatio = hitCount.toFloat() / targets.size.toFloat()
        val pct = ((rawRatio / 0.85f) * 100f).toInt().coerceIn(0, 100)
        return StageEvaluationResult(pct, if (pct >= 100) emptyList() else remaining)
    }
}
