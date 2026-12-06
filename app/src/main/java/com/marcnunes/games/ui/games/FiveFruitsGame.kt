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
import androidx.compose.ui.unit.sp
import com.marcnunes.games.ui.GameLoop
import com.marcnunes.games.ui.GameShell
import com.marcnunes.games.ui.OverlayMessage
import com.marcnunes.games.ui.ScoreBar
import kotlin.random.Random

private val FRUIT_EMOJIS = listOf("🍓", "🍌", "🍇", "🍊", "🍎")

private data class FallingFruit(val x: Float, val y: Float, val speed: Float, val emoji: String, val bad: Boolean)

@Composable
fun FiveFruitsGame(onBack: () -> Unit) {
    var basketX by remember { mutableStateOf(0.5f) }
    var fruits by remember { mutableStateOf(listOf<FallingFruit>()) }
    var target by remember { mutableStateOf(FRUIT_EMOJIS.random()) }
    var caught by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var over by remember { mutableStateOf(false) }
    var won by remember { mutableStateOf(false) }
    var spawnTimer by remember { mutableFloatStateOf(0f) }
    var runKey by remember { mutableIntStateOf(0) }
    val textMeasurer = rememberTextMeasurer()

    fun reset() {
        basketX = 0.5f
        fruits = emptyList()
        target = FRUIT_EMOJIS.random()
        caught = 0
        lives = 3
        over = false
        won = false
        spawnTimer = 0f
        runKey++
    }

    GameLoop(running = !over && !won, key = runKey) { dt ->
        spawnTimer += dt
        if (spawnTimer > 700f) {
            spawnTimer = 0f
            val bad = Random.nextInt(100) < 22
            fruits = fruits + FallingFruit(
                x = Random.nextFloat() * 0.9f + 0.05f,
                y = -0.05f,
                speed = 0.00016f + Random.nextFloat() * 0.00012f,
                emoji = if (bad) "💣" else FRUIT_EMOJIS.random(),
                bad = bad
            )
        }
        val kept = mutableListOf<FallingFruit>()
        for (f in fruits) {
            val fy = f.y + f.speed * dt
            if (fy > 0.9f && fy < 1.0f && Math.abs(f.x - basketX) < 0.09f) {
                if (f.bad) {
                    lives--
                } else if (f.emoji == target) {
                    caught++
                    if (caught >= 5) {
                        target = FRUIT_EMOJIS.random()
                        if (caught >= 25) won = true
                    }
                }
            } else if (fy < 1.1f) {
                kept += f.copy(y = fy)
            }
        }
        fruits = kept
        if (lives <= 0) over = true
    }

    GameShell(title = "5 Fruits", emoji = "🍓", onBack = onBack) {
        ScoreBar(
            "Cibles" to "$caught/25",
            "Vies" to "❤".repeat(lives.coerceAtLeast(0)),
            "Objectif" to target
        )
        Box(Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(runKey) {
                        detectDragGestures(
                            onDrag = { change, amount ->
                                change.consume()
                                basketX = (basketX + amount.x / size.width).coerceIn(0.05f, 0.95f)
                            }
                        )
                    }
            ) {
                drawRect(Color(0xFF141838))
                for (f in fruits) {
                    val ts = textMeasurer.measure(
                        f.emoji,
                        TextStyle(fontSize = 30.sp)
                    )
                    drawText(
                        ts,
                        topLeft = Offset(
                            f.x * size.width - ts.size.width / 2f,
                            f.y * size.height - ts.size.height / 2f
                        )
                    )
                }
                val basket = textMeasurer.measure("🧺", TextStyle(fontSize = 40.sp))
                drawText(
                    basket,
                    topLeft = Offset(
                        basketX * size.width - basket.size.width / 2f,
                        size.height * 0.9f - basket.size.height / 2f
                    )
                )
            }
            if (over || won) {
                OverlayMessage(
                    if (won) "Gagné ! 🎉" else "Perdu !",
                    if (won) "25 fruits attrapés" else "Score : $caught cibles",
                    onRestart = { reset() }
                )
            }
        }
    }
}
