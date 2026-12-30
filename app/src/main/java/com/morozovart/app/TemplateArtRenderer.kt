package com.morozovart.app

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.min

data class TemplatePaths(
    val outline: Path,
    val fillArea: Path,
    val details: Path
)

object TemplateArtRenderer {
    val titles = listOf(
        "Орхидея", "Ромашка", "Роза", "Гортензия", "Тюльпан",
        "Домик", "Рыбка", "Бабочка", "Кот", "Горы", "Чашка",
        "Ветка", "Ракета", "Велосипед", "Парусник", "Гитара", "Портрет"
    )

    private val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF7B9489.toInt(); style = Paint.Style.STROKE
        strokeWidth = 2.0f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF5D7A6E.toInt(); style = Paint.Style.STROKE
        strokeWidth = 1.5f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }

    fun buildPaths(index: Int): TemplatePaths {
        val out = Path()
        val fill = Path()
        val det = Path()

        when (index) {
            0 -> { // Орхидея в горшке
                // Горшок и земля
                out.moveTo(118f, 248f); out.lineTo(202f, 248f); out.lineTo(192f, 298f); out.lineTo(128f, 298f); out.close()
                out.moveTo(122f, 248f); out.quadTo(160f, 240f, 198f, 248f)
                fill.addRect(126f, 250f, 194f, 296f, Path.Direction.CW)
                // Стебель и листья
                out.moveTo(160f, 244f); out.cubicTo(148f, 195f, 172f, 155f, 160f, 122f)
                out.moveTo(156f, 240f); out.cubicTo(105f, 245f, 80f, 215f, 98f, 196f); out.cubicTo(122f, 204f, 145f, 222f, 156f, 240f)
                out.moveTo(162f, 242f); out.cubicTo(215f, 245f, 240f, 218f, 222f, 198f); out.cubicTo(198f, 206f, 175f, 224f, 162f, 242f)
                fill.addOval(96f, 200f, 154f, 240f, Path.Direction.CW)
                fill.addOval(166f, 202f, 224f, 242f, Path.Direction.CW)
                // Цветок орхидеи
                out.moveTo(160f, 92f); out.cubicTo(135f, 45f, 145f, 22f, 160f, 20f); out.cubicTo(175f, 22f, 185f, 45f, 160f, 92f)
                out.moveTo(146f, 102f); out.cubicTo(95f, 65f, 72f, 92f, 92f, 122f); out.cubicTo(115f, 132f, 135f, 120f, 146f, 102f)
                out.moveTo(174f, 102f); out.cubicTo(225f, 65f, 248f, 92f, 228f, 122f); out.cubicTo(205f, 132f, 185f, 120f, 174f, 102f)
                out.moveTo(150f, 118f); out.cubicTo(110f, 135f, 105f, 178f, 135f, 176f); out.cubicTo(152f, 165f, 156f, 140f, 150f, 118f)
                out.moveTo(170f, 118f); out.cubicTo(210f, 135f, 215f, 178f, 185f, 176f); out.cubicTo(168f, 165f, 164f, 140f, 170f, 118f)
                out.moveTo(160f, 102f); out.cubicTo(140f, 115f, 142f, 146f, 160f, 150f); out.cubicTo(178f, 146f, 180f, 115f, 160f, 102f)
                fill.addCircle(160f, 105f, 55f, Path.Direction.CW)
                // Прожилки (Этап 3)
                det.moveTo(160f, 35f); det.lineTo(160f, 85f)
                det.moveTo(105f, 102f); det.lineTo(138f, 105f); det.moveTo(215f, 102f); det.lineTo(182f, 105f)
                det.moveTo(160f, 112f); det.lineTo(160f, 140f)
                det.moveTo(125f, 162f); det.lineTo(144f, 132f); det.moveTo(195f, 162f); det.lineTo(176f, 132f)
                det.moveTo(106f, 210f); det.lineTo(148f, 234f); det.moveTo(214f, 212f); det.lineTo(170f, 236f)
                det.moveTo(125f, 262f); det.lineTo(195f, 262f)
            }
            1 -> { // Ромашка в горшке
                out.moveTo(122f, 252f); out.lineTo(198f, 252f); out.lineTo(190f, 298f); out.lineTo(130f, 298f); out.close()
                fill.addRect(128f, 254f, 192f, 296f, Path.Direction.CW)
                for (i in 0 until 12) {
                    val m = Matrix(); m.postRotate(i * 30f, 160f, 112f)
                    val petal = Path().apply {
                        moveTo(153f, 88f); cubicTo(147f, 48f, 152f, 28f, 160f, 28f); cubicTo(168f, 28f, 173f, 48f, 167f, 88f)
                    }
                    petal.transform(m); out.addPath(petal)
                    val vein = Path().apply { moveTo(160f, 42f); lineTo(160f, 82f) }
                    vein.transform(m); det.addPath(vein)
                }
                out.addCircle(160f, 112f, 23f, Path.Direction.CW)
                out.moveTo(160f, 135f); out.lineTo(160f, 252f)
                out.moveTo(160f, 205f); out.cubicTo(122f, 185f, 94f, 194f, 88f, 212f); out.cubicTo(112f, 224f, 138f, 216f, 160f, 205f)
                out.moveTo(160f, 224f); out.cubicTo(198f, 204f, 226f, 212f, 232f, 228f); out.cubicTo(208f, 238f, 182f, 234f, 160f, 224f)
                fill.addCircle(160f, 112f, 68f, Path.Direction.CW)
                fill.addOval(92f, 192f, 156f, 220f, Path.Direction.CW)
                fill.addOval(164f, 210f, 228f, 236f, Path.Direction.CW)
                det.addCircle(160f, 112f, 15f, Path.Direction.CW)
                det.moveTo(100f, 208f); det.lineTo(152f, 206f); det.moveTo(220f, 224f); det.lineTo(168f, 224f)
            }
            2 -> { // Роза в горшке
                out.moveTo(120f, 250f); out.lineTo(200f, 250f); out.lineTo(190f, 298f); out.lineTo(130f, 298f); out.close()
                fill.addRect(126f, 252f, 194f, 296f, Path.Direction.CW)
                out.moveTo(160f, 154f); out.cubicTo(98f, 150f, 92f, 78f, 132f, 52f); out.cubicTo(150f, 40f, 175f, 40f, 192f, 55f); out.cubicTo(228f, 85f, 220f, 150f, 160f, 154f)
                out.moveTo(122f, 88f); out.cubicTo(128f, 125f, 192f, 125f, 198f, 88f)
                out.moveTo(138f, 72f); out.cubicTo(145f, 55f, 178f, 55f, 182f, 74f); out.cubicTo(185f, 92f, 145f, 96f, 145f, 78f)
                out.moveTo(160f, 154f); out.lineTo(160f, 250f)
                out.moveTo(160f, 200f); out.cubicTo(125f, 178f, 88f, 188f, 82f, 212f); out.cubicTo(110f, 225f, 140f, 216f, 160f, 200f)
                out.moveTo(160f, 215f); out.cubicTo(195f, 192f, 232f, 202f, 238f, 225f); out.cubicTo(210f, 238f, 180f, 228f, 160f, 215f)
                fill.addOval(104f, 46f, 216f, 150f, Path.Direction.CW)
                fill.addOval(88f, 186f, 156f, 220f, Path.Direction.CW)
                fill.addOval(164f, 200f, 232f, 232f, Path.Direction.CW)
                det.moveTo(96f, 208f); det.lineTo(152f, 202f); det.moveTo(224f, 222f); det.lineTo(168f, 216f)
                det.moveTo(118f, 118f); det.cubicTo(140f, 140f, 180f, 140f, 202f, 118f)
                det.moveTo(160f, 175f); det.lineTo(150f, 170f); det.lineTo(160f, 182f)
            }
            3 -> { // Гортензия в горшке
                out.moveTo(120f, 252f); out.lineTo(200f, 252f); out.lineTo(190f, 298f); out.lineTo(130f, 298f); out.close()
                fill.addRect(126f, 254f, 194f, 296f, Path.Direction.CW)
                val centers = listOf(
                    floatArrayOf(160f, 65f), floatArrayOf(118f, 85f), floatArrayOf(202f, 85f),
                    floatArrayOf(102f, 128f), floatArrayOf(160f, 118f), floatArrayOf(218f, 128f),
                    floatArrayOf(122f, 165f), floatArrayOf(198f, 165f), floatArrayOf(160f, 172f)
                )
                for (pt in centers) {
                    val cx = pt[0]; val cy = pt[1]
                    for (k in 0 until 4) {
                        val m = Matrix(); m.postRotate(k * 90f, cx, cy)
                        val p4 = Path().apply {
                            moveTo(cx, cy - 4f); cubicTo(cx - 14f, cy - 18f, cx - 10f, cy - 30f, cx, cy - 30f); cubicTo(cx + 10f, cy - 30f, cx + 14f, cy - 18f, cx, cy - 4f)
                        }
                        p4.transform(m); out.addPath(p4)
                    }
                    det.addCircle(cx, cy, 3f, Path.Direction.CW)
                }
                out.moveTo(160f, 198f); out.lineTo(160f, 252f)
                out.moveTo(160f, 222f); out.cubicTo(120f, 198f, 85f, 208f, 82f, 234f); out.cubicTo(110f, 248f, 140f, 238f, 160f, 222f)
                out.moveTo(160f, 222f); out.cubicTo(200f, 198f, 235f, 208f, 238f, 234f); out.cubicTo(210f, 248f, 180f, 238f, 160f, 222f)
                fill.addCircle(160f, 118f, 76f, Path.Direction.CW)
                fill.addOval(86f, 206f, 156f, 242f, Path.Direction.CW)
                fill.addOval(164f, 206f, 234f, 242f, Path.Direction.CW)
                det.moveTo(94f, 230f); det.lineTo(152f, 223f); det.moveTo(226f, 230f); det.lineTo(168f, 223f)
            }
            4 -> { // Тюльпан в горшке
                out.moveTo(120f, 252f); out.lineTo(200f, 252f); out.lineTo(190f, 298f); out.lineTo(130f, 298f); out.close()
                fill.addRect(126f, 254f, 194f, 296f, Path.Direction.CW)
                out.moveTo(160f, 146f); out.cubicTo(110f, 142f, 108f, 72f, 132f, 38f); out.cubicTo(145f, 58f, 152f, 75f, 155f, 100f)
                out.moveTo(160f, 146f); out.cubicTo(210f, 142f, 212f, 72f, 188f, 38f); out.cubicTo(175f, 58f, 168f, 75f, 165f, 100f)
                out.moveTo(136f, 82f); out.cubicTo(145f, 45f, 155f, 32f, 160f, 32f); out.cubicTo(165f, 32f, 175f, 45f, 184f, 82f)
                out.moveTo(160f, 146f); out.lineTo(160f, 252f)
                out.moveTo(156f, 250f); out.cubicTo(105f, 228f, 88f, 178f, 112f, 142f); out.cubicTo(132f, 172f, 146f, 212f, 156f, 250f)
                out.moveTo(164f, 250f); out.cubicTo(215f, 228f, 230f, 182f, 208f, 152f); out.cubicTo(188f, 180f, 174f, 216f, 164f, 250f)
                fill.addOval(116f, 38f, 204f, 144f, Path.Direction.CW)
                fill.addOval(98f, 152f, 152f, 246f, Path.Direction.CW)
                fill.addOval(168f, 160f, 222f, 246f, Path.Direction.CW)
                det.moveTo(160f, 48f); det.lineTo(160f, 136f)
                det.moveTo(116f, 162f); det.lineTo(152f, 242f); det.moveTo(204f, 170f); det.lineTo(168f, 242f)
            }
            5 -> { // Домик
                out.moveTo(42f,143f); out.lineTo(160f,43f); out.lineTo(278f,143f); out.lineTo(254f,151f); out.lineTo(254f,288f); out.lineTo(66f,288f); out.lineTo(66f,151f); out.close()
                out.addRoundRect(132f,205f,188f,288f,8f,8f, Path.Direction.CW)
                out.addRoundRect(86f,165f,124f,205f,5f,5f, Path.Direction.CW); out.addRoundRect(198f,165f,236f,205f,5f,5f, Path.Direction.CW)
                fill.addRect(70f, 152f, 250f, 284f, Path.Direction.CW)
                det.moveTo(105f, 165f); det.lineTo(105f, 205f); det.moveTo(86f, 185f); det.lineTo(124f, 185f)
                det.moveTo(217f, 165f); det.lineTo(217f, 205f); det.moveTo(198f, 185f); det.lineTo(236f, 185f)
            }
            6 -> { // Рыбка
                out.moveTo(45f,160f); out.cubicTo(82f,85f,193f,82f,235f,145f); out.cubicTo(250f,160f,235f,190f,214f,204f); out.cubicTo(145f,250f,72f,214f,45f,160f); out.close()
                out.moveTo(226f,151f); out.cubicTo(253f,111f,282f,99f,294f,103f); out.cubicTo(282f,140f,282f,179f,294f,216f); out.cubicTo(268f,210f,247f,190f,226f,169f)
                out.addCircle(91f,145f,8f, Path.Direction.CW)
                fill.addOval(55f, 98f, 232f, 220f, Path.Direction.CW)
                det.moveTo(115f, 125f); det.cubicTo(108f, 150f, 112f, 175f, 125f, 195f)
                det.moveTo(155f, 145f); det.cubicTo(165f, 155f, 165f, 165f, 155f, 175f)
            }
            7 -> { // Бабочка
                out.moveTo(158f,155f); out.cubicTo(111f,48f,32f,48f,40f,125f); out.cubicTo(45f,172f,95f,180f,150f,171f); out.cubicTo(102f,190f,77f,263f,125f,277f); out.cubicTo(159f,284f,165f,219f,160f,170f)
                out.moveTo(162f,155f); out.cubicTo(209f,48f,288f,48f,280f,125f); out.cubicTo(275f,172f,225f,180f,170f,171f); out.cubicTo(218f,190f,243f,263f,195f,277f); out.cubicTo(161f,284f,155f,219f,160f,170f)
                out.moveTo(160f,92f); out.cubicTo(145f,133f,147f,203f,160f,230f); out.cubicTo(173f,203f,175f,133f,160f,92f)
                fill.addOval(50f, 75f, 270f, 265f, Path.Direction.CW)
                det.addCircle(90f, 118f, 16f, Path.Direction.CW); det.addCircle(230f, 118f, 16f, Path.Direction.CW)
                det.addCircle(122f, 232f, 12f, Path.Direction.CW); det.addCircle(198f, 232f, 12f, Path.Direction.CW)
            }
            8 -> { // Кот
                out.moveTo(72f,126f); out.lineTo(83f,48f); out.cubicTo(85f,37f,93f,38f,103f,48f); out.lineTo(133f,78f); out.cubicTo(151f,72f,170f,72f,188f,78f); out.lineTo(218f,48f); out.cubicTo(230f,37f,237f,42f,238f,55f); out.lineTo(248f,126f); out.cubicTo(268f,205f,226f,269f,160f,274f); out.cubicTo(92f,269f,52f,205f,72f,126f); out.close()
                out.addOval(108f,145f,145f,187f, Path.Direction.CW); out.addOval(175f,145f,212f,187f, Path.Direction.CW)
                out.moveTo(146f,203f); out.cubicTo(151f,194f,169f,194f,174f,203f); out.cubicTo(168f,220f,152f,220f,146f,203f)
                fill.addCircle(160f, 175f, 88f, Path.Direction.CW)
                det.moveTo(66f, 190f); det.lineTo(24f, 185f); det.moveTo(66f, 205f); det.lineTo(24f, 215f)
                det.moveTo(254f, 190f); det.lineTo(296f, 185f); det.moveTo(254f, 205f); det.lineTo(296f, 215f)
            }
            9 -> { // Горы
                out.moveTo(20f,250f); out.cubicTo(64f,194f,81f,177f,116f,205f); out.lineTo(181f,91f); out.cubicTo(188f,78f,198f,78f,207f,94f); out.lineTo(300f,250f); out.close()
                out.addCircle(65f,75f,28f, Path.Direction.CW)
                fill.moveTo(30f, 248f); fill.lineTo(190f, 90f); fill.lineTo(290f, 248f); fill.close()
                det.moveTo(151f, 145f); det.lineTo(181f, 91f); det.lineTo(204f, 131f)
                det.moveTo(20f, 265f); det.cubicTo(100f, 250f, 215f, 275f, 300f, 258f)
            }
            10 -> { // Чашка
                out.moveTo(66f,127f); out.cubicTo(66f,115f,78f,111f,91f,111f); out.lineTo(226f,111f); out.cubicTo(242f,111f,251f,124f,249f,141f); out.lineTo(233f,239f); out.cubicTo(229f,266f,211f,280f,185f,280f); out.lineTo(119f,280f); out.cubicTo(91f,280f,75f,263f,72f,237f); out.close()
                out.moveTo(247f,145f); out.cubicTo(302f,126f,302f,214f,238f,215f)
                fill.addRoundRect(74f, 118f, 240f, 274f, 18f, 18f, Path.Direction.CW)
                det.moveTo(120f, 85f); det.cubicTo(99f, 63f, 129f, 46f, 112f, 24f)
                det.moveTo(164f, 85f); det.cubicTo(143f, 63f, 173f, 46f, 156f, 24f)
            }
            11 -> { // Ветка
                out.moveTo(160f,294f); out.cubicTo(144f,228f,179f,160f,151f,42f); out.moveTo(160f,222f); out.cubicTo(117f,183f,88f,148f,57f,111f); out.moveTo(165f,183f); out.cubicTo(205f,151f,231f,112f,260f,73f)
                val leaves = listOf(floatArrayOf(57f,111f,25f,73f,44f,42f,84f,60f), floatArrayOf(101f,163f,64f,157f,54f,188f,82f,211f), floatArrayOf(260f,73f,275f,32f,311f,35f,302f,77f))
                leaves.forEach { a -> out.moveTo(a[0],a[1]); out.cubicTo(a[2],a[3],a[4],a[5],a[6],a[7]); out.cubicTo(a[4]-8,a[5]+28,a[2]-12,a[3]+23,a[0],a[1]); out.close() }
                fill.addCircle(160f, 150f, 95f, Path.Direction.CW)
                det.moveTo(57f, 111f); det.lineTo(80f, 84f); det.moveTo(260f, 73f); det.lineTo(282f, 57f)
            }
            12 -> { // Ракета
                out.moveTo(160f,28f); out.cubicTo(208f,64f,222f,126f,213f,203f); out.lineTo(107f,203f); out.cubicTo(98f,126f,112f,64f,160f,28f); out.close()
                out.addCircle(160f,112f,24f, Path.Direction.CW)
                out.moveTo(132f,205f); out.cubicTo(120f,238f,133f,270f,160f,298f); out.cubicTo(187f,270f,200f,238f,188f,205f)
                fill.addOval(110f, 40f, 210f, 200f, Path.Direction.CW)
                det.moveTo(125f, 78f); det.cubicTo(145f, 53f, 175f, 53f, 195f, 78f); det.moveTo(119f, 184f); det.lineTo(201f, 184f)
            }
            13 -> { // Велосипед
                out.addCircle(75f,225f,53f, Path.Direction.CW); out.addCircle(245f,225f,53f, Path.Direction.CW)
                out.moveTo(75f,225f); out.lineTo(130f,140f); out.lineTo(174f,225f); out.lineTo(75f,225f); out.lineTo(130f,140f); out.lineTo(207f,140f); out.lineTo(245f,225f)
                fill.addCircle(75f, 225f, 48f, Path.Direction.CW); fill.addCircle(245f, 225f, 48f, Path.Direction.CW)
                det.moveTo(75f, 172f); det.lineTo(75f, 278f); det.moveTo(22f, 225f); det.lineTo(128f, 225f)
                det.moveTo(245f, 172f); det.lineTo(245f, 278f); det.moveTo(192f, 225f); det.lineTo(298f, 225f)
            }
            14 -> { // Парусник
                out.moveTo(37f,218f); out.cubicTo(104f,237f,222f,237f,286f,218f); out.lineTo(260f,266f); out.cubicTo(206f,288f,107f,288f,63f,264f); out.close()
                out.moveTo(158f,54f); out.lineTo(158f,215f); out.moveTo(149f,68f); out.cubicTo(109f,98f,91f,155f,96f,194f); out.lineTo(149f,194f); out.close()
                out.moveTo(168f,81f); out.cubicTo(212f,110f,235f,159f,232f,194f); out.lineTo(168f,194f); out.close()
                fill.addRect(55f, 85f, 265f, 265f, Path.Direction.CW)
                det.moveTo(22f, 295f); det.cubicTo(80f, 282f, 140f, 305f, 200f, 292f); det.cubicTo(240f, 284f, 275f, 295f, 305f, 292f)
            }
            15 -> { // Гитара
                out.moveTo(144f,139f); out.cubicTo(119f,111f,77f,123f,62f,160f); out.cubicTo(43f,205f,71f,264f,119f,270f); out.cubicTo(145f,273f,153f,251f,160f,245f); out.cubicTo(167f,251f,175f,273f,201f,270f); out.cubicTo(249f,264f,277f,205f,258f,160f); out.cubicTo(243f,123f,201f,111f,176f,139f); out.close()
                out.moveTo(145f,145f); out.lineTo(150f,58f); out.lineTo(170f,58f); out.lineTo(175f,145f)
                out.addCircle(160f,193f,28f, Path.Direction.CW)
                fill.addOval(64f, 130f, 256f, 266f, Path.Direction.CW)
                det.moveTo(155f, 58f); det.lineTo(155f, 222f); det.moveTo(160f, 58f); det.lineTo(160f, 222f); det.moveTo(165f, 58f); det.lineTo(165f, 222f)
            }
            else -> { // Портрет
                out.moveTo(104f,279f); out.cubicTo(88f,240f,89f,205f,102f,174f); out.cubicTo(74f,147f,83f,85f,128f,57f); out.cubicTo(173f,28f,235f,60f,244f,118f); out.cubicTo(250f,155f,230f,172f,218f,185f); out.cubicTo(224f,212f,212f,230f,194f,235f); out.cubicTo(191f,259f,205f,270f,225f,279f)
                fill.addOval(94f, 60f, 230f, 232f, Path.Direction.CW)
                det.moveTo(174f,154f); det.cubicTo(187f,143f,201f,147f,207f,156f); det.moveTo(185f,184f); det.cubicTo(198f,193f,209f,188f,215f,181f)
            }
        }
        return TemplatePaths(out, fill, det)
    }

    // stage: 0 = 1. Контур, 1 = 2. Заливка (показываем контур для раскрашивания), 2 = 3. Детали (контур + тонкие прожилки)
    fun draw(c: Canvas, index: Int, stage: Int) {
        val paths = buildPaths(index)
        c.drawPath(paths.outline, guidePaint)
        if (stage >= 2) {
            c.drawPath(paths.details, detailPaint)
        }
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
