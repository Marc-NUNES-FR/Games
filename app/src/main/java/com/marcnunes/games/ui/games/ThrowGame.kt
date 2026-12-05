package com.marcnunes.games.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import kotlin.random.Random

private data class ThrowBall(val x: Float, val y: Float, val vx: Float, val vy: Float)

@Composable
fun ThrowGame(onBack: () -> Unit) {
    var ball by remember { mutableStateOf<ThrowBall?>(null) }
    var wind by remember { mutableFloatStateOf(0f) }
    var ballsLeft by remember { mutableIntStateOf(10) }
    var hits by remember { mutableIntStateOf(0) }
    var dragStart by remember { mutableStateOf(Offset.Zero) }
    var dragNow by remember { mutableStateOf(Offset.Zero) }
    var dragging by remember { mutableStateOf(false) }
    var trail by remember { mutableStateOf(listOf<Offset>()) }
    val textMeasurer = rememberTextMeasurer()

    fun newThrow() {
        ball = null
        trail = emptyList()
        wind = (Random.nextFloat() * 2f - 1f) * 0.15f
    }

    LaunchedEffect(Unit) { newThrow() }

    GameShell(title = "Throw", emoji = "🗑️", onBack = onBack) {
        ScoreBar(
            "Paniers" to "$hits",
            "Balles" to "$ballsLeft",
            "Vent" to (if (wind > 0) "→ " else "← ") + "%.1f".format(if (wind > 0) wind * 10 else -wind * 10)
        )
        Box(Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .pointerInput(ballsLeft) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                dragging = true
                                dragStart = offset
                                dragNow = offset
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                dragNow = change.position
                            },
                            onDragEnd = {
                                dragging = false
                                if (ball == null && ballsLeft > 0) {
                                    val dx = (dragStart.x - dragNow.x) / size.width
                                    val dy = (dragStart.y - dragNow.y) / size.height
                                    if (dy > 0.05f) {
                                        ball = ThrowBall(0.12f, 0.88f, dx * 1.4f + 0.35f, -dy * 1.4f)
                                        ballsLeft--
                                    }
                                }
                            }
                        )
                    }
            ) {
                drawRect(Color(0xFF16204A))
                drawRect(
                    Color(0xFF0C1128),
                    topLeft = Offset(0f, size.height * 0.92f),
                    size = Size(size.width, size.height * 0.08f)
                )
                val binLeft = size.width * 0.72f
                val binTop = size.height * 0.86f
                val binW = size.width * 0.2f
                val binH = size.height * 0.06f
                drawRoundRect(Color(0xFF5A6089), topLeft = Offset(binLeft, binTop), size = Size(binW, binH))
                drawRect(
                    Color(0xFF16204A),
                    topLeft = Offset(binLeft + binW * 0.1f, binTop),
                    size = Size(binW * 0.8f, binH * 0.35f)
                )
                val windIcon = textMeasurer.measure(
                    if (wind > 0) "→ → →" else "← ← ←",
                    TextStyle(fontSize = 16.sp, color = Color(0xFF9AA0C7))
                )
                drawText(windIcon, topLeft = Offset(size.width / 2f - windIcon.size.width / 2f, 20f))
                if (dragging && ball == null) {
                    drawLine(
                        Color(0x88FFFFFF),
                        start = Offset(size.width * 0.12f, size.height * 0.88f),
                        end = dragNow,
                        strokeWidth = 4f
                    )
                }
                trail.forEach { t ->
                    drawCircle(
                        Color(0x44FFFFFF),
                        radius = 6f,
                        center = Offset(t.x * size.width, t.y * size.height)
                    )
                }
                val b = ball
                if (b != null) {
                    drawCircle(
                        Color.White,
                        radius = size.width * 0.025f,
                        center = Offset(b.x * size.width, b.y * size.height)
                    )
                }
            }
            if (ballsLeft <= 0 && ball == null) {
                OverlayMessage(
                    if (hits >= 5) "Bravo ! 🎉" else "Terminé !",
                    "$hits paniers sur 10",
                    onRestart = {
                        ballsLeft = 10
                        hits = 0
                        newThrow()
                    }
                )
            }
        }
    }

    GameLoop(running = true, key = ballsLeft) { dt ->
        val b = ball ?: return@GameLoop
        val secs = dt / 1000f
        val nx = b.x + (b.vx + wind) * secs
        val ny = b.y + b.vy * secs
        val nvy = b.vy + 1.1f * secs
        trail = (trail + Offset(nx, ny)).takeLast(14)
        if (ny >= 0.88f && nx >= 0.72f && nx <= 0.92f) {
            hits++
            newThrow()
        } else if (ny > 1.05f || nx > 1.1f || nx < -0.1f) {
            newThrow()
        } else {
            ball = ThrowBall(nx, ny, b.vx, nvy)
        }
    }
}
