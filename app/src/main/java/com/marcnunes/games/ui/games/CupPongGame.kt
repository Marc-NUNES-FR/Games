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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.marcnunes.games.ui.GameLoop
import com.marcnunes.games.ui.GameShell
import com.marcnunes.games.ui.OverlayMessage
import com.marcnunes.games.ui.ScoreBar
import kotlin.math.hypot

private fun cupPositions(): List<Offset> {
    val list = mutableListOf<Offset>()
    val rows = listOf(4, 3, 2, 1)
    rows.forEachIndexed { r, n ->
        val y = 0.14f + r * 0.1f
        for (i in 0 until n) {
            val x = 0.5f + (i - (n - 1) / 2f) * 0.13f
            list.add(Offset(x, y))
        }
    }
    return list
}

@Composable
fun CupPongGame(onBack: () -> Unit) {
    var cups by remember { mutableStateOf(cupPositions()) }
    var ball by remember { mutableStateOf(Offset(0.5f, 0.9f)) }
    var vel by remember { mutableStateOf(Offset(0f, 0f)) }
    var moving by remember { mutableStateOf(false) }
    var ballsLeft by remember { mutableIntStateOf(10) }
    var score by remember { mutableIntStateOf(0) }
    var dragStart by remember { mutableStateOf(Offset.Zero) }
    var dragNow by remember { mutableStateOf(Offset.Zero) }

    fun reset() {
        cups = cupPositions()
        ball = Offset(0.5f, 0.9f)
        vel = Offset(0f, 0f)
        moving = false
        ballsLeft = 10
        score = 0
    }

    GameLoop(running = true, key = ballsLeft) { dt ->
        if (!moving) return@GameLoop
        val secs = dt / 1000f
        var nx = ball.x + vel.x * secs
        var ny = ball.y + vel.y * secs
        var nvx = vel.x * 0.99f
        var nvy = vel.y * 0.99f
        if (nx < 0.03f) { nx = 0.03f; nvx = -nvx }
        if (nx > 0.97f) { nx = 0.97f; nvx = -nvx }
        if (ny < 0.05f) { ny = 0.05f; nvy = -nvy }
        if (ny > 0.95f) { ny = 0.95f; nvy = -nvy }
        ball = Offset(nx, ny)
        vel = Offset(nvx, nvy)
        if (hypot(nvx, nvy) < 0.05f) {
            moving = false
            val hitIdx = cups.indexOfFirst { hypot(it.x - nx, (it.y - ny) * 1.6f) < 0.055f }
            if (hitIdx >= 0) {
                cups = cups.toMutableList().apply { removeAt(hitIdx) }
                score++
            }
            ball = Offset(0.5f, 0.9f)
        }
    }

    GameShell(title = "Cup Pong", emoji = "🥤", onBack = onBack) {
        ScoreBar("Gobelets" to "${cups.size}", "Balles" to "$ballsLeft", "Score" to "$score")
        Box(Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .pointerInput(ballsLeft) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (!moving) {
                                    dragStart = offset
                                    dragNow = offset
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                if (!moving) dragNow = change.position
                            },
                            onDragEnd = {
                                if (!moving && ballsLeft > 0) {
                                    val dx = (dragNow.x - dragStart.x) / size.width
                                    val dy = (dragNow.y - dragStart.y) / size.height
                                    if (dy < -0.03f || hypot(dx, dy) > 0.03f) {
                                        vel = Offset(dx * 2.2f, dy * 2.2f)
                                        moving = true
                                        ballsLeft--
                                    }
                                }
                            }
                        )
                    }
            ) {
                drawRect(Color(0xFF16204A))
                cups.forEach { cup ->
                    drawCircle(
                        Color(0xFFFF5C8A),
                        radius = size.width * 0.055f,
                        center = Offset(cup.x * size.width, cup.y * size.height)
                    )
                    drawCircle(
                        Color.White,
                        radius = size.width * 0.055f,
                        center = Offset(cup.x * size.width, cup.y * size.height),
                        style = Stroke(width = 5f)
                    )
                }
                drawCircle(
                    Color.White,
                    radius = size.width * 0.028f,
                    center = Offset(ball.x * size.width, ball.y * size.height)
                )
                if (dragNow != dragStart && !moving) {
                    drawLine(
                        Color(0x88FFFFFF),
                        start = Offset(ball.x * size.width, ball.y * size.height),
                        end = dragNow,
                        strokeWidth = 4f
                    )
                }
            }
            if (ballsLeft <= 0 && !moving) {
                OverlayMessage(
                    if (score >= 5) "Bravo ! 🎉" else "Terminé !",
                    "$score gobelets touchés",
                    onRestart = { reset() }
                )
            }
        }
    }
}
