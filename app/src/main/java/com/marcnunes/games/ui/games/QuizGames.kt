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
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun QuizGame(
    title: String,
    emoji: String,
    questionIcon: (String) -> String,
    questions: List<Pair<String, String>>,
    allOptions: List<String>,
    onBack: () -> Unit
) {
    var order by remember { mutableStateOf(questions.shuffled()) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableStateOf<String?>(null) }
    var done by remember { mutableStateOf(false) }

    fun reset() {
        order = questions.shuffled()
        index = 0
        score = 0
        chosen = null
        done = false
    }

    val current = order.getOrNull(index)
    val answer = current?.second
    val options = remember(current) {
        (allOptions.filter { it != answer }.shuffled().take(3) + answer!!).shuffled()
    }

    fun choose(opt: String) {
        if (chosen != null) return
        chosen = opt
        if (opt == answer) score++
    }

    LaunchedEffect(chosen) {
        if (chosen != null) {
            delay(900)
            if (index + 1 >= order.size) done = true else {
                index++
                chosen = null
            }
        }
    }

    GameShell(title = title, emoji = emoji, onBack = onBack) {
        Box(Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Question ${index + 1}/${order.size} · Score $score",
                    color = Color(0xFF9AA0C7),
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(16.dp))
                if (current != null) {
                    Text(questionIcon(current.first), fontSize = 64.sp)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        current.first,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(20.dp))
                    options.forEach { opt ->
                        val bg = when {
                            chosen == null -> Color(0xFF1B1F3B)
                            opt == answer -> Color(0xFF2ED573)
                            opt == chosen -> Color(0xFFE04040)
                            else -> Color(0xFF1B1F3B)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .background(bg, RoundedCornerShape(14.dp))
                                .clickable { choose(opt) }
                                .padding(14.dp)
                        ) {
                            Text(opt, color = Color.White, fontSize = 15.sp)
                        }
                    }
                }
            }
            if (done) {
                OverlayMessage(
                    if (score >= order.size * 3 / 5) "Bien joué ! 🎉" else "Terminé !",
                    "Score : $score / ${order.size}",
                    onRestart = { reset() }
                )
            }
        }
    }
}

@Composable
fun GuessThePersonGame(onBack: () -> Unit) {
    val questions = listOf(
        "Théorie de la relativité" to "Einstein",
        "Empereur des Français en 1804" to "Napoléon",
        "Premier homme sur la Lune" to "Armstrong",
        "A peint la Joconde" to "Léonard de Vinci",
        "Reine d'Égypte antique" to "Cléopâtre",
        "Deux prix Nobel en physique et chimie" to "Marie Curie",
        "A écrit Roméo et Juliette" to "Shakespeare",
        "Premier président des États-Unis" to "Washington",
        "A mené l'Inde à l'indépendance" to "Gandhi",
        "A fondé Microsoft" to "Bill Gates"
    )
    val options = listOf(
        "Einstein", "Newton", "Tesla", "Darwin",
        "Napoléon", "César", "Charlemagne", "Louis XIV",
        "Armstrong", "Gagarine", "Glenn", "Aldrin",
        "Léonard de Vinci", "Michel-Ange", "Raphaël", "Van Gogh",
        "Cléopâtre", "Néfertiti", "Hatchepsout", "Isis",
        "Marie Curie", "Rosalind Franklin", "Ada Lovelace", "Sophie Germain",
        "Shakespeare", "Molière", "Victor Hugo", "Dante",
        "Washington", "Lincoln", "Jefferson", "Adams",
        "Gandhi", "Nehru", "Mandela", "Bose",
        "Bill Gates", "Steve Jobs", "Elon Musk", "Larry Page"
    ).distinct()
    QuizGame(
        title = "Guess the Person",
        emoji = "🧑",
        questionIcon = { "🧑" },
        questions = questions,
        allOptions = options,
        onBack = onBack
    )
}

@Composable
fun GuessTheAnimalGame(onBack: () -> Unit) {
    val questions = listOf(
        "🦊" to "Renard",
        "🐘" to "Éléphant",
        "🦒" to "Girafe",
        "🐧" to "Pingouin",
        "🦇" to "Chauve-souris",
        "🐙" to "Pieuvre",
        "🦉" to "Hibou",
        "🐊" to "Crocodile",
        "🦓" to "Zèbre",
        "🦥" to "Paresseux"
    )
    val options = listOf(
        "Renard", "Loup", "Chien", "Raton laveur",
        "Éléphant", "Rhinocéros", "Hippopotame", "Mammouth",
        "Girafe", "Zèbre", "Antilope", "Chameau",
        "Pingouin", "Manchot", "Mouette", "Flamant",
        "Chauve-souris", "Souris", "Hérisson", "Écureuil",
        "Pieuvre", "Calmar", "Homard", "Crabe",
        "Hibou", "Aigle", "Faucon", "Corbeau",
        "Crocodile", "Alligator", "Serpent", "Varan",
        "Zèbre", "Cheval", "Âne", "Girafe",
        "Paresseux", "Koala", "Singe", "Lémurien"
    ).distinct()
    QuizGame(
        title = "Guess the Animal",
        emoji = "🐾",
        questionIcon = { it },
        questions = questions,
        allOptions = options,
        onBack = onBack
    )
}
