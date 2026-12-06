package com.marcnunes.games.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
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

@Composable
fun AnimalStackGame(onBack: () -> Unit) {
    data class Block(val x: Float, val w: Float)
    var tower by remember { mutableStateOf(listOf(Block(0.4f, 0.35f))) }
    var currentX by remember { mutableFloatStateOf(0f) }
    var direction by remember { mutableFloatStateOf(1f) }
    var width by remember { mutableFloatStateOf(0.35f) }
    var speed by remember { mutableFloatStateOf(0.7f) }
    var over by remember { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()
    val animals = listOf("🦊", "🐼", "🐸", "🦁", "🐵", "🐧", "🐯", "🐨")

    fun reset() {
        tower = listOf(Block(0.4f, 0.35f))
        currentX = 0f
        direction = 1f
        width = 0.35f
        speed = 0.7f
        over = false
    }

    fun drop() {
        if (over) return
        val prev = tower.last()
        val left = maxOf(currentX, prev.x)
        val right = minOf(currentX + width, prev.x + prev.w)
        val overlap = right - left
        if (overlap <= 0.005f) {
            over = true
            return
        }
        tower = tower + Block(left, overlap)
        width = overlap
        speed = (speed + 0.05f).coerceAtMost(1.6f)
        currentX = if (direction > 0) 0f else 1f - width
    }

    GameLoop(running = !over) { dt ->
        val secs = dt / 1000f
        currentX += direction * speed * secs
        if (currentX < 0f) { currentX = 0f; direction = 1f }
        if (currentX + width > 1f) { currentX = 1f - width; direction = -1f }
    }

    GameShell(title = "Animal Stack", emoji = "🦊", onBack = onBack) {
        ScoreBar("Hauteur" to "${tower.size - 1}", "Meilleur" to "${tower.size - 1}")
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(10.dp)
                .pointerInput(over) {
                    detectTapGestures { drop() }
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Color(0xFF141838))
                val blockH = size.height * 0.06f
                val baseY = size.height * 0.92f
                tower.asReversed().forEachIndexed { i, block ->
                    val idx = tower.size - 1 - i
                    drawRoundRect(
                        Color(0xFF7C5CFF).copy(alpha = 1f - i * 0.06f),
                        topLeft = Offset(block.x * size.width, baseY - i * blockH),
                        size = Size(block.w * size.width, blockH * 0.9f),
                        cornerRadius = CornerRadius(10f)
                    )
                    if (idx % 2 == 1 && i < 14) {
                        val emoji = textMeasurer.measure(
                            animals[idx % animals.size],
                            TextStyle(fontSize = 16.sp)
                        )
                        drawText(
                            emoji,
                            topLeft = Offset(
                                (block.x + block.w / 2f) * size.width - emoji.size.width / 2f,
                                baseY - i * blockH - emoji.size.height / 2f
                            )
                        )
                    }
                }
                val curY = baseY - tower.size * blockH
                drawRoundRect(
                    Color(0xFFFFD34D),
                    topLeft = Offset(currentX * size.width, curY),
                    size = Size(width * size.width, blockH * 0.9f),
                    cornerRadius = CornerRadius(10f)
                )
            }
            if (over) {
                OverlayMessage("Terminé !", "Hauteur : ${tower.size - 1}", onRestart = { reset() })
            }
        }
    }
}
