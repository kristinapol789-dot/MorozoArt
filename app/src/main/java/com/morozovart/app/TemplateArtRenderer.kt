package com.morozovart.app

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.min

data class GuidedStep(
    val id: Int,
    val stage: Int, // 0 = Контур, 1 = Заливка, 2 = Детали
    val title: String,
    val path: Path,
    val isFillZone: Boolean = false,
    val expectedPressure: ClosedFloatingPointRange<Float> = 0.2f..1.0f
)

data class TemplatePaths(
    val outline: Path,
    val fillArea: Path,
    val details: Path,
    val steps: List<GuidedStep>
)

object TemplateArtRenderer {
    val titles = listOf(
        "Орхидея", "Ромашка", "Роза", "Гортензия", "Тюльпан",
        "Домик", "Рыбка", "Бабочка", "Кот", "Горы", "Чашка",
        "Ветка", "Ракета", "Велосипед", "Парусник", "Гитара", "Портрет"
    )

    private val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFD2D6D9.toInt(); style = Paint.Style.STROKE
        strokeWidth = 1.8f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFDFE3E6.toInt(); style = Paint.Style.STROKE
        strokeWidth = 1.4f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }

    private fun seg(build: Path.() -> Unit): Path = Path().apply(build)

    fun buildPaths(index: Int): TemplatePaths {
        val out = Path()
        val fill = Path()
        val det = Path()
        val steps = mutableListOf<GuidedStep>()
        var stepId = 0

        fun addStep(stage: Int, title: String, path: Path, isFill: Boolean = false, pressure: ClosedFloatingPointRange<Float> = 0.2f..1.0f) {
            steps.add(GuidedStep(stepId++, stage, title, path, isFill, pressure))
            when (stage) {
                0 -> out.addPath(path)
                1 -> fill.addPath(path)
                2 -> det.addPath(path)
            }
        }

        when (index) {
            0 -> { // Орхидея
                addStep(0, "Левый край горшка", seg { moveTo(118f, 248f); lineTo(128f, 298f) }, pressure = 0.2f..0.75f)
                addStep(0, "Дно и правый край горшка", seg { moveTo(128f, 298f); lineTo(192f, 298f); lineTo(202f, 248f) }, pressure = 0.2f..0.75f)
                addStep(0, "Верхний ободок горшка", seg { moveTo(118f, 248f); lineTo(202f, 248f) }, pressure = 0.2f..0.75f)
                addStep(0, "Стебель снизу вверх", seg { moveTo(160f, 244f); cubicTo(148f, 195f, 172f, 155f, 160f, 122f) }, pressure = 0.2f..0.75f)
                addStep(0, "Левый лист", seg { moveTo(156f, 240f); cubicTo(105f, 245f, 80f, 215f, 98f, 196f); cubicTo(122f, 204f, 145f, 222f, 156f, 240f) })
                addStep(0, "Правый лист", seg { moveTo(162f, 242f); cubicTo(215f, 245f, 240f, 218f, 222f, 198f); cubicTo(198f, 206f, 175f, 224f, 162f, 242f) })
                addStep(0, "Верхний лепесток", seg { moveTo(160f, 102f); cubicTo(135f, 55f, 145f, 32f, 160f, 30f); cubicTo(175f, 32f, 185f, 55f, 160f, 102f) })
                addStep(0, "Левый лепесток", seg { moveTo(146f, 112f); cubicTo(95f, 75f, 72f, 102f, 92f, 132f); cubicTo(115f, 142f, 135f, 125f, 146f, 112f) })
                addStep(0, "Правый лепесток", seg { moveTo(174f, 112f); cubicTo(225f, 75f, 248f, 102f, 228f, 132f); cubicTo(205f, 142f, 185f, 125f, 174f, 112f) })
                addStep(0, "Центральная губа", seg { moveTo(160f, 112f); cubicTo(140f, 125f, 142f, 156f, 160f, 160f); cubicTo(178f, 156f, 180f, 125f, 160f, 112f) })

                addStep(1, "Штриховка бутона", seg { moveTo(115f, 75f); lineTo(205f, 95f); lineTo(115f, 125f); lineTo(205f, 145f) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Заливка листьев", seg { moveTo(98f, 210f); lineTo(148f, 232f); moveTo(222f, 210f); lineTo(168f, 234f) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Заливка горшка", seg { moveTo(126f, 260f); lineTo(194f, 265f); lineTo(130f, 285f); lineTo(190f, 290f) }, isFill = true, pressure = 0.45f..1.0f)

                addStep(2, "Прожилка верхнего лепестка", seg { moveTo(160f, 45f); lineTo(160f, 92f) }, pressure = 0.15f..0.65f)
                addStep(2, "Прожилки боковых лепестков", seg { moveTo(105f, 108f); lineTo(138f, 112f); moveTo(215f, 108f); lineTo(182f, 112f) }, pressure = 0.15f..0.65f)
                addStep(2, "Прожилки листьев", seg { moveTo(106f, 215f); lineTo(148f, 235f); moveTo(214f, 215f); lineTo(170f, 236f) }, pressure = 0.15f..0.65f)
            }
            1 -> { // Ромашка
                addStep(0, "Горшок ромашки", seg { moveTo(122f, 252f); lineTo(130f, 298f); lineTo(190f, 298f); lineTo(198f, 252f); close() })
                addStep(0, "Стебель сверху вниз", seg { moveTo(160f, 136f); lineTo(160f, 252f) })
                addStep(0, "Сердцевина цветка", seg { addCircle(160f, 112f, 23f, Path.Direction.CW) })
                addStep(0, "Верхние лепестки", seg {
                    for (i in listOf(-2, -1, 0, 1, 2)) {
                        val m = Matrix(); m.postRotate(i * 30f, 160f, 112f)
                        val p = seg { moveTo(153f, 88f); cubicTo(147f, 48f, 152f, 28f, 160f, 28f); cubicTo(168f, 28f, 173f, 48f, 167f, 88f) }
                        p.transform(m); addPath(p)
                    }
                })
                addStep(0, "Нижние лепестки", seg {
                    for (i in listOf(4, 5, 6, 7, 8)) {
                        val m = Matrix(); m.postRotate(i * 30f, 160f, 112f)
                        val p = seg { moveTo(153f, 88f); cubicTo(147f, 48f, 152f, 28f, 160f, 28f); cubicTo(168f, 28f, 173f, 48f, 167f, 88f) }
                        p.transform(m); addPath(p)
                    }
                })
                addStep(0, "Листья на стебле", seg {
                    moveTo(160f, 205f); cubicTo(122f, 185f, 94f, 194f, 88f, 212f); cubicTo(112f, 224f, 138f, 216f, 160f, 205f)
                    moveTo(160f, 224f); cubicTo(198f, 204f, 226f, 212f, 232f, 228f); cubicTo(208f, 238f, 182f, 234f, 160f, 224f)
                })

                addStep(1, "Заливка сердцевины", seg { moveTo(144f, 105f); lineTo(176f, 112f); lineTo(146f, 120f) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Заливка листьев и горшка", seg { moveTo(98f, 208f); lineTo(152f, 208f); moveTo(130f, 265f); lineTo(190f, 285f) }, isFill = true, pressure = 0.45f..1.0f)

                addStep(2, "Текстура сердцевины и прожилки", seg {
                    addCircle(160f, 112f, 14f, Path.Direction.CW)
                    moveTo(100f, 208f); lineTo(152f, 206f); moveTo(220f, 224f); lineTo(168f, 224f)
                }, pressure = 0.15f..0.65f)
            }
            2 -> { // Роза
                addStep(0, "Горшок розы", seg { moveTo(120f, 250f); lineTo(130f, 298f); lineTo(190f, 298f); lineTo(200f, 250f); close() })
                addStep(0, "Внешняя чаша бутона", seg { moveTo(160f, 154f); cubicTo(98f, 150f, 92f, 78f, 132f, 52f); cubicTo(150f, 40f, 175f, 40f, 192f, 55f); cubicTo(228f, 85f, 220f, 150f, 160f, 154f) })
                addStep(0, "Спираль лепестков", seg { moveTo(138f, 72f); cubicTo(145f, 55f, 178f, 55f, 182f, 74f); cubicTo(185f, 92f, 145f, 96f, 145f, 78f) })
                addStep(0, "Стебель и листья", seg {
                    moveTo(160f, 154f); lineTo(160f, 250f)
                    moveTo(160f, 200f); cubicTo(125f, 178f, 88f, 188f, 82f, 212f); cubicTo(110f, 225f, 140f, 216f, 160f, 200f)
                    moveTo(160f, 215f); cubicTo(195f, 192f, 232f, 202f, 238f, 225f); cubicTo(210f, 238f, 180f, 228f, 160f, 215f)
                })

                addStep(1, "Заливка бутона розы", seg { moveTo(118f, 75f); lineTo(202f, 90f); lineTo(120f, 120f); lineTo(198f, 132f) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Заливка листьев и горшка", seg { moveTo(96f, 208f); lineTo(224f, 218f); moveTo(130f, 265f); lineTo(190f, 285f) }, isFill = true, pressure = 0.45f..1.0f)

                addStep(2, "Шипы и прожилки листьев", seg {
                    moveTo(96f, 208f); lineTo(152f, 202f); moveTo(224f, 222f); lineTo(168f, 216f)
                    moveTo(160f, 175f); lineTo(150f, 170f); lineTo(160f, 182f)
                }, pressure = 0.15f..0.65f)
            }
            3 -> { // Гортензия
                addStep(0, "Горшок гортензии", seg { moveTo(120f, 252f); lineTo(130f, 298f); lineTo(190f, 298f); lineTo(200f, 252f); close() })
                addStep(0, "Соцветие гортензии", seg {
                    val centers = listOf(floatArrayOf(160f, 75f), floatArrayOf(118f, 105f), floatArrayOf(202f, 105f), floatArrayOf(160f, 132f), floatArrayOf(125f, 165f), floatArrayOf(195f, 165f))
                    for (pt in centers) {
                        val cx = pt[0]; val cy = pt[1]
                        for (k in 0 until 4) {
                            val m = Matrix(); m.postRotate(k * 90f, cx, cy)
                            val p4 = seg { moveTo(cx, cy - 4f); cubicTo(cx - 14f, cy - 18f, cx - 10f, cy - 30f, cx, cy - 30f); cubicTo(cx + 10f, cy - 30f, cx + 14f, cy - 18f, cx, cy - 4f) }
                            p4.transform(m); addPath(p4)
                        }
                    }
                })
                addStep(0, "Стебель и крупные листья", seg {
                    moveTo(160f, 198f); lineTo(160f, 252f)
                    moveTo(160f, 222f); cubicTo(120f, 198f, 85f, 208f, 82f, 234f); cubicTo(110f, 248f, 140f, 238f, 160f, 222f)
                    moveTo(160f, 222f); cubicTo(200f, 198f, 235f, 208f, 238f, 234f); cubicTo(210f, 248f, 180f, 238f, 160f, 222f)
                })

                addStep(1, "Заливка шапки соцветия", seg { moveTo(110f, 95f); lineTo(210f, 110f); lineTo(115f, 148f); lineTo(205f, 160f) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Заливка листьев и горшка", seg { moveTo(94f, 226f); lineTo(226f, 226f); moveTo(130f, 265f); lineTo(190f, 285f) }, isFill = true, pressure = 0.45f..1.0f)

                addStep(2, "Тычинки и прожилки", seg {
                    addCircle(160f, 75f, 3f, Path.Direction.CW); addCircle(160f, 132f, 3f, Path.Direction.CW)
                    moveTo(94f, 230f); lineTo(152f, 223f); moveTo(226f, 230f); lineTo(168f, 223f)
                }, pressure = 0.15f..0.65f)
            }
            4 -> { // Тюльпан
                addStep(0, "Горшок тюльпана", seg { moveTo(120f, 252f); lineTo(130f, 298f); lineTo(190f, 298f); lineTo(200f, 252f); close() })
                addStep(0, "Левый и правый лепесток бутона", seg {
                    moveTo(160f, 146f); cubicTo(110f, 142f, 108f, 72f, 132f, 38f); cubicTo(145f, 58f, 152f, 75f, 155f, 100f)
                    moveTo(160f, 146f); cubicTo(210f, 142f, 212f, 72f, 188f, 38f); cubicTo(175f, 58f, 168f, 75f, 165f, 100f)
                })
                addStep(0, "Центральный лепесток", seg { moveTo(136f, 82f); cubicTo(145f, 45f, 155f, 32f, 160f, 32f); cubicTo(165f, 32f, 175f, 45f, 184f, 82f) })
                addStep(0, "Стебель и длинные листья", seg {
                    moveTo(160f, 146f); lineTo(160f, 252f)
                    moveTo(156f, 250f); cubicTo(105f, 228f, 88f, 178f, 112f, 142f); cubicTo(132f, 172f, 146f, 212f, 156f, 250f)
                    moveTo(164f, 250f); cubicTo(215f, 228f, 230f, 182f, 208f, 152f); cubicTo(188f, 180f, 174f, 216f, 164f, 250f)
                })

                addStep(1, "Заливка бутона", seg { moveTo(124f, 65f); lineTo(196f, 85f); lineTo(126f, 115f); lineTo(194f, 128f) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Заливка листьев и горшка", seg { moveTo(112f, 175f); lineTo(208f, 185f); moveTo(130f, 265f); lineTo(190f, 285f) }, isFill = true, pressure = 0.45f..1.0f)

                addStep(2, "Прожилки бутона и листьев", seg {
                    moveTo(160f, 48f); lineTo(160f, 136f)
                    moveTo(116f, 162f); lineTo(152f, 242f); moveTo(204f, 170f); lineTo(168f, 242f)
                }, pressure = 0.15f..0.65f)
            }
            else -> { // Остальные 12 шаблонов (универсальные 3 этапа)
                val simple = buildSimpleTemplate(index)
                addStep(0, "Основной контур", simple.first)
                addStep(1, "Заливка внутренней области", simple.second, isFill = true, pressure = 0.45f..1.0f)
                addStep(2, "Внутренние детали", simple.third, pressure = 0.15f..0.65f)
            }
        }
        return TemplatePaths(out, fill, det, steps)
    }

    private fun buildSimpleTemplate(index: Int): Triple<Path, Path, Path> {
        val o = Path(); val f = Path(); val d = Path()
        when (index) {
            5 -> {
                o.moveTo(42f,143f); o.lineTo(160f,43f); o.lineTo(278f,143f); o.lineTo(254f,151f); o.lineTo(254f,288f); o.lineTo(66f,288f); o.lineTo(66f,151f); o.close()
                o.addRoundRect(132f,205f,188f,288f,8f,8f, Path.Direction.CW); o.addRoundRect(86f,165f,124f,205f,5f,5f, Path.Direction.CW); o.addRoundRect(198f,165f,236f,205f,5f,5f, Path.Direction.CW)
                f.moveTo(80f, 175f); f.lineTo(240f, 185f); f.lineTo(80f, 250f); f.lineTo(240f, 260f)
                d.moveTo(105f, 165f); d.lineTo(105f, 205f); d.moveTo(86f, 185f); d.lineTo(124f, 185f); d.moveTo(217f, 165f); d.lineTo(217f, 205f); d.moveTo(198f, 185f); d.lineTo(236f, 185f)
            }
            6 -> {
                o.moveTo(45f,160f); o.cubicTo(82f,85f,193f,82f,235f,145f); o.cubicTo(250f,160f,235f,190f,214f,204f); o.cubicTo(145f,250f,72f,214f,45f,160f); o.close()
                o.moveTo(226f,151f); o.cubicTo(253f,111f,282f,99f,294f,103f); o.cubicTo(282f,140f,282f,179f,294f,216f); o.cubicTo(268f,210f,247f,190f,226f,169f)
                o.addCircle(91f,145f,8f, Path.Direction.CW)
                f.moveTo(75f, 145f); f.lineTo(215f, 155f); f.lineTo(85f, 185f); f.lineTo(205f, 185f)
                d.moveTo(115f, 125f); d.cubicTo(108f, 150f, 112f, 175f, 125f, 195f); d.moveTo(155f, 145f); d.cubicTo(165f, 155f, 165f, 165f, 155f, 175f)
            }
            7 -> {
                o.moveTo(158f,155f); o.cubicTo(111f,48f,32f,48f,40f,125f); o.cubicTo(45f,172f,95f,180f,150f,171f); o.cubicTo(102f,190f,77f,263f,125f,277f); o.cubicTo(159f,284f,165f,219f,160f,170f)
                o.moveTo(162f,155f); o.cubicTo(209f,48f,288f,48f,280f,125f); o.cubicTo(275f,172f,225f,180f,170f,171f); o.cubicTo(218f,190f,243f,263f,195f,277f); o.cubicTo(161f,284f,155f,219f,160f,170f)
                f.moveTo(65f, 115f); f.lineTo(255f, 125f); f.lineTo(105f, 235f); f.lineTo(215f, 235f)
                d.addCircle(90f, 118f, 16f, Path.Direction.CW); d.addCircle(230f, 118f, 16f, Path.Direction.CW)
            }
            8 -> {
                o.moveTo(72f,126f); o.lineTo(83f,48f); o.cubicTo(85f,37f,93f,38f,103f,48f); o.lineTo(133f,78f); o.cubicTo(151f,72f,170f,72f,188f,78f); o.lineTo(218f,48f); o.cubicTo(230f,37f,237f,42f,238f,55f); o.lineTo(248f,126f); o.cubicTo(268f,205f,226f,269f,160f,274f); o.cubicTo(92f,269f,52f,205f,72f,126f); o.close()
                o.addOval(108f,145f,145f,187f, Path.Direction.CW); o.addOval(175f,145f,212f,187f, Path.Direction.CW)
                f.moveTo(90f, 140f); f.lineTo(230f, 150f); f.lineTo(95f, 220f); f.lineTo(225f, 225f)
                d.moveTo(66f, 190f); d.lineTo(24f, 185f); d.moveTo(254f, 190f); d.lineTo(296f, 185f)
            }
            9 -> {
                o.moveTo(20f,250f); o.cubicTo(64f,194f,81f,177f,116f,205f); o.lineTo(181f,91f); o.cubicTo(188f,78f,198f,78f,207f,94f); o.lineTo(300f,250f); o.close(); o.addCircle(65f,75f,28f, Path.Direction.CW)
                f.moveTo(65f, 220f); f.lineTo(255f, 220f); f.lineTo(185f, 130f)
                d.moveTo(151f, 145f); d.lineTo(181f, 91f); d.lineTo(204f, 131f)
            }
            10 -> {
                o.moveTo(66f,127f); o.cubicTo(66f,115f,78f,111f,91f,111f); o.lineTo(226f,111f); o.cubicTo(242f,111f,251f,124f,249f,141f); o.lineTo(233f,239f); o.cubicTo(229f,266f,211f,280f,185f,280f); o.lineTo(119f,280f); o.cubicTo(91f,280f,75f,263f,72f,237f); o.close()
                o.moveTo(247f,145f); o.cubicTo(302f,126f,302f,214f,238f,215f)
                f.moveTo(85f, 150f); f.lineTo(225f, 160f); f.lineTo(90f, 240f); f.lineTo(220f, 245f)
                d.moveTo(120f, 85f); d.cubicTo(99f, 63f, 129f, 46f, 112f, 24f); d.moveTo(164f, 85f); d.cubicTo(143f, 63f, 173f, 46f, 156f, 24f)
            }
            11 -> {
                o.moveTo(160f,294f); o.cubicTo(144f,228f,179f,160f,151f,42f); o.moveTo(160f,222f); o.cubicTo(117f,183f,88f,148f,57f,111f); o.moveTo(165f,183f); o.cubicTo(205f,151f,231f,112f,260f,73f)
                val leaves = listOf(floatArrayOf(57f,111f,25f,73f,44f,42f,84f,60f), floatArrayOf(101f,163f,64f,157f,54f,188f,82f,211f), floatArrayOf(260f,73f,275f,32f,311f,35f,302f,77f))
                leaves.forEach { a -> o.moveTo(a[0],a[1]); o.cubicTo(a[2],a[3],a[4],a[5],a[6],a[7]); o.cubicTo(a[4]-8,a[5]+28,a[2]-12,a[3]+23,a[0],a[1]); o.close() }
                f.moveTo(55f, 75f); f.lineTo(280f, 65f); f.lineTo(80f, 185f)
                d.moveTo(57f, 111f); d.lineTo(80f, 84f); d.moveTo(260f, 73f); d.lineTo(282f, 57f)
            }
            12 -> {
                o.moveTo(160f,28f); o.cubicTo(208f,64f,222f,126f,213f,203f); o.lineTo(107f,203f); o.cubicTo(98f,126f,112f,64f,160f,28f); o.close(); o.addCircle(160f,112f,24f, Path.Direction.CW)
                o.moveTo(132f,205f); o.cubicTo(120f,238f,133f,270f,160f,298f); o.cubicTo(187f,270f,200f,238f,188f,205f)
                f.moveTo(125f, 95f); f.lineTo(195f, 115f); f.lineTo(120f, 175f); f.lineTo(200f, 180f)
                d.moveTo(125f, 78f); d.cubicTo(145f, 53f, 175f, 53f, 195f, 78f); d.moveTo(119f, 184f); d.lineTo(201f, 184f)
            }
            13 -> {
                o.addCircle(75f,225f,53f, Path.Direction.CW); o.addCircle(245f,225f,53f, Path.Direction.CW)
                o.moveTo(75f,225f); o.lineTo(130f,140f); o.lineTo(174f,225f); o.lineTo(75f,225f); o.lineTo(130f,140f); o.lineTo(207f,140f); o.lineTo(245f,225f)
                f.moveTo(50f, 225f); f.lineTo(100f, 225f); f.moveTo(220f, 225f); f.lineTo(270f, 225f)
                d.moveTo(75f, 172f); d.lineTo(75f, 278f); d.moveTo(245f, 172f); d.lineTo(245f, 278f)
            }
            14 -> {
                o.moveTo(37f,218f); o.cubicTo(104f,237f,222f,237f,286f,218f); o.lineTo(260f,266f); o.cubicTo(206f,288f,107f,288f,63f,264f); o.close()
                o.moveTo(158f,54f); o.lineTo(158f,215f); o.moveTo(149f,68f); o.cubicTo(109f,98f,91f,155f,96f,194f); o.lineTo(149f,194f); o.close()
                o.moveTo(168f,81f); o.cubicTo(212f,110f,235f,159f,232f,194f); o.lineTo(168f,194f); o.close()
                f.moveTo(105f, 145f); f.lineTo(215f, 155f); f.lineTo(75f, 245f); f.lineTo(245f, 245f)
                d.moveTo(22f, 295f); d.cubicTo(80f, 282f, 140f, 305f, 200f, 292f)
            }
            15 -> {
                o.moveTo(144f,139f); o.cubicTo(119f,111f,77f,123f,62f,160f); o.cubicTo(43f,205f,71f,264f,119f,270f); o.cubicTo(145f,273f,153f,251f,160f,245f); o.cubicTo(167f,251f,175f,273f,201f,270f); o.cubicTo(249f,264f,277f,205f,258f,160f); o.cubicTo(243f,123f,201f,111f,176f,139f); o.close()
                o.moveTo(145f,145f); o.lineTo(150f,58f); o.lineTo(170f,58f); o.lineTo(175f,145f); o.addCircle(160f,193f,28f, Path.Direction.CW)
                f.moveTo(85f, 175f); f.lineTo(235f, 185f); f.lineTo(90f, 235f); f.lineTo(230f, 240f)
                d.moveTo(155f, 58f); d.lineTo(155f, 222f); d.moveTo(160f, 58f); d.lineTo(160f, 222f); d.moveTo(165f, 58f); d.lineTo(165f, 222f)
            }
            else -> {
                o.moveTo(104f,279f); o.cubicTo(88f,240f,89f,205f,102f,174f); o.cubicTo(74f,147f,83f,85f,128f,57f); o.cubicTo(173f,28f,235f,60f,244f,118f); o.cubicTo(250f,155f,230f,172f,218f,185f); o.cubicTo(224f,212f,212f,230f,194f,235f); o.cubicTo(191f,259f,205f,270f,225f,279f)
                f.moveTo(115f, 110f); f.lineTo(215f, 120f); f.lineTo(115f, 195f); f.lineTo(205f, 200f)
                d.moveTo(174f,154f); d.cubicTo(187f,143f,201f,147f,207f,156f); d.moveTo(185f,184f); d.cubicTo(198f,193f,209f,188f,215f,181f)
            }
        }
        return Triple(o, f, d)
    }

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
