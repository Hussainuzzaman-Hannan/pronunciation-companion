package com.example.pronunciationcompanion.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.pronunciationcompanion.Routes
import com.example.pronunciationcompanion.HomeItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen(navController: NavController) {
    val gameItems = listOf(
        HomeItem("Drag and Drop", Icons.Default.PanTool, Routes.DRAG_AND_DROP_GAME_SCREEN, Color(0xFFF44336)), // Red
        HomeItem("Matching Game", Icons.Default.Shuffle, Routes.MATCHING_GAME_SCREEN, Color(0xFFE91E63)), // Pink
        HomeItem("Word Building", Icons.Default.Create, Routes.WORD_BUILDING_GAME_SCREEN, Color(0xFF9C27B0)), // Purple
        HomeItem("Tracing Letters", Icons.Default.Draw, Routes.TRACING_LETTERS_GAME_SCREEN, Color(0xFF673AB7)), // Deep Purple
        HomeItem("Bubble Pop", Icons.Default.BubbleChart, Routes.BUBBLE_POP_GAME_SCREEN, Color(0xFF3F51B5)), // Indigo
        HomeItem("Whiteboard", Icons.Default.Edit, Routes.WHITEBOARD_SCREEN, Color(0xFF00897B)) // Teal
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp), ambientColor = Color.Blue, spotColor = Color.Green),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Interactive Games & Activities",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(gameItems.size) { index ->
                val item = gameItems[index]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clickable { navController.navigate(item.route) }
                        .shadow(elevation = 12.dp, shape = RoundedCornerShape(16.dp), ambientColor = Color.Black.copy(alpha = 0.2f), spotColor = Color.Black.copy(alpha = 0.2f)),
                    colors = CardDefaults.cardColors(containerColor = item.color)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(item.icon, contentDescription = item.title, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(item.title, style = MaterialTheme.typography.bodyLarge, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}