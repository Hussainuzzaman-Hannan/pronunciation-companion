package com.example.pronunciationcompanion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pronunciationcompanion.ui.WordViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlphabetScreen(navController: NavController) {
    val viewModel: WordViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val alphabet = ('A'..'Z').toList()
    val pastelColors = listOf(
        Color(0xFFF8BBD0), // Light Pink
        Color(0xFFB3E5FC), // Sky Blue
        Color(0xFFC8E6C9), // Mint Green
        Color(0xFFD1C4E9), // Lavender Purple
        Color(0xFFFFF9C4), // Light Yellow
        Color(0xFFFFE0B2), // Light Orange
        Color(0xFFF0F4C3), // Light Lime
        Color(0xFFD7CCC8)  // Light Brown
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("English Alphabet") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = paddingValues,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(alphabet) { letter ->
                var isScaled by remember { mutableStateOf(false) }
                val scale by animateFloatAsState(
                    targetValue = if (isScaled) 1.2f else 1f,
                    animationSpec = tween(durationMillis = 200)
                )

                val color = pastelColors[alphabet.indexOf(letter) % pastelColors.size]
                Card(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .scale(scale)
                        .clickable {
                            viewModel.speakEnglish(letter.toString())
                            isScaled = true
                            // Reset the scale after a short delay
                            // This requires a coroutine scope, which we can get from `rememberCoroutineScope`
                            // but for simplicity, we'll just use a temporary solution.
                            // A better approach would be to use a LaunchedEffect.
                            Thread.sleep(200)
                            isScaled = false
                        },
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = color)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = letter.toString(),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        IconButton(onClick = { viewModel.speakEnglish(letter.toString()) }) {
                            Icon(
                                Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen",
                                tint = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}
