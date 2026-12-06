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
import com.marcnunes.games.ui.OverlayMessage
import com.marcnunes.games.ui.ScoreBar
import kotlinx.coroutines.delay

private val TOPPINGS = listOf("🍅", "🧀", "🍄", "🫑")
private val TOPPING_COLORS = listOf(Color(0xFFE04040), Color(0xFFFFD34D), Color(0xFFB478FF), Color(0xFF37E2A9))

@Composable
fun PizzaMemoryGame(onBack: () -> Unit) {
    var sequence by remember { mutableStateOf(listOf<Int>()) }
    var playerStep by remember { mutableIntStateOf(0) }
    var litIndex by remember { mutableIntStateOf(-1) }
    var phase by remember { mutableStateOf("show") }
    var level by remember { mutableIntStateOf(0) }

    fun nextLevel() {
        sequence = sequence + kotlin.random.Random.nextInt(4)
        playerStep = 0
        level = sequence.size
        phase = "show"
    }

    LaunchedEffect(Unit) { nextLevel() }

    LaunchedEffect(phase, sequence) {
        if (phase == "show") {
            delay(600)
            sequence.forEach { idx ->
                litIndex = idx
                delay(450)
                litIndex = -1
                delay(180)
            }
            phase = "input"
        }
    }

    fun press(idx: Int) {
        if (phase != "input") return
        litIndex = idx
        if (sequence[playerStep] == idx) {
            playerStep++
            if (playerStep >= sequence.size) {
                phase = "show"
            }
        } else {
            phase = "over"
        }
    }

    LaunchedEffect(litIndex) {
        if (litIndex >= 0 && phase == "input") {
            delay(200)
            litIndex = -1
        }
    }

    fun reset() {
        sequence = emptyList()
        level = 0
        phase = "show"
        playerStep = 0
        nextLevel()
    }

    GameShell(title = "Pizza Memory", emoji = "🍕", onBack = onBack) {
        ScoreBar("Niveau" to "$level", "Étape" to "$playerStep/$level")
        Box(Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🍕", fontSize = 56.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    when (phase) {
                        "show" -> "Regarde la commande..."
                        "input" -> "Repete la commande !"
                        else -> ""
                    },
                    color = Color(0xFF9AA0C7),
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(24.dp))
                for (r in 0 until 2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (c in 0 until 2) {
                            val idx = r * 2 + c
                            val lit = litIndex == idx
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .background(
                                        if (lit) TOPPING_COLORS[idx] else TOPPING_COLORS[idx].copy(alpha = 0.25f),
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clickable { press(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(TOPPINGS[idx], fontSize = 38.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
            if (phase == "over") {
                OverlayMessage("Raté !", "Niveau atteint : $level", onRestart = { reset() })
            }
        }
    }
}
