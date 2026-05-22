package com.example.pronunciationcompanion

import android.util.Log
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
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
            FillQuizContent(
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
private fun FillQuizContent(
    questions: List<FillInTheBlanksQuestion>,
    navController: NavController,
    onQuizComplete: (Int) -> Unit
) {
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswered by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    var showResult by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val total = questions.size

    // ── Result Screen ─────────────────────────────────────────────────────────
    if (showResult) {
        FillQuizResultScreen(
            score = score,
            total = total,
            onBack = {
                onQuizComplete(score)
                navController.popBackStack()
            },
            onRetry = {
                currentQuestionIndex = 0
                selectedOption = null
                isAnswered = false
                score = 0
                showResult = false
            }
        )
        return
    }

    val currentQuestion = questions[currentQuestionIndex]

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.fill_in_the_blanks_quiz_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── Progress & Score row ──────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${currentQuestionIndex + 1}/$total",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = "✅ $score / $currentQuestionIndex",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // ── Progress bar ──────────────────────────────────────────────────
            LinearProgressIndicator(
                progress = { (currentQuestionIndex + 1).toFloat() / total.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .padding(bottom = 4.dp),
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Sentence with blank ───────────────────────────────────────────
            Text(
                text = "Fill in the blank:",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Text(
                    text = currentQuestion.sentence,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                )
            }

            // ── Options ───────────────────────────────────────────────────────
            Text(
                text = "Choose the correct word:",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            currentQuestion.options.forEach { option ->
                val isCorrect = isAnswered && option == currentQuestion.correctAnswer
                val isWrong   = isAnswered && option == selectedOption && option != currentQuestion.correctAnswer

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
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
                            isCorrect -> Color(0xFF4CAF50).copy(alpha = 0.3f)
                            isWrong   -> Color(0xFFF44336).copy(alpha = 0.3f)
                            else      -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    elevation = CardDefaults.cardElevation(if (isAnswered) 0.dp else 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        if (isCorrect) Text("✅", fontSize = 18.sp)
                        if (isWrong)   Text("❌", fontSize = 18.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Next / Finish button ──────────────────────────────────────────
            if (isAnswered) {
                val feedbackMessage = if (selectedOption == currentQuestion.correctAnswer)
                    stringResource(R.string.correct_feedback)
                else
                    stringResource(R.string.incorrect_feedback)

                LaunchedEffect(currentQuestionIndex) {
                    snackbarHostState.showSnackbar(feedbackMessage)
                }

                val isLast = currentQuestionIndex >= total - 1
                Button(
                    onClick = {
                        if (isLast) {
                            showResult = true
                        } else {
                            selectedOption = null
                            isAnswered = false
                            currentQuestionIndex++
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isLast) "See Results 🏁" else stringResource(R.string.next_button),
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

// ── Result Screen ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FillQuizResultScreen(
    score: Int,
    total: Int,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    val percentage = if (total > 0) (score * 100) / total else 0
    val (emoji, message) = when {
        percentage >= 90 -> "🏆" to "Excellent!"
        percentage >= 70 -> "🎉" to "Great job!"
        percentage >= 50 -> "👍" to "Not bad!"
        else             -> "💪" to "Keep practising!"
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Quiz Results") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 72.sp)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = message,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Out of $total questions",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$score correct",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$percentage%",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { percentage / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp),
                        color = when {
                            percentage >= 70 -> Color(0xFF4CAF50)
                            percentage >= 50 -> Color(0xFFFFC107)
                            else             -> Color(0xFFF44336)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("🔄  Try Again", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("← Back to Menu", fontSize = 16.sp)
            }
        }
    }
}