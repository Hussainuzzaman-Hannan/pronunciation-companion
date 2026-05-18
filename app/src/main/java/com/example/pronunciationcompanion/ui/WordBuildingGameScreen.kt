package com.example.pronunciationcompanion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pronunciationcompanion.model.Word

import com.example.pronunciationcompanion.ui.DraggableItem
import com.example.pronunciationcompanion.ui.DropTarget
import com.example.pronunciationcompanion.ui.Rect



@Composable
fun WordBuildingGameScreen(navController: NavController, words: List<Word>) {
    var currentWord by remember { mutableStateOf<Word?>(null) }
    var draggableItems by remember { mutableStateOf<List<DraggableItem>>(emptyList()) }
    var dropTargets by remember { mutableStateOf<List<DropTarget>>(emptyList()) }
    var gameStarted by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("") }

    fun setupNewGame() {
        val word = words.randomOrNull() // Select a random word
        currentWord = word
        if (word != null) {
            val shuffledLetters = word.word!!.toCharArray().toList().shuffled()
            draggableItems = shuffledLetters.mapIndexed { index, char ->
                DraggableItem(id = index, text = char.toString())
            }
            dropTargets = List(word.word!!.length) { index ->
                DropTarget(id = index, expectedText = word.word!![index].toString())
            }
            feedbackMessage = ""
            gameStarted = true
        }
    }

    LaunchedEffect(words) {
        if (words.isNotEmpty() && !gameStarted) {
            setupNewGame()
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
            text = "Word Building Game",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (currentWord == null) {
            Text("Loading game...", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.popBackStack() }) {
                Text("Go Back")
            }
        } else {
            // Display the target word length as empty slots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dropTargets.forEachIndexed { index, target ->
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                            .background(if (target.isOccupied) Color.Green.copy(alpha = 0.3f) else Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .onGloballyPositioned {
                                val position = it.positionInWindow()
                                val size = it.size
                                dropTargets = dropTargets.toMutableList().apply {
                                    this[index] = target.copy(
                                        bounds = Rect(
                                            topLeft = position,
                                            bottomRight = Offset(position.x + size.width, position.y + size.height)
                                        )
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (target.isOccupied && target.occupiedBy != null) {
                            Text(text = target.occupiedBy!!.text, fontSize = 24.sp)
                        }
                    }
                }
            }

            // Draggable letters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                draggableItems.forEachIndexed { index, item ->
                    if (!item.isDropped) {
                        var offsetX by remember { mutableStateOf(item.currentOffset.x) }
                        var offsetY by remember { mutableStateOf(item.currentOffset.y) }

                        Card(
                            modifier = Modifier
                                .offset(offsetX.dp, offsetY.dp)
                                .shadow(elevation = 4.dp, shape = RoundedCornerShape(8.dp))
                                .pointerInput(Unit) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { offset ->
                                            offsetX = offset.x
                                            offsetY = offset.y
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            offsetX += dragAmount.x
                                            offsetY += dragAmount.y
                                        },
                                        onDragEnd = {
                                            val currentPosition = Offset(offsetX, offsetY)
                                            var droppedIntoTarget = false
                                            dropTargets.forEachIndexed { targetIndex, target ->
                                                if (target.bounds.contains(currentPosition) && !target.isOccupied) {
                                                    droppedIntoTarget = true
                                                    dropTargets = dropTargets.toMutableList().apply {
                                                        this[targetIndex] = target.copy(isOccupied = true, occupiedBy = item)
                                                    }
                                                    draggableItems = draggableItems.toMutableList().apply {
                                                        this[index] = item.copy(isDropped = true)
                                                    }
                                                    // Reset offset for the dropped item
                                                    offsetX = 0f
                                                    offsetY = 0f
                                                    return@forEachIndexed // Exit loop once dropped
                                                }
                                            }
                                            if (!droppedIntoTarget) {
                                                // If not dropped into a target, reset position
                                                offsetX = 0f
                                                offsetY = 0f
                                            }
                                        }
                                    )
                                },
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = item.text, fontSize = 24.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                val builtWord = dropTargets.filter { it.isOccupied && it.occupiedBy != null }
                    .sortedBy { it.id } // Ensure letters are in order of drop target position
                    .joinToString("") { it.occupiedBy!!.text }

                if (builtWord.equals(currentWord!!.word, ignoreCase = true)) {
                    feedbackMessage = "Correct!"
                } else {
                    feedbackMessage = "Incorrect. Try again!"
                }
            }, enabled = dropTargets.all { it.isOccupied }) {
                Text("Check Word")
            }

            if (feedbackMessage.isNotEmpty()) {
                Text(
                    text = feedbackMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (feedbackMessage == "Correct!") Color.Green else Color.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { setupNewGame() }) {
                Text("Play Again")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { navController.popBackStack() }) {
                Text("Go Back to Games")
            }
        }
    }
}
