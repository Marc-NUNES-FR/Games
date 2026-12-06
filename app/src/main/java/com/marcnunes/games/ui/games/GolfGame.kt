package com.marcnunes.games.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import com.marcnunes.games.ui.ScoreBar
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sign

private data class GolfLevel(
    val start: Offset,
    val hole: Offset,
    val walls: List<Rect>
)

private val GOLF_LEVELS = listOf(
    GolfLevel(Offset(0.1f, 0.85f), Offset(0.85f, 0.2f), listOf(Rect(0.3f, 0.0f, 0.36f, 0.55f))),
    GolfLevel(Offset(0.1f, 0.85f), Offset(0.9f, 0.85f), listOf(Rect(0.45f, 0.25f, 0.55f, 1f))),
    GolfLevel(Offset(0.08f, 0.9f), Offset(0.9f, 0.15f), listOf(
        Rect(0.25f, 0.1f, 0.31f, 0.7f), Rect(0.6f, 0.3f, 0.66f, 1f)
    ))
)

@Composable
fun GolfGame(onBack: () -> Unit) {
    var levelIdx by remember { mutableIntStateOf(0) }
    var ball by remember { mutableStateOf(Offset(0.1f, 0.85f)) }
    var vel by remember { mutableStateOf(Offset(0f, 0f)) }
    var dragging by remember { mutableStateOf(false) }
    var dragNow by remember { mutableStateOf(Offset.Zero) }
    var strokes by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var sunk by remember { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()

    fun loadLevel(i: Int) {
        ball = GOLF_LEVELS[i].start
        vel = Offset(0f, 0f)
        strokes = 0
        sunk = false
    }

    GameShell(title = "Golf", emoji = "⛳", onBack = onBack) {
        ScoreBar(
            "Trou" to "${levelIdx + 1}/3",
            "Coups" to "$strokes",
            "Total" to "$total"
        )
        Box(Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .pointerInput(levelIdx) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                dragging = true
                                dragNow = offset
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                dragNow = change.position
                            },
                            onDragEnd = {
                                dragging = false
                                val dx = (size.width / 2f - dragNow.x) / size.width
                                val dy = (size.height / 2f - dragNow.y) / size.height
                                if (hypot(dx, dy) > 0.03f && vel == Offset(0f, 0f)) {
                                    val k = 0.09f
                                    vel = Offset(dx * k, dy * k)
                                    strokes++
                                    total++
                                }
                            }
                        )
                    }
            ) {
                val lvl = GOLF_LEVELS[levelIdx]
                drawRect(Color(0xFF1E7A46))
                lvl.walls.forEach { w ->
                    drawRect(
                        Color(0xFF8B5A2B),
                        topLeft = Offset(w.left * size.width, w.top * size.height),
                        size = Size(w.width * size.width, w.height * size.height)
                    )
                }
                drawCircle(
                    Color.Black,
                    radius = size.minDimension * 0.028f,
                    center = Offset(lvl.hole.x * size.width, lvl.hole.y * size.height)
                )
                val flag = textMeasurer.measure("🚩", TextStyle(fontSize = 24.sp))
                drawText(
                    flag,
                    topLeft = Offset(
                        lvl.hole.x * size.width - flag.size.width / 2f,
                        lvl.hole.y * size.height - flag.size.height - size.minDimension * 0.03f
                    )
                )
                drawCircle(
                    Color.White,
                    radius = size.minDimension * 0.018f,
                    center = Offset(ball.x * size.width, ball.y * size.height)
                )
                if (dragging && vel == Offset(0f, 0f)) {
                    drawLine(
                        Color(0x88FFFFFF),
                        start = Offset(ball.x * size.width, ball.y * size.height),
                        end = dragNow,
                        strokeWidth = 4f
                    )
                }
            }
        }
    }

    GameLoop(running = true, key = levelIdx) { dt ->
        if (sunk) return@GameLoop
        val lvl = GOLF_LEVELS[levelIdx]
        val secs = dt / 1000f
        val r = 0.018f
        val bounds = Rect(0.02f, 0.05f, 0.98f, 0.98f)
        var bx = ball.x + vel.x * secs
        var by = ball.y + vel.y * secs
        var nvx = vel.x
        var nvy = vel.y
        if (bx < bounds.left) { bx = bounds.left; nvx = -nvx * 0.7f }
        if (bx > bounds.right) { bx = bounds.right; nvx = -nvx * 0.7f }
        if (by < bounds.top) { by = bounds.top; nvy = -nvy * 0.7f }
        if (by > bounds.bottom) { by = bounds.bottom; nvy = -nvy * 0.7f }
        lvl.walls.forEach { w ->
            val closestX = bx.coerceIn(w.left, w.right)
            val closestY = by.coerceIn(w.top, w.bottom)
            val dx = bx - closestX
            val dy = by - closestY
            if (hypot(dx, dy) < r) {
                if (abs(dx) > abs(dy)) {
                    bx = closestX + sign(dx) * r
                    nvx = -nvx * 0.7f
                } else {
                    by = closestY + sign(dy) * r
                    nvy = -nvy * 0.7f
                }
            }
        }
        val decay = 0.75.pow(secs.toDouble())
        nvx *= decay.toFloat()
        nvy *= decay.toFloat()
        if (hypot(bx - lvl.hole.x, by - lvl.hole.y) < 0.032f && hypot(nvx, nvy) < 0.15f) {
            sunk = true
            nvx = 0f; nvy = 0f
        }
        if (hypot(nvx, nvy) < 0.004f) { nvx = 0f; nvy = 0f }
        ball = Offset(bx, by)
        vel = Offset(nvx, nvy)
    }

    LaunchedEffect(sunk) {
        if (sunk) {
            delay(1100)
            if (levelIdx + 1 < GOLF_LEVELS.size) {
                levelIdx++
                loadLevel(levelIdx)
            } else {
                total = 0
                levelIdx = 0
                loadLevel(0)
            }
        }
    }
}
