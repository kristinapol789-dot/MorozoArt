package com.morozovart.app

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.min

object TemplateArtRenderer {
    val titles = listOf(
        "Орхидея", "Ромашка", "Роза", "Гортензия", "Тюльпан",
        "Домик", "Рыбка", "Бабочка", "Кот", "Горы", "Чашка",
        "Ветка", "Ракета", "Велосипед", "Парусник", "Гитара", "Портрет"
    )

    private val guide = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF7B9489.toInt(); style = Paint.Style.STROKE
        strokeWidth = 3.2f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val detail = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFAABEB5.toInt(); style = Paint.Style.STROKE
        strokeWidth = 2.0f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val sketch = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFC5D4CD.toInt(); style = Paint.Style.STROKE
        strokeWidth = 2.2f; strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(6f, 6f), 0f)
    }
    private val colorFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private fun p(c: Canvas, paint: Paint, build: Path.() -> Unit) {
        c.drawPath(Path().apply(build), paint)
    }

    fun draw(c: Canvas, index: Int, stage: Int = 1) {
        when (index) {
            0 -> drawOrchid(c, stage)
            1 -> drawChamomile(c, stage)
            2 -> drawRose(c, stage)
            3 -> drawHydrangea(c, stage)
            4 -> drawTulip(c, stage)
            5 -> drawHouse(c, stage)
            6 -> drawFish(c, stage)
            7 -> drawButterfly(c, stage)
            8 -> drawCat(c, stage)
            9 -> drawMountains(c, stage)
            10 -> drawCup(c, stage)
            11 -> drawBranch(c, stage)
            12 -> drawRocket(c, stage)
            13 -> drawBicycle(c, stage)
            14 -> drawSailboat(c, stage)
            15 -> drawGuitar(c, stage)
            else -> drawPortrait(c, stage)
        }
    }

    private fun drawOrchid(c: Canvas, stage: Int) {
        if (stage == 0) {
            p(c, sketch) { moveTo(160f, 295f); cubicTo(145f, 220f, 175f, 150f, 160f, 95f) }
            c.drawCircle(160f, 115f, 65f, sketch); c.drawCircle(160f, 120f, 22f, sketch); return
        }
        if (stage == 2) {
            colorFill.color = 0x44E58AB2.toInt(); c.drawCircle(160f, 115f, 64f, colorFill)
            colorFill.color = 0x669E334B.toInt(); c.drawCircle(160f, 132f, 20f, colorFill)
            colorFill.color = 0x554F9D69.toInt(); c.drawOval(85f, 230f, 160f, 285f, colorFill); c.drawOval(160f, 235f, 235f, 285f, colorFill)
        }
        p(c, guide) { moveTo(160f, 295f); cubicTo(148f, 230f, 172f, 175f, 160f, 135f) }
        p(c, guide) { moveTo(156f, 275f); cubicTo(105f, 285f, 75f, 250f, 95f, 228f); cubicTo(120f, 235f, 145f, 255f, 156f, 275f) }
        p(c, guide) { moveTo(162f, 278f); cubicTo(215f, 285f, 245f, 252f, 225f, 230f); cubicTo(200f, 236f, 175f, 256f, 162f, 278f) }
        p(c, guide) { moveTo(160f, 102f); cubicTo(135f, 55f, 145f, 32f, 160f, 30f); cubicTo(175f, 32f, 185f, 55f, 160f, 102f) }
        p(c, guide) { moveTo(146f, 112f); cubicTo(95f, 75f, 72f, 102f, 92f, 132f); cubicTo(115f, 142f, 135f, 130f, 146f, 112f) }
        p(c, guide) { moveTo(174f, 112f); cubicTo(225f, 75f, 248f, 102f, 228f, 132f); cubicTo(205f, 142f, 185f, 130f, 174f, 112f) }
        p(c, guide) { moveTo(150f, 128f); cubicTo(110f, 145f, 105f, 188f, 135f, 186f); cubicTo(152f, 175f, 156f, 150f, 150f, 128f) }
        p(c, guide) { moveTo(170f, 128f); cubicTo(210f, 145f, 215f, 188f, 185f, 186f); cubicTo(168f, 175f, 164f, 150f, 170f, 128f) }
        p(c, guide) { moveTo(160f, 112f); cubicTo(140f, 125f, 142f, 156f, 160f, 160f); cubicTo(178f, 156f, 180f, 125f, 160f, 112f) }
        p(c, detail) { moveTo(160f, 120f); lineTo(160f, 150f); moveTo(110f, 112f); lineTo(140f, 115f); moveTo(210f, 112f); lineTo(180f, 115f) }
    }

    private fun drawChamomile(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawCircle(160f, 122f, 75f, sketch); c.drawCircle(160f, 122f, 24f, sketch); p(c, sketch) { moveTo(160f, 148f); lineTo(158f, 295f) }; return }
        if (stage == 2) {
            colorFill.color = 0x55E6C84F.toInt(); c.drawCircle(160f, 122f, 24f, colorFill)
            colorFill.color = 0x4475B9E7.toInt(); c.drawCircle(160f, 122f, 72f, colorFill)
            colorFill.color = 0x554F9D69.toInt(); c.drawOval(95f, 215f, 160f, 250f, colorFill)
        }
        for (i in 0 until 14) {
            c.save(); c.rotate(i * (360f / 14f), 160f, 122f)
            p(c, guide) { moveTo(153f, 98f); cubicTo(147f, 55f, 152f, 34f, 160f, 34f); cubicTo(168f, 34f, 173f, 55f, 167f, 98f) }
            c.restore()
        }
        c.drawCircle(160f, 122f, 24f, guide)
        p(c, detail) { c.drawCircle(153f, 116f, 2f, detail); c.drawCircle(166f, 118f, 2f, detail); c.drawCircle(159f, 128f, 2f, detail) }
        p(c, guide) { moveTo(160f, 146f); cubicTo(155f, 200f, 165f, 245f, 156f, 295f) }
        p(c, guide) { moveTo(159f, 232f); cubicTo(125f, 210f, 95f, 218f, 88f, 236f); cubicTo(112f, 248f, 138f, 242f, 159f, 232f) }
        p(c, guide) { moveTo(160f, 255f); cubicTo(195f, 235f, 222f, 242f, 228f, 258f); cubicTo(205f, 268f, 180f, 264f, 160f, 255f) }
    }

    private fun drawRose(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawOval(100f, 45f, 220f, 165f, sketch); p(c, sketch) { moveTo(160f, 165f); lineTo(160f, 295f) }; return }
        if (stage == 2) {
            colorFill.color = 0x55E45757.toInt(); c.drawOval(102f, 48f, 218f, 162f, colorFill)
            colorFill.color = 0x554F9D69.toInt(); c.drawOval(80f, 205f, 158f, 245f, colorFill); c.drawOval(162f, 220f, 238f, 258f, colorFill)
        }
        p(c, guide) { moveTo(160f, 164f); cubicTo(98f, 160f, 92f, 88f, 132f, 62f); cubicTo(150f, 50f, 175f, 50f, 192f, 65f); cubicTo(228f, 95f, 220f, 160f, 160f, 164f) }
        p(c, guide) { moveTo(122f, 98f); cubicTo(128f, 135f, 192f, 135f, 198f, 98f) }
        p(c, guide) { moveTo(138f, 82f); cubicTo(145f, 65f, 178f, 65f, 182f, 84f); cubicTo(185f, 102f, 145f, 106f, 145f, 88f); cubicTo(145f, 78f, 168f, 76f, 168f, 88f) }
        p(c, guide) { moveTo(145f, 162f); lineTo(128f, 178f); lineTo(152f, 168f); moveTo(175f, 162f); lineTo(192f, 178f); lineTo(168f, 168f) }
        p(c, guide) { moveTo(160f, 166f); lineTo(160f, 295f) }
        p(c, guide) { moveTo(160f, 195f); lineTo(150f, 190f); lineTo(160f, 202f); moveTo(160f, 248f); lineTo(170f, 243f); lineTo(160f, 255f) }
        p(c, guide) { moveTo(160f, 222f); cubicTo(125f, 198f, 88f, 208f, 82f, 232f); cubicTo(110f, 245f, 140f, 236f, 160f, 222f) }
        p(c, guide) { moveTo(160f, 236f); cubicTo(195f, 212f, 232f, 222f, 238f, 245f); cubicTo(210f, 258f, 180f, 248f, 160f, 236f) }
        p(c, detail) { moveTo(96f, 229f); lineTo(152f, 223f); moveTo(224f, 242f); lineTo(168f, 237f) }
    }

    private fun drawHydrangea(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawCircle(160f, 128f, 82f, sketch); p(c, sketch) { moveTo(160f, 210f); lineTo(160f, 295f) }; return }
        if (stage == 2) {
            colorFill.color = 0x4475B9E7.toInt(); c.drawCircle(160f, 128f, 80f, colorFill)
            colorFill.color = 0x338967B2.toInt(); c.drawCircle(145f, 115f, 45f, colorFill)
            colorFill.color = 0x554F9D69.toInt(); c.drawOval(85f, 215f, 155f, 265f, colorFill); c.drawOval(165f, 215f, 235f, 265f, colorFill)
        }
        val centers = listOf(
            floatArrayOf(160f, 75f), floatArrayOf(118f, 95f), floatArrayOf(202f, 95f),
            floatArrayOf(102f, 138f), floatArrayOf(160f, 128f), floatArrayOf(218f, 138f),
            floatArrayOf(122f, 175f), floatArrayOf(198f, 175f), floatArrayOf(160f, 182f)
        )
        for ((idx, pt) in centers.withIndex()) {
            val cx = pt[0]; val cy = pt[1]; c.save(); c.rotate((idx * 17f), cx, cy)
            for (k in 0 until 4) {
                c.rotate(90f, cx, cy)
                p(c, guide) { moveTo(cx, cy - 4f); cubicTo(cx - 14f, cy - 18f, cx - 10f, cy - 30f, cx, cy - 30f); cubicTo(cx + 10f, cy - 30f, cx + 14f, cy - 18f, cx, cy - 4f) }
            }
            c.drawCircle(cx, cy, 3f, detail); c.restore()
        }
        p(c, guide) { moveTo(160f, 210f); lineTo(160f, 295f) }
        p(c, guide) { moveTo(160f, 240f); cubicTo(120f, 210f, 82f, 222f, 80f, 252f); cubicTo(108f, 270f, 140f, 258f, 160f, 240f) }
        p(c, guide) { moveTo(160f, 240f); cubicTo(200f, 210f, 238f, 222f, 240f, 252f); cubicTo(212f, 270f, 180f, 258f, 160f, 240f) }
    }

    private fun drawTulip(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawOval(115f, 45f, 205f, 155f, sketch); p(c, sketch) { moveTo(160f, 155f); lineTo(160f, 295f) }; return }
        if (stage == 2) {
            colorFill.color = 0x55F29E4C.toInt(); c.drawOval(116f, 48f, 204f, 154f, colorFill)
            colorFill.color = 0x554F9D69.toInt(); c.drawOval(95f, 175f, 155f, 290f, colorFill); c.drawOval(165f, 185f, 225f, 290f, colorFill)
        }
        p(c, guide) { moveTo(160f, 156f); cubicTo(110f, 152f, 108f, 82f, 132f, 48f); cubicTo(145f, 68f, 152f, 85f, 155f, 110f) }
        p(c, guide) { moveTo(160f, 156f); cubicTo(210f, 152f, 212f, 82f, 188f, 48f); cubicTo(175f, 68f, 168f, 85f, 165f, 110f) }
        p(c, guide) { moveTo(136f, 92f); cubicTo(145f, 55f, 155f, 42f, 160f, 42f); cubicTo(165f, 42f, 175f, 55f, 184f, 92f) }
        p(c, guide) { moveTo(160f, 156f); lineTo(160f, 295f) }
        p(c, guide) { moveTo(156f, 292f); cubicTo(105f, 265f, 88f, 205f, 112f, 162f); cubicTo(132f, 198f, 146f, 245f, 156f, 292f) }
        p(c, guide) { moveTo(164f, 292f); cubicTo(215f, 268f, 230f, 215f, 208f, 175f); cubicTo(188f, 208f, 174f, 250f, 164f, 292f) }
    }

    private fun drawHouse(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawRect(66f, 145f, 254f, 290f, sketch); p(c, sketch) { moveTo(45f, 145f); lineTo(160f, 45f); lineTo(275f, 145f) }; return }
        if (stage == 2) { colorFill.color = 0x44F4B49A.toInt(); c.drawRect(66f, 150f, 254f, 292f, colorFill); colorFill.color = 0x55E45757.toInt(); p(c, colorFill) { moveTo(45f, 145f); lineTo(160f, 45f); lineTo(275f, 145f); close() } }
        p(c, guide) { moveTo(42f,143f); cubicTo(65f,120f,118f,75f,160f,43f); cubicTo(204f,78f,257f,120f,278f,143f); lineTo(254f,151f); lineTo(254f,278f); cubicTo(254f,289f,244f,294f,233f,294f); lineTo(87f,294f); cubicTo(75f,294f,66f,287f,66f,275f); lineTo(66f,151f); close() }
        c.drawRoundRect(132f,205f,188f,294f,8f,8f,guide); c.drawRoundRect(86f,165f,124f,205f,5f,5f,guide); c.drawRoundRect(198f,165f,236f,205f,5f,5f,guide)
    }

    private fun drawFish(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawOval(45f, 95f, 235f, 225f, sketch); return }
        if (stage == 2) { colorFill.color = 0x4475B9E7.toInt(); c.drawOval(48f, 98f, 232f, 222f, colorFill) }
        p(c, guide) { moveTo(45f,160f); cubicTo(82f,85f,193f,82f,235f,145f); cubicTo(250f,160f,235f,190f,214f,204f); cubicTo(145f,250f,72f,214f,45f,160f); close() }
        p(c, guide) { moveTo(226f,151f); cubicTo(253f,111f,282f,99f,294f,103f); cubicTo(282f,140f,282f,179f,294f,216f); cubicTo(268f,210f,247f,190f,226f,169f) }
        c.drawCircle(91f,145f,8f,guide)
    }

    private fun drawButterfly(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawOval(40f, 65f, 280f, 270f, sketch); return }
        if (stage == 2) { colorFill.color = 0x44E6C84F.toInt(); c.drawOval(45f, 70f, 275f, 265f, colorFill) }
        p(c, guide) { moveTo(158f,155f); cubicTo(111f,48f,32f,48f,40f,125f); cubicTo(45f,172f,95f,180f,150f,171f); cubicTo(102f,190f,77f,263f,125f,277f); cubicTo(159f,284f,165f,219f,160f,170f) }
        p(c, guide) { moveTo(162f,155f); cubicTo(209f,48f,288f,48f,280f,125f); cubicTo(275f,172f,225f,180f,170f,171f); cubicTo(218f,190f,243f,263f,195f,277f); cubicTo(161f,284f,155f,219f,160f,170f) }
        p(c, guide) { moveTo(160f,92f); cubicTo(145f,133f,147f,203f,160f,230f); cubicTo(173f,203f,175f,133f,160f,92f) }
    }

    private fun drawCat(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawCircle(160f, 175f, 95f, sketch); return }
        if (stage == 2) { colorFill.color = 0x44D49A42.toInt(); c.drawCircle(160f, 175f, 92f, colorFill) }
        p(c, guide) { moveTo(72f,126f); lineTo(83f,48f); cubicTo(85f,37f,93f,38f,103f,48f); lineTo(133f,78f); cubicTo(151f,72f,170f,72f,188f,78f); lineTo(218f,48f); cubicTo(230f,37f,237f,42f,238f,55f); lineTo(248f,126f); cubicTo(268f,205f,226f,269f,160f,274f); cubicTo(92f,269f,52f,205f,72f,126f); close() }
        c.drawOval(108f,145f,145f,187f,guide); c.drawOval(175f,145f,212f,187f,guide)
        p(c, guide) { moveTo(146f,203f); cubicTo(151f,194f,169f,194f,174f,203f); cubicTo(168f,220f,152f,220f,146f,203f); moveTo(160f,218f); cubicTo(145f,238f,126f,226f,120f,218f); moveTo(160f,218f); cubicTo(175f,238f,194f,226f,200f,218f) }
    }

    private fun drawMountains(c: Canvas, stage: Int) {
        if (stage == 0) { p(c, sketch) { moveTo(20f, 250f); lineTo(190f, 85f); lineTo(300f, 250f) }; return }
        if (stage == 2) { colorFill.color = 0x4442A5A0.toInt(); p(c, colorFill) { moveTo(20f, 250f); lineTo(190f, 85f); lineTo(300f, 250f); close() } }
        p(c, guide) { moveTo(20f,250f); cubicTo(64f,194f,81f,177f,116f,205f); lineTo(181f,91f); cubicTo(188f,78f,198f,78f,207f,94f); lineTo(300f,250f); close() }
        c.drawCircle(65f,75f,28f,guide)
    }

    private fun drawCup(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawRect(70f, 115f, 245f, 275f, sketch); return }
        if (stage == 2) { colorFill.color = 0x44E58AB2.toInt(); c.drawRoundRect(70f, 115f, 245f, 275f, 20f, 20f, colorFill) }
        p(c, guide) { moveTo(66f,127f); cubicTo(66f,115f,78f,111f,91f,111f); lineTo(226f,111f); cubicTo(242f,111f,251f,124f,249f,141f); lineTo(233f,239f); cubicTo(229f,266f,211f,280f,185f,280f); lineTo(119f,280f); cubicTo(91f,280f,75f,263f,72f,237f); close() }
        p(c, guide) { moveTo(247f,145f); cubicTo(302f,126f,302f,214f,238f,215f) }
    }

    private fun drawBranch(c: Canvas, stage: Int) {
        if (stage == 0) { p(c, sketch) { moveTo(160f, 290f); lineTo(155f, 45f) }; return }
        if (stage == 2) { colorFill.color = 0x449DBB50.toInt(); c.drawCircle(160f, 150f, 105f, colorFill) }
        p(c, guide) { moveTo(160f,294f); cubicTo(144f,228f,179f,160f,151f,42f); moveTo(160f,222f); cubicTo(117f,183f,88f,148f,57f,111f); moveTo(165f,183f); cubicTo(205f,151f,231f,112f,260f,73f) }
        val leaves = listOf(floatArrayOf(57f,111f,25f,73f,44f,42f,84f,60f), floatArrayOf(101f,163f,64f,157f,54f,188f,82f,211f), floatArrayOf(260f,73f,275f,32f,311f,35f,302f,77f))
        leaves.forEach { a -> p(c, guide) { moveTo(a[0],a[1]); cubicTo(a[2],a[3],a[4],a[5],a[6],a[7]); cubicTo(a[4]-8,a[5]+28,a[2]-12,a[3]+23,a[0],a[1]); close() } }
    }

    private fun drawRocket(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawRect(110f, 40f, 210f, 210f, sketch); return }
        if (stage == 2) { colorFill.color = 0x44477BD1.toInt(); c.drawOval(108f, 35f, 212f, 205f, colorFill) }
        p(c, guide) { moveTo(160f,28f); cubicTo(208f,64f,222f,126f,213f,203f); lineTo(107f,203f); cubicTo(98f,126f,112f,64f,160f,28f); close() }
        c.drawCircle(160f,112f,24f,guide)
        p(c, guide) { moveTo(132f,205f); cubicTo(120f,238f,133f,270f,160f,298f); cubicTo(187f,270f,200f,238f,188f,205f) }
    }

    private fun drawBicycle(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawCircle(75f,225f,53f,sketch); c.drawCircle(245f,225f,53f,sketch); return }
        if (stage == 2) { colorFill.color = 0x44F29E4C.toInt(); c.drawCircle(75f,225f,50f,colorFill); c.drawCircle(245f,225f,50f,colorFill) }
        c.drawCircle(75f,225f,53f,guide); c.drawCircle(245f,225f,53f,guide)
        p(c, guide) { moveTo(75f,225f); lineTo(130f,140f); lineTo(174f,225f); lineTo(75f,225f); lineTo(130f,140f); lineTo(207f,140f); lineTo(245f,225f) }
    }

    private fun drawSailboat(c: Canvas, stage: Int) {
        if (stage == 0) { p(c, sketch) { moveTo(158f, 55f); lineTo(158f, 260f) }; return }
        if (stage == 2) { colorFill.color = 0x444FC3F7.toInt(); c.drawRect(35f, 65f, 285f, 275f, colorFill) }
        p(c, guide) { moveTo(37f,218f); cubicTo(104f,237f,222f,237f,286f,218f); lineTo(260f,266f); cubicTo(206f,288f,107f,288f,63f,264f); close() }
        p(c, guide) { moveTo(158f,54f); lineTo(158f,215f); moveTo(149f,68f); cubicTo(109f,98f,91f,155f,96f,194f); lineTo(149f,194f); close() }
        p(c, guide) { moveTo(168f,81f); cubicTo(212f,110f,235f,159f,232f,194f); lineTo(168f,194f); close() }
    }

    private fun drawGuitar(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawOval(60f, 125f, 260f, 270f, sketch); return }
        if (stage == 2) { colorFill.color = 0x44936B4F.toInt(); c.drawOval(62f, 128f, 258f, 268f, colorFill) }
        p(c, guide) { moveTo(144f,139f); cubicTo(119f,111f,77f,123f,62f,160f); cubicTo(43f,205f,71f,264f,119f,270f); cubicTo(145f,273f,153f,251f,160f,245f); cubicTo(167f,251f,175f,273f,201f,270f); cubicTo(249f,264f,277f,205f,258f,160f); cubicTo(243f,123f,201f,111f,176f,139f); close() }
        p(c, guide) { moveTo(145f,145f); lineTo(150f,58f); lineTo(170f,58f); lineTo(175f,145f) }
        c.drawCircle(160f,193f,28f,guide)
    }

    private fun drawPortrait(c: Canvas, stage: Int) {
        if (stage == 0) { c.drawOval(90f, 55f, 235f, 235f, sketch); return }
        if (stage == 2) { colorFill.color = 0x44F4B49A.toInt(); c.drawOval(92f, 58f, 232f, 232f, colorFill) }
        p(c, guide) { moveTo(104f,279f); cubicTo(88f,240f,89f,205f,102f,174f); cubicTo(74f,147f,83f,85f,128f,57f); cubicTo(173f,28f,235f,60f,244f,118f); cubicTo(250f,155f,230f,172f,218f,185f); cubicTo(224f,212f,212f,230f,194f,235f); cubicTo(191f,259f,205f,270f,225f,279f) }
        p(c, detail) { moveTo(174f,154f); cubicTo(187f,143f,201f,147f,207f,156f); moveTo(185f,184f); cubicTo(198f,193f,209f,188f,215f,181f) }
    }
}

class TemplatePreviewView(context: Context) : View(context) {
    var templateIndex: Int = 0
        set(value) { field = value; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.WHITE)
        val side = min(width, height) * 0.84f
        val save = canvas.save()
        canvas.translate((width - side) / 2f, (height - side) / 2f)
        canvas.scale(side / 320f, side / 320f)
        TemplateArtRenderer.draw(canvas, templateIndex, stage = 2)
        canvas.restoreToCount(save)
    }
}
