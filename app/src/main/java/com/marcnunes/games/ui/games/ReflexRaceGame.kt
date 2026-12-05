package com.marcnunes.games.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcnunes.games.ui.GameShell
import com.marcnunes.games.ui.ScoreBar
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val ROUNDS = 5

@Composable
fun ReflexRaceGame(onBack: () -> Unit) {
    var phase by remember { mutableStateOf("idle") }
    var round by remember { mutableIntStateOf(1) }
    var times by remember { mutableStateOf(listOf<Long>()) }
    var goAt by remember { mutableLongStateOf(0L) }

    LaunchedEffect(phase) {
        if (phase == "waiting") {
            delay(Random.nextLong(1000, 3000))
            goAt = System.currentTimeMillis()
            phase = "go"
        }
    }

    fun onTap() {
        when (phase) {
            "idle" -> { round = 1; times = emptyList(); phase = "waiting" }
            "waiting" -> {
                times = times + 999L
                phase = "early"
            }
            "go" -> {
                times = times + (System.currentTimeMillis() - goAt)
                if (round >= ROUNDS) phase = "done" else { round++; phase = "waiting" }
            }
            "early", "done" -> phase = "idle"
        }
    }

    GameShell(title = "Reflex Race", emoji = "⚡", onBack = onBack) {
        val best = times.filter { it < 900 }.minOrNull()
        val avg = times.filter { it < 900 }.takeIf { it.isNotEmpty() }?.average()?.toInt()
        ScoreBar(
            "Manche" to "$round/$ROUNDS",
            "Record" to (best?.let { "${it} ms" } ?: "-"),
            "Moyenne" to (avg?.let { "${it} ms" } ?: "-")
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp)
                .background(
                    when (phase) {
                        "go" -> Color(0xFF2ED573)
                        "waiting" -> Color(0xFFE04040)
                        "early" -> Color(0xFFFF9F43)
                        "done" -> Color(0xFF7C5CFF)
                        else -> Color(0xFF1B1F3B)
                    },
                    RoundedCornerShape(20.dp)
                )
                .clickable { onTap() }
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val (big, small) = when (phase) {
                    "idle" -> "⚡" to "Touche pour commencer"
                    "waiting" -> "Attends..." to "Passe au vert = TAP !"
                    "go" -> "TAP !" to ""
                    "early" -> "Trop tôt ! 😅" to "Pénalité +999 ms — touche pour continuer"
                    "done" -> "🏁" to "Terminé ! Touche pour rejouer"
                    else -> "" to ""
                }
                Text(big, fontSize = 44.sp, fontWeight = FontWeight.Black, color = Color.White)
                if (small.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(small, fontSize = 16.sp, color = Color.White.copy(alpha = 0.85f))
                }
                if (phase == "done") {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        times.joinToString(" ms, ") { it.toString() } + " ms",
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}
