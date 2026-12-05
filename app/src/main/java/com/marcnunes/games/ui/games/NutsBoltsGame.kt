package com.marcnunes.games.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcnunes.games.ui.GameShell
import com.marcnunes.games.ui.OverlayMessage
import kotlin.random.Random

private val NUT_COLORS = listOf(
    Color(0xFFE04040), Color(0xFFFFD34D),
    Color(0xFF37E2A9), Color(0xFF4DA3FF), Color(0xFFB478FF)
)

@Composable
fun NutsBoltsGame(onBack: () -> Unit) {
    var bolts by remember { mutableStateOf(listOf<List<Int>>()) }
    var selected by remember { mutableIntStateOf(-1) }
    var moves by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }

    fun newGame() {
        val pool = (0 until 4).flatMap { c -> List(4) { c } }.shuffled()
        var split: List<List<Int>>
        do {
            split = pool.shuffled().chunked(4)
        } while (split.any { s -> s.size == 4 && s.distinct().size == 1 })
        bolts = split
        selected = -1
        moves = 0
        won = false
    }

    LaunchedEffect(Unit) { newGame() }

    fun isSolved(): Boolean =
        bolts.all { b -> b.isEmpty() || (b.size == 4 && b.distinct().size == 1) }

    fun tap(boltIndex: Int) {
        if (won) return
        if (selected == -1) {
            if (bolts[boltIndex].isNotEmpty()) selected = boltIndex
            return
        }
        if (selected == boltIndex) {
            selected = -1
            return
        }
        val src = bolts[selected]
        val dst = bolts[boltIndex]
        val top = src.last()
        if (dst.size < 4 && (dst.isEmpty() || dst.last() == top)) {
            val newBolts = bolts.toMutableList()
            newBolts[selected] = src.dropLast(1)
            newBolts[boltIndex] = dst + top
            bolts = newBolts
            moves++
        }
        selected = -1
        if (isSolved()) won = true
    }

    GameShell(title = "Nuts and Bolts", emoji = "🔩", onBack = onBack) {
        Text(
            "Trie les écrous par couleur — 4 max par boulon",
            color = Color(0xFF9AA0C7),
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        Box(Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Coups : $moves", color = Color.White, fontSize = 15.sp)
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    bolts.forEachIndexed { bi, stack ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Column(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(210.dp)
                                    .background(
                                        if (bi == selected) Color(0xFF3A4070) else Color(0xFF1B1F3B),
                                        RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
                                    )
                                    .clickable { tap(bi) }
                                    .padding(4.dp),
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                stack.forEach { colorIdx ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .padding(vertical = 2.dp)
                                            .background(NUT_COLORS[colorIdx], CircleShape)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("🔩", fontSize = 20.sp)
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    "Le dessus va sur une même couleur ou un boulon vide",
                    color = Color(0xFF5A6089),
                    fontSize = 11.sp
                )
            }
            if (won) {
                OverlayMessage("Trié ! 🎉", "$moves coups", onRestart = { newGame() })
            }
        }
    }
}
