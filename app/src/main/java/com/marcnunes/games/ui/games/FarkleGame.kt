package com.marcnunes.games.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import kotlin.random.Random

private val DICE_FACES = listOf("⚀", "⚁", "⚂", "⚃", "⚄", "⚅")

private fun scoreOf(values: List<Int>): Int {
    if (values.isEmpty()) return 0
    val counts = IntArray(7)
    values.forEach { counts[it]++ }
    var score = 0
    if ((1..6).all { counts[it] >= 1 }) return 1500
    val pairs = (1..6).count { counts[it] == 2 }
    if (pairs == 3 && counts.sum() == 6) return 1500
    for (n in 1..6) {
        var c = counts[n]
        if (c >= 3) {
            val base = if (n == 1) 1000 else n * 100
            score += base shl (c - 3).coerceAtMost(3)
            c %= 3
        }
        if (n == 1) score += c * 100
        if (n == 5) score += c * 50
    }
    return score
}

@Composable
fun FarkleGame(onBack: () -> Unit) {
    var dice by remember { mutableStateOf(List(6) { 0 }) }
    var locked by remember { mutableStateOf(listOf<Int>()) }
    var selected by remember { mutableStateOf(setOf<Int>()) }
    var rolled by remember { mutableStateOf(false) }
    var turnScore by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var turns by remember { mutableIntStateOf(1) }
    var message by remember { mutableStateOf("Lance les dés !") }
    var won by remember { mutableStateOf(false) }

    fun roll() {
        val count = 6 - locked.size
        if (count <= 0) {
            locked = emptyList()
            return
        }
        dice = List(6) { i -> if (i < locked.size) locked[i] else Random.nextInt(1, 7) }
        selected = emptySet()
        rolled = true
        val remaining = dice.drop(locked.size)
        if (scoreOf(remaining) == 0) {
            message = "💥 Farkle ! Tour perdu"
            turnScore = 0
            locked = emptyList()
            turns++
            rolled = false
            dice = List(6) { 0 }
        } else {
            message = "Sélectionne les dés qui marquent"
        }
    }

    fun keep() {
        val chosen = selected.map { dice[locked.size + it] }
        val s = scoreOf(chosen)
        if (s == 0) {
            message = "Cette sélection ne marque rien"
            return
        }
        turnScore += s
        locked = locked + chosen
        selected = emptySet()
        if (locked.size == 6) {
            message = "🔥 Dés chauds ! Relance les 6"
            locked = emptyList()
            rolled = false
        } else {
            message = "$turnScore pts ce tour — relance ou garde"
        }
    }

    fun bank() {
        if (turnScore == 0) return
        total += turnScore
        if (total >= 1000) {
            won = true
        } else {
            message = "Banque ! $total pts en $turns tours"
        }
        turnScore = 0
        locked = emptyList()
        rolled = false
        dice = List(6) { 0 }
        turns++
    }

    fun reset() {
        dice = List(6) { 0 }
        locked = emptyList()
        selected = emptySet()
        rolled = false
        turnScore = 0
        total = 0
        turns = 1
        message = "Lance les dés !"
        won = false
    }

    GameShell(title = "Farkle", emoji = "🎲", onBack = onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Objectif : 1000 pts en un minimum de tours", color = Color(0xFF9AA0C7), fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Tour", color = Color(0xFF9AA0C7), fontSize = 11.sp)
                    Text("$turnScore", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total", color = Color(0xFF9AA0C7), fontSize = 11.sp)
                    Text("$total", color = Color(0xFF37E2A9), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
            dice.forEachIndexed { i, value ->
                val isLocked = i < locked.size
                val faceIdx = if (value in 1..6) value - 1 else 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isLocked) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color(0xFF262B52), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔒", fontSize = 18.sp)
                        }
                        Text(
                            "  dé gardé : ${DICE_FACES[faceIdx]}  (valeur $value)",
                            color = Color(0xFF9AA0C7),
                            fontSize = 16.sp,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    } else if (value in 1..6) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(
                                    if (i - locked.size in selected) Color(0xFF7C5CFF) else Color(0xFF1B1F3B),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    val idx = i - locked.size
                                    selected = if (idx in selected) selected - idx else selected + idx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(DICE_FACES[faceIdx], fontSize = 36.sp, color = Color.White)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(Color(0xFF141838), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("·", fontSize = 30.sp, color = Color(0xFF3A4070))
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(message, color = Color(0xFF9AA0C7), fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { roll() },
                    enabled = !rolled || scoreOf(selected.map { dice[locked.size + it] }) > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C5CFF))
                ) { Text(if (rolled) "Relancer (${6 - locked.size})" else "Lancer", color = Color.White) }
                Button(
                    onClick = { keep() },
                    enabled = rolled && scoreOf(selected.map { dice[locked.size + it] }) > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF37E2A9))
                ) { Text("Scorer", color = Color(0xFF06301F)) }
                Button(
                    onClick = { bank() },
                    enabled = turnScore > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD34D))
                ) { Text("Encaisser", color = Color(0xFF3D3200)) }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "1 = 100 · 5 = 50 · brelan = n×100 (111 = 1000) · suites et paires = 1500",
                color = Color(0xFF5A6089),
                fontSize = 11.sp
            )
        }
        if (won) {
            OverlayMessage("🏆 Gagné !", "1000 pts en $turns tours", onRestart = { reset() })
        }
    }
}
