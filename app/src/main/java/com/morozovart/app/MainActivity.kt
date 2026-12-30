package com.morozovart.app

import android.content.Context
import android.graphics.Path
import android.graphics.PointF
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush as Gradient
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoFixNormal
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Menu
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private val Green = Color(0xFF426B62)
private val Dark = Color(0xFF20352F)
private val Back = Color(0xFFF7F8F6)

private val palette = listOf(
    0xFF2B2D42, 0xFF111111, 0xFF8D99AE, 0xFFFFFFFF, 0xFFFF4D5E, 0xFFC9184A, 0xFFFF8C32, 0xFFFFB5A0,
    0xFFFFD60A, 0xFFA7E22E, 0xFF2DC66B, 0xFF12C2B9, 0xFF5BC8FF, 0xFF3A7BFF, 0xFF8B5CF6, 0xFFFF77B7,
    0xFFA97155, 0xFFF5A623, 0xFFE8602C, 0xFFFF6F61, 0xFFF28FAD, 0xFF7B2D8E, 0xFFC4A7FF, 0xFF4051D3,
    0xFF38BDF8, 0xFF6EE7CF, 0xFF059669, 0xFF84A930, 0xFFFFDDA8, 0xFFFFC42E, 0xFF6D4C41, 0xFF64748B,
    0xFFFF3D71, 0xFFB5179E, 0xFF4D7CFF, 0xFF22C07A, 0xFFA66CFF, 0xFFFF7A30, 0xFF00E5FF
).map { it.toInt() }

// ---------- Сохранение прогресса ----------

private data class LessonState(
    val strokes: List<DrawingStrokeSnapshot>,
    val stage: Int, val unlocked: Int, val step: Int,
    val progress: Int, val count: Int, val seconds: Int
)

private object ProgressStore {
    private fun file(c: Context, key: String) = File(c.filesDir, "$key-v3.json")

    fun exists(c: Context, key: String) = file(c, key).exists()

    fun delete(c: Context, key: String) {
        file(c, key).delete()
    }

    fun save(c: Context, key: String, s: LessonState) {
        val strokes = JSONArray()
        s.strokes.forEach { st ->
            val points = JSONArray()
            st.points.forEach { points.put(it.x.toDouble()); points.put(it.y.toDouble()) }
            strokes.put(
                JSONObject().put("color", st.color).put("width", st.width.toDouble())
                    .put("style", st.style.name).put("stage", st.stage).put("step", st.step)
                    .put("pts", points)
            )
        }
        val json = JSONObject().put("strokes", strokes)
            .put("guide", s.stage).put("unlocked", s.unlocked).put("step", s.step)
            .put("progress", s.progress).put("count", s.count).put("seconds", s.seconds)
        runCatching { file(c, key).writeText(json.toString()) }
    }

    fun load(c: Context, key: String): LessonState? = runCatching {
        val json = JSONObject(file(c, key).readText())
        val list = json.getJSONArray("strokes")
        val strokes = (0 until list.length()).map { i ->
            val item = list.getJSONObject(i)
            val a = item.getJSONArray("pts")
            val points = (0 until a.length() step 2).map {
                PointF(a.getDouble(it).toFloat(), a.getDouble(it + 1).toFloat())
            }
            val path = Path()
            points.forEachIndexed { n, p -> if (n == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
            DrawingStrokeSnapshot(
                path, item.getInt("color"), item.getDouble("width").toFloat(),
                BrushStyle.valueOf(item.getString("style")), points,
                item.getInt("stage"), item.getInt("step")
            )
        }
        LessonState(
            strokes, json.getInt("guide"), json.getInt("unlocked"), json.getInt("step"),
            json.getInt("progress"), json.getInt("count"), json.getInt("seconds")
        )
    }.getOrNull()
}

// ---------- Приложение ----------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MorozovArtApp() }
    }
}

@Composable
private fun MorozovArtApp() {
    var mode by remember { mutableStateOf(PracticeMode.LESSONS) }
    var opened by remember { mutableStateOf<Int?>(null) }

    MaterialTheme(colorScheme = lightColorScheme(primary = Green, background = Back, surface = Color.White)) {
        val index = opened
        if (index == null) {
            Gallery(mode, onMode = { mode = it }, onOpen = { opened = it })
        } else {
            Studio(mode, index, onBack = { opened = null })
        }
    }
}

private val cardColors = listOf(0xFFFFD6E8, 0xFFFFE9A8, 0xFFC9F2DC, 0xFFCDE4FF, 0xFFE6D5FF, 0xFFFFD9C2)
    .map { Color(it) }

@Composable
private fun Gallery(mode: PracticeMode, onMode: (PracticeMode) -> Unit, onOpen: (Int) -> Unit) {
    val context = LocalContext.current
    val titles = TemplateArtRenderer.getTitles(mode)
    val sky = Gradient.verticalGradient(listOf(Color(0xFFFFF0F6), Color(0xFFFFF7DB), Color(0xFFE3F8FF)))

    Box(Modifier.fillMaxSize().background(sky)) {
        // цветы и пятна на фоне
        Canvas(Modifier.fillMaxSize()) {
            fun flower(x: Float, y: Float, r: Float, color: Color) {
                val center = Offset(size.width * x, size.height * y)
                for (i in 0 until 6) {
                    val a = i * Math.PI / 3
                    val petal = center + Offset((cos(a) * r).toFloat(), (sin(a) * r).toFloat())
                    drawCircle(color.copy(alpha = 0.35f), r * 0.65f, petal)
                }
                drawCircle(Color(0xFFFFC42E), r * 0.45f, center)
            }
            flower(0.04f, 0.3f, 38.dp.toPx(), Color(0xFFFF6FB5))
            flower(0.97f, 0.5f, 46.dp.toPx(), Color(0xFFA66CFF))
            flower(0.1f, 0.92f, 52.dp.toPx(), Color(0xFF22C07A))
            flower(0.88f, 0.96f, 34.dp.toPx(), Color(0xFFFF7A30))
        }

        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
            Column(
                Modifier.fillMaxWidth().background(
                    Gradient.linearGradient(listOf(Color(0xFFFF3D71), Color(0xFFFF7A30), Color(0xFFA66CFF))),
                    RoundedCornerShape(24.dp)
                ).padding(18.dp)
            ) {
                Text(
                    "✿ MorozovArt", style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold, color = Color.White
                )
                Text(
                    if (mode == PracticeMode.LESSONS) "Рисуем яркие цветы шаг за шагом"
                    else "Разминаем руку: линии, штрихи и нажим",
                    color = Color.White
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PracticeMode.entries.forEach {
                    FilterChip(
                        selected = mode == it, onClick = { onMode(it) },
                        label = { Text(it.title) }, modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            selectedContainerColor = Color(0xFFFFC42E)
                        )
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(155.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(titles.size) { i ->
                    val started = ProgressStore.exists(context, "${mode.name}_$i")
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColors[i % cardColors.size]),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                        modifier = Modifier.aspectRatio(0.9f).clickable { onOpen(i) }
                    ) {
                        Column(Modifier.fillMaxSize().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            AndroidView(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                factory = { TemplatePreviewView(it) },
                                update = { it.practiceMode = mode; it.templateIndex = i }
                            )
                            Text(titles[i], fontWeight = FontWeight.Bold, color = Dark)
                            Text(
                                if (started) "Продолжить • 20 шагов" else "20 шагов",
                                style = MaterialTheme.typography.labelSmall, color = Dark
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun hintFor(stage: Int) = when (stage) {
    0 -> "Обведите выделенный контур"
    1 -> "Закрасьте выделенную область"
    else -> "Прорисуйте объём и тонкие детали"
}

@Composable
private fun ToolButton(icon: ImageVector, label: String, selected: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Color(0xFF414356) else Color.White,
        border = BorderStroke(1.dp, Color(0xFFDDDDE3)),
        modifier = Modifier.size(46.dp)
    ) {
        Icon(
            icon, contentDescription = label, modifier = Modifier.padding(11.dp),
            tint = if (selected) Color.White else Color(0xFF333544)
        )
    }
}

private fun Modifier.vertical() = this
    .graphicsLayer { rotationZ = 270f; transformOrigin = TransformOrigin(0f, 0f) }
    .layout { measurable, c ->
        val p = measurable.measure(Constraints(c.minHeight, c.maxHeight, c.minWidth, c.maxWidth))
        layout(p.height, p.width) { p.place(-p.width, 0) }
    }

@Composable
private fun Studio(mode: PracticeMode, index: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val key = "${mode.name}_$index"
    val saved = remember(key) { ProgressStore.load(context, key) }
    val allSteps = remember(key) { TemplateArtRenderer.buildPaths(mode, index).steps }

    var stage by remember { mutableIntStateOf(saved?.stage ?: 0) }
    var unlocked by remember { mutableIntStateOf(saved?.unlocked ?: 0) }
    var step by remember { mutableIntStateOf(saved?.step ?: 0) }
    var progress by remember { mutableIntStateOf(saved?.progress ?: 0) }
    var count by remember { mutableIntStateOf(saved?.count ?: 0) }
    var seconds by remember { mutableIntStateOf(saved?.seconds ?: 0) }
    var status by remember { mutableStateOf(hintFor(saved?.stage ?: 0)) }

    var showMask by remember { mutableStateOf(true) }
    var size by remember { mutableFloatStateOf(24f) }
    var color by remember { mutableIntStateOf(palette[0]) }
    var brush by remember { mutableStateOf(BrushStyle.LINER) }
    var view by remember { mutableStateOf<DrawingView?>(null) }
    var live by remember { mutableFloatStateOf(0f) }

    var menu by remember { mutableStateOf(false) }
    var brushes by remember { mutableStateOf(false) }
    var colors by remember { mutableStateOf(false) }
    var bigExample by remember { mutableStateOf(false) }

    fun save() {
        val strokes = view?.exportStrokes() ?: return
        ProgressStore.save(context, key, LessonState(strokes, stage, unlocked, step, progress, count, seconds))
    }

    fun leave() {
        save()
        onBack()
    }

    fun openStage(next: Int) {
        stage = next
        step = 0
        progress = 0
        status = hintFor(next)
    }

    BackHandler { leave() }

    LaunchedEffect(key) {
        while (true) {
            delay(1000L)
            seconds++
        }
    }

    val total = allSteps.size
    val current = allSteps.filter { it.stage == stage }.getOrNull(step)
    val given = current?.color?.takeIf { it != 0 }
    val done = allSteps.count { it.stage < stage } + step
    val number = minOf(done + 1, total)

    Row(Modifier.fillMaxSize().background(Color(0xFFDCDCDC)).safeDrawingPadding()) {
        // Левая панель инструментов
        Column(
            Modifier.fillMaxHeight().width(62.dp).background(Color(0xFFF2F3F7))
                .verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box {
                ToolButton(Icons.Default.Menu, "Меню") { menu = true }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    fun item(title: String, action: () -> Unit): @Composable () -> Unit = {
                        DropdownMenuItem(text = { Text(title) }, onClick = { menu = false; action() })
                    }
                    item("← В галерею") { leave() }()
                    listOf("Этап 1: контур", "Этап 2: заливка", "Этап 3: детали").forEachIndexed { i, name ->
                        if (i <= unlocked) item(name) { openStage(i); save() }()
                    }
                    item(if (showMask) "Скрыть маску" else "Показать маску") { showMask = !showMask }()
                    item("Выровнять холст") { view?.resetViewport() }()
                    item("Начать заново") {
                        view?.clearStrokes()
                        ProgressStore.delete(context, key)
                        unlocked = 0
                        openStage(0)
                        count = 0
                        seconds = 0
                    }()
                }
            }
            ToolButton(Icons.AutoMirrored.Filled.Undo, "Отменить") { view?.undoLastStroke() }
            ToolButton(Icons.AutoMirrored.Filled.Redo, "Вернуть") { view?.redoStroke() }

            Surface(
                onClick = { if (given == null) colors = true else status = "Цвет для этого шага выбран игрой" },
                shape = CircleShape,
                color = Color(given ?: color),
                border = BorderStroke(3.dp, Color(0xFFB9B9C2)),
                modifier = Modifier.size(42.dp)
            ) {}

            Box(Modifier.size(46.dp, 160.dp), contentAlignment = Alignment.TopCenter) {
                Slider(
                    value = size, onValueChange = { size = it }, valueRange = 4f..90f,
                    modifier = Modifier.vertical().width(160.dp).height(46.dp)
                )
            }

            Box {
                ToolButton(Icons.Default.Brush, "Кисть", brush != BrushStyle.ERASER) { brushes = true }
                DropdownMenu(expanded = brushes, onDismissRequest = { brushes = false }) {
                    BrushStyle.entries.filter { it != BrushStyle.ERASER }.forEach {
                        DropdownMenuItem(text = { Text(it.title) }, onClick = { brush = it; brushes = false })
                    }
                }
            }
            ToolButton(Icons.Default.AutoFixNormal, "Ластик", brush == BrushStyle.ERASER) {
                brush = BrushStyle.ERASER
            }
        }

        Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 8.dp)) {
            Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else (done + live) / total },
                    modifier = Modifier.weight(1f).height(14.dp)
                )
                Spacer(Modifier.width(10.dp))
                val percent = if (total == 0) 0 else ((done + live) / total * 100).toInt().coerceIn(0, 100)
                Text("$percent% • $number/$total", fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(current?.title ?: "Этап завершён!", fontWeight = FontWeight.Bold, color = Dark)
                    Text(status, style = MaterialTheme.typography.labelSmall, color = Dark)
                }
                if (current == null && stage < 2) {
                    Button(onClick = { openStage(stage + 1); save() }) { Text("Следующий этап →") }
                }
            }

            Box(Modifier.weight(1f).fillMaxWidth().padding(top = 4.dp).clipToBounds()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        DrawingView(ctx).also { v ->
                            view = v
                            v.practiceMode = mode
                            v.template = index
                            v.guideStage = stage
                            v.activeStepIndexInStage = step
                            v.importStrokes(saved?.strokes ?: emptyList())
                            v.onStepEvaluated = { verdict, next ->
                                count++
                                status = verdict.message
                                progress = verdict.stagePercent
                                step = next
                                // этап закончен: сразу переходим к следующему
                                if (verdict.accepted && verdict.stagePercent >= 100 && stage < 2) {
                                    unlocked = maxOf(unlocked, stage + 1)
                                }
                            }
                            v.onStepUndone = { verdict, previous ->
                                stage = v.guideStage
                                step = previous
                                status = verdict.message
                                progress = verdict.stagePercent
                            }
                            v.onStrokesChanged = { save() }
                            v.onProgress = { live = it }
                            v.emitProgress()
                        }
                    },
                    update = { v ->
                        v.guideStage = stage
                        v.activeStepIndexInStage = step
                        v.showTemplate = showMask
                        v.brushWidth = size
                        v.brushColor = color
                        v.brushStyle = brush
                    }
                )

                // Образец в углу; нажатие увеличивает
                Card(
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        .size(if (bigExample) 240.dp else 100.dp)
                        .clickable { bigExample = !bigExample },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray)
                ) {
                    Box {
                        AndroidView(
                            modifier = Modifier.fillMaxSize().padding(4.dp),
                            factory = { TemplatePreviewView(it) },
                            update = { it.practiceMode = mode; it.templateIndex = index }
                        )
                        Box(Modifier.matchParentSize().clickable { bigExample = !bigExample })
                    }
                }
            }
        }
    }

    if (colors) {
        AlertDialog(
            onDismissRequest = { colors = false },
            confirmButton = { TextButton(onClick = { colors = false }) { Text("Закрыть") } },
            title = { Text("Палитра") },
            text = {
                Column(
                    Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    palette.chunked(6).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach {
                                Surface(
                                    onClick = {
                                        color = it
                                        if (brush == BrushStyle.ERASER) brush = BrushStyle.LINER
                                        colors = false
                                    },
                                    shape = CircleShape,
                                    color = Color(it),
                                    border = BorderStroke(if (color == it) 3.dp else 1.dp, Color.Gray),
                                    modifier = Modifier.size(40.dp)
                                ) {}
                            }
                        }
                    }
                }
            }
        )
    }
}
