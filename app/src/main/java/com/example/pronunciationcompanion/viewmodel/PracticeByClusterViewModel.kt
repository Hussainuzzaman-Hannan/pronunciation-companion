package com.example.pronunciationcompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pronunciationcompanion.data.WordRepository
import com.example.pronunciationcompanion.model.Word
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

import kotlinx.coroutines.flow.map

class PracticeByClusterViewModel(wordRepository: WordRepository) : ViewModel() {

    val words: StateFlow<List<Word>> = wordRepository.getAllWordsAsModel()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getWordsForCluster(cluster: String): StateFlow<List<Word>> {
        return words.map { allWords ->
            allWords.filter { it.cluster == cluster }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }
}