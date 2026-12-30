package com.morozovart.app

import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.Region
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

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
        outlineTargets = samplePathPoints(paths.outline, step = 10f)
        detailTargets = samplePathPoints(paths.details, step = 10f)

        val region = Region()
        val clip = Region(0, 0, 320, 320)
        region.setPath(paths.fillArea, clip)
        val grid = mutableListOf<PointF>()
        for (y in 20..300 step 14) {
            for (x in 20..300 step 14) {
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

    fun calculatePercent(
        viewWidth: Int,
        viewHeight: Int,
        template: Int,
        guideStage: Int,
        strokePointsWithRadius: List<Pair<PointF, Float>>
    ): Int {
        if (viewWidth <= 0 || viewHeight <= 0) return 0
        ensureTargets(template)

        val targets = when (guideStage) {
            0 -> outlineTargets
            1 -> fillTargets
            else -> detailTargets
        }
        if (targets.isEmpty()) return 100
        if (strokePointsWithRadius.isEmpty()) return 0

        val side = min(viewWidth, viewHeight) * 0.88f
        val offsetX = (viewWidth - side) / 2f
        val offsetY = (viewHeight - side) / 2f
        val scale = side / 320f

        var hitCount = 0
        for (t in targets) {
            val tx = offsetX + t.x * scale
            val ty = offsetY + t.y * scale
            var hit = false
            for ((pt, rad) in strokePointsWithRadius) {
                if (abs(pt.x - tx) <= rad && abs(pt.y - ty) <= rad) {
                    hit = true
                    break
                }
            }
            if (hit) hitCount++
        }

        val rawRatio = hitCount.toFloat() / targets.size.toFloat()
        return ((rawRatio / 0.86f) * 100f).toInt().coerceIn(0, 100)
    }
}
