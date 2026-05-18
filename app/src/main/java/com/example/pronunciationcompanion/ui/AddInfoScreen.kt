package com.example.pronunciationcompanion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.pronunciationcompanion.AppViewModelProvider
import com.example.pronunciationcompanion.model.Word

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddInfoScreen(
    navController: NavController,
    word: String? // Now optional
) {
    val viewModel: WordViewModel = viewModel(factory = AppViewModelProvider.Factory)

    var wordValue by remember { mutableStateOf("") }
    var clusterValue by remember { mutableStateOf("") }
    var bengaliMeaningValue by remember { mutableStateOf("") }
    var exampleSentenceValue by remember { mutableStateOf("") }

    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    val scope = rememberCoroutineScope() // Moved here

    // Fetch word data if editing an existing word
    LaunchedEffect(word) {
        if (word != null && word != "new_word") { // "new_word" is a placeholder for adding new words
            val existingWord = viewModel.getWord(word)
            existingWord?.let {
                wordValue = it.word
                clusterValue = it.cluster ?: ""
                bengaliMeaningValue = it.bengaliMeaning ?: ""
                exampleSentenceValue = it.exampleSentence ?: ""
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (word == null || word == "new_word") "Add New Word" else "Edit Word") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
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
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = wordValue,
                onValueChange = { wordValue = it },
                label = { Text("Enter Word") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = word != null && word != "new_word" // Make word field read-only when editing
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = clusterValue,
                onValueChange = { clusterValue = it },
                label = { Text("Enter Cluster") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = bengaliMeaningValue,
                onValueChange = { bengaliMeaningValue = it },
                label = { Text("Enter Bengali Meaning") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = exampleSentenceValue,
                onValueChange = { exampleSentenceValue = it },
                label = { Text("Enter Example Sentence") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                if (wordValue.isNotBlank()) {
                    scope.launch {
                        val currentWord = if (word != null && word != "new_word") viewModel.getWord(word) else null
                        val wordToSave = if (currentWord != null) {
                            currentWord.copy(
                                word = wordValue,
                                cluster = clusterValue.ifBlank { null },
                                bengaliMeaning = bengaliMeaningValue.ifBlank { null },
                                exampleSentence = exampleSentenceValue.ifBlank { null }
                            )
                        } else {
                            Word(
                                id = 0, // Room will auto-generate for new words
                                word = wordValue,
                                cluster = clusterValue.ifBlank { null },
                                englishPronunciation = null,
                                bengaliPronunciation = null,
                                explanation = null,
                                exampleSentence = exampleSentenceValue.ifBlank { null },
                                ipa = null,
                                definition = null,
                                bengaliMeaning = bengaliMeaningValue.ifBlank { null },
                                syllableBreakdown = null,
                                isLearned = false
                            )
                        }

                        if (word == null || word == "new_word") {
                            viewModel.insertWord(wordToSave)
                        } else {
                            viewModel.updateWord(wordToSave)
                        }
                        navController.popBackStack()
                    }
                } else {
                    // Handle empty word case if needed
                    navController.popBackStack()
                }
            }) {
                Text("Save")
            }

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (error != null) {
                Text(text = "Error: ${error}", color = MaterialTheme.colorScheme.error)
                LaunchedEffect(error) {
                    snackbarHostState.showSnackbar("Error: ${error}")
                }
            } else {
                LaunchedEffect(Unit) {}
            }
        }
    }
}
