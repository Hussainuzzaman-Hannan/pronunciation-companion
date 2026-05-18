package com.example.pronunciationcompanion

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pronunciationcompanion.model.Word
import com.example.pronunciationcompanion.ui.WordViewModel
import com.example.pronunciationcompanion.ui.components.HighlightedText
import com.google.accompanist.flowlayout.FlowRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordDetailScreen(
    wordName: String,
    navController: NavController
) {
    val viewModel: WordViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val wordState by viewModel.wordState.collectAsState()
    val syllables by viewModel.syllables.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(wordName) {
        viewModel.getWordDetails(wordName)
    }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.word_details_title)) },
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
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (error != null) {
                Text(text = "Error: ${error}", color = MaterialTheme.colorScheme.error)
                LaunchedEffect(error) {
                    snackbarHostState.showSnackbar("Error: ${error}")
                }
            } else {
                wordState?.let { word ->
                    // Word as headline
                    Text(
                        text = word.word,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Cluster Tag
                    word.cluster?.let { cluster ->
                        if (cluster.isNotBlank()) {
                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Text(
                                    text = cluster,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        } else {
                            Button(onClick = { navController.navigate("add_info/${word.word}/cluster") }) {
                                Text(stringResource(R.string.add_cluster_button))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // IPA
                    word.englishPronunciation?.let { englishPronunciation ->
                        if (englishPronunciation.isNotBlank()) {
                            Text(
                                text = englishPronunciation,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Gray
                            )
                        } else {
                            Button(onClick = { navController.navigate("add_info/${word.word}/ipa") }) {
                                Text(stringResource(R.string.add_ipa_button))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // English Section
                    Text(
                        text = stringResource(R.string.english_section_title),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (word.definition?.isNotBlank() == true) {
                            Text(text = word.definition ?: "", style = MaterialTheme.typography.bodyLarge)
                        } else {
                            Text(text = stringResource(R.string.no_definition_available), style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { viewModel.speakEnglish(word.word) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, stringResource(R.string.listen_english_description))
                        }
                    }
                    word.explanation?.let { explanation ->
                        if (explanation.isNotBlank()) {
                            Text(text = stringResource(R.string.explanation_prefix) + explanation, style = MaterialTheme.typography.bodyMedium)
                        } else {
                            Button(onClick = { navController.navigate("add_info/${word.word}/definition") }) {
                                Text(stringResource(R.string.add_explanation_button))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Bangla Section
                    Text(
                        text = stringResource(R.string.bengali_section_title),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (word.bengaliMeaning?.isNotBlank() == true) {
                            Text(text = word.bengaliMeaning ?: "", style = MaterialTheme.typography.bodyLarge)
                        } else {
                            Text(text = stringResource(R.string.no_bengali_meaning_available), style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { word.bengaliMeaning?.let { viewModel.speakBengali(it) } }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, stringResource(R.string.listen_bengali_description))
                        }
                    }
                    word.bengaliPronunciation?.let { bengaliPronunciation ->
                        if (bengaliPronunciation.isNotBlank()) {
                            Text(text = stringResource(R.string.pronunciation_prefix) + bengaliPronunciation, style = MaterialTheme.typography.bodyMedium)
                        } else {
                            Button(onClick = { navController.navigate("add_info/${word.word}/bengaliMeaning") }) {
                                Text(stringResource(R.string.add_bengali_pronunciation_button))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Example Sentence
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.example_sentence_title),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            word.exampleSentence?.let { exampleSentence ->
                                if (exampleSentence.isNotBlank()) {
                                    Text(text = exampleSentence, style = MaterialTheme.typography.bodyLarge)
                                } else {
                                    Text(text = stringResource(R.string.no_example_sentence_available), style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                                    Button(onClick = { navController.navigate("add_info/${word.word}/exampleSentence") }) {
                                        Text(stringResource(R.string.add_example_sentence_button))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Syllable Breakdown
                    Text(
                        text = stringResource(R.string.syllables_title),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    if (syllables.isNotEmpty()) {
                        FlowRow(modifier = Modifier.fillMaxWidth()) {
                            syllables.forEach { syllable ->
                                Card(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .clickable { viewModel.speakEnglish(syllable) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                                ) {
                                    Text(
                                        text = syllable,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.no_syllable_breakdown_available_message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f)) // Pushes content to top

                    // Bottom Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(onClick = { navController.navigate("add_info?word=${word.word}") }) {
                            Icon(Icons.Filled.Edit, stringResource(R.string.edit_word_description))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.edit_button_text))
                        }
                        Button(onClick = { viewModel.updateIsLearned(word.word, !word.isLearned) }) {
                            Text(if (word.isLearned) stringResource(R.string.mark_as_unlearned_button) else stringResource(R.string.mark_as_learned_button))
                        }
                    }
                }
            }
        }
    }
}
