package com.example.pronunciationcompanion.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.asLiveData
import com.example.pronunciationcompanion.data.WordRepository
import com.example.pronunciationcompanion.utils.mapWordsToConsonantClusters

class HomeViewModel(private val wordRepository: WordRepository) : ViewModel() {

    val clusterToWordsMap: LiveData<Map<String, List<String>>> =
        wordRepository.getAllWords().asLiveData().map { wordList ->
            mapWordsToConsonantClusters(wordList)
        }
}
