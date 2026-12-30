package com.morozovart.app

import android.content.Context
import android.graphics.Path
import android.graphics.PointF
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
    0xFF263238, 0xFF111111, 0xFF777777, 0xFFFFFFFF, 0xFFE45757, 0xFF9E334B, 0xFFF29E4C, 0xFFF4B49A,
    0xFFE6C84F, 0xFF9DBB50, 0xFF4F9D69, 0xFF42A5A0, 0xFF75B9E7, 0xFF477BD1, 0xFF8967B2, 0xFFE58AB2,
    0xFF936B4F, 0xFFD49A42, 0xFFC85A3B, 0xFFFF6F61, 0xFFD48C9C, 0xFF6B355A, 0xFFB39DDB, 0xFF3949AB,
    0xFF4FC3F7, 0xFF80CBC4, 0xFF1B8A5A, 0xFF7C8B3A, 0xFFE6CFA8, 0xFFFFCA28, 0xFF5D4037, 0xFF546E7A
).map { it.toInt() }

// ---------- Сохранение прогресса ----------

private data class LessonState(
    val strokes: List<DrawingStrokeSnapshot>,
    val stage: Int, val unlocked: Int, val step: Int,
    val progress: Int, val count: Int, val seconds: Int
)

private object ProgressStore {
    private fun file(c: Context, key: String) = File(c.filesDir, "$key.json")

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

@Composable
private fun Gallery(mode: PracticeMode, onMode: (PracticeMode) -> Unit, onOpen: (Int) -> Unit) {
    val context = LocalContext.current
    val titles = TemplateArtRenderer.getTitles(mode)

    Column(Modifier.fillMaxSize().background(Back).safeDrawingPadding().padding(16.dp)) {
        Text("MorozovArt", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Dark)
        Text(
            if (mode == PracticeMode.LESSONS) "Пошаговые уроки рисования цветов"
            else "Тренажёры: постановка руки, штриховка и нажим",
            style = MaterialTheme.typography.bodyMedium, color = Green
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PracticeMode.entries.forEach {
                FilterChip(
                    selected = mode == it, onClick = { onMode(it) },
                    label = { Text(it.title) }, modifier = Modifier.weight(1f)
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
                val steps = TemplateArtRenderer.buildPaths(mode, i).steps.size
                val started = ProgressStore.exists(context, "${mode.name}_$i")
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.aspectRatio(0.92f).clickable { onOpen(i) }
                ) {
                    Column(Modifier.fillMaxSize().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        AndroidView(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            factory = { TemplatePreviewView(it) },
                            update = { it.practiceMode = mode; it.templateIndex = i; it.invalidate() }
                        )
                        Text(titles[i], style = MaterialTheme.typography.titleSmall, color = Dark)
                        Text(
                            if (started) "В процессе • $steps шагов" else "$steps шагов • 3 этапа",
                            style = MaterialTheme.typography.labelSmall, color = Green
                        )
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

    var tracing by remember { mutableStateOf(true) }
    var size by remember { mutableFloatStateOf(5f) }
    var color by remember { mutableIntStateOf(palette[0]) }
    var brush by remember { mutableStateOf(BrushStyle.LINER) }
    var view by remember { mutableStateOf<DrawingView?>(null) }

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

    val names = if (mode == PracticeMode.LESSONS) listOf("1. Контур", "2. Заливка", "3. Детали")
    else listOf("1. База", "2. Отработка", "3. Закрепление")
    val stepTitle = allSteps.filter { it.stage == stage }.getOrNull(step)?.title ?: "Этап завершён!"

    Column(Modifier.fillMaxSize().background(Back).safeDrawingPadding().padding(horizontal = 14.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { leave() }) { Text("← Назад") }
            Text(
                TemplateArtRenderer.getTitles(mode)[index],
                modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Dark
            )
            Text(
                "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')} • Штрихов: $count",
                style = MaterialTheme.typography.labelSmall, color = Green
            )
            TextButton(onClick = { view?.undoLastStroke() }) { Text("↶") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            names.forEachIndexed { i, name ->
                FilterChip(
                    selected = stage == i, enabled = i <= unlocked,
                    onClick = { if (stage != i) openStage(i) },
                    label = { Text(if (i <= unlocked) name else "🔒 $name", maxLines = 1) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text("$stepTitle ($progress%)", style = MaterialTheme.typography.labelMedium, color = Dark)
                Text(status, style = MaterialTheme.typography.labelSmall, color = Green)
            }
            if (progress >= 100 && stage < 2) {
                Button(onClick = {
                    unlocked = maxOf(unlocked, stage + 1)
                    openStage(stage + 1)
                }) { Text("Далее →") }
            }
        }

        LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))

        Card(Modifier.weight(1f).fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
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
                            if (verdict.accepted && verdict.stagePercent >= 100 && unlocked == stage && stage < 2) {
                                unlocked = stage + 1
                            }
                        }
                        v.onStepUndone = { verdict, previous ->
                            status = verdict.message
                            progress = verdict.stagePercent
                            step = previous
                        }
                        v.onStrokesChanged = { save() }
                    }
                },
                update = { v ->
                    v.guideStage = stage
                    v.activeStepIndexInStage = step
                    v.showTemplate = tracing
                    v.brushWidth = size
                    v.brushColor = color
                    v.brushStyle = brush
                }
            )
        }

        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BrushStyle.entries.forEach {
                FilterChip(selected = brush == it, onClick = { brush = it }, label = { Text(it.title) })
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Размер", color = Dark)
            Slider(
                value = size, onValueChange = { size = it }, valueRange = 1.5f..22f,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            )
            Text("${size.toInt()} px", color = Dark)
        }

        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            palette.forEach {
                Surface(
                    onClick = { color = it },
                    shape = CircleShape,
                    color = Color(it),
                    border = BorderStroke(if (color == it) 3.dp else 1.dp, if (color == it) Green else Color.LightGray),
                    modifier = Modifier.size(if (color == it) 34.dp else 28.dp)
                ) {}
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { tracing = !tracing }, modifier = Modifier.weight(1f)) {
                Text(if (tracing) "Скрыть слой" else "Показать слой")
            }
            OutlinedButton(onClick = { view?.resetViewport() }, modifier = Modifier.weight(1f)) {
                Text("Вид 1× / 0°")
            }
            OutlinedButton(onClick = {
                view?.clearStrokes()
                ProgressStore.delete(context, key)
                unlocked = 0
                openStage(0)
                count = 0
                seconds = 0
            }, modifier = Modifier.weight(1f)) { Text("Сброс") }
        }
    }
}
