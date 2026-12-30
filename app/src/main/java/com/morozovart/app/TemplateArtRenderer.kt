package com.morozovart.app

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.min

data class GuidedStep(
    val id: Int,
    val stage: Int, // 0 = Контур, 1 = Заливка, 2 = Объём и детали
    val title: String,
    val path: Path,
    val isFillZone: Boolean = false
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
        strokeWidth = 1.6f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFBEC4C8.toInt(); style = Paint.Style.STROKE
        strokeWidth = 1.2f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }

    private fun seg(build: Path.() -> Unit): Path = Path().apply(build)

    fun buildPaths(index: Int): TemplatePaths {
        val out = Path()
        val fill = Path()
        val det = Path()
        val steps = mutableListOf<GuidedStep>()
        var stepId = 0

        fun addStep(stage: Int, title: String, path: Path, isFill: Boolean = false) {
            steps.add(GuidedStep(stepId++, stage, title, path, isFill))
            when (stage) {
                0 -> out.addPath(path)
                1 -> fill.addPath(path)
                2 -> det.addPath(path)
            }
        }

        when (index) {
            0 -> { // Орхидея (многослойная, с рельефным горшком и объёмом)
                addStep(0, "Рельефный ободок горшка", seg {
                    moveTo(112f, 242f); lineTo(208f, 242f); lineTo(205f, 253f); lineTo(115f, 253f); close()
                    moveTo(116f, 253f); lineTo(204f, 253f); lineTo(201f, 259f); lineTo(119f, 259f); close()
                })
                addStep(0, "Корпус и донце горшка", seg {
                    moveTo(120f, 259f); cubicTo(121f, 276f, 125f, 288f, 129f, 298f)
                    lineTo(191f, 298f); cubicTo(195f, 288f, 199f, 276f, 200f, 259f)
                    moveTo(132f, 298f); lineTo(135f, 303f); lineTo(185f, 303f); lineTo(188f, 298f)
                })
                addStep(0, "Изогнутый стебель с узлами", seg {
                    moveTo(158f, 242f); cubicTo(144f, 200f, 172f, 162f, 158f, 124f)
                    moveTo(162f, 242f); cubicTo(148f, 200f, 176f, 162f, 162f, 124f)
                })
                addStep(0, "Объёмные листья с отворотом", seg {
                    moveTo(156f, 240f); cubicTo(106f, 248f, 72f, 216f, 92f, 190f); cubicTo(118f, 198f, 144f, 220f, 156f, 240f)
                    moveTo(92f, 190f); cubicTo(82f, 206f, 92f, 226f, 114f, 232f)
                    moveTo(164f, 240f); cubicTo(214f, 248f, 248f, 216f, 228f, 190f); cubicTo(202f, 198f, 176f, 220f, 164f, 240f)
                    moveTo(228f, 190f); cubicTo(238f, 206f, 228f, 226f, 206f, 232f)
                })
                addStep(0, "Верхний и боковые чашелистики", seg {
                    moveTo(160f, 96f); cubicTo(130f, 50f, 140f, 22f, 160f, 18f); cubicTo(180f, 22f, 190f, 50f, 160f, 96f)
                    moveTo(150f, 124f); cubicTo(106f, 144f, 100f, 188f, 134f, 186f); cubicTo(152f, 174f, 156f, 146f, 150f, 124f)
                    moveTo(170f, 124f); cubicTo(214f, 144f, 220f, 188f, 186f, 186f); cubicTo(168f, 174f, 164f, 146f, 170f, 124f)
                })
                addStep(0, "Широкие лепестки и центральная губа", seg {
                    moveTo(146f, 108f); cubicTo(88f, 64f, 62f, 98f, 86f, 134f); cubicTo(112f, 146f, 136f, 126f, 146f, 108f)
                    moveTo(174f, 108f); cubicTo(232f, 64f, 258f, 98f, 234f, 134f); cubicTo(208f, 146f, 184f, 126f, 174f, 108f)
                    moveTo(160f, 104f); cubicTo(136f, 118f, 138f, 158f, 160f, 164f); cubicTo(182f, 158f, 184f, 118f, 160f, 104f)
                })

                addStep(1, "Закрасьте лепестки орхидеи", seg { addCircle(160f, 105f, 62f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Закрасьте листья и стебель", seg { addOval(88f, 192f, 232f, 244f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Закрасьте горшок", seg { addRect(120f, 253f, 200f, 298f, Path.Direction.CW) }, isFill = true)

                addStep(2, "Тонкие прожилки лепестков", seg {
                    moveTo(160f, 28f); lineTo(160f, 90f); moveTo(151f, 40f); quadTo(153f, 66f, 157f, 88f); moveTo(169f, 40f); quadTo(167f, 66f, 163f, 88f)
                    moveTo(92f, 108f); quadTo(116f, 105f, 140f, 110f); moveTo(98f, 122f); quadTo(120f, 118f, 142f, 114f)
                    moveTo(228f, 108f); quadTo(204f, 105f, 180f, 110f); moveTo(222f, 122f); quadTo(200f, 118f, 178f, 114f)
                    moveTo(153f, 122f); quadTo(150f, 140f, 156f, 156f); moveTo(167f, 122f); quadTo(170f, 140f, 164f, 156f)
                })
                addStep(2, "Объёмная светотень листьев и горшка", seg {
                    moveTo(98f, 204f); quadTo(124f, 220f, 150f, 238f); moveTo(106f, 218f); quadTo(128f, 228f, 146f, 240f)
                    moveTo(222f, 204f); quadTo(196f, 220f, 170f, 238f); moveTo(214f, 218f); quadTo(192f, 228f, 174f, 240f)
                    moveTo(182f, 263f); lineTo(176f, 294f); moveTo(188f, 263f); lineTo(182f, 294f); moveTo(193f, 263f); lineTo(187f, 294f)
                })
            }
            1 -> { // Ромашка (двойной ряд лепестков + выпуклая середина + объём)
                addStep(0, "Двойной ободок и горшок", seg {
                    moveTo(116f, 246f); lineTo(204f, 246f); lineTo(201f, 256f); lineTo(119f, 256f); close()
                    moveTo(120f, 256f); lineTo(128f, 298f); lineTo(192f, 298f); lineTo(200f, 256f)
                })
                addStep(0, "Двойной стебель с изгибом", seg {
                    moveTo(158f, 136f); cubicTo(153f, 180f, 163f, 215f, 156f, 246f)
                    moveTo(162f, 136f); cubicTo(157f, 180f, 167f, 215f, 160f, 246f)
                })
                addStep(0, "Выпуклая сердцевина", seg {
                    addCircle(160f, 112f, 25f, Path.Direction.CW)
                    addCircle(160f, 112f, 19f, Path.Direction.CW)
                })
                addStep(0, "Передний веер лепестков", seg {
                    for (i in 0 until 12) {
                        val m = Matrix(); m.postRotate(i * 30f, 160f, 112f)
                        val p = seg { moveTo(153f, 87f); cubicTo(146f, 44f, 152f, 24f, 160f, 24f); cubicTo(168f, 24f, 174f, 44f, 167f, 87f) }
                        p.transform(m); addPath(p)
                    }
                })
                addStep(0, "Задний слой лепестков и резные листья", seg {
                    for (i in 0 until 12) {
                        val m = Matrix(); m.postRotate(i * 30f + 15f, 160f, 112f)
                        val p = seg { moveTo(155f, 87f); cubicTo(150f, 52f, 154f, 32f, 160f, 32f); cubicTo(166f, 32f, 170f, 52f, 165f, 87f) }
                        p.transform(m); addPath(p)
                    }
                    moveTo(157f, 200f); cubicTo(118f, 178f, 86f, 190f, 80f, 212f); cubicTo(108f, 226f, 136f, 216f, 157f, 200f)
                    moveTo(162f, 220f); cubicTo(202f, 198f, 234f, 210f, 240f, 232f); cubicTo(212f, 244f, 184f, 234f, 162f, 220f)
                })

                addStep(1, "Закрасьте цветок", seg { addCircle(160f, 112f, 70f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Закрасьте листья и горшок", seg { addRect(92f, 192f, 228f, 296f, Path.Direction.CW) }, isFill = true)

                addStep(2, "Зернистость сердцевины, прожилки и тени", seg {
                    for (i in 0 until 12) {
                        val m = Matrix(); m.postRotate(i * 30f, 160f, 112f)
                        val v = seg { moveTo(160f, 38f); lineTo(160f, 82f) }
                        v.transform(m); addPath(v)
                    }
                    addArc(RectF(144f, 96f, 176f, 128f), 15f, 160f)
                    moveTo(92f, 208f); lineTo(152f, 202f); moveTo(228f, 228f); lineTo(166f, 222f)
                    moveTo(184f, 260f); lineTo(178f, 294f); moveTo(190f, 260f); lineTo(184f, 294f)
                })
            }
            2 -> { // Роза (глубокий многослойный бутон + чашелистики + объём)
                addStep(0, "Рельефный горшок", seg {
                    moveTo(116f, 246f); lineTo(204f, 246f); lineTo(201f, 256f); lineTo(119f, 256f); close()
                    moveTo(120f, 256f); lineTo(128f, 298f); lineTo(192f, 298f); lineTo(200f, 256f)
                })
                addStep(0, "Внешняя чаша и отвороты лепестков", seg {
                    moveTo(160f, 158f); cubicTo(90f, 154f, 84f, 74f, 130f, 46f); cubicTo(150f, 34f, 175f, 34f, 194f, 48f); cubicTo(236f, 80f, 228f, 154f, 160f, 158f)
                    moveTo(100f, 92f); cubicTo(86f, 86f, 86f, 112f, 108f, 122f)
                    moveTo(220f, 92f); cubicTo(234f, 86f, 234f, 112f, 212f, 122f)
                })
                addStep(0, "Внутренние слои и спираль розы", seg {
                    moveTo(108f, 92f); cubicTo(120f, 134f, 200f, 134f, 212f, 92f)
                    moveTo(122f, 78f); cubicTo(132f, 112f, 188f, 112f, 198f, 78f)
                    moveTo(136f, 68f); cubicTo(145f, 48f, 180f, 48f, 184f, 70f); cubicTo(186f, 90f, 142f, 94f, 144f, 74f); cubicTo(146f, 64f, 168f, 62f, 168f, 74f)
                })
                addStep(0, "Чашелистики, стебель и зубчатые листья", seg {
                    moveTo(145f, 157f); lineTo(118f, 176f); lineTo(152f, 164f); moveTo(175f, 157f); lineTo(202f, 176f); lineTo(168f, 164f)
                    moveTo(158f, 158f); lineTo(158f, 246f); moveTo(162f, 158f); lineTo(162f, 246f)
                    moveTo(158f, 196f); cubicTo(120f, 172f, 80f, 184f, 74f, 212f); cubicTo(106f, 228f, 138f, 216f, 158f, 196f)
                    moveTo(162f, 212f); cubicTo(200f, 188f, 240f, 200f, 246f, 228f); cubicTo(214f, 244f, 182f, 232f, 162f, 212f)
                })

                addStep(1, "Закрасьте бутон розы", seg { addOval(98f, 42f, 222f, 154f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Закрасьте листья и горшок", seg { addRect(88f, 186f, 232f, 296f, Path.Direction.CW) }, isFill = true)

                addStep(2, "Светотеневая штриховка лепестков, шипы и прожилки", seg {
                    moveTo(122f, 130f); cubicTo(144f, 148f, 176f, 148f, 198f, 130f)
                    moveTo(132f, 138f); cubicTo(148f, 152f, 172f, 152f, 188f, 138f)
                    moveTo(158f, 180f); lineTo(147f, 175f); lineTo(158f, 187f); moveTo(162f, 230f); lineTo(173f, 225f); lineTo(162f, 237f)
                    moveTo(88f, 208f); lineTo(152f, 199f); moveTo(110f, 204f); lineTo(120f, 192f); moveTo(128f, 202f); lineTo(138f, 190f)
                    moveTo(232f, 224f); lineTo(168f, 214f); moveTo(210f, 220f); lineTo(200f, 208f); moveTo(192f, 218f); lineTo(182f, 206f)
                    moveTo(184f, 260f); lineTo(178f, 294f); moveTo(190f, 260f); lineTo(184f, 294f)
                })
            }
            3 -> { // Гортензия (многоцветковая шапка + рельефные листья)
                addStep(0, "Горшок с ободком", seg {
                    moveTo(116f, 248f); lineTo(204f, 248f); lineTo(201f, 258f); lineTo(119f, 258f); close()
                    moveTo(120f, 258f); lineTo(128f, 298f); lineTo(192f, 298f); lineTo(200f, 258f)
                })
                addStep(0, "Пышная шапка соцветий", seg {
                    val centers = listOf(
                        floatArrayOf(160f, 58f), floatArrayOf(116f, 78f), floatArrayOf(204f, 78f),
                        floatArrayOf(96f, 122f), floatArrayOf(142f, 110f), floatArrayOf(182f, 112f), floatArrayOf(224f, 122f),
                        floatArrayOf(114f, 162f), floatArrayOf(160f, 156f), floatArrayOf(206f, 162f)
                    )
                    for (pt in centers) {
                        for (k in 0 until 4) {
                            val m = Matrix(); m.postRotate(k * 90f + 15f, pt[0], pt[1])
                            val p4 = seg { moveTo(pt[0], pt[1] - 4f); cubicTo(pt[0] - 13f, pt[1] - 17f, pt[0] - 9f, pt[1] - 28f, pt[0], pt[1] - 28f); cubicTo(pt[0] + 9f, pt[1] - 28f, pt[0] + 13f, pt[1] - 17f, pt[0], pt[1] - 4f) }
                            p4.transform(m); addPath(p4)
                        }
                    }
                })
                addStep(0, "Стебель и объёмные листья", seg {
                    moveTo(158f, 192f); lineTo(158f, 248f); moveTo(162f, 192f); lineTo(162f, 248f)
                    moveTo(158f, 220f); cubicTo(116f, 194f, 78f, 206f, 74f, 236f); cubicTo(106f, 252f, 138f, 240f, 158f, 220f)
                    moveTo(162f, 220f); cubicTo(204f, 194f, 242f, 206f, 246f, 236f); cubicTo(214f, 252f, 182f, 240f, 162f, 220f)
                })

                addStep(1, "Закрасьте соцветие гортензии", seg { addCircle(160f, 118f, 80f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Закрасьте листья и горшок", seg { addRect(86f, 204f, 234f, 296f, Path.Direction.CW) }, isFill = true)

                addStep(2, "Тычинки, тени шапки и прожилки", seg {
                    for (pt in listOf(floatArrayOf(160f, 58f), floatArrayOf(116f, 78f), floatArrayOf(204f, 78f), floatArrayOf(142f, 110f), floatArrayOf(182f, 112f), floatArrayOf(160f, 156f))) {
                        addCircle(pt[0], pt[1], 2.5f, Path.Direction.CW)
                    }
                    addArc(RectF(88f, 48f, 232f, 188f), 20f, 140f)
                    moveTo(88f, 232f); lineTo(152f, 222f); moveTo(112f, 228f); lineTo(124f, 212f); moveTo(132f, 225f); lineTo(142f, 210f)
                    moveTo(232f, 232f); lineTo(168f, 222f); moveTo(208f, 228f); lineTo(196f, 212f); moveTo(188f, 225f); lineTo(178f, 210f)
                    moveTo(184f, 262f); lineTo(178f, 294f)
                })
            }
            4 -> { // Тюльпан (объёмный бутон с перекрытием лепестков + рельеф)
                addStep(0, "Горшок с двойным ободком", seg {
                    moveTo(116f, 248f); lineTo(204f, 248f); lineTo(201f, 258f); lineTo(119f, 258f); close()
                    moveTo(120f, 258f); lineTo(128f, 298f); lineTo(192f, 298f); lineTo(200f, 258f)
                })
                addStep(0, "Объёмный бутон из 5 лепестков", seg {
                    moveTo(160f, 150f); cubicTo(104f, 146f, 102f, 68f, 130f, 34f); cubicTo(146f, 58f, 154f, 78f, 156f, 106f)
                    moveTo(160f, 150f); cubicTo(216f, 146f, 218f, 68f, 190f, 34f); cubicTo(174f, 58f, 166f, 78f, 164f, 106f)
                    moveTo(134f, 84f); cubicTo(144f, 42f, 154f, 26f, 160f, 26f); cubicTo(166f, 26f, 176f, 42f, 186f, 84f)
                    moveTo(122f, 56f); cubicTo(114f, 46f, 118f, 34f, 128f, 38f)
                    moveTo(198f, 56f); cubicTo(206f, 46f, 202f, 34f, 192f, 38f)
                })
                addStep(0, "Стебель и длинные изогнутые листья", seg {
                    moveTo(157f, 150f); lineTo(157f, 248f); moveTo(163f, 150f); lineTo(163f, 248f)
                    moveTo(156f, 246f); cubicTo(100f, 224f, 82f, 170f, 108f, 134f); cubicTo(132f, 168f, 146f, 210f, 156f, 246f)
                    moveTo(164f, 246f); cubicTo(220f, 224f, 236f, 174f, 212f, 144f); cubicTo(188f, 176f, 174f, 214f, 164f, 246f)
                })

                addStep(1, "Закрасьте бутон тюльпана", seg { addOval(110f, 34f, 210f, 148f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Закрасьте листья и горшок", seg { addRect(98f, 152f, 222f, 296f, Path.Direction.CW) }, isFill = true)

                addStep(2, "Рёбра лепестков, светотень и прожилки", seg {
                    moveTo(160f, 38f); lineTo(160f, 142f)
                    moveTo(132f, 56f); quadTo(134f, 102f, 150f, 144f); moveTo(188f, 56f); quadTo(186f, 102f, 170f, 144f)
                    moveTo(112f, 154f); lineTo(152f, 242f); moveTo(104f, 168f); lineTo(144f, 238f)
                    moveTo(208f, 162f); lineTo(168f, 242f); moveTo(216f, 176f); lineTo(176f, 238f)
                    moveTo(184f, 262f); lineTo(178f, 294f); moveTo(190f, 262f); lineTo(184f, 294f)
                })
            }
            else -> {
                val simple = buildSimpleTemplate(index)
                addStep(0, "Основной контур", simple.first)
                addStep(1, "Закрасьте рисунок внутри", simple.second, isFill = true)
                addStep(2, "Объём и внутренние детали", simple.third)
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
