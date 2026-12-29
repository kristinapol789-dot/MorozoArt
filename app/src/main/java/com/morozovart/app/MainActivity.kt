package com.morozovart.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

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
    val titles = listOf("Цветок", "Домик", "Рыбка")
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Color(0xFF426B62), background = Color(0xFFF7F8F6),
        surface = Color.White
    )) {
        Column(Modifier.fillMaxSize().background(Color(0xFFF7F8F6)).padding(16.dp)) {
            Text("MorozovArt", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF20352F))
            Text("Рисуй. Учись. Создавай.", color = Color(0xFF6D7B75))
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                titles.forEachIndexed { index, title ->
                    FilterChip(selected == index, onClick = { selected = index },
                        label = { Text(title) })
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(Modifier.weight(1f).fillMaxWidth(), shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)) {
                key(selected, resetKey) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        factory = { context -> DrawingView(context).apply {
                            template = selected
                            showTemplate = tracing
                        } },
                        update = { it.template = selected; it.showTemplate = tracing }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { tracing = !tracing }, modifier = Modifier.weight(1f)) {
                    Text(if (tracing) "Скрыть образец" else "Показать образец")
                }
                OutlinedButton(onClick = { resetKey++ }, modifier = Modifier.weight(1f)) { Text("Очистить") }
            }
            Text("Можно рисовать пальцем или совместимым стилусом. Давление пера влияет на толщину линии.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFF718078),
                modifier = Modifier.padding(top = 8.dp))
        }
    }
}
