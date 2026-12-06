package com.marcnunes.games.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcnunes.games.ui.GameShell
import com.marcnunes.games.ui.OverlayMessage
import com.marcnunes.games.ui.ScoreBar
import kotlin.random.Random

private const val SP_DECKS = 8

private fun rankLabel(r: Int) = when (r) {
    1 -> "A"; 11 -> "J"; 12 -> "Q"; 13 -> "K"
    else -> r.toString()
}

@Composable
fun SpiderSolitaireGame(onBack: () -> Unit) {
    var columns by remember { mutableStateOf(listOf<List<Int>>()) }
    var stock by remember { mutableIntStateOf(0) }
    var moves by remember { mutableIntStateOf(0) }
    var completed by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var won by remember { mutableStateOf(false) }

    fun newGame() {
        val deck = (1..SP_DECKS).flatMap { (1..13).toList() }.shuffled()
        val cols = mutableListOf<MutableList<Int>>()
        var idx = 0
        repeat(10) { c ->
            val n = if (c < 4) 6 else 5
            cols.add(deck.subList(idx, idx + n).toMutableList())
            idx += n
        }
        columns = cols
        stock = 5
        moves = 0
        completed = 0
        selected = null
        won = false
    }

    LaunchedEffect(Unit) { newGame() }

    fun runValid(col: Int, start: Int): Boolean {
        val c = columns[col]
        for (i in start until c.size - 1) {
            if (c[i] != c[i + 1] + 1) return false
        }
        return true
    }

    fun removeCompleteRuns() {
        val cols = columns.map { it.toMutableList() }
        var comp = completed
        cols.forEach { c ->
            if (c.size >= 13) {
                val tail = c.takeLast(13)
                var ok = tail[0] == 13
                for (i in 0 until 12) if (tail[i] != tail[i + 1] + 1) ok = false
                if (ok) {
                    repeat(13) { c.removeAt(c.size - 1) }
                    comp++
                }
            }
        }
        completed = comp
        columns = cols
        if (completed >= 8) won = true
    }

    fun tapCard(col: Int, cardIdx: Int) {
        if (won || col >= columns.size) return
        val sel = selected
        if (sel == null) {
            if (cardIdx < columns[col].size && runValid(col, cardIdx)) selected = col to cardIdx
            return
        }
        if (sel.first == col) {
            selected = if (sel.second == cardIdx) null
            else if (cardIdx < columns[col].size && runValid(col, cardIdx)) col to cardIdx
            else null
            return
        }
        val moving = columns[sel.first].subList(sel.second, columns[sel.first].size)
        val dest = columns[col]
        val canDrop = dest.isEmpty() || dest.last() == moving.first() + 1
        if (canDrop) {
            val cols = columns.map { it.toMutableList() }
            val movingList = cols[sel.first].drop(sel.second)
            repeat(movingList.size) { cols[sel.first].removeAt(cols[sel.first].size - 1) }
            cols[col].addAll(movingList)
            columns = cols
            moves++
            selected = null
            removeCompleteRuns()
        } else {
            selected = null
        }
    }

    fun deal() {
        if (stock <= 0) return
        val deck = (1..13).toList().shuffled()
        val cols = columns.map { it.toMutableList() }
        repeat(10) { c -> cols[c].add(deck[c]) }
        columns = cols
        stock--
        selected = null
        removeCompleteRuns()
    }

    val score = 500 - moves + completed * 100

    GameShell(title = "Spider Solitaire", emoji = "♠️", onBack = onBack) {
        ScoreBar("Score" to "$score", "Pioche" to "$stock", "Suites" to "$completed/8")
        Box(Modifier.weight(1f)) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    columns.forEachIndexed { col, cards ->
                        Column(
                            modifier = Modifier.width(52.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (cards.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(30.dp)
                                        .background(Color(0xFF141838), RoundedCornerShape(6.dp))
                                        .clickable { tapCard(col, 0) }
                                )
                            }
                            cards.forEachIndexed { ci, rank ->
                                val sel = selected
                                val isSel = sel != null && sel.first == col && ci >= sel.second
                                Text(
                                    rankLabel(rank) + "♠",
                                    color = if (isSel) Color(0xFF7C5CFF) else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isSel) Color(0xFF262B52) else Color(0xFF1B1F3B),
                                            RoundedCornerShape(5.dp)
                                        )
                                        .clickable { tapCard(col, ci) }
                                        .padding(vertical = 4.dp, horizontal = 5.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF7C5CFF), RoundedCornerShape(12.dp))
                            .clickable { deal() }
                            .padding(horizontal = 22.dp, vertical = 10.dp)
                    ) {
                        Text("Piocher ($stock)", color = Color.White, fontSize = 15.sp)
                    }
                }
            }
            if (won) {
                OverlayMessage("🏆 Gagné !", "8 suites complétées — score $score", onRestart = { newGame() })
            }
        }
    }
}
