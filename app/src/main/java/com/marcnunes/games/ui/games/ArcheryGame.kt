package com.marcnunes.games.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import com.marcnunes.games.ui.ScoreBar
import kotlinx.coroutines.isActive
import androidx.compose.runtime.withFrameMillis
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun ArcheryGame(onBack: () -> Unit) {
    var targetY by remember { mutableFloatStateOf(0.5f) }
    var targetDir by remember { mutableFloatStateOf(1f) }
    var power by remember { mutableFloatStateOf(0f) }
    var powerDir by remember { mutableFloatStateOf(1f) }
    var charging by remember { mutableStateOf(false) }
    var wind by remember { mutableFloatStateOf(0f) }
    var arrowY by remember { mutableStateOf(0.5f) }
    var arrowX by remember { mutableFloatStateOf(0.08f) }
    var flying by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var arrowsLeft by remember { mutableIntStateOf(10) }
    var lastHit by remember { mutableStateOf("") }
    val textMeasurer = rememberTextMeasurer()

    LaunchedEffect(flying) {
        if (flying) {
            while (isActive && arrowX < 0.82f) {
                withFrameMillis { }
                arrowX += 0.03f
                arrowY += wind * 0.04f
            }
            if (arrowX >= 0.82f) {
                val diff = abs(arrowY - targetY)
                val pts = when {
                    diff < 0.035f -> 50
                    diff < 0.07f -> 25
                    diff < 0.11f -> 10
                    else -> 0
                }
                score += pts
                lastHit = if (pts > 0) "+$pts" else "Raté !"
                arrowsLeft--
            }
            flying = false
            arrowX = 0.08f
            arrowY = 0.5f
            wind = (Random.nextFloat() * 2f - 1f) * 0.6f
        }
    }

    GameLoop(running = true) { dt ->
        val secs = dt / 1000f
        targetY += targetDir * 0.25f * secs
        if (targetY > 0.85f) { targetY = 0.85f; targetDir = -1f }
        if (targetY < 0.15f) { targetY = 0.15f; targetDir = 1f }
        if (charging) {
            power += powerDir * 1.4f * secs
            if (power > 1f) { power = 1f; powerDir = -1f }
            if (power < 0.15f && powerDir < 0) { powerDir = 1f }
        }
    }

    GameShell(title = "Archery", emoji = "🏹", onBack = onBack) {
        ScoreBar("Score" to "$score", "Flèches" to "$arrowsLeft", "Dernier" to lastHit)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(10.dp)
                .pointerInput(flying, arrowsLeft) {
                    detectTapGestures(
                        onPress = {
                            if (!flying && arrowsLeft > 0) {
                                charging = true
                                power = 0f
                                powerDir = 1f
                                try {
                                    awaitRelease()
                                } finally {
                                    charging = false
                                    flying = true
                                    arrowY = 0.5f + (0.5f - power) * 0.5f
                                }
                            }
                        }
                    )
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Color(0xFF16204A))
                val tx = size.width * 0.85f
                val ty = targetY * size.height
                val tr = size.width * 0.11f
                drawCircle(Color.White, radius = tr, center = Offset(tx, ty))
                drawCircle(Color(0xFFE04040), radius = tr * 0.66f, center = Offset(tx, ty))
                drawCircle(Color(0xFFFFD34D), radius = tr * 0.33f, center = Offset(tx, ty))
                if (flying) {
                    drawLine(
                        Color.White,
                        start = Offset(arrowX * size.width, arrowY * size.height),
                        end = Offset(arrowX * size.width + 40f, arrowY * size.height),
                        strokeWidth = 5f
                    )
                }
                drawLine(
                    Color(0xFF9AA0C7),
                    start = Offset(0f, size.height * 0.5f),
                    end = Offset(size.width * 0.1f, size.height * 0.5f),
                    strokeWidth = 3f
                )
                val bow = textMeasurer.measure("🏹", TextStyle(fontSize = 36.sp))
                drawText(
                    bow,
                    topLeft = Offset(
                        size.width * 0.02f,
                        size.height * 0.5f - bow.size.height / 2f
                    )
                )
                val pBarW = size.width * 0.4f
                drawRect(
                    Color(0xFF1B1F3B),
                    topLeft = Offset(size.width * 0.3f, size.height * 0.93f),
                    size = Size(pBarW, size.height * 0.025f)
                )
                drawRect(
                    Color(0xFF37E2A9),
                    topLeft = Offset(size.width * 0.3f, size.height * 0.93f),
                    size = Size(pBarW * power, size.height * 0.025f)
                )
            }
        }
    }
}
