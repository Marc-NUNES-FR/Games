package com.marcnunes.games.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcnunes.games.ui.GameShell
import com.marcnunes.games.ui.OverlayMessage
import com.marcnunes.games.ui.ScoreBar
import kotlin.math.abs

private val MERGE_EMOJIS = mapOf(
    2 to "🍒", 4 to "🍓", 8 to "🍇", 16 to "🍊", 32 to "🍋",
    64 to "🍑", 128 to "🍎", 256 to "🍉", 512 to "🥝",
    1024 to "🥑", 2048 to "🍍", 4096 to "🌈"
)

private fun slide(row: List<Int>): Pair<List<Int>, Int> {
    val vals = row.filter { it != 0 }
    val out = mutableListOf<Int>()
    var gained = 0
    var i = 0
    while (i < vals.size) {
        if (i + 1 < vals.size && vals[i] == vals[i + 1]) {
            out += vals[i] * 2
            gained += vals[i] * 2
            i += 2
        } else {
            out += vals[i]
            i++
        }
    }
    return out + List(4 - out.size) { 0 } to gained
}

@Composable
fun FruitMergeGame(onBack: () -> Unit) {
    var grid by remember { mutableStateOf(List(16) { 0 }) }
    var score by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }
    var over by remember { mutableStateOf(false) }

    fun emptyCells() = (0 until 16).filter { grid[it] == 0 }

    fun spawn() {
        val empties = emptyCells()
        if (empties.isNotEmpty()) {
            grid = grid.toMutableList().also {
                it[empties.random()] = if (Math.random() < 0.9) 2 else 4
            }
        }
    }

    fun newGame() {
        grid = List(16) { 0 }
        score = 0
        won = false
        over = false
        spawn()
        spawn()
    }

    LaunchedEffect(Unit) { newGame() }

    fun move(dirName: String) {
        var gain = 0
        var moved = false
        val g = grid.toMutableList()
        fun line(indices: List<Int>) {
            val vals = indices.map { g[it] }
            val (merged, gainPart) = slide(vals)
            gain += gainPart
            if (merged != vals) moved = true
            indices.forEachIndexed { i, idx -> g[idx] = merged[i] }
        }
        for (i in 0 until 4) {
            when (dirName) {
                "left" -> line(listOf(i * 4, i * 4 + 1, i * 4 + 2, i * 4 + 3))
                "right" -> line(listOf(i * 4 + 3, i * 4 + 2, i * 4 + 1, i * 4))
                "up" -> line(listOf(i, i + 4, i + 8, i + 12))
                "down" -> line(listOf(i + 12, i + 8, i + 4, i))
            }
        }
        if (moved) {
            grid = g
            score += gain
            if (grid.contains(2048)) won = true
            spawn()
            val canMove = grid.any { it == 0 } || listOf("left", "right", "up", "down").any { d ->
                val test = grid.toList()
                var any = false
                for (i in 0 until 4) {
                    val idx = when (d) {
                        "left" -> listOf(i * 4, i * 4 + 1, i * 4 + 2, i * 4 + 3)
                        "right" -> listOf(i * 4 + 3, i * 4 + 2, i * 4 + 1, i * 4)
                        "up" -> listOf(i, i + 4, i + 8, i + 12)
                        else -> listOf(i + 12, i + 8, i + 4, i)
                    }
                    if (slide(idx.map { test[it] }).first != idx.map { test[it] }) any = true
                }
                any
            }
            if (!canMove) over = true
        }
    }

    fun reset() {
        newGame()
    }

    GameShell(title = "Fruit Merge", emoji = "🍉", onBack = onBack) {
        ScoreBar("Score" to "$score", "Objectif" to "🍍 2048")
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(14.dp)
                .pointerInput(Unit) {
                    var accX = 0f
                    var accY = 0f
                    var fired = false
                    detectDragGestures(
                        onDragStart = { accX = 0f; accY = 0f; fired = false },
                        onDrag = { change, amount ->
                            change.consume()
                            if (!fired) {
                                accX += amount.x
                                accY += amount.y
                                if (abs(accX) > 50f || abs(accY) > 50f) {
                                    fired = true
                                    if (abs(accX) > abs(accY)) {
                                        move(if (accX > 0) "right" else "left")
                                    } else {
                                        move(if (accY > 0) "down" else "up")
                                    }
                                }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0 until 4) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0 until 4) {
                            val v = grid[r * 4 + c]
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(
                                        if (v == 0) Color(0xFF1B1F3B)
                                        else Color(0xFF7C5CFF).copy(alpha = 0.25f + (v.toString().length * 0.08f)),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (v != 0) Text(MERGE_EMOJIS[v] ?: "🌈", fontSize = 30.sp)
                            }
                        }
                    }
                }
            }
            if (won || over) {
                OverlayMessage(
                    if (won) "🍍 2048 ! Gagné" else "Bloqué !",
                    "Score : $score",
                    onRestart = { reset() }
                )
            }
        }
    }
}
