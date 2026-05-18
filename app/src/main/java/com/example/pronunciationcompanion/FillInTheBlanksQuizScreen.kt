package com.example.pronunciationcompanion

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pronunciationcompanion.model.Word
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pronunciationcompanion.viewmodel.FillInTheBlanksQuestion
import com.example.pronunciationcompanion.viewmodel.QuizUiState
import com.example.pronunciationcompanion.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FillInTheBlanksQuizScreen(
    navController: NavController,
    onQuizComplete: (Int) -> Unit
) {
    val viewModel: QuizViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val quizState by viewModel.fillInTheBlanksState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadFillInTheBlanksQuestions()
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
    questions: List<FillInTheBlanksQuestion>,
    navController: NavController,
    onQuizComplete: (Int) -> Unit
) {
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswered by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }

    if (currentQuestionIndex >= questions.size) {
        Log.d("FillInTheBlanksQuizScreen", "Quiz finished. Score: $score")
        LaunchedEffect(Unit) {
            onQuizComplete(score)
            navController.popBackStack()
        }
        return
    }

    val currentQuestion = questions[currentQuestionIndex]

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.fill_in_the_blanks_quiz_title)) })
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
            Text(
                text = currentQuestion.sentence,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            currentQuestion.options.forEach { option ->
                val isCorrect = isAnswered && option == currentQuestion.correctAnswer
                val isWrong = isAnswered && option == selectedOption && option != currentQuestion.correctAnswer

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable(enabled = !isAnswered) {
                            selectedOption = option
                            isAnswered = true
                            if (option == currentQuestion.correctAnswer) {
                                score++
                                Log.d("FillInTheBlanksQuizScreen", "Correct answer!")
                            } else {
                                Log.d("FillInTheBlanksQuizScreen", "Incorrect answer.")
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
                val feedbackMessage = if (selectedOption == currentQuestion.correctAnswer) stringResource(R.string.correct_feedback) else stringResource(R.string.incorrect_feedback)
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