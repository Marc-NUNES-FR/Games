package com.marcnunes.games.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.withFrameMillis
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.isActive
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameShell(
    title: String,
    emoji: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F1226))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text("←", color = Color.White, fontSize = 24.sp)
            }
            Text(emoji, fontSize = 20.sp)
            Spacer(Modifier.width(6.dp))
            Text(
                title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        content()
    }
}

@Composable
fun ScoreBar(vararg values: Pair<String, String>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        values.forEach { (label, value) ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFF1B1F3B), RoundedCornerShape(12.dp))
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(label, color = Color(0xFF9AA0C7), fontSize = 11.sp)
                Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun OverlayMessage(text: String, sub: String, onRestart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB3000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(sub, color = Color(0xFF9AA0C7), fontSize = 16.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            Button(onClick = onRestart, shape = CircleShape) {
                Text("Rejouer", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun EmojiText(text: String, size: Int, modifier: Modifier = Modifier) {
    Text(text, fontSize = size.sp, modifier = modifier)
}

@Composable
fun GameLoop(running: Boolean, key: Any? = null, onFrame: (dtMs: Float) -> Unit) {
    LaunchedEffect(running, key) {
        var last = withFrameMillis { it }
        while (isActive) {
            withFrameMillis { now ->
                val dt = (now - last).coerceIn(1L, 60L)
                last = now
                onFrame(dt.toFloat())
            }
        }
    }
}
