package com.example.pronunciationcompanion.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pronunciationcompanion.data.local.WordEntity
import com.example.pronunciationcompanion.data.WordRepository
import com.example.pronunciationcompanion.data.sampleWords
import com.example.pronunciationcompanion.data.mappers.toEntity
import com.example.pronunciationcompanion.data.mappers.toModel
import com.example.pronunciationcompanion.util.SyllableBreaker
import com.example.pronunciationcompanion.util.TextToSpeechManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

class WordViewModel(application: Application, private val repository: WordRepository) : AndroidViewModel(application) {

    private val ttsManager = TextToSpeechManager(application.applicationContext)

    val words: StateFlow<List<com.example.pronunciationcompanion.model.Word>> = repository.getAllWordsAsModel()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _wordState = MutableStateFlow<WordEntity?>(null)
    val wordState: StateFlow<WordEntity?> = _wordState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _syllables = MutableStateFlow<List<String>>(emptyList())
    val syllables: StateFlow<List<String>> = _syllables

    

    suspend fun getWord(word: String): com.example.pronunciationcompanion.model.Word? {
        _isLoading.value = true
        _error.value = null
        return try {
            val fetchedWordEntity = repository.getWord(word)
            val fetchedWord = fetchedWordEntity?.toModel()
            if (fetchedWord == null) {
                Log.e("WordViewModel", "Word not found in DB or API: $word")
            }
            fetchedWord
        } catch (e: Exception) {
            _error.value = "Failed to fetch word: ${e.message}"
            Log.e("WordViewModel", "Error fetching word: $word", e)
            null
        } finally {
            _isLoading.value = false
        }
    }

    fun getWordDetails(word: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val fetchedWord = repository.getWord(word)?.toModel()
                _wordState.value = fetchedWord?.toEntity()
                fetchedWord?.let {
                    _syllables.value = SyllableBreaker.getSyllables(it.word)
                }
            } catch (e: Exception) {
                _error.value = "Failed to fetch word details: ${e.message}"
                Log.e("WordViewModel", "Error fetching word details for: $word", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun speakEnglish(text: String) {
        ttsManager.speak(text, Locale.US)
    }

    fun speakBengali(text: String) {
        ttsManager.speak(text, Locale("bn", "BD"))
    }

    fun updateWord(word: com.example.pronunciationcompanion.model.Word) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.updateWordEntity(word.toEntity())
                Log.d("WordViewModel", "Word updated: ${word.word}")
            } catch (e: Exception) {
                _error.value = "Failed to update word: ${word.word} - ${e.message}"
                Log.e("WordViewModel", "Error updating word: ${word.word}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun insertWord(word: com.example.pronunciationcompanion.model.Word) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.updateWordEntity(word.toEntity()) // Using update with REPLACE strategy to insert
                Log.d("WordViewModel", "Word inserted: ${word.word}")
            } catch (e: Exception) {
                _error.value = "Failed to save word: ${e.message}"
                Log.e("WordViewModel", "Error inserting word: ${word.word}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addWord(
        wordText: String,
        ipaText: String,
        definitionText: String,
        bengaliMeaningText: String,
        bengaliPronunciationText: String,
        exampleSentenceText: String,
        clusterText: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                if (wordText.isNotBlank()) {
                    val newWordEntity = com.example.pronunciationcompanion.model.Word(
                        word = wordText,
                        ipa = ipaText.ifBlank { null },
                        definition = definitionText.ifBlank { null },
                        bengaliMeaning = bengaliMeaningText.ifBlank { null },
                        cluster = clusterText.ifBlank { null },
                        englishPronunciation = ipaText.ifBlank { null }, // Assuming IPA is used for English pronunciation
                        bengaliPronunciation = bengaliPronunciationText.ifBlank { null },
                        explanation = definitionText.ifBlank { null }, // Assuming definition is used for explanation
                        exampleSentence = exampleSentenceText.ifBlank { null },
                        syllableBreakdown = null
                    )
                    repository.updateWordEntity(newWordEntity.toEntity())
                    Log.d("WordViewModel", "Word added: ${newWordEntity.word}")
                } else {
                    _error.value = "Word cannot be empty"
                }
            } catch (e: Exception) {
                _error.value = "Failed to add word: ${e.message}"
                Log.e("WordViewModel", "Error adding word", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateIsLearned(word: String, isLearned: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val currentWord = repository.getWord(word)
                currentWord?.let {
                    val updatedWord = it.copy(isLearned = isLearned)
                    repository.updateWordEntity(updatedWord)
                    _wordState.value = updatedWord // Update UI immediately
                    Log.d("WordViewModel", "Word \"${word}\" isLearned status updated to $isLearned")
                } ?: run {
                    _error.value = "Word not found for update: $word"
                    Log.e("WordViewModel", "Word not found for update: $word")
                }
            } catch (e: Exception) {
                _error.value = "Failed to update isLearned status: ${e.message}"
                Log.e("WordViewModel", "Error updating isLearned status for word: $word", e)
            }
            finally {
                _isLoading.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}