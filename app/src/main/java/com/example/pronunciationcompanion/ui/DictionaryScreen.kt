package com.example.pronunciationcompanion.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pronunciationcompanion.AppViewModelProvider
import com.example.pronunciationcompanion.Routes
import com.example.pronunciationcompanion.data.local.WordEntity
import com.example.pronunciationcompanion.data.mappers.toModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryScreen(navController: NavController) {
    val viewModel: WordViewModel = viewModel(factory = AppViewModelProvider.Factory)

    var searchText by remember { mutableStateOf("") }
    val wordState by viewModel.wordState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(modifier = Modifier
            .padding(paddingValues)
            .padding(16.dp)) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Enter word") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(onClick = { 
                coroutineScope.launch {
                    viewModel.getWord(searchText)
                }
            }) {
                Text("Search")
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (error != null) {
                Text(text = "Error: $error", color = MaterialTheme.colorScheme.error)
                LaunchedEffect(error) {
                    snackbarHostState.showSnackbar("Error: $error")
                }
            } else {
                wordState?.let { word ->
                    val wordModel = word.toModel()
                    Column(modifier = Modifier.clickable { navController.navigate("${Routes.WORD_DETAIL_SCREEN.substringBefore("/")}/${wordModel.word}") }) {
                        Text(text = "Word: ${wordModel.word}", style = MaterialTheme.typography.headlineSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        wordModel.ipa?.let { ipa ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "IPA: $ipa", style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { viewModel.speakEnglish(wordModel.word) }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen English")
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        wordModel.definition?.let { definition ->
                            Text(text = "Definition: $definition", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        wordModel.bengaliMeaning?.let { bengaliMeaning ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "Bengali Meaning: $bengaliMeaning", style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { viewModel.speakBengali(wordModel.word) }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen Bengali")
                                }
                            }
                        }
                    }
                } ?: run {
                    if (searchText.isNotBlank()) {
                        Text(text = "Word not found.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}