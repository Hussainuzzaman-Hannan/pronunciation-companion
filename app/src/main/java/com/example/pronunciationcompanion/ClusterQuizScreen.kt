package com.example.pronunciationcompanion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.pronunciationcompanion.viewmodel.QuizUiState
import com.example.pronunciationcompanion.viewmodel.QuizViewModel
import androidx.compose.runtime.LaunchedEffect

@Composable
fun ClusterQuizScreen(
    cluster: String,
    navController: NavController,
    onQuizComplete: (Int) -> Unit
) {
    val viewModel: QuizViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val quizState by viewModel.clusterQuizState.collectAsState()

    LaunchedEffect(cluster) {
        viewModel.loadClusterQuizQuestions(cluster)
    }

    when (val state = quizState) {
        is QuizUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is QuizUiState.Success -> {
            MultipleChoiceQuizScreen(
                navController = navController,
                onQuizComplete = onQuizComplete
            )
        }
        is QuizUiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = state.message)
            }
        }
        is QuizUiState.Empty -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = stringResource(R.string.not_enough_words_for_cluster_quiz))
            }
        }
    }
}