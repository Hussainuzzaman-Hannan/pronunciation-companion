package com.example.pronunciationcompanion

import android.app.Application
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pronunciationcompanion.model.Word
import com.example.pronunciationcompanion.ui.WordViewModel
import com.example.pronunciationcompanion.viewmodel.ListeningQuestion
import com.example.pronunciationcompanion.viewmodel.QuizUiState
import com.example.pronunciationcompanion.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeningQuizScreen(
    navController: NavController,
    onQuizComplete: (Int) -> Unit
) {
    val viewModel: QuizViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val quizState by viewModel.listeningQuizState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadListeningQuizQuestions()
    }

    when (val state = quizState) {
        is QuizUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is QuizUiState.Success -> {
            QuizContent(
                questions = state.questions,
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
                Text(text = stringResource(R.string.not_enough_words_for_quiz))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuizContent(
    questions: List<ListeningQuestion>,
    navController: NavController,
    onQuizComplete: (Int) -> Unit
) {
    val viewModel: WordViewModel = viewModel(factory = AppViewModelProvider.Factory)

    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswered by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }

    if (currentQuestionIndex >= questions.size) {
        Log.d("ListeningQuizScreen", "Quiz finished. Score: $score")
        LaunchedEffect(Unit) {
            onQuizComplete(score)
        }
        return
    }

    val currentQuestion = questions[currentQuestionIndex]

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.listening_quiz_title)) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Listen Button
            Button(
                onClick = { viewModel.speakEnglish(currentQuestion.word.word) },
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, stringResource(R.string.listen_button))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.listen_button))
            }

            currentQuestion.options.forEach { option ->
                val isCorrect = isAnswered && option == currentQuestion.correctAnswer.word
                val isWrong = isAnswered && option == selectedOption && option != currentQuestion.correctAnswer.word

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable(enabled = !isAnswered) {
                            selectedOption = option
                            isAnswered = true
                            if (option == currentQuestion.correctAnswer.word) {
                                score++
                                Log.d("ListeningQuizScreen", "Correct answer!")
                            } else {
                                Log.d("ListeningQuizScreen", "Incorrect answer.")
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isCorrect -> Color.Green.copy(alpha = 0.3f)
                            isWrong -> Color.Red.copy(alpha = 0.3f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Text(
                        text = option,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (isAnswered) {
                val feedbackMessage = if (selectedOption == currentQuestion.correctAnswer.word) stringResource(R.string.correct_feedback) else stringResource(R.string.incorrect_feedback)
                LaunchedEffect(feedbackMessage) {
                    snackbarHostState.showSnackbar(feedbackMessage)
                }
                Button(onClick = {
                    selectedOption = null
                    isAnswered = false
                    currentQuestionIndex++
                }) {
                    Text(if (currentQuestionIndex < questions.size - 1) stringResource(R.string.next_button) else stringResource(R.string.finish_quiz_button))
                }
            }
        }
    }
}