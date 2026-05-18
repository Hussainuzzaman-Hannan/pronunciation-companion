package com.example.pronunciationcompanion.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pronunciationcompanion.data.WordRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import java.util.Locale
import android.speech.tts.TextToSpeech
import com.example.pronunciationcompanion.data.mappers.toModel
import com.example.pronunciationcompanion.model.Word
import com.example.pronunciationcompanion.util.rememberTextToSpeech
import com.example.pronunciationcompanion.util.speak

// ViewModel for ClusterWordListScreen
class ClusterWordListViewModel(private val wordRepository: WordRepository, private val cluster: String) : ViewModel() {

    private val _wordsForCluster = androidx.lifecycle.MutableLiveData<List<Word>>()
    val wordsForCluster: LiveData<List<Word>> = _wordsForCluster

    init {
        loadWordsForCluster()
    }

    private fun loadWordsForCluster() {
        viewModelScope.launch {
            val allWords = wordRepository.getAllWords().first()
            val filteredWords = allWords?.filter { it.word.contains(cluster, ignoreCase = true) }?.map { it.toModel() } ?: emptyList()
            _wordsForCluster.postValue(filteredWords)
        }
    }

    // Factory for ClusterWordListViewModel
    class Factory(private val wordRepository: WordRepository, private val cluster: String) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ClusterWordListViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ClusterWordListViewModel(wordRepository, cluster) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

@Composable
fun ClusterWordListScreen(cluster: String, wordRepository: WordRepository) {
    val viewModel: ClusterWordListViewModel = viewModel(factory = ClusterWordListViewModel.Factory(wordRepository, cluster))
    val words by viewModel.wordsForCluster.observeAsState(initial = emptyList())

    val textToSpeech = rememberTextToSpeech()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Words with cluster: \"$cluster\"",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (words.isEmpty()) {
            Text("No words found for this cluster.")
        } else {
            LazyColumn {
                items(words) { word ->
                    WordListItem(word = word) { textToSpeech.speak(word.word, TextToSpeech.QUEUE_FLUSH, null, null) }
                }
            }
        }
    }
}

@Composable
fun WordListItem(word: Word, onSpeakClick: (Word) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = word.word,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onSpeakClick(word) }) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak")
                }
            }
            Text(
                text = "Bengali: ${word.bengaliMeaning}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Sentence: ${word.exampleSentence}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
