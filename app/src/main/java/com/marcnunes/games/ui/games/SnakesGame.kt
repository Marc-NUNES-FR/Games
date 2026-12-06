package com.marcnunes.games.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import kotlin.math.abs
import kotlin.random.Random

private const val COLS = 15
private const val ROWS = 20

private data class Pt(val x: Int, val y: Int)

@Composable
fun SnakesGame(onBack: () -> Unit) {
    var snake by remember { mutableStateOf(listOf(Pt(7, 10), Pt(7, 11), Pt(7, 12))) }
    var dir by remember { mutableStateOf(Pt(0, -1)) }
    var pendingDir by remember { mutableStateOf(Pt(0, -1)) }
    var food by remember { mutableStateOf(Pt(7, 5)) }
    var alive by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }
    var acc by remember { mutableFloatStateOf(0f) }
    var speed by remember { mutableFloatStateOf(130f) }
    val textMeasurer = rememberTextMeasurer()

    fun reset() {
        snake = listOf(Pt(7, 10), Pt(7, 11), Pt(7, 12))
        dir = Pt(0, -1)
        pendingDir = Pt(0, -1)
        food = Pt(7, 5)
        alive = true
        score = 0
        speed = 130f
    }

    fun step() {
        dir = pendingDir
        val head = snake.first()
        val nh = Pt((head.x + dir.x + COLS) % COLS, (head.y + dir.y + ROWS) % ROWS)
        if (snake.dropLast(1).contains(nh)) {
            alive = false
            return
        }
        snake = listOf(nh) + snake
        if (nh == food) {
            score++
            speed = (speed - 4f).coerceAtLeast(60f)
            var nf: Pt
            do {
                nf = Pt(Random.nextInt(COLS), Random.nextInt(ROWS))
            } while (snake.contains(nf))
            food = nf
        } else {
            snake = snake.dropLast(1)
        }
    }

    GameLoop(running = alive, key = score) { dt ->
        acc += dt
        if (acc >= speed) {
            acc = 0f
            step()
        }
    }

    GameShell(title = "Snakes", emoji = "🐍", onBack = onBack) {
        ScoreBar("Pommes" to "$score", "Longueur" to "${snake.size}")
        Box(Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, amount ->
                            change.consume()
                            if (abs(amount.x) > abs(amount.y)) {
                                if (amount.x > 0 && dir.x == 0) pendingDir = Pt(1, 0)
                                else if (amount.x < 0 && dir.x == 0) pendingDir = Pt(-1, 0)
                            } else {
                                if (amount.y > 0 && dir.y == 0) pendingDir = Pt(0, 1)
                                else if (amount.y < 0 && dir.y == 0) pendingDir = Pt(0, -1)
                            }
                        }
                    }
            ) {
                val cell = size.width / COLS
                drawRect(Color(0xFF141838))
                for (i in 0 until COLS step 2) {
                    for (j in 0 until ROWS step 2) {
                        drawRect(
                            Color(0xFF1B1F3B),
                            topLeft = Offset(i * cell, j * cell),
                            size = Size(cell, cell)
                        )
                    }
                }
                val foodIcon = textMeasurer.measure("🍎", TextStyle(fontSize = 18.sp))
                drawText(
                    foodIcon,
                    topLeft = Offset(
                        food.x * cell + cell / 2f - foodIcon.size.width / 2f,
                        food.y * cell + cell / 2f - foodIcon.size.height / 2f
                    )
                )
                snake.forEachIndexed { i, p ->
                    drawRoundRect(
                        if (i == 0) Color(0xFF2ED573) else Color(0xFF1F9E52),
                        topLeft = Offset(p.x * cell + 1f, p.y * cell + 1f),
                        size = Size(cell - 2f, cell - 2f),
                        cornerRadius = CornerRadius(cell * 0.25f)
                    )
                }
            }
            if (!alive) {
                OverlayMessage("Game Over", "Pommes mangées : $score", onRestart = { reset() })
            }
        }
    }
}
