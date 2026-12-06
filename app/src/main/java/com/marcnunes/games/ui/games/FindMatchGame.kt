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
import kotlin.random.Random

@Composable
fun FindMatchGame(onBack: () -> Unit) {
    val emojis = listOf("🐶", "🐱", "🦊", "🐼", "🐸", "🐵", "🦁", "🐯")
    var cards by remember { mutableStateOf(listOf<String>()) }
    var flipped by remember { mutableStateOf(setOf<Int>()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }

    fun newGame() {
        cards = (emojis + emojis).shuffled()
        flipped = emptySet()
        matched = emptySet()
        moves = 0
        busy = false
    }

    LaunchedEffect(Unit) { newGame() }

    fun tap(i: Int) {
        if (busy || i in flipped || i in matched) return
        val newFlipped = flipped + i
        flipped = newFlipped
        if (newFlipped.size == 2) {
            moves++
            val (a, b) = newFlipped.toList()
            if (cards[a] == cards[b]) {
                matched = matched + a + b
                flipped = emptySet()
            } else {
                busy = true
            }
        }
    }

    LaunchedEffect(busy) {
        if (busy) {
            delay(700)
            flipped = emptySet()
            busy = false
        }
    }

    val won = matched.size == cards.size && cards.isNotEmpty()

    GameShell(title = "Find Match", emoji = "🃏", onBack = onBack) {
        ScoreBar("Paires" to "${matched.size / 2}/8", "Coups" to "$moves")
        Box(Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.Center
            ) {
                for (r in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0 until 4) {
                            val i = r * 4 + c
                            val revealed = i in flipped || i in matched
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.8f)
                                    .background(
                                        if (revealed) Color(0xFF262B52) else Color(0xFF7C5CFF),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { tap(i) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (revealed) {
                                    Text(cards[i], fontSize = 30.sp)
                                } else {
                                    Text("?", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            if (won) {
                OverlayMessage("Gagné ! 🎉", "$moves coups", onRestart = { newGame() })
            }
        }
    }
}
