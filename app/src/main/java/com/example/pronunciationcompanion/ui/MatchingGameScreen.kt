package com.example.pronunciationcompanion.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pronunciationcompanion.model.Word
import kotlinx.coroutines.delay

data class MatchingCard(
    val id: Int,
    val pairId: Int,          // English card and Bengali card share the same pairId
    val text: String,
    val isWord: Boolean,      // true = English word, false = Bengali meaning
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

private fun buildCards(gameWords: List<Word>): List<MatchingCard> {
    val cards = mutableListOf<MatchingCard>()
    var id = 0
    gameWords.forEachIndexed { pairId, word ->
        val w = word.word?.takeIf { it.isNotBlank() } ?: return@forEachIndexed
        val m = word.bengaliMeaning?.takeIf { it.isNotBlank() } ?: return@forEachIndexed
        cards.add(MatchingCard(id++, pairId, w, isWord = true))
        cards.add(MatchingCard(id++, pairId, m, isWord = false))
    }
    return cards.shuffled()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchingGameScreen(navController: NavController, words: List<Word>) {

    // Only keep words that have both English word and Bengali meaning
    val validWords = remember(words) {
        words.filter { !it.word.isNullOrBlank() && !it.bengaliMeaning.isNullOrBlank() }
    }

    var cards by remember { mutableStateOf(emptyList<MatchingCard>()) }
    var firstSelected by remember { mutableStateOf<MatchingCard?>(null) }
    var isChecking by remember { mutableStateOf(false) }   // block taps while checking
    var matchedPairs by remember { mutableStateOf(0) }
    var attempts by remember { mutableStateOf(0) }
    val totalPairs = cards.size / 2

    // Build initial cards once words are available
    LaunchedEffect(validWords) {
        if (validWords.size >= 4) {
            cards = buildCards(validWords.shuffled().take(6))
            firstSelected = null
            isChecking = false
            matchedPairs = 0
            attempts = 0
        }
    }

    fun resetGame() {
        if (validWords.size >= 4) {
            cards = buildCards(validWords.shuffled().take(6))
            firstSelected = null
            isChecking = false
            matchedPairs = 0
            attempts = 0
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Matching Game") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            when {
                // ── Not enough words ─────────────────────────────────────────
                validWords.size < 4 -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Not enough words to play.\nPlease add more words first.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                // ── Game complete ────────────────────────────────────────────
                matchedPairs == totalPairs && totalPairs > 0 -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            elevation = CardDefaults.cardElevation(8.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("🎉", fontSize = 64.sp)
                                Text(
                                    "Congratulations!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    "You matched all $totalPairs pairs\nin $attempts attempts!",
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { resetGame() },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("🔄  Play Again")
                                }
                                OutlinedButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("← Back to Games")
                                }
                            }
                        }
                    }
                }

                // ── Playing ──────────────────────────────────────────────────
                else -> {
                    // Stats row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatChip(label = "Pairs", value = "$matchedPairs / $totalPairs")
                        StatChip(label = "Attempts", value = "$attempts")
                    }

                    Text(
                        text = "Match each English word with its Bengali meaning",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(cards.size) { index ->
                            val card = cards[index]
                            val isFirstSelected = firstSelected?.id == card.id

                            val bgColor = when {
                                card.isMatched      -> Color(0xFF4CAF50).copy(alpha = 0.3f)
                                isFirstSelected     -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)
                                card.isFaceUp       -> MaterialTheme.colorScheme.primaryContainer
                                else                -> MaterialTheme.colorScheme.surfaceVariant
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                                    .shadow(
                                        elevation = if (card.isMatched || isChecking) 0.dp else 3.dp,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable(
                                        enabled = !card.isMatched && !isFirstSelected && !isChecking
                                    ) {
                                        val tapped = card.copy(isFaceUp = true)
                                        // Update card face-up state
                                        cards = cards.toMutableList().also { it[index] = tapped }

                                        if (firstSelected == null) {
                                            // First card tapped
                                            firstSelected = tapped
                                        } else {
                                            // Second card tapped — check match
                                            isChecking = true
                                            attempts++
                                        }
                                    },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = bgColor)
                            ) {
                                Box(
                                    Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (card.isFaceUp || card.isMatched) {
                                        Text(
                                            text = card.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(6.dp)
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
                }
            }
        }
    }

    // ── Match checking coroutine ──────────────────────────────────────────────
    LaunchedEffect(isChecking) {
        if (!isChecking) return@LaunchedEffect

        val first  = firstSelected ?: run { isChecking = false; return@LaunchedEffect }
        val second = cards.firstOrNull { it.isFaceUp && !it.isMatched && it.id != first.id }
            ?: run { isChecking = false; return@LaunchedEffect }

        delay(700)

        if (first.pairId == second.pairId && first.isWord != second.isWord) {
            // Match!
            cards = cards.map {
                if (it.id == first.id || it.id == second.id) it.copy(isMatched = true, isFaceUp = true)
                else it
            }
            matchedPairs++
        } else {
            // No match — flip both back
            cards = cards.map {
                if (it.id == first.id || it.id == second.id) it.copy(isFaceUp = false)
                else it
            }
        }

        firstSelected = null
        isChecking = false
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}