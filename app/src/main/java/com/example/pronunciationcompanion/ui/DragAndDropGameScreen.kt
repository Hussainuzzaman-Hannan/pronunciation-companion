package com.example.pronunciationcompanion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.scale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntSize
import android.util.Log
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pronunciationcompanion.model.Word
import kotlin.random.Random


import com.example.pronunciationcompanion.ui.DraggableItem
import com.example.pronunciationcompanion.ui.DropTarget
import com.example.pronunciationcompanion.ui.Rect
import kotlin.math.roundToInt

@Composable
fun DragAndDropGameScreen(navController: NavController, words: List<Word>) {
    var currentWord by remember { mutableStateOf<Word?>(null) }
    var draggableItems by remember { mutableStateOf<List<DraggableItem>>(emptyList()) }
    var dropTargets by remember { mutableStateOf<List<DropTarget>>(emptyList()) }
    var correctDrops by remember { mutableStateOf(0) }
    var gameStarted by remember { mutableStateOf(false) }

    fun setupNewGame() {
        val word = words.randomOrNull() // Select a random word
        currentWord = word
        if (word != null) {
            val shuffledLetters = word.word!!.toCharArray().toList().shuffled()
            draggableItems = shuffledLetters.mapIndexed { index, char ->
                DraggableItem(id = index, text = char.toString())
            }
            dropTargets = word.word!!.mapIndexed { index, char ->
                DropTarget(id = index, expectedText = char.toString())
            }
            correctDrops = 0
            gameStarted = true
        }
    }

    LaunchedEffect(Unit) {
        setupNewGame()
    }

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Drag and Drop Game",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Spacer(modifier = Modifier.height(64.dp))

        if (currentWord == null) {
            Text("Loading game...", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.popBackStack() }) {
                Text("Go Back")
            }
        } else if (correctDrops == currentWord!!.word!!.length) {
            Text(
                text = "Congratulations! You spelled ${currentWord!!.word}!",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(16.dp)
            )
            Button(onClick = { setupNewGame() }) {
                Text("Play Again")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { navController.popBackStack() }) {
                Text("Go Back to Games")
            }
        
            
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Drop targets
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dropTargets.forEachIndexed { index, target ->
                        Box(
                            modifier = Modifier
                                .size(60.dp) // Increased size for better visibility
                                .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                                .background(Color(0xFF8BC34A), RoundedCornerShape(8.dp)) // Child-friendly green
                                .onGloballyPositioned { coordinates ->
                                    val position = coordinates.positionInWindow()
                                    val size = coordinates.size
                                    Log.d("DragAndDrop", "Drop Target $index Position: $position, Size: $size")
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
                            if (target.isOccupied) {
                                Text(text = target.expectedText, fontSize = 32.sp) // Increased font size
                            }
                        }
                        if (index < dropTargets.size - 1) {
                            Spacer(modifier = Modifier.width(8.dp)) // Small gap between drop targets
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp)) // Reduced vertical gap between rows

                // Draggable items
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    draggableItems.forEachIndexed { index, item ->
                        if (!item.isDropped) {
                            var offsetX by remember { mutableStateOf(item.currentOffset.x) }
                            var offsetY by remember { mutableStateOf(item.currentOffset.y) }
                            var cardSize by remember { mutableStateOf(IntSize.Zero) }
                            var currentGlobalPosition by remember { mutableStateOf(Offset.Zero) }
                            var isDragging by remember { mutableStateOf(false) }

                            val scale by animateFloatAsState(if (isDragging) 1.1f else 1f, label = "")

                            val density = LocalDensity.current

                            Card(
                                modifier = Modifier
                                    .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(8.dp))
                                    .scale(scale)
                                    .onGloballyPositioned {
                                        cardSize = it.size
                                        currentGlobalPosition = it.positionInWindow()
                                        Log.d("DragAndDrop", "Draggable Card Initial Position: ${it.positionInWindow()}, Size: $cardSize")
                                    }
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = { isDragging = true },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                offsetX += dragAmount.x
                                                offsetY += dragAmount.y
                                            },
                                            onDragEnd = {
                                                isDragging = false
                                                val cardCenter = Offset(
                                                    x = currentGlobalPosition.x + (cardSize.width / 2),
                                                    y = currentGlobalPosition.y + (cardSize.height / 2)
                                                )
                                                Log.d("DragAndDrop", "Card Center: $cardCenter")

                                                val dropTolerance = with(density) { 20.dp.toPx() }

                                                var droppedCorrectly = false
                                                Log.d("DragAndDrop", """--- OnDragEnd Debug ---
Draggable Item: ${item.text}, Current Center: $cardCenter""")

                                                dropTargets.forEachIndexed { targetIndex, target ->
                                                    val expandedBounds = Rect(
                                                        topLeft = Offset(target.bounds.topLeft.x - dropTolerance, target.bounds.topLeft.y - dropTolerance),
                                                        bottomRight = Offset(target.bounds.bottomRight.x + dropTolerance, target.bounds.bottomRight.y + dropTolerance)
                                                    )
                                                    Log.d("DragAndDrop", """Drop Target $targetIndex (Expected: ${target.expectedText}, Occupied: ${target.isOccupied})
  Original Bounds: ${target.bounds}
  Expanded Bounds: $expandedBounds
  Contains Check Result: ${expandedBounds.contains(cardCenter)}
  Text Match Check: ${item.text} == ${target.expectedText} -> ${item.text == target.expectedText}""")

                                                    if (expandedBounds.contains(cardCenter) && !target.isOccupied && item.text.lowercase() == target.expectedText.lowercase()) {
                                                        droppedCorrectly = true
                                                        dropTargets = dropTargets.toMutableList().apply {
                                                            this[targetIndex] = target.copy(isOccupied = true)
                                                        }
                                                        draggableItems = draggableItems.toMutableList().apply {
                                                            this[index] = item.copy(isDropped = true)
                                                        }
                                                        correctDrops++
                                                        offsetX = 0f
                                                        offsetY = 0f
                                                        return@forEachIndexed
                                                    }
                                                }

                                                if (!droppedCorrectly) {
                                                    offsetX = 0f
                                                    offsetY = 0f
                                                }
                                            }
                                        )
                                    },
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFA726)) // Child-friendly orange
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp) // Increased size for better visibility
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = item.text, fontSize = 32.sp) // Increased font size
                                }
                            }
                            if (index < draggableItems.size - 1) {
                                Spacer(modifier = Modifier.width(8.dp)) // Small gap between draggable items
                            }
                        }
                    }
                }
            }
        }
    }
}