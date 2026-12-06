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
import kotlin.random.Random

private data class GrObstacle(val x: Float, val w: Float, val h: Float, val fromFloor: Boolean)

@Composable
fun GravityRunGame(onBack: () -> Unit) {
    var obstacles by remember { mutableStateOf(listOf<GrObstacle>()) }
    var onFloor by remember { mutableStateOf(true) }
    var alive by remember { mutableStateOf(true) }
    var distance by remember { mutableFloatStateOf(0f) }
    var speed by remember { mutableFloatStateOf(0.5f) }
    var spawnTimer by remember { mutableFloatStateOf(0f) }
    var spawnGap by remember { mutableFloatStateOf(1.4f) }
    val textMeasurer = rememberTextMeasurer()

    fun reset() {
        obstacles = emptyList()
        onFloor = true
        alive = true
        distance = 0f
        speed = 0.5f
        spawnTimer = 0f
        spawnGap = 1.4f
    }

    GameLoop(running = alive) { dt ->
        val secs = dt / 1000f
        distance += speed * secs * 10f
        speed = (speed + 0.006f * secs * 60f).coerceAtMost(1.4f)
        spawnTimer += secs
        if (spawnTimer > spawnGap) {
            spawnTimer = 0f
            spawnGap = (spawnGap - 0.02f).coerceAtLeast(0.7f)
            obstacles = obstacles + GrObstacle(
                x = 1.1f,
                w = 0.05f + Random.nextFloat() * 0.06f,
                h = 0.18f + Random.nextFloat() * 0.12f,
                fromFloor = Random.nextBoolean()
            )
        }
        val kept = mutableListOf<GrObstacle>()
        for (o in obstacles) {
            val nx = o.x - speed * secs
            val overlapping = nx < 0.18f && nx + o.w > 0.08f
            val playerTop = if (onFloor) 0.75f else 0.18f
            val playerBottom = if (onFloor) 0.9f else 0.33f
            val obsTop = if (o.fromFloor) 1f - o.h else 0f
            val obsBottom = if (o.fromFloor) 1f else o.h
            val colliding = overlapping && obsTop < playerBottom && obsBottom > playerTop
            if (colliding) alive = false
            if (nx > -0.15f) kept += o.copy(x = nx)
        }
        obstacles = kept
    }

    GameShell(title = "Gravity Run", emoji = "🌀", onBack = onBack) {
        ScoreBar("Distance" to "${distance.toInt()}", "Vitesse" to "%.1f".format(speed * 100))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(10.dp)
                .pointerInput(alive) {
                    detectTapGestures { if (alive) onFloor = !onFloor }
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Color(0xFF141838))
                drawRect(
                    Color(0xFF262B52),
                    topLeft = Offset(0f, size.height * 0.9f),
                    size = Size(size.width, size.height * 0.1f)
                )
                drawRect(
                    Color(0xFF262B52),
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, size.height * 0.1f)
                )
                for (o in obstacles) {
                    val top = if (o.fromFloor) size.height * (1f - o.h) else 0.1f * size.height
                    val h = if (o.fromFloor) size.height * o.h else size.height * (o.h - 0.1f)
                    drawRoundRect(
                        Color(0xFFE04040),
                        topLeft = Offset(o.x * size.width, top),
                        size = Size(o.w * size.width, h),
                        cornerRadius = CornerRadius(12f)
                    )
                }
                val playerY = if (onFloor) size.height * 0.9f - 40f else size.height * 0.1f
                val player = textMeasurer.measure("👾", TextStyle(fontSize = 36.sp))
                drawText(
                    player,
                    topLeft = Offset(
                        size.width * 0.09f,
                        if (onFloor) playerY - player.size.height else playerY
                    )
                )
                val hint = textMeasurer.measure(
                    "Tape pour inverser la gravité",
                    TextStyle(fontSize = 13.sp, color = Color(0xFF9AA0C7))
                )
                drawText(hint, topLeft = Offset(size.width / 2f - hint.size.width / 2f, size.height * 0.47f))
            }
            if (!alive) {
                OverlayMessage("Écrasé ! 💥", "Distance : ${distance.toInt()}", onRestart = { reset() })
            }
        }
    }
}
