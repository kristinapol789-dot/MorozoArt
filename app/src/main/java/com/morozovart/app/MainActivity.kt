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

private data class InkColor(val title: String, val color: Int)

private val palette = listOf(
    InkColor("Графит", 0xFF263238.toInt()),
    InkColor("Чёрный", 0xFF111111.toInt()),
    InkColor("Серый", 0xFF777777.toInt()),
    InkColor("Белый", 0xFFFFFFFF.toInt()),
    InkColor("Красный", 0xFFE45757.toInt()),
    InkColor("Бордовый", 0xFF9E334B.toInt()),
    InkColor("Оранжевый", 0xFFF29E4C.toInt()),
    InkColor("Персиковый", 0xFFF4B49A.toInt()),
    InkColor("Жёлтый", 0xFFE6C84F.toInt()),
    InkColor("Лаймовый", 0xFF9DBB50.toInt()),
    InkColor("Зелёный", 0xFF4F9D69.toInt()),
    InkColor("Бирюзовый", 0xFF42A5A0.toInt()),
    InkColor("Голубой", 0xFF75B9E7.toInt()),
    InkColor("Синий", 0xFF477BD1.toInt()),
    InkColor("Фиолетовый", 0xFF8967B2.toInt()),
    InkColor("Розовый", 0xFFE58AB2.toInt()),
    InkColor("Коричневый", 0xFF936B4F.toInt()),
    InkColor("Охра", 0xFFD49A42.toInt()),
    InkColor("Терракота", 0xFFC85A3B.toInt()),
    InkColor("Коралловый", 0xFFFF6F61.toInt()),
    InkColor("Пыльная роза", 0xFFD48C9C.toInt()),
    InkColor("Сливовый", 0xFF6B355A.toInt()),
    InkColor("Лавандовый", 0xFFB39DDB.toInt()),
    InkColor("Индиго", 0xFF3949AB.toInt()),
    InkColor("Небесный", 0xFF4FC3F7.toInt()),
    InkColor("Мятный", 0xFF80CBC4.toInt()),
    InkColor("Изумрудный", 0xFF1B8A5A.toInt()),
    InkColor("Оливковый", 0xFF7C8B3A.toInt()),
    InkColor("Песочный", 0xFFE6CFA8.toInt()),
    InkColor("Золотой", 0xFFFFCA28.toInt()),
    InkColor("Шоколадный", 0xFF5D4037.toInt()),
    InkColor("Сине-серый", 0xFF546E7A.toInt())
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MorozovArtApp()
        }
    }
}

@Composable
private fun MorozovArtApp() {
    var activeTemplate by remember { mutableStateOf<Int?>(null) }

    val savedDrawings: SnapshotStateMap<Int, List<DrawingStrokeSnapshot>> =
        remember { mutableStateMapOf() }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF426B62),
            background = Color(0xFFF7F8F6),
            surface = Color.White
        )
    ) {
        val current = activeTemplate

        if (current == null) {
            GalleryScreen(
                savedDrawings = savedDrawings,
                onSelectTemplate = { index ->
                    activeTemplate = index
                }
            )
        } else {
            StudioScreen(
                templateIndex = current,
                savedDrawings = savedDrawings,
                onBackToGallery = {
                    activeTemplate = null
                }
            )
        }
    }
}

@Composable
private fun GalleryScreen(
    savedDrawings: Map<Int, List<DrawingStrokeSnapshot>>,
    onSelectTemplate: (Int) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8F6))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            "MorozovArt",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF20352F)
        )

        Text(
            "Выберите рисунок для поэтапного создания",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF6D7B75)
        )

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
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.92f)
                        .clickable {
                            onSelectTemplate(index)
                        }
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(
                                    Color(0xFFFAFBFA),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(6.dp)
                        ) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { ctx ->
                                    TemplatePreviewView(ctx).apply {
                                        templateIndex = index
                                    }
                                },
                                update = {
                                    it.templateIndex = index
                                }
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(
                            TemplateArtRenderer.titles[index],
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF20352F)
                        )

                        Text(
                            if (hasProgress) "В процессе" else "3 этапа",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasProgress) {
                                Color(0xFF426B62)
                            } else {
                                Color(0xFF8A9992)
                            }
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
    var tracing by remember { mutableStateOf(true) }
    var guideStage by remember { mutableIntStateOf(1) }
    var brushSize by remember { mutableFloatStateOf(5f) }
    var selectedColor by remember { mutableIntStateOf(0) }
    var selectedBrush by remember {
        mutableStateOf(BrushStyle.LINER)
    }

    var drawingView by remember {
        mutableStateOf<DrawingView?>(null)
    }

    val stageNames = listOf(
        "1. Набросок",
        "2. Контур",
        "3. Цвет"
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8F6))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = {
                        drawingView?.let {
                            savedDrawings[templateIndex] = it.exportStrokes()
                        }
                        onBackToGallery()
                    }
                ) {
                    Text("← Галерея")
                }

                Text(
                    TemplateArtRenderer.titles[templateIndex],
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF20352F)
                )
            }

            TextButton(
                onClick = {
                    drawingView?.undoLastStroke()
                }
            ) {
                Text("↶ Отменить")
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            stageNames.forEachIndexed { idx, label ->
                FilterChip(
                    selected = tracing && guideStage == idx,
                    onClick = {
                        tracing = true
                        guideStage = idx
                    },
                    label = {
                        Text(label)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Card(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),

                factory = { context ->
                    DrawingView(context).also { view ->
                        drawingView = view

                        view.template = templateIndex
                        view.guideStage = guideStage
                        view.showTemplate = tracing
                        view.brushWidth = brushSize
                        view.brushColor = palette[selectedColor].color
                        view.brushStyle = selectedBrush

                        view.importStrokes(
                            savedDrawings[templateIndex] ?: emptyList()
                        )
                    }
                },

                update = { view ->
                    view.template = templateIndex
                    view.guideStage = guideStage
                    view.showTemplate = tracing
                    view.brushWidth = brushSize
                    view.brushColor = palette[selectedColor].color
                    view.brushStyle = selectedBrush

                    drawingView = view
                }
            )
        }

        Spacer(Modifier.height(6.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BrushStyle.entries.forEach { style ->
                FilterChip(
                    selected = selectedBrush == style,
                    onClick = {
                        selectedBrush = style
                    },
                    label = {
                        Text(style.title)
                    }
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Размер",
                color = Color(0xFF40534B),
                style = MaterialTheme.typography.labelLarge
            )

            Slider(
                value = brushSize,
                onValueChange = {
                    brushSize = it
                },
                valueRange = 1.5f..22f,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )

            Text(
                "${brushSize.toInt()} px",
                color = Color(0xFF40534B),
                style = MaterialTheme.typography.labelMedium
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            palette.forEachIndexed { index, item ->
                Surface(
                    onClick = {
                        selectedColor = index
                    },
                    shape = CircleShape,
                    color = Color(item.color),
                    border = if (selectedColor == index) {
                        BorderStroke(3.dp, Color(0xFF426B62))
                    } else {
                        BorderStroke(1.dp, Color(0xFFDDDDDD))
                    },
                    modifier = Modifier.size(
                        if (selectedColor == index) 34.dp else 28.dp
                    )
                ) {}
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = {
                    tracing = !tracing
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    if (tracing) "Скрыть слой" else "Показать слой"
                )
            }

            OutlinedButton(
                onClick = {
                    drawingView?.resetViewport()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Масштаб 1×")
            }

            OutlinedButton(
                onClick = {
                    drawingView?.clearStrokes()
                    savedDrawings[templateIndex] = emptyList()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Очистить")
            }
        }
    }
}
