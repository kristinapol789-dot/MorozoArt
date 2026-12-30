package com.morozovart.app

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.min

enum class PracticeMode(val title: String) {
    LESSONS("Уроки и курсы"),
    TRAINERS("Тренажёры навыков")
}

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
    val lessonTitles = listOf("Орхидея", "Ромашка", "Роза", "Гортензия", "Тюльпан")
    val trainerTitles = listOf(
        "Прямые линии",
        "Плавные дуги и волны",
        "Овалы и эллипсы",
        "Параллельная штриховка",
        "Перекрёстная штриховка",
        "Контроль нажима"
    )

    private val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFD0D5D8.toInt(); style = Paint.Style.STROKE
        strokeWidth = 1.55f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFB8C0C4.toInt(); style = Paint.Style.STROKE
        strokeWidth = 1.15f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }

    private fun seg(build: Path.() -> Unit): Path = Path().apply(build)

    fun getTitles(mode: PracticeMode): List<String> =
        if (mode == PracticeMode.LESSONS) lessonTitles else trainerTitles

    fun buildPaths(mode: PracticeMode, index: Int): TemplatePaths {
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

        if (mode == PracticeMode.TRAINERS) {
            buildTrainer(index, ::addStep)
            return TemplatePaths(out, fill, det, steps)
        }

        when (index) {
            0 -> { // Урок 1: Орхидея (14 последовательных шагов)
                addStep(0, "Шаг 1: Верхний ободок горшка", seg { moveTo(114f, 240f); quadTo(160f, 236f, 206f, 240f); lineTo(203f, 250f); quadTo(160f, 246f, 117f, 250f); close() })
                addStep(0, "Шаг 2: Стенки и донце горшка", seg { moveTo(120f, 250f); cubicTo(121f, 268f, 125f, 282f, 129f, 294f); quadTo(160f, 298f, 191f, 294f); cubicTo(195f, 282f, 199f, 268f, 200f, 250f) })
                addStep(0, "Шаг 3: Поддон горшка", seg { moveTo(124f, 297f); quadTo(160f, 302f, 196f, 297f); lineTo(193f, 303f); quadTo(160f, 307f, 127f, 303f); close() })
                addStep(0, "Шаг 4: Изогнутый цветонос", seg { moveTo(156f, 238f); cubicTo(140f, 196f, 178f, 158f, 158f, 118f); moveTo(160f, 238f); cubicTo(144f, 196f, 182f, 158f, 162f, 118f) })
                addStep(0, "Шаг 5: Боковой нераскрывшийся бутон", seg { moveTo(165f, 166f); quadTo(188f, 156f, 204f, 146f); moveTo(204f, 146f); cubicTo(212f, 134f, 226f, 136f, 228f, 148f); cubicTo(226f, 160f, 210f, 160f, 204f, 146f) })
                addStep(0, "Шаг 6: Левый лист с отворотом", seg { moveTo(155f, 238f); cubicTo(104f, 248f, 66f, 214f, 88f, 184f); cubicTo(116f, 194f, 144f, 218f, 155f, 238f); moveTo(88f, 184f); cubicTo(76f, 202f, 88f, 224f, 112f, 230f) })
                addStep(0, "Шаг 7: Правый лист с отворотом", seg { moveTo(163f, 238f); cubicTo(214f, 246f, 250f, 212f, 230f, 184f); cubicTo(202f, 194f, 176f, 218f, 163f, 238f); moveTo(230f, 184f); cubicTo(242f, 202f, 230f, 224f, 206f, 230f) })
                addStep(0, "Шаг 8: Верхний лепесток", seg { moveTo(158f, 92f); cubicTo(126f, 48f, 138f, 18f, 158f, 14f); cubicTo(178f, 18f, 190f, 48f, 158f, 92f) })
                addStep(0, "Шаг 9: Боковые широкие лепестки", seg { moveTo(144f, 104f); cubicTo(86f, 58f, 56f, 94f, 82f, 132f); cubicTo(108f, 146f, 134f, 124f, 144f, 104f); moveTo(172f, 104f); cubicTo(230f, 58f, 260f, 94f, 234f, 132f); cubicTo(208f, 146f, 182f, 124f, 172f, 104f) })
                addStep(0, "Шаг 10: Нижние лепестки и губа", seg { moveTo(148f, 120f); cubicTo(102f, 142f, 96f, 188f, 132f, 184f); moveTo(168f, 120f); cubicTo(214f, 142f, 220f, 188f, 184f, 184f); moveTo(158f, 100f); cubicTo(132f, 114f, 134f, 156f, 158f, 164f); cubicTo(182f, 156f, 184f, 114f, 158f, 100f) })

                addStep(1, "Шаг 11: Заливка лепестков", seg { addCircle(158f, 102f, 64f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Шаг 12: Заливка листьев и горшка", seg { addRect(88f, 190f, 232f, 296f, Path.Direction.CW) }, isFill = true)

                addStep(2, "Шаг 13: Прожилки лепестков", seg { moveTo(158f, 24f); lineTo(158f, 86f); moveTo(88f, 104f); quadTo(114f, 102f, 138f, 106f); moveTo(228f, 104f); quadTo(202f, 102f, 178f, 106f) })
                addStep(2, "Шаг 14: Объёмная тень листьев и горшка", seg { moveTo(94f, 198f); quadTo(122f, 216f, 150f, 236f); moveTo(226f, 198f); quadTo(198f, 216f, 170f, 236f); moveTo(182f, 256f); lineTo(176f, 290f); moveTo(188f, 256f); lineTo(182f, 290f) })
            }
            1 -> { // Урок 2: Ромашка (12 последовательных шагов)
                addStep(0, "Шаг 1: Ободок горшка", seg { moveTo(116f, 244f); quadTo(160f, 240f, 204f, 244f); lineTo(201f, 254f); quadTo(160f, 250f, 119f, 254f); close() })
                addStep(0, "Шаг 2: Корпус горшка", seg { moveTo(121f, 254f); cubicTo(123f, 272f, 126f, 285f, 130f, 296f); quadTo(160f, 300f, 190f, 296f); cubicTo(194f, 285f, 197f, 272f, 199f, 254f) })
                addStep(0, "Шаг 3: Стебель и бутончик", seg { moveTo(154f, 134f); cubicTo(146f, 176f, 166f, 212f, 156f, 244f); moveTo(158f, 134f); cubicTo(150f, 176f, 170f, 212f, 160f, 244f); moveTo(160f, 186f); quadTo(192f, 168f, 216f, 154f); addCircle(222f, 148f, 9f, Path.Direction.CW) })
                addStep(0, "Шаг 4: Выпуклая сердцевина", seg { addOval(132f, 88f, 182f, 134f, Path.Direction.CW); addOval(138f, 93f, 176f, 128f, Path.Direction.CW) })
                addStep(0, "Шаг 5: Передний веер лепестков", seg {
                    for (i in 0 until 13) {
                        val m = Matrix(); m.postRotate(i * (360f / 13f), 157f, 111f)
                        val p = seg { moveTo(150f, 86f); cubicTo(143f, 44f, 149f, 22f, 157f, 22f); cubicTo(165f, 22f, 171f, 44f, 164f, 86f) }
                        p.transform(m); addPath(p)
                    }
                })
                addStep(0, "Шаг 6: Задний ряд лепестков", seg {
                    for (i in 0 until 13) {
                        val m = Matrix(); m.postRotate(i * (360f / 13f) + 14f, 157f, 111f)
                        val p = seg { moveTo(152f, 86f); cubicTo(147f, 50f, 151f, 30f, 157f, 30f); cubicTo(163f, 30f, 167f, 50f, 162f, 86f) }
                        p.transform(m); addPath(p)
                    }
                })
                addStep(0, "Шаг 7: Левый и правый лист", seg {
                    moveTo(155f, 198f); cubicTo(116f, 174f, 82f, 186f, 76f, 210f); cubicTo(106f, 224f, 134f, 214f, 155f, 198f)
                    moveTo(161f, 218f); cubicTo(202f, 194f, 236f, 206f, 242f, 230f); cubicTo(212f, 244f, 184f, 234f, 161f, 218f)
                })

                addStep(1, "Шаг 8: Заливка цветка", seg { addCircle(158f, 112f, 72f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Шаг 9: Заливка листьев", seg { addOval(80f, 184f, 238f, 240f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Шаг 10: Заливка горшка", seg { addRect(120f, 250f, 200f, 296f, Path.Direction.CW) }, isFill = true)

                addStep(2, "Шаг 11: Прожилки лепестков", seg {
                    for (i in 0 until 13) {
                        val m = Matrix(); m.postRotate(i * (360f / 13f), 157f, 111f)
                        val v = seg { moveTo(157f, 36f); lineTo(157f, 80f) }; v.transform(m); addPath(v)
                    }
                })
                addStep(2, "Шаг 12: Объём сердцевины и тени", seg { addArc(RectF(140f, 96f, 174f, 126f), 15f, 165f); moveTo(88f, 206f); lineTo(150f, 200f); moveTo(230f, 226f); lineTo(165f, 220f); moveTo(182f, 258f); lineTo(176f, 292f) })
            }
            2 -> { // Урок 3: Роза (13 последовательных шагов)
                addStep(0, "Шаг 1: Ободок горшка", seg { moveTo(114f, 244f); quadTo(160f, 240f, 206f, 244f); lineTo(203f, 254f); quadTo(160f, 250f, 117f, 254f); close() })
                addStep(0, "Шаг 2: Корпус горшка", seg { moveTo(120f, 254f); cubicTo(122f, 272f, 125f, 285f, 129f, 296f); quadTo(160f, 300f, 191f, 296f); cubicTo(195f, 285f, 198f, 272f, 200f, 254f) })
                addStep(0, "Шаг 3: Внешняя чаша бутона", seg { moveTo(158f, 156f); cubicTo(86f, 152f, 80f, 70f, 128f, 42f); cubicTo(148f, 30f, 174f, 30f, 192f, 44f); cubicTo(236f, 76f, 228f, 152f, 158f, 156f) })
                addStep(0, "Шаг 4: Боковые отвороты лепестков", seg { moveTo(96f, 88f); cubicTo(78f, 80f, 78f, 110f, 104f, 122f); moveTo(220f, 88f); cubicTo(238f, 80f, 238f, 110f, 212f, 122f) })
                addStep(0, "Шаг 5: Средний ярус лепестков", seg { moveTo(106f, 88f); cubicTo(118f, 132f, 198f, 132f, 210f, 88f); moveTo(120f, 74f); cubicTo(130f, 110f, 186f, 110f, 196f, 74f) })
                addStep(0, "Шаг 6: Внутренняя спираль розы", seg { moveTo(134f, 64f); cubicTo(143f, 44f, 178f, 44f, 182f, 66f); cubicTo(184f, 86f, 140f, 90f, 142f, 70f); cubicTo(144f, 60f, 166f, 58f, 166f, 70f) })
                addStep(0, "Шаг 7: Чашелистики, стебель и малый бутон", seg { moveTo(143f, 155f); lineTo(114f, 176f); lineTo(150f, 162f); moveTo(173f, 155f); lineTo(202f, 176f); lineTo(166f, 162f); moveTo(156f, 156f); lineTo(156f, 244f); moveTo(160f, 156f); lineTo(160f, 244f); moveTo(160f, 188f); quadTo(192f, 170f, 218f, 152f); moveTo(218f, 152f); cubicTo(212f, 134f, 228f, 124f, 238f, 134f); cubicTo(244f, 146f, 230f, 158f, 218f, 152f) })
                addStep(0, "Шаг 8: Листья розы", seg { moveTo(156f, 194f); cubicTo(116f, 170f, 76f, 182f, 70f, 212f); cubicTo(104f, 228f, 136f, 216f, 156f, 194f); moveTo(160f, 210f); cubicTo(200f, 186f, 240f, 198f, 246f, 228f); cubicTo(212f, 244f, 180f, 232f, 160f, 210f) })

                addStep(1, "Шаг 9: Заливка бутонов", seg { addOval(94f, 38f, 222f, 152f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Шаг 10: Заливка листьев", seg { addOval(76f, 180f, 242f, 238f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Шаг 11: Заливка горшка", seg { addRect(120f, 250f, 200f, 296f, Path.Direction.CW) }, isFill = true)

                addStep(2, "Шаг 12: Светотень лепестков и шипы", seg { moveTo(120f, 128f); cubicTo(142f, 146f, 174f, 146f, 196f, 128f); moveTo(130f, 136f); cubicTo(146f, 150f, 170f, 150f, 186f, 136f); moveTo(156f, 178f); lineTo(145f, 173f); lineTo(156f, 185f); moveTo(160f, 228f); lineTo(171f, 223f); lineTo(160f, 235f) })
                addStep(2, "Шаг 13: Прожилки листьев и тень горшка", seg { moveTo(84f, 208f); lineTo(150f, 198f); moveTo(232f, 224f); lineTo(166f, 213f); moveTo(182f, 258f); lineTo(176f, 292f); moveTo(188f, 258f); lineTo(182f, 292f) })
            }
            3 -> { // Урок 4: Гортензия (12 последовательных шагов)
                addStep(0, "Шаг 1: Ободок горшка", seg { moveTo(114f, 246f); quadTo(160f, 242f, 206f, 246f); lineTo(203f, 256f); quadTo(160f, 252f, 117f, 256f); close() })
                addStep(0, "Шаг 2: Корпус горшка", seg { moveTo(120f, 256f); cubicTo(122f, 274f, 125f, 286f, 129f, 296f); quadTo(160f, 300f, 191f, 296f); cubicTo(195f, 286f, 198f, 274f, 200f, 256f) })
                addStep(0, "Шаг 3: Верхний ряд соцветий", seg { drawHydrangeaRow(this, listOf(floatArrayOf(160f, 52f), floatArrayOf(114f, 72f), floatArrayOf(206f, 72f))) })
                addStep(0, "Шаг 4: Средний ряд соцветий", seg { drawHydrangeaRow(this, listOf(floatArrayOf(90f, 116f), floatArrayOf(140f, 104f), floatArrayOf(182f, 106f), floatArrayOf(230f, 116f))) })
                addStep(0, "Шаг 5: Нижний ряд соцветий", seg { drawHydrangeaRow(this, listOf(floatArrayOf(112f, 156f), floatArrayOf(160f, 150f), floatArrayOf(208f, 156f), floatArrayOf(136f, 182f), floatArrayOf(184f, 182f))) })
                addStep(0, "Шаг 6: Стебель и крупные листья", seg { moveTo(158f, 198f); lineTo(158f, 246f); moveTo(162f, 198f); lineTo(162f, 246f); moveTo(158f, 220f); cubicTo(114f, 192f, 74f, 204f, 70f, 236f); cubicTo(104f, 254f, 138f, 240f, 158f, 220f); moveTo(162f, 220f); cubicTo(206f, 192f, 246f, 204f, 250f, 236f); cubicTo(216f, 254f, 182f, 240f, 162f, 220f) })

                addStep(1, "Шаг 7: Заливка шапки соцветия", seg { addCircle(160f, 118f, 82f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Шаг 8: Заливка листьев", seg { addOval(74f, 198f, 246f, 248f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Шаг 9: Заливка горшка", seg { addRect(120f, 252f, 200f, 296f, Path.Direction.CW) }, isFill = true)

                addStep(2, "Шаг 10: Тычинки и тень шапки", seg {
                    for (pt in listOf(floatArrayOf(160f, 52f), floatArrayOf(114f, 72f), floatArrayOf(206f, 72f), floatArrayOf(140f, 104f), floatArrayOf(182f, 106f), floatArrayOf(160f, 150f))) addCircle(pt[0], pt[1], 2.5f, Path.Direction.CW)
                    addArc(RectF(86f, 44f, 234f, 192f), 20f, 140f)
                })
                addStep(2, "Шаг 11: Прожилки листьев", seg { moveTo(84f, 232f); lineTo(152f, 222f); moveTo(108f, 228f); lineTo(122f, 210f); moveTo(236f, 232f); lineTo(168f, 222f); moveTo(212f, 228f); lineTo(198f, 210f) })
                addStep(2, "Шаг 12: Светотень горшка", seg { moveTo(182f, 260f); lineTo(176f, 292f); moveTo(188f, 260f); lineTo(182f, 292f) })
            }
            else -> { // Урок 5: Тюльпан (12 последовательных шагов)
                addStep(0, "Шаг 1: Ободок горшка", seg { moveTo(114f, 246f); quadTo(160f, 242f, 206f, 246f); lineTo(203f, 256f); quadTo(160f, 252f, 117f, 256f); close() })
                addStep(0, "Шаг 2: Корпус горшка", seg { moveTo(120f, 256f); cubicTo(122f, 274f, 125f, 286f, 129f, 296f); quadTo(160f, 300f, 191f, 296f); cubicTo(195f, 286f, 198f, 274f, 200f, 256f) })
                addStep(0, "Шаг 3: Внешние лепестки главного бутона", seg { moveTo(148f, 146f); cubicTo(92f, 142f, 90f, 64f, 118f, 30f); cubicTo(134f, 54f, 142f, 74f, 144f, 102f); moveTo(148f, 146f); cubicTo(204f, 142f, 206f, 64f, 178f, 30f); cubicTo(162f, 54f, 154f, 74f, 152f, 102f) })
                addStep(0, "Шаг 4: Центральный и задние лепестки", seg { moveTo(122f, 80f); cubicTo(132f, 38f, 142f, 22f, 148f, 22f); cubicTo(154f, 22f, 164f, 38f, 174f, 80f); moveTo(110f, 52f); cubicTo(102f, 42f, 106f, 30f, 116f, 34f); moveTo(186f, 52f); cubicTo(194f, 42f, 190f, 30f, 180f, 34f) })
                addStep(0, "Шаг 5: Второй меньший бутон", seg { moveTo(212f, 158f); cubicTo(184f, 154f, 184f, 108f, 200f, 88f); cubicTo(208f, 102f, 212f, 114f, 212f, 130f); moveTo(212f, 158f); cubicTo(240f, 154f, 240f, 108f, 224f, 88f); cubicTo(216f, 102f, 212f, 114f, 212f, 130f); moveTo(202f, 116f); cubicTo(208f, 92f, 216f, 92f, 222f, 116f) })
                addStep(0, "Шаг 6: Стебли и обвивающие листья", seg { moveTo(146f, 146f); cubicTo(144f, 184f, 152f, 216f, 150f, 246f); moveTo(151f, 146f); cubicTo(149f, 184f, 157f, 216f, 155f, 246f); moveTo(210f, 158f); cubicTo(202f, 194f, 184f, 222f, 172f, 246f); moveTo(148f, 244f); cubicTo(88f, 220f, 70f, 162f, 98f, 126f); cubicTo(124f, 162f, 138f, 206f, 148f, 244f); moveTo(166f, 244f); cubicTo(226f, 224f, 248f, 174f, 226f, 142f); cubicTo(202f, 176f, 182f, 212f, 166f, 244f) })

                addStep(1, "Шаг 7: Заливка бутонов", seg { addOval(98f, 30f, 238f, 156f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Шаг 8: Заливка листьев", seg { addOval(80f, 136f, 242f, 246f, Path.Direction.CW) }, isFill = true)
                addStep(1, "Шаг 9: Заливка горшка", seg { addRect(120f, 252f, 200f, 296f, Path.Direction.CW) }, isFill = true)

                addStep(2, "Шаг 10: Рёбра и объём бутонов", seg { moveTo(148f, 34f); lineTo(148f, 138f); moveTo(120f, 52f); quadTo(122f, 98f, 138f, 140f); moveTo(176f, 52f); quadTo(174f, 98f, 158f, 140f); moveTo(212f, 96f); lineTo(212f, 152f) })
                addStep(2, "Шаг 11: Прожилки листьев", seg { moveTo(102f, 146f); lineTo(144f, 238f); moveTo(222f, 160f); lineTo(174f, 238f) })
                addStep(2, "Шаг 12: Светотень горшка", seg { moveTo(182f, 260f); lineTo(176f, 292f); moveTo(188f, 260f); lineTo(182f, 292f) })
            }
        }
        return TemplatePaths(out, fill, det, steps)
    }

    private fun drawHydrangeaRow(path: Path, centers: List<FloatArray>) {
        for ((idx, pt) in centers.withIndex()) {
            for (k in 0 until 4) {
                val m = Matrix(); m.postRotate(k * 90f + idx * 17f, pt[0], pt[1])
                val p4 = seg { moveTo(pt[0], pt[1] - 4f); cubicTo(pt[0] - 13f, pt[1] - 17f, pt[0] - 9f, pt[1] - 28f, pt[0], pt[1] - 28f); cubicTo(pt[0] + 9f, pt[1] - 28f, pt[0] + 13f, pt[1] - 17f, pt[0], pt[1] - 4f) }
                p4.transform(m); path.addPath(p4)
            }
        }
    }

    private fun buildTrainer(index: Int, addStep: (Int, String, Path, Boolean) -> Unit) {
        when (index) {
            0 -> { // Прямые линии
                addStep(0, "Упражнение 1: Горизонтальные параллели", seg { moveTo(45f, 70f); lineTo(275f, 70f); moveTo(45f, 110f); lineTo(275f, 110f) }, false)
                addStep(1, "Упражнение 2: Вертикальные опоры", seg { moveTo(95f, 140f); lineTo(95f, 275f); moveTo(160f, 140f); lineTo(160f, 275f); moveTo(225f, 140f); lineTo(225f, 275f) }, false)
                addStep(2, "Упражнение 3: Диагонали", seg { moveTo(55f, 145f); lineTo(265f, 270f); moveTo(265f, 145f); lineTo(55f, 270f) }, false)
            }
            1 -> { // Плавные дуги и волны
                addStep(0, "Упражнение 1: Мягкие арки", seg { moveTo(45f, 105f); cubicTo(105f, 35f, 215f, 35f, 275f, 105f) }, false)
                addStep(1, "Упражнение 2: S-образная волна", seg { moveTo(45f, 175f); cubicTo(115f, 115f, 205f, 235f, 275f, 175f) }, false)
                addStep(2, "Упражнение 3: Ритмичные волны", seg { moveTo(45f, 245f); quadTo(100f, 205f, 160f, 245f); quadTo(220f, 285f, 275f, 245f) }, false)
            }
            2 -> { // Овалы и эллипсы
                addStep(0, "Упражнение 1: Большой круг", seg { addCircle(160f, 155f, 105f, Path.Direction.CW) }, false)
                addStep(1, "Упражнение 2: Горизонтальный эллипс", seg { addOval(55f, 115f, 265f, 195f, Path.Direction.CW) }, false)
                addStep(2, "Упражнение 3: Вертикальный эллипс", seg { addOval(115f, 50f, 205f, 260f, Path.Direction.CW) }, false)
            }
            3 -> { // Параллельная штриховка
                addStep(0, "Упражнение 1: Рамка тона", seg { addRect(65f, 65f, 255f, 255f, Path.Direction.CW) }, false)
                addStep(1, "Упражнение 2: Плотное заполнение штрихом", seg { addRect(70f, 70f, 250f, 250f, Path.Direction.CW) }, true)
                addStep(2, "Упражнение 3: Направляющие штрихи", seg { for (y in 85..235 step 25) { moveTo(80f, y.toFloat()); lineTo(240f, (y - 12).toFloat()) } }, false)
            }
            4 -> { // Перекрёстная штриховка
                addStep(0, "Упражнение 1: Сфера объёма", seg { addCircle(160f, 160f, 95f, Path.Direction.CW) }, false)
                addStep(1, "Упражнение 2: Набор светотени", seg { addCircle(160f, 160f, 90f, Path.Direction.CW) }, true)
                addStep(2, "Упражнение 3: Перекрёстные дуги тени", seg { addArc(RectF(80f, 80f, 240f, 240f), 15f, 150f); addArc(RectF(95f, 95f, 225f, 225f), 25f, 130f) }, false)
            }
            else -> { // Контроль нажима
                addStep(0, "Упражнение 1: Лёгкая осевая линия", seg { moveTo(50f, 90f); lineTo(270f, 90f) }, false)
                addStep(1, "Упражнение 2: Плотная заливка полосы", seg { addRect(55f, 135f, 265f, 185f, Path.Direction.CW) }, true)
                addStep(2, "Упражнение 3: Плавная каллиграфическая дуга", seg { moveTo(50f, 255f); cubicTo(120f, 200f, 200f, 290f, 270f, 230f) }, false)
            }
        }
    }

    fun draw(c: Canvas, mode: PracticeMode, index: Int, stage: Int) {
        val paths = buildPaths(mode, index)
        c.drawPath(paths.outline, guidePaint)
        if (stage >= 2) {
            c.drawPath(paths.details, detailPaint)
        }
    }
}

class TemplatePreviewView(context: Context) : View(context) {
    var practiceMode: PracticeMode = PracticeMode.LESSONS
        set(value) { field = value; invalidate() }
    var templateIndex: Int = 0
        set(value) { field = value; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.WHITE)
        val side = min(width, height) * 0.84f
        val save = canvas.save()
        canvas.translate((width - side) / 2f, (height - side) / 2f)
        canvas.scale(side / 320f, side / 320f)
        TemplateArtRenderer.draw(canvas, practiceMode, templateIndex, stage = 2)
        canvas.restoreToCount(save)
    }
}
