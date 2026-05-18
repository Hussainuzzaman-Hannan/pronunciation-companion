package com.example.pronunciationcompanion.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pronunciationcompanion.model.Word
import kotlin.random.Random

data class MatchingCard(
    val id: Int,
    val text: String,
    val isWord: Boolean, // true for English word, false for Bengali meaning
    var isFaceUp: Boolean = false,
    var isMatched: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchingGameScreen(navController: NavController, words: List<Word>) {
    var cards by remember { mutableStateOf(emptyList<MatchingCard>()) }
    var selectedCards by remember { mutableStateOf(emptyList<MatchingCard>()) }
    var matchedPairs by remember { mutableStateOf(0) }

    LaunchedEffect(words) {
        if (words.isNotEmpty()) {
            val gameWords = words.shuffled().take(6)
            val initialCards = mutableListOf<MatchingCard>()
            var idCounter = 0
            gameWords.forEach { word ->
                initialCards.add(MatchingCard(idCounter++, word.word!!, true))
                initialCards.add(MatchingCard(idCounter++, word.bengaliMeaning!!, false))
            }
            cards = initialCards.shuffled()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Matching Game",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (matchedPairs == cards.size / 2 && cards.isNotEmpty()) {
            Text(
                text = "Congratulations! You matched all pairs!",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(16.dp)
            )
            Button(onClick = {
                // Reset game
                val gameWords = words.shuffled().take(6)
                val initialCards = mutableListOf<MatchingCard>()
                var idCounter = 0
                gameWords.forEach { word ->
                    initialCards.add(MatchingCard(idCounter++, word.word!!, true))
                    initialCards.add(MatchingCard(idCounter++, word.bengaliMeaning!!, false))
                }
                cards = initialCards.shuffled()
                selectedCards = emptyList()
                matchedPairs = 0
            }) {
                Text("Play Again")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { navController.popBackStack() }) {
                Text("Go Back to Games")
            }
        } else if (cards.isNotEmpty()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(cards.size) { index ->
                    val card = cards[index]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clickable(enabled = !card.isMatched && !card.isFaceUp) {
                                if (selectedCards.size < 2) {
                                    val newCards = cards.toMutableList()
                                    newCards[index] = card.copy(isFaceUp = true)
                                    cards = newCards
                                    selectedCards = selectedCards + newCards[index]
                                }
                            }
                            .shadow(elevation = 4.dp, shape = RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (card.isFaceUp || card.isMatched) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (card.isFaceUp || card.isMatched) {
                                Text(
                                    text = card.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                Text(
                                    text = "?",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Text("Loading words for the game...", style = MaterialTheme.typography.bodyLarge)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedCards.size == 2) {
            LaunchedEffect(selectedCards) {
                val firstCard = selectedCards[0]
                val secondCard = selectedCards[1]

                val isMatch = if (firstCard.isWord != secondCard.isWord) {
                    val wordCard = if (firstCard.isWord) firstCard else secondCard
                    val meaningCard = if (firstCard.isWord) secondCard else firstCard
                    words.any { it.word == wordCard.text && it.bengaliMeaning == meaningCard.text }
                } else {
                    false
                }

                if (isMatch) {
                    val newCards = cards.toMutableList()
                    val firstCardIndex = newCards.indexOfFirst { it.id == firstCard.id }
                    val secondCardIndex = newCards.indexOfFirst { it.id == secondCard.id }
                    if (firstCardIndex != -1) newCards[firstCardIndex] = newCards[firstCardIndex].copy(isMatched = true)
                    if (secondCardIndex != -1) newCards[secondCardIndex] = newCards[secondCardIndex].copy(isMatched = true)
                    cards = newCards
                    matchedPairs++
                }

                // Wait a bit before flipping back or clearing selection
                kotlinx.coroutines.delay(1000)

                val newCards = cards.toMutableList()
                val firstCardIndex = newCards.indexOfFirst { it.id == firstCard.id }
                val secondCardIndex = newCards.indexOfFirst { it.id == secondCard.id }
                if (firstCardIndex != -1) newCards[firstCardIndex] = newCards[firstCardIndex].copy(isFaceUp = false)
                if (secondCardIndex != -1) newCards[secondCardIndex] = newCards[secondCardIndex].copy(isFaceUp = false)
                cards = newCards
                selectedCards = emptyList()
            }
        }
    }
}