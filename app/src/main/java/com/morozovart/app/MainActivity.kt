package com.morozovart.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private data class InkColor(val title: String, val color: Int)
private val palette = listOf(
    InkColor("Графит", 0xFF263238.toInt()),
    InkColor("Чёрный", 0xFF111111.toInt()),
    InkColor("Красный", 0xFFE45757.toInt()),
    InkColor("Оранжевый", 0xFFF29E4C.toInt()),
    InkColor("Жёлтый", 0xFFE6C84F.toInt()),
    InkColor("Зелёный", 0xFF4F9D69.toInt()),
    InkColor("Бирюзовый", 0xFF42A5A0.toInt()),
    InkColor("Синий", 0xFF477BD1.toInt()),
    InkColor("Фиолетовый", 0xFF8967B2.toInt()),
    InkColor("Розовый", 0xFFE58AB2.toInt()),
    InkColor("Коричневый", 0xFF936B4F.toInt())
)
private val templates = listOf(
    "Цветок", "Домик", "Рыбка", "Бабочка", "Кот", "Горы", "Чашка",
    "Лист", "Ракета", "Велосипед", "Парусник", "Гитара", "Портрет"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MorozovArtScreen() }
    }
}

@Composable
private fun MorozovArtScreen() {
    var tracing by remember { mutableStateOf(true) }
    var selected by remember { mutableIntStateOf(0) }
    var resetKey by remember { mutableIntStateOf(0) }
    var brushSize by remember { mutableFloatStateOf(5f) }
    var selectedColor by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Color(0xFF426B62), background = Color(0xFFF7F8F6), surface = Color.White
    )) {
        Column(Modifier.fillMaxSize().background(Color(0xFFF7F8F6)).padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text("MorozovArt", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF20352F))
            Text("Рисуй. Учись. Создавай.", color = Color(0xFF6D7B75))
            Spacer(Modifier.height(10.dp))
            Text("Шаблоны", style = MaterialTheme.typography.labelLarge, color = Color(0xFF52645C))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                templates.forEachIndexed { index, title ->
                    FilterChip(selected == index, onClick = { selected = index }, label = { Text(title) })
                }
            }
            Spacer(Modifier.height(8.dp))
            Card(Modifier.weight(1f).fillMaxWidth(), shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)) {
                key(resetKey) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        factory = { context -> DrawingView(context).apply {
                            template = selected; showTemplate = tracing
                            brushWidth = brushSize; brushColor = palette[selectedColor].color
                        } },
                        update = {
                            it.template = selected; it.showTemplate = tracing
                            it.brushWidth = brushSize; it.brushColor = palette[selectedColor].color
                        }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Кисть", color = Color(0xFF40534B), style = MaterialTheme.typography.labelLarge)
                Slider(value = brushSize, onValueChange = { brushSize = it }, valueRange = 1.5f..18f,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                Text("${brushSize.toInt()} px", color = Color(0xFF40534B), style = MaterialTheme.typography.labelMedium)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                palette.forEachIndexed { index, item ->
                    Surface(
                        onClick = { selectedColor = index },
                        shape = CircleShape,
                        color = Color(item.color),
                        border = if (selectedColor == index) androidx.compose.foundation.BorderStroke(3.dp, Color(0xFF426B62)) else null,
                        modifier = Modifier.size(if (selectedColor == index) 35.dp else 29.dp)
                    ) {}
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { tracing = !tracing }, modifier = Modifier.weight(1f)) {
                    Text(if (tracing) "Скрыть образец" else "Показать образец")
                }
                OutlinedButton(onClick = { resetKey++ }, modifier = Modifier.weight(1f)) { Text("Очистить") }
            }
            Text("Палитра и размер кисти применяются к новым штрихам. Совместимый стилус может передавать давление пера.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFF718078), modifier = Modifier.padding(top = 5.dp))
        }
    }
}
