package com.morozovart.app

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

private data class InkColor(val title: String, val color: Int)
private val palette = listOf(
    InkColor("Графит", 0xFF263238.toInt()), InkColor("Чёрный", 0xFF111111.toInt()),
    InkColor("Серый", 0xFF777777.toInt()), InkColor("Белый", 0xFFFFFFFF.toInt()),
    InkColor("Красный", 0xFFE45757.toInt()), InkColor("Бордовый", 0xFF9E334B.toInt()),
    InkColor("Оранжевый", 0xFFF29E4C.toInt()), InkColor("Персиковый", 0xFFF4B49A.toInt()),
    InkColor("Жёлтый", 0xFFE6C84F.toInt()), InkColor("Лаймовый", 0xFF9DBB50.toInt()),
    InkColor("Зелёный", 0xFF4F9D69.toInt()), InkColor("Бирюзовый", 0xFF42A5A0.toInt()),
    InkColor("Голубой", 0xFF75B9E7.toInt()), InkColor("Синий", 0xFF477BD1.toInt()),
    InkColor("Фиолетовый", 0xFF8967B2.toInt()), InkColor("Розовый", 0xFFE58AB2.toInt()),
    InkColor("Коричневый", 0xFF936B4F.toInt()),
    InkColor("Охра", 0xFFD49A42.toInt()), InkColor("Терракота", 0xFFC85A3B.toInt()),
    InkColor("Коралловый", 0xFFFF6F61.toInt()), InkColor("Пыльная роза", 0xFFD48C9C.toInt()),
    InkColor("Сливовый", 0xFF6B355A.toInt()), InkColor("Лавандовый", 0xFFB39DDB.toInt()),
    InkColor("Индиго", 0xFF3949AB.toInt()), InkColor("Небесный", 0xFF4FC3F7.toInt()),
    InkColor("Мятный", 0xFF80CBC4.toInt()), InkColor("Изумрудный", 0xFF1B8A5A.toInt()),
    InkColor("Оливковый", 0xFF7C8B3A.toInt()), InkColor("Песочный", 0xFFE6CFA8.toInt()),
    InkColor("Золотой", 0xFFFFCA28.toInt()), InkColor("Шоколадный", 0xFF5D4037.toInt()),
    InkColor("Сине-серый", 0xFF546E7A.toInt())
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MorozovArtApp() }
    }
}

@Composable
private fun MorozovArtApp() {
    var activeTemplate by remember { mutableStateOf<Int?>(null) }
    val savedDrawings: SnapshotStateMap<Int, List<DrawingStrokeSnapshot>> = remember { mutableStateMapOf() }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Color(0xFF426B62), background = Color(0xFFF7F8F6), surface = Color.White
    )) {
        val current = activeTemplate
        if (current == null) {
            GalleryScreen(savedDrawings = savedDrawings, onSelectTemplate = { activeTemplate = it })
        } else {
            StudioScreen(templateIndex = current, savedDrawings = savedDrawings, onBackToGallery = { activeTemplate = null })
        }
    }
}

@Composable
private fun GalleryScreen(savedDrawings: Map<Int, List<DrawingStrokeSnapshot>>, onSelectTemplate: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFFF7F8F6)).padding(horizontal = 16.dp, vertical = 14.dp)) {
        Text("MorozovArt", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color(0xFF20352F))
        Text("Выберите контур для пошагового тренажёра", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6D7B75))
        Spacer(Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 155.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(TemplateArtRenderer.titles.size) { index ->
                val hasProgress = !savedDrawings[index].isNullOrEmpty()
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().aspectRatio(0.92f).clickable { onSelectTemplate(index) }
                ) {
                    Column(Modifier.fillMaxSize().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFFFAFBFA), RoundedCornerShape(14.dp)).padding(6.dp)) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { ctx -> TemplatePreviewView(ctx).apply { templateIndex = index } },
                                update = { it.templateIndex = index }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(TemplateArtRenderer.titles[index], style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = Color(0xFF20352F))
                        Text(
                            if (hasProgress) "В процессе" else "Контур • 3 этапа",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasProgress) Color(0xFF426B62) else Color(0xFF8A9992)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioScreen(
    templateIndex: Int,
    savedDrawings: SnapshotStateMap<Int, List<DrawingStrokeSnapshot>>,
    onBackToGallery: () -> Unit
) {
    val allSteps = remember(templateIndex) { TemplateArtRenderer.buildPaths(templateIndex).steps }
    var tracing by remember { mutableStateOf(true) }
    var guideStage by remember { mutableIntStateOf(0) }
    var unlockedStage by remember { mutableIntStateOf(0) }
    var stepInStage by remember { mutableIntStateOf(0) }
    var stageProgress by remember { mutableIntStateOf(0) }

    var verdictText by remember { mutableStateOf("Ведите линию по красной стрелке") }
    var verdictIsError by remember { mutableStateOf(false) }
    var attempts by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    var brushSize by remember { mutableFloatStateOf(5f) }
    var selectedColor by remember { mutableIntStateOf(0) }
    var selectedBrush by remember { mutableStateOf(BrushStyle.LINER) }
    var drawingView by remember { mutableStateOf<DrawingView?>(null) }

    LaunchedEffect(templateIndex) {
        while (true) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val stageNames = listOf("1. Контур", "2. Заливка", "3. Детали")
    val stageSteps = remember(allSteps, guideStage) { allSteps.filter { it.stage == guideStage } }
    val currentStepTitle = stageSteps.getOrNull(stepInStage)?.title ?: "Этап завершён!"

    Column(Modifier.fillMaxSize().background(Color(0xFFF7F8F6)).padding(horizontal = 14.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = {
                    drawingView?.let { savedDrawings[templateIndex] = it.exportStrokes() }
                    onBackToGallery()
                }) { Text("← Галерея") }
                Text(TemplateArtRenderer.titles[templateIndex], style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF20352F))
            }
            Text(
                "⏱ ${elapsedSeconds / 60}:${(elapsedSeconds % 60).toString().padStart(2, '0')} • Попыток: $attempts",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF52645C)
            )
            TextButton(onClick = { drawingView?.undoLastStroke() }) { Text("↶") }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            stageNames.forEachIndexed { idx, label ->
                val isUnlocked = idx <= unlockedStage
                FilterChip(
                    selected = guideStage == idx,
                    enabled = isUnlocked,
                    onClick = {
                        if (isUnlocked && guideStage != idx) {
                            guideStage = idx
                            stepInStage = 0
                            stageProgress = 0
                            verdictIsError = false
                            verdictText = if (idx == 1) "Закрасьте выделенную область" else "Этап ${idx + 1}: следуйте за стрелкой"
                        }
                    },
                    label = { Text(if (isUnlocked) label else "🔒 $label", maxLines = 1) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Surface(
            color = if (verdictIsError) Color(0xFFFDECEA) else Color(0xFFEBF3EF),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        ) {
            Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Шаг: $currentStepTitle ($stageProgress%)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF20352F))
                    Text(verdictText, style = MaterialTheme.typography.labelSmall, color = if (verdictIsError) Color(0xFFC62828) else Color(0xFF2E7D32))
                }
                if (stageProgress >= 100 && guideStage < 2) {
                    Button(
                        onClick = {
                            val next = guideStage + 1
                            unlockedStage = maxOf(unlockedStage, next)
                            guideStage = next
                            stepInStage = 0
                            stageProgress = 0
                            verdictIsError = false
                            verdictText = if (next == 1) "Закрасьте выделенную область" else "Прорисуйте объём и прожилки по стрелкам"
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) { Text("Далее →", style = MaterialTheme.typography.labelSmall) }
                }
            }
        }

        LinearProgressIndicator(
            progress = { stageProgress / 100f },
            modifier = Modifier.fillMaxWidth().height(5.dp),
            color = if (stageProgress >= 100) Color(0xFF4F9D69) else Color(0xFF426B62),
            trackColor = Color(0xFFDCE4E0)
        )
        Spacer(Modifier.height(6.dp))

        Card(Modifier.weight(1f).fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            AndroidView(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                factory = { context -> DrawingView(context).also { view ->
                    drawingView = view
                    view.template = templateIndex
                    view.guideStage = guideStage
                    view.activeStepIndexInStage = stepInStage
                    view.showTemplate = tracing
                    view.brushWidth = brushSize
                    view.brushColor = palette[selectedColor].color
                    view.brushStyle = selectedBrush
                    view.onStepEvaluated = { verdict, nextStepIdx ->
                        attempts++
                        verdictIsError = !verdict.accepted
                        verdictText = verdict.message
                        if (verdict.accepted) {
                            stepInStage = nextStepIdx
                            stageProgress = verdict.stagePercent
                            if (verdict.stagePercent >= 100 && unlockedStage == guideStage && unlockedStage < 2) {
                                unlockedStage = guideStage + 1
                            }
                        }
                    }
                    view.importStrokes(savedDrawings[templateIndex] ?: emptyList())
                } },
                update = { view ->
                    view.template = templateIndex
                    view.guideStage = guideStage
                    view.activeStepIndexInStage = stepInStage
                    view.showTemplate = tracing
                    view.brushWidth = brushSize
                    view.brushColor = palette[selectedColor].color
                    view.brushStyle = selectedBrush
                    drawingView = view
                }
            )
        }
        Spacer(Modifier.height(6.dp))

        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BrushStyle.entries.forEach { style ->
                FilterChip(selected = selectedBrush == style, onClick = { selectedBrush = style }, label = { Text(style.title) })
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Размер", color = Color(0xFF40534B), style = MaterialTheme.typography.labelLarge)
            Slider(value = brushSize, onValueChange = { brushSize = it }, valueRange = 1.5f..22f, modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
            Text("${brushSize.toInt()} px", color = Color(0xFF40534B), style = MaterialTheme.typography.labelMedium)
        }

        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            palette.forEachIndexed { index, item ->
                Surface(onClick = { selectedColor = index }, shape = CircleShape, color = Color(item.color),
                    border = if (selectedColor == index) BorderStroke(3.dp, Color(0xFF426B62)) else BorderStroke(1.dp, Color(0xFFDDDDDD)),
                    modifier = Modifier.size(if (selectedColor == index) 34.dp else 28.dp)) {}
            }
        }
        Spacer(Modifier.height(6.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { tracing = !tracing }, modifier = Modifier.weight(1f)) { Text(if (tracing) "Скрыть слой" else "Показать слой") }
            OutlinedButton(onClick = { drawingView?.resetViewport() }, modifier = Modifier.weight(1f)) { Text("Вид 1× / 0°") }
            OutlinedButton(onClick = {
                drawingView?.clearStrokes()
                savedDrawings[templateIndex] = emptyList()
                guideStage = 0; unlockedStage = 0; stepInStage = 0; stageProgress = 0
                attempts = 0; elapsedSeconds = 0; verdictIsError = false
                verdictText = "Ведите линию по красной стрелке"
            }, modifier = Modifier.weight(1f)) { Text("Сброс") }
        }
    }
}
