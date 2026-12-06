package com.marcnunes.games.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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

private val TRIPLE_EMOJIS = listOf("🍓", "🍋", "🍇", "🍊", "🍉", "🥝", "🍍", "🥑")

@Composable
fun TripleGame(onBack: () -> Unit) {
    var board by remember { mutableStateOf(listOf<String>()) }
    var tray by remember { mutableStateOf(listOf<String>()) }
    var started by remember { mutableStateOf(false) }

    fun newGame() {
        board = TRIPLE_EMOJIS.flatMap { listOf(it, it, it) }.shuffled()
        tray = emptyList()
        started = true
    }

    LaunchedEffect(Unit) { newGame() }

    fun tap(index: Int) {
        if (index >= board.size || tray.size >= 7) return
        val emoji = board[index]
        board = board.toMutableList().apply { removeAt(index) }
        tray = tray + emoji
        if (tray.count { it == emoji } >= 3) {
            tray = tray.toMutableList().apply {
                repeat(3) { remove(emoji) }
            }
        }
    }

    val won = started && board.isEmpty() && tray.isEmpty()
    val lost = tray.size >= 7

    GameShell(title = "Triple", emoji = "🀄", onBack = onBack) {
        Text(
            "Réunit 3 fruits identiques dans le plateau du bas",
            color = Color(0xFF9AA0C7),
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Box(Modifier.weight(1f)) {
            Column(Modifier.fillMaxSize().padding(10.dp)) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(board) { index, emoji ->
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .background(Color(0xFF1B1F3B), RoundedCornerShape(12.dp))
                                .clickable { tap(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 26.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .background(Color(0xFF141838), RoundedCornerShape(14.dp))
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    repeat(7) { slot ->
                        val emoji = tray.getOrNull(slot)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(Color(0xFF262B52), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (emoji != null) Text(emoji, fontSize = 22.sp)
                        }
                    }
                }
            }
            if (won) {
                OverlayMessage("Gagné ! 🎉", "Tous les fruits réunis", onRestart = { newGame() })
            }
            if (lost) {
                OverlayMessage("Perdu !", "Plateau plein — ${board.size} tuiles restantes", onRestart = { newGame() })
            }
        }
    }
}
