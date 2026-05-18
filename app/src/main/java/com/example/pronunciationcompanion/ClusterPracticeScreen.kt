package com.example.pronunciationcompanion

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.pronunciationcompanion.ui.WordViewModel
import com.example.pronunciationcompanion.viewmodel.PracticeByClusterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClusterPracticeScreen(
    cluster: String,
    navController: NavController
) {
    val wordViewModel: WordViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val practiceViewModel: PracticeByClusterViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val clusterWords by practiceViewModel.getWordsForCluster(cluster).collectAsState(initial = emptyList())
    var currentWordIndex by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.practice_cluster_title, cluster)) })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (clusterWords.isNotEmpty()) {
                val currentWord = clusterWords[currentWordIndex]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = currentWord.word, style = MaterialTheme.typography.headlineLarge)
                        Text(text = currentWord.ipa ?: "", style = MaterialTheme.typography.bodyLarge)
                        IconButton(onClick = { wordViewModel.speakEnglish(currentWord.word) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, stringResource(R.string.listen_button))
                        }
                        Text(text = currentWord.syllableBreakdown ?: "", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = { currentWordIndex = (currentWordIndex - 1 + clusterWords.size) % clusterWords.size }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.previous_button_description))
                    }
                    IconButton(onClick = { currentWordIndex = (currentWordIndex + 1) % clusterWords.size }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, stringResource(R.string.next_button_description))
                    }
                }

                Button(onClick = { navController.navigate("${Routes.CLUSTER_QUIZ_SCREEN.substringBefore("/")}/${cluster}") }) {
                    Text(stringResource(R.string.take_quiz_button))
                }
            } else {
                Text(stringResource(R.string.no_words_for_cluster))
            }
        }
    }
}