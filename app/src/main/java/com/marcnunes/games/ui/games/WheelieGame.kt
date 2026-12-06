package com.marcnunes.games.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WheelieGame(onBack: () -> Unit) {
    var holding by remember { mutableStateOf(false) }
    var angle by remember { mutableFloatStateOf(0f) }
    var distance by remember { mutableFloatStateOf(0f) }
    var speed by remember { mutableFloatStateOf(14f) }
    var over by remember { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()

    fun reset() {
        angle = 0f
        distance = 0f
        speed = 14f
        over = false
        holding = false
    }

    GameLoop(running = !over) { dt ->
        val secs = dt / 1000f
        if (holding) angle += 60f * secs else angle -= 80f * secs
        angle = angle.coerceIn(0f, 95f)
        if (angle >= 95f) over = true
        if (angle in 25f..65f) {
            distance += speed * secs
            speed = (speed + 0.4f * secs).coerceAtMost(40f)
        }
    }

    GameShell(title = "Wheelie", emoji = "🏍️", onBack = onBack) {
        ScoreBar("Distance" to "${distance.toInt()} m", "Vitesse" to "${speed.toInt()} km/h")
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(10.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            if (!over) {
                                holding = true
                                try {
                                    awaitRelease()
                                } finally {
                                    holding = false
                                }
                            }
                        }
                    )
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Color(0xFF141838))
                drawRect(
                    Color(0xFF262B52),
                    topLeft = Offset(0f, size.height * 0.75f),
                    size = Size(size.width, size.height * 0.25f)
                )
                val cx = size.width / 2f
                val cy = size.height * 0.55f
                val radius = size.minDimension * 0.32f
                drawCircle(Color(0xFF1B1F3B), radius = radius, center = Offset(cx, cy))
                for (a in 0..90 step 15) {
                    val rad = Math.toRadians((180 + a).toDouble())
                    val col = if (a in 25..65) Color(0xFF37E2A9) else Color(0xFF5A6089)
                    drawLine(
                        col,
                        start = Offset(
                            cx + (radius - 14f) * cos(rad).toFloat(),
                            cy + (radius - 14f) * sin(rad).toFloat()
                        ),
                        end = Offset(cx + radius * cos(rad).toFloat(), cy + radius * sin(rad).toFloat()),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                }
                val needle = Math.toRadians((180 + angle).toDouble())
                drawLine(
                    Color(0xFFFF5C8A),
                    start = Offset(cx, cy),
                    end = Offset(
                        cx + (radius - 24f) * cos(needle).toFloat(),
                        cy + (radius - 24f) * sin(needle).toFloat()
                    ),
                    strokeWidth = 8f,
                    cap = StrokeCap.Round
                )
                val bike = textMeasurer.measure("🏍️", TextStyle(fontSize = 44.sp))
                drawText(
                    bike,
                    topLeft = Offset(
                        cx - bike.size.width / 2f,
                        size.height * 0.75f - bike.size.height + 10f
                    )
                )
                val hint = textMeasurer.measure(
                    if (over) "" else "Maintiens pour lever la roue — garde le vert",
                    TextStyle(fontSize = 13.sp, color = Color(0xFF9AA0C7))
                )
                drawText(hint, topLeft = Offset(cx - hint.size.width / 2f, size.height * 0.94f))
            }
            if (over) {
                OverlayMessage("Crash ! 💥", "Distance : ${distance.toInt()} m", onRestart = { reset() })
            }
        }
    }
}
