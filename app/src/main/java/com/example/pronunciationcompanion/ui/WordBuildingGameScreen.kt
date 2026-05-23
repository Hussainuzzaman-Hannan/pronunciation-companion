package com.example.pronunciationcompanion.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pronunciationcompanion.model.Word

// ── Letter tile state ─────────────────────────────────────────────────────────

data class LetterTile(
    val id: Int,
    val letter: String,
    val placedAtSlot: Int? = null   // null = still in tray
)

// ── Screen ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordBuildingGameScreen(navController: NavController, words: List<Word>) {

    val validWords = remember(words) {
        words.filter { !it.word.isNullOrBlank() }
    }

    var currentWord  by remember { mutableStateOf<Word?>(null) }
    var tiles        by remember { mutableStateOf(listOf<LetterTile>()) }
    var feedbackMsg  by remember { mutableStateOf("") }
    var isCorrect    by remember { mutableStateOf<Boolean?>(null) }
    var score        by remember { mutableStateOf(0) }
    var roundCount   by remember { mutableStateOf(0) }

    // selectedTileId: the tile the user tapped in the tray (waiting to be placed)
    var selectedTileId by remember { mutableStateOf<Int?>(null) }

    fun startNewRound() {
        val word = validWords.randomOrNull() ?: return
        currentWord = word
        val letters = word.word!!.toList().shuffled()
        tiles = letters.mapIndexed { i, ch -> LetterTile(id = i, letter = ch.toString()) }
        feedbackMsg  = ""
        isCorrect    = null
        selectedTileId = null
        roundCount++
    }

    LaunchedEffect(validWords) {
        if (validWords.isNotEmpty()) startNewRound()
    }

    // Derived: which slots are filled
    val wordLength = currentWord?.word?.length ?: 0
    val slotContents: List<LetterTile?> = List(wordLength) { slot ->
        tiles.firstOrNull { it.placedAtSlot == slot }
    }
    val trayTiles = tiles.filter { it.placedAtSlot == null }

    // ── Interaction logic ─────────────────────────────────────────────────────

    fun onTrayTileTapped(tile: LetterTile) {
        if (isCorrect == true) return
        // Toggle selection
        selectedTileId = if (selectedTileId == tile.id) null else tile.id
    }

    fun onSlotTapped(slotIndex: Int) {
        if (isCorrect == true) return
        val occupant = slotContents[slotIndex]

        if (occupant != null) {
            // Slot occupied → remove letter back to tray
            tiles = tiles.map {
                if (it.id == occupant.id) it.copy(placedAtSlot = null) else it
            }
            // If we had a tile selected, now place it here instead
            selectedTileId?.let { selId ->
                tiles = tiles.map {
                    if (it.id == selId) it.copy(placedAtSlot = slotIndex) else it
                }
                selectedTileId = null
            }
        } else {
            // Slot empty → place selected tile here (if any)
            selectedTileId?.let { selId ->
                tiles = tiles.map {
                    if (it.id == selId) it.copy(placedAtSlot = slotIndex) else it
                }
                selectedTileId = null
            }
        }
    }

    fun checkWord() {
        val built = (0 until wordLength)
            .mapNotNull { slot -> slotContents[slot]?.letter }
            .joinToString("")
        val target = currentWord?.word ?: return

        if (built.equals(target, ignoreCase = true)) {
            feedbackMsg = "✅ Correct! Well done!"
            isCorrect   = true
            score++
        } else {
            feedbackMsg = "❌ Not quite! Try again."
            isCorrect   = false
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────────

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Word Building") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            if (validWords.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No words available.", style = MaterialTheme.typography.bodyLarge)
                }
                return@Column
            }

            // ── Stats ─────────────────────────────────────────────────────────
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatChipWB("Score", "$score")
                StatChipWB("Round", "$roundCount")
            }

            // ── Hint ──────────────────────────────────────────────────────────
            currentWord?.let { w ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Meaning: ${w.bengaliMeaning ?: w.definition ?: ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        if (!w.exampleSentence.isNullOrBlank()) {
                            Text(
                                "\"${w.exampleSentence}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // ── Target slots ──────────────────────────────────────────────────
            Text(
                "Build the word:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(wordLength) { slotIndex ->
                    val occupant = slotContents[slotIndex]
                    val slotColor by animateColorAsState(
                        targetValue = when {
                            isCorrect == true  -> Color(0xFF4CAF50).copy(alpha = 0.35f)
                            occupant != null   -> MaterialTheme.colorScheme.primaryContainer
                            else               -> Color.LightGray.copy(alpha = 0.4f)
                        },
                        animationSpec = tween(300),
                        label = "slotColor$slotIndex"
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(slotColor, RoundedCornerShape(8.dp))
                            .border(
                                width = if (occupant != null) 2.dp else 1.5.dp,
                                color = if (occupant != null)
                                    MaterialTheme.colorScheme.primary
                                else Color.Gray,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable(enabled = isCorrect != true) { onSlotTapped(slotIndex) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (occupant != null) {
                            Text(
                                occupant.letter.uppercase(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ── Tray of letter tiles ──────────────────────────────────────────
            Text(
                if (selectedTileId == null) "Tap a letter, then tap a slot"
                else "Now tap a slot to place it",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.wrapContentWidth()
            ) {
                tiles.forEach { tile ->
                    if (tile.placedAtSlot != null) return@forEach
                    val isSelected = selectedTileId == tile.id
                    val tileColor by animateColorAsState(
                        targetValue = if (isSelected)
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                        else
                            MaterialTheme.colorScheme.primaryContainer,
                        animationSpec = tween(200),
                        label = "tileColor${tile.id}"
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(tileColor, RoundedCornerShape(8.dp))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected)
                                    MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable(enabled = isCorrect != true) { onTrayTileTapped(tile) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            tile.letter.uppercase(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                // Placed tiles show as dim placeholders
                tiles.filter { it.placedAtSlot != null }.forEach { _ ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.Gray.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    )
                }
            }

            // ── Feedback ──────────────────────────────────────────────────────
            if (feedbackMsg.isNotEmpty()) {
                Text(
                    feedbackMsg,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isCorrect == true) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            }

            // ── Buttons ───────────────────────────────────────────────────────
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Check Word button — only when all slots filled and not yet correct
                if (isCorrect != true) {
                    Button(
                        onClick = { checkWord() },
                        enabled = slotContents.all { it != null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Check Word ✔", fontSize = 16.sp)
                    }
                    // Clear all slots
                    OutlinedButton(
                        onClick = {
                            tiles = tiles.map { it.copy(placedAtSlot = null) }
                            selectedTileId = null
                            feedbackMsg = ""
                            isCorrect = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Clear Slots", fontSize = 16.sp)
                    }
                } else {
                    Button(
                        onClick = { startNewRound() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Next Word ➜", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChipWB(label: String, value: String) {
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
                value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}