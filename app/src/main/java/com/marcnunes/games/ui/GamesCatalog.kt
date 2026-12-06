package com.marcnunes.games.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.marcnunes.games.ui.games.*

data class GameEntry(
    val id: String,
    val title: String,
    val emoji: String,
    val color: Color
)

object GamesCatalog {
    val onePlayer = listOf(
        GameEntry("fivefruits", "5 Fruits", "🍓", Color(0xFFFF5C8A)),
        GameEntry("reflexrace", "Reflex Race", "⚡", Color(0xFFFFD34D)),
        GameEntry("farkle", "Farkle", "🎲", Color(0xFF37E2A9)),
        GameEntry("triple", "Triple", "🀄", Color(0xFF7C5CFF)),
        GameEntry("guessperson", "Guess the Person", "🧑", Color(0xFF4DA3FF)),
        GameEntry("guessanimal", "Guess the Animal", "🐾", Color(0xFFFF9F43)),
        GameEntry("snakes", "Snakes", "🐍", Color(0xFF2ED573)),
        GameEntry("nutsbolts", "Nuts and Bolts", "🔩", Color(0xFF9AA0C7)),
        GameEntry("colorblocks", "Color Blocks", "🟩", Color(0xFF5CD2FF)),
        GameEntry("fruitmerge", "Fruit Merge", "🍉", Color(0xFFFF6B6B)),
        GameEntry("spider", "Spider Solitaire", "♠️", Color(0xFF4DA3FF)),
        GameEntry("golf", "Golf", "⛳", Color(0xFF37E2A9)),
        GameEntry("throw", "Throw", "🗑️", Color(0xFFFFD34D)),
        GameEntry("oops", "Oops", "🙂", Color(0xFFFF5C8A)),
        GameEntry("findmatch", "Find Match", "🃏", Color(0xFF7C5CFF)),
        GameEntry("crashit", "Crash It", "🧱", Color(0xFFFF6B6B)),
        GameEntry("pizzamemory", "Pizza Memory", "🍕", Color(0xFFFF9F43)),
        GameEntry("cuppong", "Cup Pong", "🥤", Color(0xFF5CD2FF)),
        GameEntry("wheelie", "Wheelie", "🏍️", Color(0xFFFF6B6B)),
        GameEntry("animalstack", "Animal Stack", "🦊", Color(0xFFFF9F43)),
        GameEntry("hoops", "Basketball Hoops", "🏀", Color(0xFFFF9F43)),
        GameEntry("brainrotstack", "Brainrot Stack", "🧠", Color(0xFF7C5CFF)),
        GameEntry("archery", "Archery", "🏹", Color(0xFF37E2A9)),
        GameEntry("gravityrun", "Gravity Run", "🌀", Color(0xFF5CD2FF))
    )

    @Composable
    fun GameRoute(id: String, onBack: () -> Unit) {
        when (id) {
            "fivefruits" -> FiveFruitsGame(onBack)
            "reflexrace" -> ReflexRaceGame(onBack)
            "farkle" -> FarkleGame(onBack)
            "triple" -> TripleGame(onBack)
            "guessperson" -> GuessThePersonGame(onBack)
            "guessanimal" -> GuessTheAnimalGame(onBack)
            "snakes" -> SnakesGame(onBack)
            "nutsbolts" -> NutsBoltsGame(onBack)
            "colorblocks" -> ColorBlocksGame(onBack)
            "fruitmerge" -> FruitMergeGame(onBack)
            "spider" -> SpiderSolitaireGame(onBack)
            "golf" -> GolfGame(onBack)
            "throw" -> ThrowGame(onBack)
            "oops" -> OopsGame(onBack)
            "findmatch" -> FindMatchGame(onBack)
            "crashit" -> CrashItGame(onBack)
            "pizzamemory" -> PizzaMemoryGame(onBack)
            "cuppong" -> CupPongGame(onBack)
            "wheelie" -> WheelieGame(onBack)
            "animalstack" -> AnimalStackGame(onBack)
            "hoops" -> BasketballHoopsGame(onBack)
            "brainrotstack" -> BrainrotStackGame(onBack)
            "archery" -> ArcheryGame(onBack)
            "gravityrun" -> GravityRunGame(onBack)
        }
    }
}
