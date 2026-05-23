package com.example.pronunciationcompanion

import com.example.pronunciationcompanion.ui.BubblePopGameScreen
import com.example.pronunciationcompanion.ui.TracingLettersGameScreen
import com.example.pronunciationcompanion.ui.WhiteboardScreen
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pronunciationcompanion.model.Progress
import com.example.pronunciationcompanion.ui.AddInfoScreen
import com.example.pronunciationcompanion.ui.DictionaryScreen
import com.example.pronunciationcompanion.ui.DragAndDropGameScreen
import com.example.pronunciationcompanion.ui.GamesScreen
import com.example.pronunciationcompanion.ui.MatchingGameScreen
import com.example.pronunciationcompanion.ui.WordBuildingGameScreen
import com.example.pronunciationcompanion.ui.WordListScreen
import com.example.pronunciationcompanion.ui.WordViewModel

@Composable
fun PronunciationCompanionApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val application = context.applicationContext as MyApplication

    var progress by remember { mutableStateOf(Progress()) }

    val appViewModel: WordViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val words by appViewModel.words.collectAsState()

    if (words.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        NavHost(navController = navController, startDestination = Routes.MAIN_SCREEN) {
            composable(Routes.MAIN_SCREEN) {
                MainScreen(
                    words = words,
                    navController = navController,
                    onWordSelected = { word ->
                        Log.d("MainActivity", "Word selected: ${word.word}")
                        navController.navigate("${Routes.WORD_DETAIL_SCREEN.substringBefore("/")}/${word.word}")
                    }
                )
            }
            composable(
                route = Routes.WORD_DETAIL_SCREEN,
                arguments = listOf(navArgument("word") { type = androidx.navigation.NavType.StringType })
            ) {
                    backStackEntry ->
                val wordString = backStackEntry.arguments?.getString("word")
                WordDetailScreen(wordName = wordString ?: "", navController = navController)
            }
            composable(Routes.QUIZZES_SCREEN) {
                QuizzesScreen(navController = navController)
            }
            composable(Routes.MULTIPLE_CHOICE_QUIZ_SCREEN) {
                MultipleChoiceQuizScreen(
                    navController = navController,
                    onQuizComplete = {
                        progress = progress.copy(multipleChoiceScore = it)
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.FILL_IN_THE_BLANKS_QUIZ_SCREEN) {
                FillInTheBlanksQuizScreen(
                    navController = navController,
                    onQuizComplete = {
                        progress = progress.copy(fillInTheBlanksScore = it)
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.LISTENING_QUIZ_SCREEN) {
                ListeningQuizScreen(
                    navController = navController,
                    onQuizComplete = {
                        progress = progress.copy(listeningQuizScore = it)
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.PROGRESS_SCREEN) {
                ProgressScreen(progress = progress, navController = navController)
            }
            composable(Routes.PARENTS_GUIDE_SCREEN) {
                ParentsGuideScreen(navController = navController)
            }
            composable(Routes.DICTIONARY_SCREEN) {
                DictionaryScreen(navController = navController)
            }
            composable(Routes.WORD_LIST_SCREEN) {
                WordListScreen(words = words, navController = navController)
            }
            composable(
                route = Routes.ADD_INFO_SCREEN,
                arguments = listOf(navArgument("word") { type = androidx.navigation.NavType.StringType; nullable = true })
            ) {
                    backStackEntry ->
                val word = backStackEntry.arguments?.getString("word")
                AddInfoScreen(navController = navController, word = word)
            }
            composable(Routes.PRACTICE_BY_CLUSTER_SCREEN) {
                PracticeByClusterScreen(navController = navController)
            }
            composable(
                route = Routes.CLUSTER_PRACTICE_SCREEN,
                arguments = listOf(navArgument("cluster") { type = androidx.navigation.NavType.StringType })
            ) {
                    backStackEntry ->
                val cluster = backStackEntry.arguments?.getString("cluster")
                if (cluster != null) {
                    ClusterPracticeScreen(cluster = cluster, navController = navController)
                } else {
                    Log.e("MainActivity", "Missing cluster for ClusterPracticeScreen. Popping back stack.")
                    navController.popBackStack()
                }
            }
            composable(
                route = Routes.CLUSTER_QUIZ_SCREEN,
                arguments = listOf(navArgument("cluster") { type = androidx.navigation.NavType.StringType })
            ) {
                    backStackEntry ->
                val cluster = backStackEntry.arguments?.getString("cluster")
                if (cluster != null) {
                    ClusterQuizScreen(cluster = cluster, navController = navController, onQuizComplete = {
                        navController.popBackStack()
                    })
                } else {
                    Log.e("MainActivity", "Missing cluster for ClusterQuizScreen. Popping back stack.")
                    navController.popBackStack()
                }
            }
            composable(Routes.ALPHABET_SCREEN) {
                AlphabetScreen(navController = navController)
            }
            composable(Routes.GAMES_SCREEN) {
                GamesScreen(navController = navController)
            }
            composable(Routes.DRAG_AND_DROP_GAME_SCREEN) {
                DragAndDropGameScreen(navController = navController, words = words)
            }
            composable(Routes.MATCHING_GAME_SCREEN) {
                MatchingGameScreen(navController = navController, words = words)
            }
            composable(Routes.WORD_BUILDING_GAME_SCREEN) {
                WordBuildingGameScreen(navController = navController, words = words)
            }
            composable(Routes.TRACING_LETTERS_GAME_SCREEN) {
                TracingLettersGameScreen(navController = navController)
            }
            composable(Routes.BUBBLE_POP_GAME_SCREEN) {
                BubblePopGameScreen(navController = navController, words = words)
            }
            composable(Routes.WHITEBOARD_SCREEN) {
                WhiteboardScreen(navController = navController)
            }
        }
    }
}