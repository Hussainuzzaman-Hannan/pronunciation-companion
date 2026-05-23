package com.example.pronunciationcompanion

import android.app.Application
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pronunciationcompanion.ui.components.HighlightedText
import com.example.pronunciationcompanion.ui.components.WordCard
import com.example.pronunciationcompanion.ui.theme.PronunciationCompanionTheme
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.Extension
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pronunciationcompanion.data.WordRepository
import com.example.pronunciationcompanion.ui.WordViewModel
import com.example.pronunciationcompanion.data.mappers.toModel
import com.example.pronunciationcompanion.ui.DictionaryScreen
import com.example.pronunciationcompanion.ui.AddInfoScreen
import com.example.pronunciationcompanion.ui.WordListScreen
import com.example.pronunciationcompanion.ui.GamesScreen
import com.example.pronunciationcompanion.ui.MatchingGameScreen
import com.example.pronunciationcompanion.ui.DragAndDropGameScreen
import com.example.pronunciationcompanion.ui.WordBuildingGameScreen
import com.example.pronunciationcompanion.model.Word
import com.example.pronunciationcompanion.model.Progress
import com.example.pronunciationcompanion.data.local.WordEntity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PronunciationCompanionTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PronunciationCompanionApp()
                }
            }
        }
    }
}

object Routes {
    const val MAIN_SCREEN = "main"
    const val WORD_DETAIL_SCREEN = "word_detail/{word}"
    const val QUIZZES_SCREEN = "quizzes"
    const val MULTIPLE_CHOICE_QUIZ_SCREEN = "multiple_choice_quiz"
    const val FILL_IN_THE_BLANKS_QUIZ_SCREEN = "fill_in_the_blanks_quiz"
    const val LISTENING_QUIZ_SCREEN = "listening_quiz"
    const val ADD_WORD_SCREEN = "add_word"
    const val PROGRESS_SCREEN = "progress"
    const val PARENTS_GUIDE_SCREEN = "parents_guide"
    const val DICTIONARY_SCREEN = "dictionary"
    const val ADD_INFO_SCREEN = "add_info?word={word}"
    const val WORD_LIST_SCREEN = "word_list"
    const val PRACTICE_BY_CLUSTER_SCREEN = "practice_by_cluster"
    const val CLUSTER_PRACTICE_SCREEN = "cluster_practice/{cluster}"
    const val CLUSTER_QUIZ_SCREEN = "cluster_quiz/{cluster}"
    const val ALPHABET_SCREEN = "alphabet"
    const val GAMES_SCREEN = "games"
    const val DRAG_AND_DROP_GAME_SCREEN = "drag_and_drop_game"
    const val MATCHING_GAME_SCREEN = "matching_game"
    const val WORD_BUILDING_GAME_SCREEN = "word_building_game"
    const val TRACING_LETTERS_GAME_SCREEN = "tracing_letters_game"
    const val BUBBLE_POP_GAME_SCREEN = "bubble_pop_game"
    const val WHITEBOARD_SCREEN = "whiteboard"
}

data class HomeItem(val title: String, val icon: ImageVector, val route: String, val color: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    words: List<Word>,
    navController: NavController,
    onWordSelected: (Word) -> Unit
) {
    val sections = listOf(
        "Learning Zone" to listOf(
            HomeItem("Alphabet", Icons.Default.Abc, Routes.ALPHABET_SCREEN, Color(0xFF795548)),
            HomeItem("Quizzes", Icons.Default.Quiz, Routes.QUIZZES_SCREEN, Color(0xFF2196F3)),
            HomeItem("Practice by Cluster", Icons.Default.Book, Routes.PRACTICE_BY_CLUSTER_SCREEN, Color(0xFF9C27B0)),
            HomeItem("Word List", Icons.AutoMirrored.Filled.List, Routes.WORD_LIST_SCREEN, Color(0xFF607D8B))
        ),
        "Your Journey" to listOf(
            HomeItem("Games & Activities", Icons.Default.Extension, Routes.GAMES_SCREEN, Color(0xFF00BCD4)),
            HomeItem("Add New Word", Icons.Default.Add, Routes.ADD_INFO_SCREEN, Color(0xFF4CAF50)),
            HomeItem("View Progress", Icons.Default.Star, Routes.PROGRESS_SCREEN, Color(0xFFFF9800))
        ),
        "Explore" to listOf(
            HomeItem("Guidance for Parents", Icons.AutoMirrored.Filled.Help, Routes.PARENTS_GUIDE_SCREEN, Color(0xFF009688)),
            HomeItem("Dictionary", Icons.Default.Book, Routes.DICTIONARY_SCREEN, Color(0xFF263238))
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // App title card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp), ambientColor = Color.Blue, spotColor = Color.Green),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // Sections
        sections.forEachIndexed { index, (title, items) ->
            if (index > 0) Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
            )

            val rows = items.chunked(2)
            rows.forEachIndexed { rowIndex, rowItems ->
                if (rowIndex > 0) Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(80.dp)
                                .clickable { navController.navigate(item.route) }
                                .shadow(
                                    elevation = 6.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    ambientColor = Color.Black.copy(alpha = 0.15f),
                                    spotColor = Color.Black.copy(alpha = 0.15f)
                                ),
                            colors = CardDefaults.cardColors(containerColor = item.color),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Icon(
                                    item.icon,
                                    contentDescription = item.title,
                                    modifier = Modifier.size(28.dp),
                                    tint = Color.White.copy(alpha = 0.9f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    PronunciationCompanionTheme {
        PronunciationCompanionApp()
    }
}