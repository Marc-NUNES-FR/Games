package com.marcnunes.games.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
import kotlin.math.abs
import kotlin.random.Random

private data class Obstacle(val x: Float, val y: Float, val speed: Float, val emoji: String, val size: Int)

@Composable
fun OopsGame(onBack: () -> Unit) {
    var playerX by remember { mutableStateOf(0.5f) }
    var obstacles by remember { mutableStateOf(listOf<Obstacle>()) }
    var alive by remember { mutableStateOf(true) }
    var elapsed by remember { mutableFloatStateOf(0f) }
    var spawnTimer by remember { mutableFloatStateOf(0f) }
    val badEmojis = listOf("🧱", "🪨", "🔨", "💀")
    val textMeasurer = rememberTextMeasurer()

    fun reset() {
        playerX = 0.5f
        obstacles = emptyList()
        alive = true
        elapsed = 0f
        spawnTimer = 0f
    }

    GameLoop(running = alive) { dt ->
        elapsed += dt
        val secs = dt / 1000f
        spawnTimer += dt
        val interval = (900f - elapsed / 12f).coerceAtLeast(280f)
        if (spawnTimer > interval) {
            spawnTimer = 0f
            obstacles = obstacles + Obstacle(
                x = Random.nextFloat() * 0.9f + 0.05f,
                y = -0.06f,
                speed = 0.22f + elapsed / 60000f + Random.nextFloat() * 0.08f,
                emoji = badEmojis.random(),
                size = 30 + Random.nextInt(20)
            )
        }
        val kept = mutableListOf<Obstacle>()
        for (o in obstacles) {
            val ny = o.y + o.speed * secs
            if (ny > 0.86f && ny < 0.98f && abs(o.x - playerX) < 0.06f) {
                alive = false
            }
            if (ny < 1.1f) kept += o.copy(y = ny)
        }
        obstacles = kept
    }

    GameShell(title = "Oops", emoji = "🙂", onBack = onBack) {
        ScoreBar("Score" to "${(elapsed / 100).toInt()}", "Survie" to "${(elapsed / 1000).toInt()} s")
        Box(Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDrag = { change, amount ->
                                change.consume()
                                playerX = (playerX + amount.x / size.width).coerceIn(0.05f, 0.95f)
                            }
                        )
                    }
            ) {
                drawRect(Color(0xFF141838))
                for (o in obstacles) {
                    val ts = textMeasurer.measure(o.emoji, TextStyle(fontSize = o.size.sp))
                    drawText(
                        ts,
                        topLeft = Offset(
                            o.x * size.width - ts.size.width / 2f,
                            o.y * size.height - ts.size.height / 2f
                        )
                    )
                }
                val player = textMeasurer.measure("🙂", TextStyle(fontSize = 40.sp))
                drawText(
                    player,
                    topLeft = Offset(
                        playerX * size.width - player.size.width / 2f,
                        size.height * 0.93f - player.size.height / 2f
                    )
                )
            }
            if (!alive) {
                OverlayMessage("Oups !", "Score : ${(elapsed / 100).toInt()}", onRestart = { reset() })
            }
        }
    }
}
