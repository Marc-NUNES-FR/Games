package com.marcnunes.games.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Category(
    val title: String,
    val emoji: String,
    val count: String,
    val colors: List<Color>,
    val enabled: Boolean
)

@Composable
fun HomeScreen(onOpenOnePlayer: () -> Unit) {
    val categories = listOf(
        Category("1 Player", "👤", "24 jeux", listOf(Color(0xFF7C5CFF), Color(0xFF9B7CFF)), true),
        Category("2 Players", "👥", "Bientôt", listOf(Color(0xFF1B1F3B), Color(0xFF262B52)), false),
        Category("3 Players", "👨‍👩‍👦", "Bientôt", listOf(Color(0xFF1B1F3B), Color(0xFF262B52)), false),
        Category("4 Players", "👨‍👩‍👧‍👦", "Bientôt", listOf(Color(0xFF1B1F3B), Color(0xFF262B52)), false),
        Category("2 vs 2 Team Play", "🤝", "Bientôt", listOf(Color(0xFF1B1F3B), Color(0xFF262B52)), false),
        Category("Party Games", "🎉", "Bientôt", listOf(Color(0xFF1B1F3B), Color(0xFF262B52)), false)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F1226))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "GAMES",
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            style = androidx.compose.ui.text.TextStyle(
                brush = Brush.linearGradient(listOf(Color(0xFF7C5CFF), Color(0xFFFF5C8A)))
            ),
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
        )
        Text("Choisis ton mode de jeu", color = Color(0xFF9AA0C7), fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))
        categories.forEach { cat ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .background(
                        Brush.horizontalGradient(cat.colors),
                        RoundedCornerShape(18.dp)
                    )
                    .then(
                        if (cat.enabled) Modifier.clickable { onOpenOnePlayer() } else Modifier
                    )
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(cat.emoji, fontSize = 30.sp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(cat.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(cat.count, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                }
                Text(if (cat.enabled) "▶" else "🔒", fontSize = 18.sp, color = Color.White)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Partie 1 Player — 24 jeux inspirés de 1234 Player Games. Les autres modes arrivent ensuite.",
            color = Color(0xFF9AA0C7),
            fontSize = 12.sp
        )
    }
}
