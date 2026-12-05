package com.marcnunes.games.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcnunes.games.ui.GameLoop
import com.marcnunes.games.ui.GameShell
import com.marcnunes.games.ui.OverlayMessage
import com.marcnunes.games.ui.ScoreBar
import kotlin.math.sin
import kotlin.random.Random

private val BRAINROT_EMOJIS = listOf("🧠", "🚽", "🦈", "💣", "🍌", "🗿")

@Composable
fun BrainrotStackGame(onBack: () -> Unit) {
    var zoneStart by remember { mutableFloatStateOf(0.3f) }
    var zoneWidth by remember { mutableFloatStateOf(0.24f) }
    var marker by remember { mutableFloatStateOf(0f) }
    var markerDir by remember { mutableFloatStateOf(1f) }
    var speed by remember { mutableFloatStateOf(0.55f) }
    var score by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()

    fun reset() {
        zoneStart = 0.3f
        zoneWidth = 0.24f
        marker = 0f
        markerDir = 1f
        speed = 0.55f
        score = 0
        over = false
    }

    fun tap() {
        if (over) return
        if (marker >= zoneStart && marker <= zoneStart + zoneWidth) {
            score++
            zoneWidth = (zoneWidth - 0.008f).coerceAtLeast(0.05f)
            zoneStart = Random.nextFloat() * (1f - zoneWidth)
            speed = (speed + 0.045f).coerceAtMost(2.2f)
        } else {
            over = true
        }
    }

    GameLoop(running = !over) { dt ->
        val secs = dt / 1000f
        marker += markerDir * speed * secs
        if (marker > 1f) { marker = 1f; markerDir = -1f }
        if (marker < 0f) { marker = 0f; markerDir = 1f }
    }

    GameShell(title = "Brainrot Stack", emoji = "🧠", onBack = onBack) {
        ScoreBar("Empilés" to "$score", "Vitesse" to "%.1f".format(speed))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(10.dp)
                .pointerInput(over) {
                    detectTapGestures { tap() }
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Color(0xFF141838))
                val rowH = size.height * 0.07f
                val baseY = size.height * 0.9f
                for (i in 0 until score.coerceAtMost(12)) {
                    val emoji = textMeasurer.measure(
                        BRAINROT_EMOJIS[i % BRAINROT_EMOJIS.size],
                        TextStyle(fontSize = 22.sp)
                    )
                    drawText(
                        emoji,
                        topLeft = Offset(
                            size.width / 2f - emoji.size.width / 2f + sin(i * 1.7f) * 40f,
                            baseY - i * rowH - emoji.size.height / 2f
                        )
                    )
                }
                val rowY = baseY - score.coerceAtMost(12) * rowH
                drawRect(
                    Color(0xFF37E2A9).copy(alpha = 0.5f),
                    topLeft = Offset(zoneStart * size.width, rowY),
                    size = Size(zoneWidth * size.width, rowH * 0.9f)
                )
                drawRect(
                    Color(0xFFFFD34D),
                    topLeft = Offset(marker * size.width - 3f, rowY - 6f),
                    size = Size(6f, rowH + 12f)
                )
                val hint = textMeasurer.measure(
                    "Stoppe le curseur dans la zone verte",
                    TextStyle(fontSize = 13.sp, color = Color(0xFF9AA0C7))
                )
                drawText(hint, topLeft = Offset(size.width / 2f - hint.size.width / 2f, size.height * 0.96f))
            }
            if (over) {
                OverlayMessage("Raté !", "Empilés : $score", onRestart = { reset() })
            }
        }
    }
}
