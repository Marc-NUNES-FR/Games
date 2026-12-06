package com.marcnunes.games.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.marcnunes.games.ui.GameShell
import com.marcnunes.games.ui.OverlayMessage
import com.marcnunes.games.ui.ScoreBar
import kotlin.random.Random

private const val CB_COLS = 10
private const val CB_ROWS = 10

private val BLOCK_COLORS = listOf(
    Color(0xFFE04040), Color(0xFFFFD34D), Color(0xFF37E2A9), Color(0xFF4DA3FF), Color(0xFFB478FF)
)

@Composable
fun ColorBlocksGame(onBack: () -> Unit) {
    var grid by remember { mutableStateOf(List(CB_ROWS) { List(CB_COLS) { Random.nextInt(5) } }) }
    var score by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }

    fun groupAt(r: Int, c: Int): List<Pair<Int, Int>> {
        val color = grid[r][c]
        val seen = mutableSetOf<Pair<Int, Int>>()
        val stack = ArrayDeque(listOf(r to c))
        val result = mutableListOf<Pair<Int, Int>>()
        while (stack.isNotEmpty()) {
            val p = stack.removeLast()
            if (p in seen) continue
            if (p.first !in 0 until CB_ROWS || p.second !in 0 until CB_COLS) continue
            if (grid[p.first][p.second] != color) continue
            seen += p
            result += p
            stack += listOf(
                (p.first + 1) to p.second, (p.first - 1) to p.second,
                p.first to (p.second + 1), p.first to (p.second - 1)
            )
        }
        return result
    }

    fun hasMoves(): Boolean {
        for (r in 0 until CB_ROWS) for (c in 0 until CB_COLS) {
            if (grid[r][c] < 0) continue
            val right = c + 1 < CB_COLS && grid[r][c + 1] == grid[r][c]
            val down = r + 1 < CB_ROWS && grid[r + 1][c] == grid[r][c]
            if (right || down) return true
        }
        return false
    }

    fun tap(r: Int, c: Int) {
        if (r !in 0 until CB_ROWS || c !in 0 until CB_COLS) return
        if (grid[r][c] < 0) return
        val group = groupAt(r, c)
        if (group.size < 2) return
        val g = grid.map { it.toMutableList() }
        group.forEach { (gr, gc) -> g[gr][gc] = -1 }
        for (cIdx in 0 until CB_COLS) {
            val column = (0 until CB_ROWS).map { g[it][cIdx] }.filter { it >= 0 }
            val filled = List(CB_ROWS - column.size) { -1 } + column
            for (rIdx in 0 until CB_ROWS) g[rIdx][cIdx] = filled[rIdx]
        }
        for (rIdx in 0 until CB_ROWS) {
            val row = (0 until CB_COLS).map { g[rIdx][it] }
            val kept = row.filter { it >= 0 }
            val new = List(CB_COLS - kept.size) { -1 } + kept
            for (cIdx in 0 until CB_COLS) g[rIdx][cIdx] = new[cIdx]
        }
        grid = g
        score += group.size * (group.size - 1)
        if (!hasMoves()) done = true
    }

    fun newGame() {
        grid = List(CB_ROWS) { List(CB_COLS) { Random.nextInt(5) } }
        score = 0
        done = false
    }

    GameShell(title = "Color Blocks", emoji = "🟩", onBack = onBack) {
        ScoreBar("Score" to "$score", "Blocs" to "${grid.sumOf { row -> row.count { it >= 0 } }}")
        Box(Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val cell = size.width / CB_COLS.toFloat()
                            tap((offset.y / cell).toInt(), (offset.x / cell).toInt())
                        }
                    }
            ) {
                val cellW = size.width / CB_COLS
                val cellH = size.height / CB_ROWS
                drawRect(Color(0xFF141838))
                for (r in 0 until CB_ROWS) {
                    for (c in 0 until CB_COLS) {
                        val v = grid[r][c]
                        if (v >= 0) {
                            drawRoundRect(
                                BLOCK_COLORS[v],
                                topLeft = Offset(c * cellW + 2f, r * cellH + 2f),
                                size = Size(cellW - 4f, cellH - 4f),
                                cornerRadius = CornerRadius(8f)
                            )
                        }
                    }
                }
            }
            if (done) {
                OverlayMessage("Plus de coups !", "Score final : $score", onRestart = { newGame() })
            }
        }
    }
}
