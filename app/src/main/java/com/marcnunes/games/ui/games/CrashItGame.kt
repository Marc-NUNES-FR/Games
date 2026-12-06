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
import androidx.compose.ui.unit.dp
import com.marcnunes.games.ui.GameLoop
import com.marcnunes.games.ui.GameShell
import com.marcnunes.games.ui.OverlayMessage
import com.marcnunes.games.ui.ScoreBar
import kotlin.math.abs
import kotlin.random.Random

private const val BRICK_COLS = 7
private const val BRICK_ROWS = 5
private val BRICK_COLORS = listOf(
    Color(0xFFE04040), Color(0xFFFFD34D), Color(0xFF37E2A9),
    Color(0xFF4DA3FF), Color(0xFFB478FF)
)

@Composable
fun CrashItGame(onBack: () -> Unit) {
    var bricks by remember { mutableStateOf(Array(BRICK_ROWS) { IntArray(BRICK_COLS) { 1 } }) }
    var paddleX by remember { mutableStateOf(0.5f) }
    var ball by remember { mutableStateOf(Offset(0.5f, 0.7f)) }
    var vel by remember { mutableStateOf(Offset(0.25f, -0.35f)) }
    var lives by remember { mutableIntStateOf(3) }
    var score by remember { mutableIntStateOf(0) }
    var over by remember { mutableStateOf(false) }
    var won by remember { mutableStateOf(false) }

    fun reset() {
        bricks = Array(BRICK_ROWS) { IntArray(BRICK_COLS) { 1 } }
        paddleX = 0.5f
        ball = Offset(0.5f, 0.7f)
        vel = Offset(0.25f, -0.35f)
        lives = 3
        score = 0
        over = false
        won = false
    }

    GameLoop(running = !over && !won) { dt ->
        val secs = dt / 1000f
        var nx = ball.x + vel.x * secs
        var ny = ball.y + vel.y * secs
        var nvx = vel.x
        var nvy = vel.y
        if (nx < 0.02f) { nx = 0.02f; nvx = -nvx }
        if (nx > 0.98f) { nx = 0.98f; nvx = -nvx }
        if (ny < 0.08f) { ny = 0.08f; nvy = -nvy }
        if (ny > 0.95f) {
            lives--
            if (lives <= 0) over = true
            nx = 0.5f; ny = 0.7f
            nvx = if (Random.nextBoolean()) 0.25f else -0.25f
            nvy = -0.35f
        }
        if (ny > 0.9f && ny < 0.95f && abs(nx - paddleX) < 0.09f && nvy > 0) {
            nvy = -abs(nvy)
            nvx = (nvx + (nx - paddleX) * 1.4f).coerceIn(-0.5f, 0.5f)
        }
        val bw = 0.98f / BRICK_COLS
        val bh = 0.1f
        val b = bricks.map { it.copyOf() }
        var hit = false
        for (r in 0 until BRICK_ROWS) {
            for (c in 0 until BRICK_COLS) {
                if (b[r][c] == 0 || hit) continue
                val top = 0.09f + r * bh
                val left = 0.01f + c * bw
                if (nx > left && nx < left + bw * 0.97f && ny > top && ny < top + bh * 0.9f) {
                    b[r][c] = 0
                    hit = true
                    score += 10
                    if (nx < left + bw * 0.1f || nx > left + bw * 0.87f) nvx = -nvx else nvy = -nvy
                }
            }
        }
        if (hit) {
            bricks = b.toTypedArray()
            if (bricks.all { row -> row.all { it == 0 } }) won = true
        }
        ball = Offset(nx, ny)
        vel = Offset(nvx, nvy)
    }

    GameShell(title = "Crash It", emoji = "🧱", onBack = onBack) {
        ScoreBar("Score" to "$score", "Vies" to "❤".repeat(lives.coerceAtLeast(0)))
        Box(Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDrag = { change, amount ->
                                change.consume()
                                paddleX = (paddleX + amount.x / size.width).coerceIn(0.09f, 0.91f)
                            }
                        )
                    }
            ) {
                drawRect(Color(0xFF141838))
                val bw = size.width * (0.98f / BRICK_COLS)
                val bh = size.height * 0.1f
                for (r in 0 until BRICK_ROWS) {
                    for (c in 0 until BRICK_COLS) {
                        if (bricks[r][c] == 0) continue
                        drawRoundRect(
                            BRICK_COLORS[r % BRICK_COLORS.size],
                            topLeft = Offset(c * bw + size.width * 0.01f, 0.09f * size.height + r * bh),
                            size = Size(bw * 0.95f, bh * 0.85f),
                            cornerRadius = CornerRadius(8f)
                        )
                    }
                }
                drawRoundRect(
                    Color.White,
                    topLeft = Offset((paddleX - 0.09f) * size.width, size.height * 0.92f),
                    size = Size(size.width * 0.18f, size.height * 0.018f),
                    cornerRadius = CornerRadius(10f)
                )
                drawCircle(
                    Color(0xFFFFD34D),
                    radius = size.width * 0.018f,
                    center = Offset(ball.x * size.width, ball.y * size.height)
                )
            }
            if (over || won) {
                OverlayMessage(
                    if (won) "Gagné ! 🎉" else "Perdu !",
                    "Score : $score",
                    onRestart = { reset() }
                )
            }
        }
    }
}
