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
import androidx.compose.ui.unit.dp
import com.marcnunes.games.ui.GameLoop
import com.marcnunes.games.ui.GameShell
import com.marcnunes.games.ui.ScoreBar
import kotlin.math.hypot
import kotlin.random.Random

@Composable
fun BasketballHoopsGame(onBack: () -> Unit) {
    var ball by remember { mutableStateOf(Offset(0.3f, 0.85f)) }
    var vel by remember { mutableStateOf(Offset(0f, 0f)) }
    var flying by remember { mutableStateOf(false) }
    var hoopY by remember { mutableFloatStateOf(0.3f) }
    var score by remember { mutableIntStateOf(0) }
    var scoredThisShot by remember { mutableStateOf(false) }
    var dragStart by remember { mutableStateOf(Offset.Zero) }
    var dragNow by remember { mutableStateOf(Offset.Zero) }

    fun resetShot() {
        ball = Offset(0.3f, 0.85f)
        vel = Offset(0f, 0f)
        flying = false
        scoredThisShot = false
    }

    GameLoop(running = true) { dt ->
        if (!flying) return@GameLoop
        val secs = dt / 1000f
        var nx = ball.x + vel.x * secs
        var ny = ball.y + vel.y * secs
        var nvx = vel.x
        var nvy = vel.y + 0.9f * secs
        if (nx < 0.03f) { nx = 0.03f; nvx = -nvx }
        if (nx > 0.97f) { nx = 0.97f; nvx = -nvx }
        if (ny < 0.08f) { ny = 0.08f; nvy = -nvy * 0.6f }
        val rimLeft = 0.62f
        val rimRight = 0.82f
        if (!scoredThisShot && ny >= hoopY && ball.y < hoopY && nx > rimLeft && nx < rimRight) {
            score++
            hoopY = 0.18f + Random.nextFloat() * 0.3f
            resetShot()
            return@GameLoop
        }
        ball = Offset(nx, ny)
        vel = Offset(nvx, nvy)
        if (ny > 1.1f) {
            resetShot()
        }
    }

    GameShell(title = "Basketball Hoops", emoji = "🏀", onBack = onBack) {
        ScoreBar("Paniers" to "$score", "Cible" to "↕ mobile")
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(10.dp)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            if (!flying) {
                                dragStart = offset
                                dragNow = offset
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            if (!flying) dragNow = change.position
                        },
                        onDragEnd = {
                            if (!flying) {
                                val dx = (dragNow.x - dragStart.x) / size.width
                                val dy = (dragNow.y - dragStart.y) / size.height
                                if (hypot(dx, dy) > 0.03f) {
                                    vel = Offset(dx * 1.6f, dy * 1.6f)
                                    flying = true
                                }
                            }
                        }
                    )
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Color(0xFF16204A))
                val rimLeft = 0.62f
                val rimRight = 0.82f
                drawRect(
                    Color(0xFF8B5A2B),
                    topLeft = Offset(size.width * 0.86f, size.height * (hoopY - 0.12f)),
                    size = Size(size.width * 0.1f, size.height * 0.24f)
                )
                drawLine(
                    Color(0xFFFF5C8A),
                    start = Offset(rimLeft * size.width, hoopY * size.height),
                    end = Offset(rimRight * size.width, hoopY * size.height),
                    strokeWidth = 8f
                )
                drawCircle(
                    Color(0xFFFF9F43),
                    radius = size.width * 0.035f,
                    center = Offset(ball.x * size.width, ball.y * size.height)
                )
                if (!flying && dragNow != dragStart) {
                    drawLine(
                        Color(0x66FFFFFF),
                        start = Offset(ball.x * size.width, ball.y * size.height),
                        end = dragNow,
                        strokeWidth = 4f
                    )
                }
            }
        }
    }
}
