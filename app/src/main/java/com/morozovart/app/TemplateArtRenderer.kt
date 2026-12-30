package com.morozovart.app

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.min

data class GuidedStep(
    val id: Int,
    val stage: Int, // 0 = Контур, 1 = Заливка (свободное закрашивание), 2 = Объём и детали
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
        color = 0xFFD0D5D8.toInt(); style = Paint.Style.STROKE
        strokeWidth = 1.7f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFBCC3C7.toInt(); style = Paint.Style.STROKE
        strokeWidth = 1.3f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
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
            0 -> { // Орхидея (высокая детализация + объём)
                // Этап 1: Каждый элемент отдельным штрихом
                addStep(0, "Верхний ободок горшка", seg { moveTo(114f, 244f); lineTo(206f, 244f); lineTo(203f, 254f); lineTo(117f, 254f); close() })
                addStep(0, "Левая стенка горшка", seg { moveTo(120f, 254f); cubicTo(122f, 272f, 126f, 286f, 130f, 298f) })
                addStep(0, "Дно и правая стенка горшка", seg { moveTo(130f, 298f); lineTo(190f, 298f); cubicTo(194f, 286f, 198f, 272f, 200f, 254f) })
                addStep(0, "Изогнутый стебель", seg { moveTo(160f, 244f); cubicTo(146f, 200f, 174f, 160f, 160f, 124f) })
                addStep(0, "Левый объёмный лист", seg { moveTo(156f, 242f); cubicTo(110f, 248f, 76f, 218f, 94f, 194f); cubicTo(118f, 202f, 144f, 222f, 156f, 242f) })
                addStep(0, "Правый объёмный лист", seg { moveTo(163f, 242f); cubicTo(210f, 248f, 244f, 218f, 226f, 194f); cubicTo(202f, 202f, 176f, 222f, 163f, 242f) })
                addStep(0, "Верхний лепесток (чашелистик)", seg { moveTo(160f, 96f); cubicTo(132f, 52f, 142f, 26f, 160f, 22f); cubicTo(178f, 26f, 188f, 52f, 160f, 96f) })
                addStep(0, "Левый широкий лепесток", seg { moveTo(146f, 108f); cubicTo(92f, 68f, 66f, 98f, 88f, 132f); cubicTo(112f, 144f, 136f, 126f, 146f, 108f) })
                addStep(0, "Правый широкий лепесток", seg { moveTo(174f, 108f); cubicTo(228f, 68f, 254f, 98f, 232f, 132f); cubicTo(208f, 144f, 184f, 126f, 174f, 108f) })
                addStep(0, "Нижний левый лепесток", seg { moveTo(150f, 124f); cubicTo(108f, 142f, 104f, 186f, 134f, 184f); cubicTo(152f, 172f, 156f, 146f, 150f, 124f) })
                addStep(0, "Нижний правый лепесток", seg { moveTo(170f, 124f); cubicTo(212f, 142f, 216f, 186f, 186f, 184f); cubicTo(168f, 172f, 164f, 146f, 170f, 124f) })
                addStep(0, "Центральная губа орхидеи", seg { moveTo(160f, 106f); cubicTo(138f, 120f, 140f, 156f, 160f, 162f); cubicTo(180f, 156f, 182f, 120f, 160f, 106f) })

                // Этап 2: Свободная заливка зон
                addStep(1, "Закрасьте лепестки орхидеи", seg { addCircle(160f, 105f, 58f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Закрасьте листья и стебель", seg { addOval(92f, 196f, 228f, 244f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Закрасьте горшок", seg { addRect(122f, 254f, 198f, 296f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)

                // Этап 3: Объём, складки и тонкие прожилки
                addStep(2, "Прожилки и объём верхнего лепестка", seg {
                    moveTo(160f, 34f); lineTo(160f, 90f)
                    moveTo(152f, 44f); quadTo(154f, 68f, 157f, 88f); moveTo(168f, 44f); quadTo(166f, 68f, 163f, 88f)
                }, pressure = 0.15f..0.65f)
                addStep(2, "Прожилки и тени боковых лепестков", seg {
                    moveTo(96f, 108f); quadTo(118f, 106f, 140f, 110f); moveTo(102f, 120f); quadTo(122f, 118f, 142f, 114f)
                    moveTo(224f, 108f); quadTo(202f, 106f, 180f, 110f); moveTo(218f, 120f); quadTo(198f, 118f, 178f, 114f)
                }, pressure = 0.15f..0.65f)
                addStep(2, "Объёмная штриховка листьев и горшка", seg {
                    moveTo(102f, 206f); quadTo(126f, 220f, 150f, 238f); moveTo(218f, 206f); quadTo(194f, 220f, 170f, 238f)
                    moveTo(182f, 260f); lineTo(176f, 292f); moveTo(189f, 260f); lineTo(183f, 292f)
                }, pressure = 0.15f..0.65f)
            }
            1 -> { // Ромашка (пышная + объём)
                addStep(0, "Ободок и горшок", seg { moveTo(118f, 248f); lineTo(202f, 248f); lineTo(192f, 298f); lineTo(128f, 298f); close() })
                addStep(0, "Стебель с изгибом", seg { moveTo(160f, 136f); cubicTo(155f, 180f, 165f, 215f, 158f, 248f) })
                addStep(0, "Выпуклая сердцевина", seg { addCircle(160f, 112f, 24f, Path.Direction.CW) })
                addStep(0, "Верхний веер лепестков", seg {
                    for (i in listOf(-2, -1, 0, 1, 2)) {
                        val m = Matrix(); m.postRotate(i * 30f, 160f, 112f)
                        val p = seg { moveTo(153f, 88f); cubicTo(146f, 46f, 152f, 26f, 160f, 26f); cubicTo(168f, 26f, 174f, 46f, 167f, 88f) }
                        p.transform(m); addPath(p)
                    }
                })
                addStep(0, "Нижний веер лепестков", seg {
                    for (i in listOf(4, 5, 6, 7, 8)) {
                        val m = Matrix(); m.postRotate(i * 30f, 160f, 112f)
                        val p = seg { moveTo(153f, 88f); cubicTo(146f, 46f, 152f, 26f, 160f, 26f); cubicTo(168f, 26f, 174f, 46f, 167f, 88f) }
                        p.transform(m); addPath(p)
                    }
                })
                addStep(0, "Резные листья", seg {
                    moveTo(159f, 202f); cubicTo(120f, 182f, 90f, 192f, 84f, 212f); cubicTo(110f, 224f, 138f, 216f, 159f, 202f)
                    moveTo(160f, 222f); cubicTo(198f, 202f, 228f, 212f, 234f, 230f); cubicTo(208f, 240f, 182f, 234f, 160f, 222f)
                })

                addStep(1, "Закрасьте сердцевину и лепестки", seg { addCircle(160f, 112f, 68f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Закрасьте листья и горшок", seg { addRect(95f, 195f, 225f, 295f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)

                addStep(2, "Объём сердцевины и тени", seg {
                    addArc(RectF(142f, 94f, 178f, 130f), 20f, 150f)
                    moveTo(152f, 106f); lineTo(154f, 108f); moveTo(165f, 116f); lineTo(167f, 118f); moveTo(158f, 122f); lineTo(160f, 124f)
                    moveTo(96f, 208f); lineTo(152f, 204f); moveTo(222f, 226f); lineTo(166f, 222f)
                    moveTo(184f, 255f); lineTo(178f, 292f)
                }, pressure = 0.15f..0.65f)
            }
            2 -> { // Роза (многослойная + объём)
                addStep(0, "Горшок с ободком", seg { moveTo(116f, 248f); lineTo(204f, 248f); lineTo(192f, 298f); lineTo(128f, 298f); close() })
                addStep(0, "Внешняя чаша бутона", seg { moveTo(160f, 156f); cubicTo(94f, 152f, 88f, 76f, 132f, 50f); cubicTo(150f, 38f, 175f, 38f, 192f, 52f); cubicTo(232f, 82f, 224f, 152f, 160f, 156f) })
                addStep(0, "Заворот боковых лепестков", seg { moveTo(106f, 94f); cubicTo(118f, 134f, 202f, 134f, 214f, 94f) })
                addStep(0, "Центральная спираль розы", seg { moveTo(136f, 72f); cubicTo(145f, 52f, 180f, 52f, 184f, 74f); cubicTo(186f, 94f, 142f, 98f, 144f, 78f); cubicTo(146f, 68f, 168f, 66f, 168f, 78f) })
                addStep(0, "Чашелистики и стебель", seg {
                    moveTo(145f, 155f); lineTo(124f, 174f); lineTo(152f, 162f); moveTo(175f, 155f); lineTo(196f, 174f); lineTo(168f, 162f)
                    moveTo(160f, 158f); lineTo(160f, 248f)
                })
                addStep(0, "Листья розы", seg {
                    moveTo(160f, 198f); cubicTo(122f, 174f, 84f, 186f, 78f, 212f); cubicTo(108f, 226f, 140f, 216f, 160f, 198f)
                    moveTo(160f, 214f); cubicTo(198f, 190f, 236f, 202f, 242f, 226f); cubicTo(212f, 240f, 180f, 230f, 160f, 214f)
                })

                addStep(1, "Закрасьте бутон розы", seg { addOval(102f, 44f, 218f, 152f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Закрасьте листья и горшок", seg { addRect(90f, 188f, 230f, 295f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)

                addStep(2, "Светотень лепестков, шипы и прожилки", seg {
                    moveTo(124f, 128f); cubicTo(145f, 146f, 175f, 146f, 196f, 128f)
                    moveTo(160f, 180f); lineTo(149f, 175f); lineTo(160f, 187f); moveTo(160f, 232f); lineTo(171f, 227f); lineTo(160f, 239f)
                    moveTo(92f, 208f); lineTo(152f, 200f); moveTo(228f, 222f); lineTo(168f, 215f)
                }, pressure = 0.15f..0.65f)
            }
            3 -> { // Гортензия (пышная + объём)
                addStep(0, "Горшок гортензии", seg { moveTo(118f, 250f); lineTo(202f, 250f); lineTo(192f, 298f); lineTo(128f, 298f); close() })
                addStep(0, "Верхний ряд цветков", seg {
                    for (pt in listOf(floatArrayOf(160f, 66f), floatArrayOf(116f, 88f), floatArrayOf(204f, 88f))) {
                        for (k in 0 until 4) {
                            val m = Matrix(); m.postRotate(k * 90f, pt[0], pt[1])
                            val p4 = seg { moveTo(pt[0], pt[1] - 4f); cubicTo(pt[0] - 14f, pt[1] - 18f, pt[0] - 10f, pt[1] - 30f, pt[0], pt[1] - 30f); cubicTo(pt[0] + 10f, pt[1] - 30f, pt[0] + 14f, pt[1] - 18f, pt[0], pt[1] - 4f) }
                            p4.transform(m); addPath(p4)
                        }
                    }
                })
                addStep(0, "Нижний ряд цветков", seg {
                    for (pt in listOf(floatArrayOf(104f, 134f), floatArrayOf(160f, 126f), floatArrayOf(216f, 134f), floatArrayOf(132f, 168f), floatArrayOf(188f, 168f))) {
                        for (k in 0 until 4) {
                            val m = Matrix(); m.postRotate(k * 90f, pt[0], pt[1])
                            val p4 = seg { moveTo(pt[0], pt[1] - 4f); cubicTo(pt[0] - 14f, pt[1] - 18f, pt[0] - 10f, pt[1] - 30f, pt[0], pt[1] - 30f); cubicTo(pt[0] + 10f, pt[1] - 30f, pt[0] + 14f, pt[1] - 18f, pt[0], pt[1] - 4f) }
                            p4.transform(m); addPath(p4)
                        }
                    }
                })
                addStep(0, "Стебель и объёмные листья", seg {
                    moveTo(160f, 198f); lineTo(160f, 250f)
                    moveTo(160f, 222f); cubicTo(118f, 196f, 82f, 208f, 78f, 236f); cubicTo(108f, 250f, 140f, 240f, 160f, 222f)
                    moveTo(160f, 222f); cubicTo(202f, 196f, 238f, 208f, 242f, 236f); cubicTo(212f, 250f, 180f, 240f, 160f, 222f)
                })

                addStep(1, "Закрасьте шапку гортензии", seg { addCircle(160f, 120f, 76f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Закрасьте листья и горшок", seg { addRect(88f, 206f, 232f, 295f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)

                addStep(2, "Тычинки, тени соцветия и прожилки", seg {
                    addCircle(160f, 66f, 3f, Path.Direction.CW); addCircle(160f, 126f, 3f, Path.Direction.CW)
                    addArc(RectF(92f, 54f, 228f, 188f), 25f, 130f)
                    moveTo(92f, 232f); lineTo(152f, 223f); moveTo(228f, 232f); lineTo(168f, 223f)
                }, pressure = 0.15f..0.65f)
            }
            4 -> { // Тюльпан (объёмный + детали)
                addStep(0, "Горшок тюльпана", seg { moveTo(118f, 250f); lineTo(202f, 250f); lineTo(192f, 298f); lineTo(128f, 298f); close() })
                addStep(0, "Левый лепесток бутона", seg { moveTo(160f, 148f); cubicTo(108f, 144f, 106f, 70f, 132f, 36f); cubicTo(146f, 58f, 154f, 78f, 156f, 105f) })
                addStep(0, "Правый лепесток бутона", seg { moveTo(160f, 148f); cubicTo(212f, 144f, 214f, 70f, 188f, 36f); cubicTo(174f, 58f, 166f, 78f, 164f, 105f) })
                addStep(0, "Центральный лепесток", seg { moveTo(136f, 82f); cubicTo(145f, 44f, 155f, 30f, 160f, 30f); cubicTo(165f, 30f, 175f, 44f, 184f, 82f) })
                addStep(0, "Стебель и длинные листья", seg {
                    moveTo(160f, 148f); lineTo(160f, 250f)
                    moveTo(156f, 248f); cubicTo(104f, 226f, 86f, 174f, 110f, 138f); cubicTo(132f, 170f, 146f, 210f, 156f, 248f)
                    moveTo(164f, 248f); cubicTo(216f, 226f, 232f, 178f, 210f, 148f); cubicTo(188f, 178f, 174f, 214f, 164f, 248f)
                })

                addStep(1, "Закрасьте бутон тюльпана", seg { addOval(114f, 36f, 206f, 146f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)
                addStep(1, "Закрасьте листья и горшок", seg { addRect(102f, 155f, 218f, 295f, Path.Direction.CW) }, isFill = true, pressure = 0.45f..1.0f)

                addStep(2, "Объёмные ребра бутона и прожилки", seg {
                    moveTo(160f, 42f); lineTo(160f, 140f)
                    moveTo(134f, 58f); quadTo(136f, 102f, 150f, 142f); moveTo(186f, 58f); quadTo(184f, 102f, 170f, 142f)
                    moveTo(114f, 158f); lineTo(152f, 242f); moveTo(206f, 166f); lineTo(168f, 242f)
                }, pressure = 0.15f..0.65f)
            }
            else -> {
                val simple = buildSimpleTemplate(index)
                addStep(0, "Основной контур", simple.first)
                addStep(1, "Закрасьте рисунок внутри", simple.second, isFill = true, pressure = 0.45f..1.0f)
                addStep(2, "Объём и внутренние детали", simple.third, pressure = 0.15f..0.65f)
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
                f.addRect(70f, 152f, 250f, 284f, Path.Direction.CW)
                d.moveTo(105f, 165f); d.lineTo(105f, 205f); d.moveTo(86f, 185f); d.lineTo(124f, 185f); d.moveTo(217f, 165f); d.lineTo(217f, 205f); d.moveTo(198f, 185f); d.lineTo(236f, 185f)
            }
            6 -> {
                o.moveTo(45f,160f); o.cubicTo(82f,85f,193f,82f,235f,145f); o.cubicTo(250f,160f,235f,190f,214f,204f); o.cubicTo(145f,250f,72f,214f,45f,160f); o.close()
                o.moveTo(226f,151f); o.cubicTo(253f,111f,282f,99f,294f,103f); o.cubicTo(282f,140f,282f,179f,294f,216f); o.cubicTo(268f,210f,247f,190f,226f,169f); o.addCircle(91f,145f,8f, Path.Direction.CW)
                f.addOval(55f, 98f, 232f, 220f, Path.Direction.CW)
                d.moveTo(115f, 125f); d.cubicTo(108f, 150f, 112f, 175f, 125f, 195f); d.moveTo(155f, 145f); d.cubicTo(165f, 155f, 165f, 165f, 155f, 175f)
            }
            7 -> {
                o.moveTo(158f,155f); o.cubicTo(111f,48f,32f,48f,40f,125f); o.cubicTo(45f,172f,95f,180f,150f,171f); o.cubicTo(102f,190f,77f,263f,125f,277f); o.cubicTo(159f,284f,165f,219f,160f,170f)
                o.moveTo(162f,155f); o.cubicTo(209f,48f,288f,48f,280f,125f); o.cubicTo(275f,172f,225f,180f,170f,171f); o.cubicTo(218f,190f,243f,263f,195f,277f); o.cubicTo(161f,284f,155f,219f,160f,170f)
                f.addOval(50f, 75f, 270f, 265f, Path.Direction.CW)
                d.addCircle(90f, 118f, 16f, Path.Direction.CW); d.addCircle(230f, 118f, 16f, Path.Direction.CW)
            }
            8 -> {
                o.moveTo(72f,126f); o.lineTo(83f,48f); o.cubicTo(85f,37f,93f,38f,103f,48f); o.lineTo(133f,78f); o.cubicTo(151f,72f,170f,72f,188f,78f); o.lineTo(218f,48f); o.cubicTo(230f,37f,237f,42f,238f,55f); o.lineTo(248f,126f); o.cubicTo(268f,205f,226f,269f,160f,274f); o.cubicTo(92f,269f,52f,205f,72f,126f); o.close()
                o.addOval(108f,145f,145f,187f, Path.Direction.CW); o.addOval(175f,145f,212f,187f, Path.Direction.CW)
                f.addCircle(160f, 175f, 88f, Path.Direction.CW)
                d.moveTo(66f, 190f); d.lineTo(24f, 185f); d.moveTo(254f, 190f); d.lineTo(296f, 185f)
            }
            9 -> {
                o.moveTo(20f,250f); o.cubicTo(64f,194f,81f,177f,116f,205f); o.lineTo(181f,91f); o.cubicTo(188f,78f,198f,78f,207f,94f); o.lineTo(300f,250f); o.close(); o.addCircle(65f,75f,28f, Path.Direction.CW)
                f.addRect(55f, 130f, 265f, 248f, Path.Direction.CW)
                d.moveTo(151f, 145f); d.lineTo(181f, 91f); d.lineTo(204f, 131f)
            }
            10 -> {
                o.moveTo(66f,127f); o.cubicTo(66f,115f,78f,111f,91f,111f); o.lineTo(226f,111f); o.cubicTo(242f,111f,251f,124f,249f,141f); o.lineTo(233f,239f); o.cubicTo(229f,266f,211f,280f,185f,280f); o.lineTo(119f,280f); o.cubicTo(91f,280f,75f,263f,72f,237f); o.close(); o.moveTo(247f,145f); o.cubicTo(302f,126f,302f,214f,238f,215f)
                f.addRoundRect(74f, 118f, 240f, 274f, 18f, 18f, Path.Direction.CW)
                d.moveTo(120f, 85f); d.cubicTo(99f, 63f, 129f, 46f, 112f, 24f); d.moveTo(164f, 85f); d.cubicTo(143f, 63f, 173f, 46f, 156f, 24f)
            }
            11 -> {
                o.moveTo(160f,294f); o.cubicTo(144f,228f,179f,160f,151f,42f); o.moveTo(160f,222f); o.cubicTo(117f,183f,88f,148f,57f,111f); o.moveTo(165f,183f); o.cubicTo(205f,151f,231f,112f,260f,73f)
                val leaves = listOf(floatArrayOf(57f,111f,25f,73f,44f,42f,84f,60f), floatArrayOf(101f,163f,64f,157f,54f,188f,82f,211f), floatArrayOf(260f,73f,275f,32f,311f,35f,302f,77f))
                leaves.forEach { a -> o.moveTo(a[0],a[1]); o.cubicTo(a[2],a[3],a[4],a[5],a[6],a[7]); o.cubicTo(a[4]-8,a[5]+28,a[2]-12,a[3]+23,a[0],a[1]); o.close() }
                f.addCircle(160f, 150f, 95f, Path.Direction.CW)
                d.moveTo(57f, 111f); d.lineTo(80f, 84f); d.moveTo(260f, 73f); d.lineTo(282f, 57f)
            }
            12 -> {
                o.moveTo(160f,28f); o.cubicTo(208f,64f,222f,126f,213f,203f); o.lineTo(107f,203f); o.cubicTo(98f,126f,112f,64f,160f,28f); o.close(); o.addCircle(160f,112f,24f, Path.Direction.CW)
                o.moveTo(132f,205f); o.cubicTo(120f,238f,133f,270f,160f,298f); o.cubicTo(187f,270f,200f,238f,188f,205f)
                f.addOval(110f, 40f, 210f, 200f, Path.Direction.CW)
                d.moveTo(125f, 78f); d.cubicTo(145f, 53f, 175f, 53f, 195f, 78f); d.moveTo(119f, 184f); d.lineTo(201f, 184f)
            }
            13 -> {
                o.addCircle(75f,225f,53f, Path.Direction.CW); o.addCircle(245f,225f,53f, Path.Direction.CW)
                o.moveTo(75f,225f); o.lineTo(130f,140f); o.lineTo(174f,225f); o.lineTo(75f,225f); o.lineTo(130f,140f); o.lineTo(207f,140f); o.lineTo(245f,225f)
                f.addCircle(75f, 225f, 48f, Path.Direction.CW); f.addCircle(245f, 225f, 48f, Path.Direction.CW)
                d.moveTo(75f, 172f); d.lineTo(75f, 278f); d.moveTo(245f, 172f); d.lineTo(245f, 278f)
            }
            14 -> {
                o.moveTo(37f,218f); o.cubicTo(104f,237f,222f,237f,286f,218f); o.lineTo(260f,266f); o.cubicTo(206f,288f,107f,288f,63f,264f); o.close()
                o.moveTo(158f,54f); o.lineTo(158f,215f); o.moveTo(149f,68f); o.cubicTo(109f,98f,91f,155f,96f,194f); o.lineTo(149f,194f); o.close(); o.moveTo(168f,81f); o.cubicTo(212f,110f,235f,159f,232f,194f); o.lineTo(168f,194f); o.close()
                f.addRect(55f, 85f, 265f, 265f, Path.Direction.CW)
                d.moveTo(22f, 295f); d.cubicTo(80f, 282f, 140f, 305f, 200f, 292f)
            }
            15 -> {
                o.moveTo(144f,139f); o.cubicTo(119f,111f,77f,123f,62f,160f); o.cubicTo(43f,205f,71f,264f,119f,270f); o.cubicTo(145f,273f,153f,251f,160f,245f); o.cubicTo(167f,251f,175f,273f,201f,270f); o.cubicTo(249f,264f,277f,205f,258f,160f); o.cubicTo(243f,123f,201f,111f,176f,139f); o.close()
                o.moveTo(145f,145f); o.lineTo(150f,58f); o.lineTo(170f,58f); o.lineTo(175f,145f); o.addCircle(160f,193f,28f, Path.Direction.CW)
                f.addOval(64f, 130f, 256f, 266f, Path.Direction.CW)
                d.moveTo(155f, 58f); d.lineTo(155f, 222f); d.moveTo(160f, 58f); d.lineTo(160f, 222f); d.moveTo(165f, 58f); d.lineTo(165f, 222f)
            }
            else -> {
                o.moveTo(104f,279f); o.cubicTo(88f,240f,89f,205f,102f,174f); o.cubicTo(74f,147f,83f,85f,128f,57f); o.cubicTo(173f,28f,235f,60f,244f,118f); o.cubicTo(250f,155f,230f,172f,218f,185f); o.cubicTo(224f,212f,212f,230f,194f,235f); o.cubicTo(191f,259f,205f,270f,225f,279f)
                f.addOval(94f, 60f, 230f, 232f, Path.Direction.CW)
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
