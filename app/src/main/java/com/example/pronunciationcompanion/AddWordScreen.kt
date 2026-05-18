package com.example.pronunciationcompanion

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pronunciationcompanion.ui.WordViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWordScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val viewModel: WordViewModel = viewModel(factory = AppViewModelProvider.Factory)

    var wordText by remember { mutableStateOf("") }
    var ipaText by remember { mutableStateOf("") }
    var definitionText by remember { mutableStateOf("") }
    var bengaliMeaningText by remember { mutableStateOf("") }
    var bengaliPronunciationText by remember { mutableStateOf("") }
    var exampleSentenceText by remember { mutableStateOf("") }
    var clusterText by remember { mutableStateOf("") }

    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_new_word_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back_button_description))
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
                value = wordText,
                onValueChange = { wordText = it },
                label = { Text(stringResource(R.string.english_word_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = clusterText,
                onValueChange = { clusterText = it },
                label = { Text(stringResource(R.string.cluster_optional_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = ipaText,
                onValueChange = { ipaText = it },
                label = { Text(stringResource(R.string.ipa_optional_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = definitionText,
                onValueChange = { definitionText = it },
                label = { Text(stringResource(R.string.english_definition_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = bengaliMeaningText,
                onValueChange = { bengaliMeaningText = it },
                label = { Text(stringResource(R.string.bengali_meaning_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = bengaliPronunciationText,
                onValueChange = { bengaliPronunciationText = it },
                label = { Text(stringResource(R.string.bengali_pronunciation_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = exampleSentenceText,
                onValueChange = { exampleSentenceText = it },
                label = { Text(stringResource(R.string.example_sentence_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.addWord(
                        wordText = wordText,
                        ipaText = ipaText,
                        definitionText = definitionText,
                        bengaliMeaningText = bengaliMeaningText,
                        bengaliPronunciationText = bengaliPronunciationText,
                        exampleSentenceText = exampleSentenceText,
                        clusterText = clusterText
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text(stringResource(R.string.save_word_button))
                }
            }

            LaunchedEffect(error) {
                error?.let {
                    scope.launch {
                        snackbarHostState.showSnackbar(it)
                    }
                }
            }

            val wordAddedMessage = stringResource(R.string.word_added_successfully)
            LaunchedEffect(viewModel.words) {
                if (!isLoading && error == null) {
                    scope.launch {
                        snackbarHostState.showSnackbar(wordAddedMessage)
                        navController.popBackStack()
                    }
                }
            }
        }
    }
}
