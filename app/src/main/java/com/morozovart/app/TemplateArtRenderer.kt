package com.morozovart.app

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class PracticeMode(val title: String) {
    LESSONS("Уроки и курсы"),
    TRAINERS("Тренажёры навыков")
}

data class GuidedStep(
    val id: Int,
    val stage: Int, // 0 = контур, 1 = заливка, 2 = объём и детали
    val title: String,
    val path: Path,
    val isFillZone: Boolean = false,
    val color: Int = 0, // цвет, который даёт игра; 0 = любой
    val shading: List<Shade> = emptyList()
)

class Shade(val path: Path, val from: PointF, val to: PointF)

data class TemplatePaths(
    val outline: Path,
    val fillArea: Path,
    val details: Path,
    val steps: List<GuidedStep>
)

private const val ROSE = 0xFFFF3D71.toInt()
private const val PINK = 0xFFFF6FB5.toInt()
private const val PLUM = 0xFFB5179E.toInt()
private const val BLUE = 0xFF4D7CFF.toInt()
private const val LILAC = 0xFFA66CFF.toInt()
private const val CREAM = 0xFFFFE8A3.toInt()
private const val YELLOW = 0xFFFFC42E.toInt()
private const val ORANGE = 0xFFFF7A30.toInt()
private const val LEAF = 0xFF22C07A.toInt()
private const val STEM = 0xFF2F9E5B.toInt()
private const val CLAY = 0xFFFF8A5B.toInt()

/** Делает ровно 20 шагов: 7 контуров, 7 заливок, 6 деталей. */
private object Balancer {
    fun balance(steps: List<GuidedStep>): List<GuidedStep> {
        val result = mutableListOf<GuidedStep>()
        listOf(7, 7, 6).forEachIndexed { stage, wanted ->
            val list = steps.filter { it.stage == stage }.toMutableList()
            while (list.size > wanted) {
                // объединяем два самых маленьких участка одного цвета
                val pair = list.groupBy { it.color }.values.filter { it.size > 1 }
                    .map { group -> group.sortedBy { size(it) }.take(2) }
                    .minByOrNull { size(it[0]) + size(it[1]) } ?: break
                list[list.indexOf(pair[0])] = merge(pair[0], pair[1])
                list.remove(pair[1])
            }
            while (list.size in 1 until wanted) {
                // делим самый большой участок пополам
                val big = list.maxByOrNull { size(it) } ?: break
                val halves = split(big)
                if (halves.size < 2) break
                val at = list.indexOf(big)
                list[at] = halves[0]
                list.add(at + 1, halves[1])
            }
            result.addAll(list)
        }
        return result.mapIndexed { i, s -> s.copy(id = i) }
    }

    private fun size(step: GuidedStep): Float {
        if (step.isFillZone) {
            val region = Region().apply { setPath(step.path, Region(0, 0, 320, 320)) }
            val rects = RegionIterator(region)
            val r = Rect()
            var area = 0f
            while (rects.next(r)) area += r.width() * r.height()
            return area
        }
        val measure = PathMeasure(step.path, false)
        var length = 0f
        do { length += measure.length } while (measure.nextContour())
        return length
    }

    private fun merge(a: GuidedStep, b: GuidedStep): GuidedStep {
        val path = Path(a.path)
        if (a.isFillZone) path.op(b.path, Path.Op.UNION) else path.addPath(b.path)
        return a.copy(path = path)
    }

    private fun split(step: GuidedStep): List<GuidedStep> {
        val paths = if (step.isFillZone) {
            val b = RectF()
            step.path.computeBounds(b, true)
            val wide = b.width() > b.height()
            val first = RectF(b.left, b.top, if (wide) b.centerX() else b.right, if (wide) b.bottom else b.centerY())
            val second = RectF(if (wide) b.centerX() else b.left, if (wide) b.top else b.centerY(), b.right, b.bottom)
            listOf(first, second).map { rect ->
                val half = Path().apply { addRect(rect, Path.Direction.CW) }
                half.op(step.path, Path.Op.INTERSECT)
                half
            }
        } else {
            val middle = size(step) / 2f
            val halves = listOf(Path(), Path())
            val measure = PathMeasure(step.path, false)
            var passed = 0f
            do {
                val length = measure.length
                val cut = (middle - passed).coerceIn(0f, length)
                if (cut > 0f) measure.getSegment(0f, cut, halves[0], true)
                if (cut < length) measure.getSegment(cut, length, halves[1], true)
                passed += length
            } while (measure.nextContour())
            halves
        }
        return paths.filter { !it.isEmpty }.map { step.copy(path = it) }
    }
}

/** Деталь рисунка. shade: точка тени, light: точка света. */
private class Part(
    val path: Path, val color: Int,
    val shade: PointF? = null, val light: PointF? = null,
    val veins: Path? = null, val lineWidth: Float = 0f
)

private class Art {
    val parts = mutableListOf<Part>() // порядок = от дальних к ближним
    val steps = mutableListOf<GuidedStep>()

    private fun addStep(
        stage: Int, title: String, path: Path, fill: Boolean = false,
        color: Int = 0, shading: List<Shade> = emptyList()
    ) {
        if (path.isEmpty) return
        steps.add(GuidedStep(steps.size, stage, title, path, fill, color, shading))
    }

    private fun area(part: Part): Path {
        if (part.lineWidth == 0f) return Path(part.path)
        val brush = Paint().apply { style = Paint.Style.STROKE; strokeWidth = part.lineWidth }
        return Path().also { brush.getFillPath(part.path, it) }
    }

    /** Только видимая часть детали: всё, что лежит поверх, вырезается. */
    private val visibleCache = HashMap<Part, Path>()
    private fun visible(part: Part): Path = visibleCache.getOrPut(part) {
        val result = area(part)
        for (i in parts.indexOf(part) + 1 until parts.size) result.op(area(parts[i]), Path.Op.DIFFERENCE)
        result
    }

    private fun darker(c: Int) = Color.rgb(
        (Color.red(c) * 0.6f).toInt(), (Color.green(c) * 0.6f).toInt(), (Color.blue(c) * 0.6f).toInt()
    )

    fun contour(title: String, list: List<Part>) {
        list.groupBy { it.color }.forEach { (color, group) ->
            val lines = Path()
            group.forEach { lines.addPath(if (it.lineWidth > 0f) it.path else visible(it)) }
            addStep(0, title, lines, color = darker(color))
        }
    }

    fun fill(title: String, list: List<Part>) {
        list.groupBy { it.color }.forEach { (color, group) ->
            val union = Path()
            group.forEach { union.op(visible(it), Path.Op.UNION) }
            val shading = group.mapNotNull { p ->
                val from = p.shade
                val to = p.light
                if (from != null && to != null) Shade(visible(p), from, to) else null
            }
            addStep(1, title, union, true, color, shading)
        }
    }

    fun detail(title: String, list: List<Part>) {
        list.groupBy { it.color }.forEach { (color, group) ->
            val lines = Path()
            group.forEach { p -> p.veins?.let { lines.addPath(clip(it, visible(p))) } }
            addStep(2, title, lines, color = darker(color))
        }
    }

    /** Оставляет только те куски линий, которые видны на детали. */
    private fun clip(lines: Path, area: Path): Path {
        val region = Region().apply { setPath(area, Region(0, 0, 320, 320)) }
        val result = Path()
        val measure = PathMeasure(lines, false)
        val pos = FloatArray(2)
        do {
            var d = 0f
            var drawing = false
            while (d <= measure.length) {
                measure.getPosTan(d, pos, null)
                val inside = region.contains(pos[0].toInt(), pos[1].toInt())
                if (inside && drawing) result.lineTo(pos[0], pos[1])
                if (inside && !drawing) result.moveTo(pos[0], pos[1])
                drawing = inside
                d += 3f
            }
        } while (measure.nextContour())
        return result
    }

    fun exercise(stage: Int, title: String, path: Path, fill: Boolean = false) =
        addStep(stage, title, path, fill)

    fun add(part: Part): Part = part.also { parts.add(it) }

    /** Лепесток или лист: растёт из (x, y), 0° смотрит вверх. */
    fun blade(x: Float, y: Float, angle: Float, len: Float, wide: Float, color: Int, pointed: Boolean = false): Part {
        val shape = Path().apply {
            moveTo(0f, 0f)
            if (pointed) {
                cubicTo(-wide * 0.7f, -len * 0.2f, -wide * 0.6f, -len * 0.7f, 0f, -len)
                cubicTo(wide * 0.6f, -len * 0.7f, wide * 0.7f, -len * 0.2f, 0f, 0f)
            } else {
                cubicTo(-wide * 0.55f, -len * 0.15f, -wide * 0.8f, -len * 0.85f, -wide * 0.18f, -len)
                quadTo(0f, -len * 0.9f, wide * 0.18f, -len)
                cubicTo(wide * 0.8f, -len * 0.85f, wide * 0.55f, -len * 0.15f, 0f, 0f)
            }
            close()
        }
        val veins = Path().apply {
            moveTo(0f, -len * 0.08f)
            quadTo(wide * 0.08f, -len * 0.45f, 0f, -len * 0.78f)
            for (t in listOf(0.3f, 0.52f)) {
                moveTo(0f, -len * t)
                quadTo(-wide * 0.12f, -len * (t + 0.06f), -wide * 0.27f, -len * (t + 0.15f))
                moveTo(0f, -len * t)
                quadTo(wide * 0.12f, -len * (t + 0.06f), wide * 0.27f, -len * (t + 0.15f))
            }
        }
        val move = Matrix().apply { setRotate(angle); postTranslate(x, y) }
        shape.transform(move)
        veins.transform(move)
        val tip = floatArrayOf(0f, -len)
        move.mapPoints(tip)
        return add(Part(shape, color, PointF(x, y), PointF(tip[0], tip[1]), veins))
    }

    fun shape(color: Int, shade: PointF, light: PointF, veins: Path? = null, build: Path.() -> Unit): Part =
        add(Part(Path().apply(build), color, shade, light, veins))

    fun stem(width: Float = 6f, build: Path.() -> Unit): Part =
        add(Part(Path().apply(build), STEM, lineWidth = width))
}

private fun orchid() = Art().apply {
    val stems = listOf(
        stem { moveTo(158f, 252f); cubicTo(150f, 190f, 90f, 150f, 120f, 92f) },
        stem(4f) { moveTo(147f, 196f); cubicTo(160f, 150f, 188f, 138f, 214f, 136f) },
        stem(3f) { moveTo(120f, 92f); quadTo(150f, 42f, 196f, 50f) }
    )
    val leaves = listOf(
        blade(158f, 254f, -68f, 92f, 56f, LEAF, true),
        blade(164f, 254f, 66f, 96f, 58f, LEAF, true)
    )
    val pot = listOf(
        shape(CLAY, PointF(196f, 310f), PointF(128f, 252f)) {
            moveTo(122f, 260f); lineTo(198f, 260f); lineTo(188f, 308f); quadTo(160f, 314f, 132f, 308f); close()
        },
        shape(CLAY, PointF(206f, 262f), PointF(116f, 244f)) {
            addRoundRect(RectF(114f, 246f, 206f, 262f), 6f, 6f, Path.Direction.CW)
        }
    )
    val petals = mutableListOf<Part>()
    val lips = mutableListOf<Part>()
    for ((x, y, k) in listOf(Triple(120f, 94f, 1f), Triple(214f, 138f, 0.82f))) {
        for (a in listOf(0f, 130f, -130f)) petals += blade(x, y, a, 50f * k, 34f * k, PINK)
        petals += blade(x, y, -76f, 52f * k, 62f * k, PINK)
        petals += blade(x, y, 76f, 52f * k, 62f * k, PINK)
        lips += blade(x, y, 180f, 36f * k, 34f * k, PLUM)
        lips += shape(YELLOW, PointF(x, y + 8f * k), PointF(x, y - 6f * k)) {
            addOval(RectF(x - 8f * k, y - 7f * k, x + 8f * k, y + 8f * k), Path.Direction.CW)
        }
    }
    val bud = listOf(blade(196f, 50f, 100f, 28f, 24f, PINK))

    contour("Горшок", pot)
    contour("Цветонос", stems)
    contour("Листья", leaves)
    contour("Лепестки большого цветка", petals.take(5))
    contour("Лепестки второго цветка", petals.drop(5))
    contour("Губы и бутон", lips + bud)
    fill("Заливка большого цветка", petals.take(5) + lips.take(2))
    fill("Заливка второго цветка", petals.drop(5) + lips.drop(2) + bud)
    fill("Заливка листьев", leaves)
    fill("Заливка горшка", pot)
    detail("Прожилки лепестков", petals)
    detail("Прожилки листьев", leaves)
}

private fun daisy() = Art().apply {
    val stems = listOf(stem(7f) { moveTo(150f, 308f); cubicTo(168f, 250f, 150f, 190f, 160f, 116f) })
    val leaves = listOf(
        blade(156f, 262f, -55f, 90f, 46f, LEAF, true),
        blade(158f, 232f, 58f, 80f, 40f, LEAF, true)
    )
    val back = (0 until 12).map { blade(160f, 112f, it * 30f + 15f, 84f, 30f, CREAM) }
    val front = (0 until 12).map {
        val a = it * 30f
        blade(160f, 112f, a, if (a in 90f..270f) 82f else 70f, 32f, CREAM)
    }
    val center = listOf(shape(YELLOW, PointF(178f, 130f), PointF(146f, 96f),
        Path().apply {
            for (i in 1..40) {
                val r = 4.2f * kotlin.math.sqrt(i.toFloat())
                val a = i * 2.4f
                addCircle(160f + cos(a) * r, 112f + sin(a) * r * 0.8f, 1.4f, Path.Direction.CW)
            }
        }) { addOval(RectF(130f, 88f, 190f, 136f), Path.Direction.CW) })

    contour("Стебель", stems)
    contour("Листья", leaves)
    contour("Сердцевина", center)
    contour("Передние лепестки: верх", listOf(front[10], front[11], front[0], front[1], front[2]))
    contour("Передние лепестки: низ", front.subList(3, 10))
    contour("Задние лепестки", back)
    fill("Заливка сердцевины", center)
    fill("Заливка лепестков: верх", listOf(front[10], front[11], front[0], front[1], front[2]))
    fill("Заливка листьев", leaves)
    detail("Семена в сердцевине", center)
    detail("Складки лепестков", front)
    detail("Прожилки листьев", leaves)
}

private fun rose() = Art().apply {
    val stems = listOf(stem(8f) { moveTo(150f, 310f); cubicTo(170f, 260f, 156f, 210f, 161f, 164f) })
    val leaves = listOf(
        blade(158f, 250f, -65f, 92f, 56f, LEAF, true),
        blade(161f, 224f, 68f, 86f, 52f, LEAF, true)
    )
    val sepals = listOf(-125f, 125f, 180f).map { blade(161f, 164f, it, 44f, 18f, LEAF, true) }
    val outer = listOf(-78f, 78f, -40f, 40f, 0f).map { blade(160f, 162f, it, 108f, 92f, ROSE) }
    val middle = listOf(-32f, 32f, 0f).map { blade(160f, 148f, it, 80f, 70f, ROSE) }
    val heart = listOf(shape(ROSE, PointF(160f, 130f), PointF(146f, 70f), Path().apply {
        // спираль в центре бутона
        moveTo(134f, 92f); cubicTo(142f, 68f, 188f, 70f, 188f, 98f)
        cubicTo(186f, 118f, 148f, 122f, 142f, 100f)
        cubicTo(142f, 82f, 174f, 80f, 176f, 97f)
        cubicTo(174f, 110f, 154f, 110f, 154f, 97f)
        cubicTo(156f, 89f, 166f, 89f, 167f, 96f)
    }) {
        moveTo(128f, 96f); cubicTo(126f, 58f, 196f, 58f, 194f, 98f)
        cubicTo(190f, 136f, 132f, 136f, 128f, 96f); close()
    })
    val cup = listOf(
        shape(ROSE, PointF(160f, 168f), PointF(108f, 98f)) {
            moveTo(106f, 100f); cubicTo(92f, 140f, 122f, 172f, 168f, 166f)
            cubicTo(140f, 150f, 128f, 130f, 132f, 108f); quadTo(120f, 94f, 106f, 100f); close()
        },
        shape(ROSE, PointF(160f, 168f), PointF(214f, 98f)) {
            moveTo(216f, 100f); cubicTo(230f, 140f, 196f, 174f, 150f, 166f)
            cubicTo(178f, 150f, 192f, 130f, 188f, 108f); quadTo(202f, 92f, 216f, 100f); close()
        },
        shape(ROSE, PointF(162f, 172f), PointF(146f, 122f), Path().apply {
            moveTo(122f, 130f); quadTo(160f, 154f, 200f, 128f) // отогнутый край
        }) {
            moveTo(118f, 124f); quadTo(160f, 146f, 204f, 122f)
            cubicTo(206f, 184f, 118f, 188f, 118f, 124f); close()
        }
    )

    contour("Стебель и чашелистики", stems + sepals)
    contour("Листья", leaves)
    contour("Спираль в центре", heart)
    contour("Передний лепесток", listOf(cup[2]))
    contour("Боковые лепестки чаши", cup.take(2))
    contour("Средний ряд", middle)
    contour("Внешние лепестки", outer)
    fill("Заливка внешних лепестков", outer)
    fill("Заливка бутона", middle + heart + cup)
    fill("Заливка листьев", leaves + sepals)
    detail("Глубина спирали и край", heart + cup.drop(2))
    detail("Складки лепестков", outer.takeLast(1) + middle.takeLast(1))
    detail("Прожилки листьев", leaves)
}

private fun hydrangea() = Art().apply {
    val rows = listOf(
        listOf(140f to 60f, 180f to 60f),
        listOf(110f to 82f, 148f to 86f, 184f to 84f, 214f to 82f),
        listOf(94f to 114f, 128f to 114f, 164f to 112f, 198f to 114f, 228f to 114f),
        listOf(108f to 144f, 144f to 142f, 182f to 144f, 214f to 142f),
        listOf(138f to 168f, 178f to 168f)
    )
    val main = stem(8f) { moveTo(160f, 310f); quadTo(154f, 250f, 160f, 190f) }
    // веточка к каждому цветочку, поэтому ничего не висит в воздухе
    val branches = rows.flatten().map { (x, y) ->
        stem(2.5f) { moveTo(160f, 196f); quadTo((160f + x) / 2f, y + 24f, x, y) }
    }
    val leaves = listOf(
        blade(158f, 222f, -84f, 112f, 76f, LEAF, true),
        blade(160f, 236f, 86f, 108f, 74f, LEAF, true)
    )
    val colors = listOf(BLUE, LILAC, BLUE, BLUE, LILAC)
    val flowers = rows.mapIndexed { r, row ->
        row.flatMapIndexed { i, (x, y) ->
            val turn = (r * 31 + i * 47) % 90f
            val petals = (0 until 4).map { blade(x, y, turn + it * 90f, 24f, 28f, colors[(r + i) % 5]) }
            petals + shape(CREAM, PointF(x + 4f, y + 4f), PointF(x - 3f, y - 3f)) {
                addCircle(x, y, 4f, Path.Direction.CW)
            }
        }
    }

    contour("Главный стебель и листья", listOf(main) + leaves)
    contour("Веточки", branches)
    val names = listOf("Верхушка", "Второй ряд", "Середина", "Четвёртый ряд", "Нижние цветочки")
    flowers.forEachIndexed { i, list -> contour(names[i], list) }
    fill("Заливка верха", flowers[0] + flowers[1])
    fill("Заливка середины", flowers[2])
    fill("Заливка низа", flowers[3] + flowers[4])
    fill("Заливка листьев", leaves)
    detail("Прожилки листьев", leaves)
}

private fun tulip() = Art().apply {
    val stems = listOf(stem(9f) { moveTo(162f, 310f); cubicTo(156f, 260f, 164f, 210f, 160f, 168f) })
    val leaves = listOf(
        blade(158f, 306f, -24f, 180f, 52f, LEAF, true),
        blade(166f, 308f, 32f, 148f, 48f, LEAF, true)
    )
    val back = listOf(-22f, 22f).map { blade(160f, 172f, it, 132f, 62f, ORANGE, true) }
    val sides = listOf(-30f, 30f).map { blade(160f, 174f, it, 116f, 84f, ORANGE) }
    val front = listOf(blade(160f, 176f, 0f, 112f, 90f, ORANGE))

    contour("Стебель", stems)
    contour("Листья", leaves)
    contour("Передний лепесток", front)
    contour("Боковые лепестки", sides)
    contour("Задние лепестки", back)
    fill("Заливка задних лепестков", back)
    fill("Заливка боковых лепестков", sides)
    fill("Заливка переднего лепестка", front)
    fill("Заливка листьев", leaves)
    detail("Прожилки лепестков", front + sides)
    detail("Прожилки листьев", leaves)
}

private fun trainer(index: Int) = Art().apply {
    fun line(build: Path.() -> Unit) = Path().apply(build)
    fun lines(build: Path.(Float) -> Unit) = Path().apply { for (i in 0..4) build(60f + i * 50f) }
    val exercises: List<Path> = when (index) {
        0 -> listOf(
            lines { moveTo(40f, it); lineTo(280f, it) },
            lines { moveTo(it, 40f); lineTo(it, 280f) },
            lines { moveTo(it - 30f, 280f); lineTo(it + 30f, 40f) }
        )
        1 -> listOf(
            lines { moveTo(40f, it); quadTo(160f, it - 45f, 280f, it) },
            lines { moveTo(40f, it); cubicTo(120f, it - 50f, 200f, it + 50f, 280f, it) },
            line {
                moveTo(40f, 220f); cubicTo(70f, 40f, 150f, 40f, 160f, 160f)
                cubicTo(170f, 280f, 250f, 280f, 280f, 100f)
            }
        )
        2 -> listOf(
            line { addCircle(160f, 160f, 100f, Path.Direction.CW) },
            line { addOval(RectF(40f, 100f, 280f, 220f), Path.Direction.CW) },
            line { addOval(RectF(100f, 40f, 220f, 280f), Path.Direction.CW) }
        )
        3 -> listOf(
            line { for (x in 50..270 step 22) { moveTo(x.toFloat(), 80f); lineTo(x.toFloat(), 240f) } },
            line { for (x in 40..220 step 22) { moveTo(x.toFloat(), 240f); lineTo(x + 60f, 80f) } },
            line { for (y in 60..260 step 20) { moveTo(70f, y.toFloat()); lineTo(250f, y.toFloat()) } }
        )
        4 -> listOf(
            line { for (x in 40..220 step 30) { moveTo(x.toFloat(), 230f); lineTo(x + 60f, 90f) } },
            line { for (x in 40..220 step 30) { moveTo(x.toFloat(), 90f); lineTo(x + 60f, 230f) } },
            line {
                for (i in 0..5) {
                    val d = i * 30f
                    moveTo(60f + d, 80f); quadTo(40f + d, 160f, 100f + d, 240f)
                }
            }
        )
        else -> listOf(
            line { moveTo(40f, 90f); cubicTo(110f, 30f, 200f, 150f, 280f, 90f) },
            line { addRect(50f, 130f, 270f, 190f, Path.Direction.CW) },
            line { addCircle(160f, 240f, 55f, Path.Direction.CW) }
        )
    }
    exercises.forEachIndexed { stage, path ->
        val fill = index == 5 && stage > 0
        exercise(stage, "Упражнение ${stage + 1}", path, fill)
    }
}

object TemplateArtRenderer {
    val lessonTitles = listOf("Орхидея", "Ромашка", "Роза", "Гортензия", "Тюльпан")
    val trainerTitles = listOf(
        "Прямые линии", "Плавные дуги и волны", "Овалы и эллипсы",
        "Параллельная штриховка", "Перекрёстная штриховка", "Контроль нажима"
    )

    private val cache = HashMap<Pair<PracticeMode, Int>, Pair<Art, TemplatePaths>>()
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun getTitles(mode: PracticeMode) = if (mode == PracticeMode.LESSONS) lessonTitles else trainerTitles

    private fun load(mode: PracticeMode, index: Int) = cache.getOrPut(mode to index) {
        val art = if (mode == PracticeMode.TRAINERS) trainer(index) else when (index) {
            0 -> orchid()
            1 -> daisy()
            2 -> rose()
            3 -> hydrangea()
            else -> tulip()
        }
        fun join(stage: Int) = Path().apply {
            art.steps.filter { it.stage == stage }.forEach { addPath(it.path) }
        }
        art to TemplatePaths(join(0), join(1), join(2), Balancer.balance(art.steps))
    }

    fun buildPaths(mode: PracticeMode, index: Int): TemplatePaths = load(mode, index).second

    private fun mix(a: Int, b: Int, t: Float) = Color.rgb(
        (Color.red(a) + (Color.red(b) - Color.red(a)) * t).toInt(),
        (Color.green(a) + (Color.green(b) - Color.green(a)) * t).toInt(),
        (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t).toInt()
    )

    /** stage = -1 означает полноцветную картинку для галереи. */
    fun draw(c: Canvas, mode: PracticeMode, index: Int, stage: Int) {
        val (art, paths) = load(mode, index)
        if (mode == PracticeMode.TRAINERS) {
            pen.color = 0xFFC5CCCF.toInt()
            pen.strokeWidth = 1.6f
            c.drawPath(paths.outline, pen)
            c.drawPath(paths.fillArea, pen)
            c.drawPath(paths.details, pen)
            return
        }

        val strength = when (stage) { 0 -> 0.3f; 1 -> 0.45f; 2 -> 0.6f; else -> 1f }
        fun tone(color: Int) = mix(Color.WHITE, color, strength)

        if (stage < 0) {
            listOf(
                Triple(90f, 90f, 0x55FF7AB6), Triple(245f, 130f, 0x554FB8FF),
                Triple(150f, 250f, 0x55FFC83D)
            ).forEach { (x, y, color) ->
                fill.shader = RadialGradient(x, y, 110f, color, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                c.drawCircle(x, y, 110f, fill)
            }
        }

        for (part in art.parts) {
            if (part.lineWidth > 0f) {
                pen.color = tone(part.color)
                pen.strokeWidth = part.lineWidth
                c.drawPath(part.path, pen)
                continue
            }
            val from = part.shade ?: continue
            val to = part.light ?: continue
            fill.shader = LinearGradient(
                from.x, from.y, to.x, to.y,
                intArrayOf(
                    tone(mix(part.color, 0xFF2B0A5E.toInt(), 0.5f)),
                    tone(part.color),
                    tone(mix(part.color, 0xFFFFF4C2.toInt(), 0.65f))
                ),
                null, Shader.TileMode.CLAMP
            )
            if (stage < 0) {
                fill.shader = null
                fill.color = 0x40200030
                c.save()
                c.translate(3f, 4f)
                c.drawPath(part.path, fill)
                c.restore()
                fill.color = Color.BLACK
                fill.shader = LinearGradient(
                    from.x, from.y, to.x, to.y,
                    intArrayOf(
                        mix(part.color, 0xFF2B0A5E.toInt(), 0.5f), part.color,
                        mix(part.color, 0xFFFFF4C2.toInt(), 0.65f)
                    ),
                    null, Shader.TileMode.CLAMP
                )
            }
            c.drawPath(part.path, fill)
            pen.color = mix(Color.WHITE, mix(part.color, Color.BLACK, 0.35f), strength.coerceAtLeast(0.5f))
            pen.strokeWidth = 2f
            c.drawPath(part.path, pen)
            if ((stage < 0 || stage == 2) && part.veins != null) {
                pen.strokeWidth = 0.8f
                c.drawPath(part.veins, pen)
            }
        }
    }
}

class TemplatePreviewView(context: Context) : View(context) {
    var practiceMode = PracticeMode.LESSONS
        set(value) { field = value; invalidate() }
    var templateIndex = 0
        set(value) { field = value; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val side = min(width, height).toFloat()
        canvas.translate((width - side) / 2f, (height - side) / 2f)
        canvas.scale(side / 320f, side / 320f)
        TemplateArtRenderer.draw(canvas, practiceMode, templateIndex, -1)
    }
}
