package com.example.pronunciationcompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pronunciationcompanion.data.WordRepository
import com.example.pronunciationcompanion.model.Word
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.random.Random

// --- Data Classes for Questions ---
data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswer: String
)

data class FillInTheBlanksQuestion(
    val sentence: String,
    val correctAnswer: String,
    val options: List<String>
)

data class ListeningQuestion(
    val word: Word,
    val options: List<String>,
    val correctAnswer: Word
)

// --- UI State ---
sealed class QuizUiState<out T> {
    object Loading : QuizUiState<Nothing>()
    data class Success<out T>(val questions: List<T>) : QuizUiState<T>()
    data class Error(val message: String) : QuizUiState<Nothing>()
    object Empty : QuizUiState<Nothing>()
}

class QuizViewModel(private val wordRepository: WordRepository) : ViewModel() {

    private val _multipleChoiceState = MutableStateFlow<QuizUiState<QuizQuestion>>(QuizUiState.Loading)
    val multipleChoiceState: StateFlow<QuizUiState<QuizQuestion>> = _multipleChoiceState.asStateFlow()

    private val _fillInTheBlanksState = MutableStateFlow<QuizUiState<FillInTheBlanksQuestion>>(QuizUiState.Loading)
    val fillInTheBlanksState: StateFlow<QuizUiState<FillInTheBlanksQuestion>> = _fillInTheBlanksState.asStateFlow()

    private val _listeningQuizState = MutableStateFlow<QuizUiState<ListeningQuestion>>(QuizUiState.Loading)
    val listeningQuizState: StateFlow<QuizUiState<ListeningQuestion>> = _listeningQuizState.asStateFlow()

    private val _clusterQuizState = MutableStateFlow<QuizUiState<QuizQuestion>>(QuizUiState.Loading)
    val clusterQuizState: StateFlow<QuizUiState<QuizQuestion>> = _clusterQuizState.asStateFlow()

    fun loadMultipleChoiceQuestions() {
        viewModelScope.launch {
            try {
                val words = wordRepository.getAllWordsAsModel().first()
                val questions = generateQuizQuestions(words)
                if (questions.isEmpty()) {
                    _multipleChoiceState.value = QuizUiState.Empty
                } else {
                    _multipleChoiceState.value = QuizUiState.Success(questions)
                }
            } catch (e: Exception) {
                _multipleChoiceState.value = QuizUiState.Error("Failed to load questions.")
            }
        }
    }

    fun loadFillInTheBlanksQuestions() {
        viewModelScope.launch {
            try {
                val words = wordRepository.getAllWordsAsModel().first()
                val questions = generateFillInTheBlanksQuestions(words)
                if (questions.isEmpty()) {
                    _fillInTheBlanksState.value = QuizUiState.Empty
                } else {
                    _fillInTheBlanksState.value = QuizUiState.Success(questions)
                }
            } catch (e: Exception) {
                _fillInTheBlanksState.value = QuizUiState.Error("Failed to load questions.")
            }
        }
    }

    fun loadListeningQuizQuestions() {
        viewModelScope.launch {
            try {
                val words = wordRepository.getAllWordsAsModel().first()
                val questions = generateListeningQuizQuestions(words)
                if (questions.isEmpty()) {
                    _listeningQuizState.value = QuizUiState.Empty
                } else {
                    _listeningQuizState.value = QuizUiState.Success(questions)
                }
            } catch (e: Exception) {
                _listeningQuizState.value = QuizUiState.Error("Failed to load questions.")
            }
        }
    }

    fun loadClusterQuizQuestions(cluster: String) {
        viewModelScope.launch {
            try {
                val words = wordRepository.getAllWordsAsModel().first()
                val questions = generateClusterQuizQuestions(words, cluster)
                if (questions.isEmpty()) {
                    _clusterQuizState.value = QuizUiState.Empty
                } else {
                    _clusterQuizState.value = QuizUiState.Success(questions)
                }
            } catch (e: Exception) {
                _clusterQuizState.value = QuizUiState.Error("Failed to load questions.")
            }
        }
    }

    private fun generateQuizQuestions(words: List<Word>): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        val availableWords = words.filter { it.definition?.isNotBlank() == true && it.word.isNotBlank() }

        if (availableWords.size < 4) return emptyList()

        availableWords.forEach { correctWord ->
            val questionText = "What is the meaning of \"${correctWord.word}\""
            val options = mutableListOf<String>()
            options.add(correctWord.definition!!)

            while (options.size < 4) {
                val randomWord = availableWords.random()
                if (randomWord.definition != correctWord.definition && !options.contains(randomWord.definition)) {
                    options.add(randomWord.definition!!)
                }
            }
            options.shuffle()
            questions.add(QuizQuestion(questionText, options, correctWord.definition!!))
        }
        return questions.shuffled()
    }

    private fun generateFillInTheBlanksQuestions(words: List<Word>): List<FillInTheBlanksQuestion> {
        val questions = mutableListOf<FillInTheBlanksQuestion>()
        val availableWords = words.filter { !it.exampleSentence.isNullOrBlank() && it.word.isNotBlank() }

        if (availableWords.size < 4) return emptyList()

        availableWords.forEach { word ->
            word.exampleSentence?.let { sentence ->
                val modifiedSentence = sentence.replace(word.word, "___", ignoreCase = true)
                val options = mutableListOf<String>()
                options.add(word.word)

                while (options.size < 4) {
                    val randomWord = availableWords.random()
                    if (randomWord.word != word.word && !options.contains(randomWord.word)) {
                        options.add(randomWord.word)
                    }
                }
                options.shuffle()
                questions.add(FillInTheBlanksQuestion(modifiedSentence, word.word, options))
            }
        }
        return questions.shuffled()
    }

    private fun generateListeningQuizQuestions(words: List<Word>): List<ListeningQuestion> {
        val questions = mutableListOf<ListeningQuestion>()
        val availableWords = words.filter { it.word.isNotBlank() }

        if (availableWords.size < 4) return emptyList()

        availableWords.forEach { correctWord ->
            val options = mutableListOf<String>()
            options.add(correctWord.word)

            while (options.size < 4) {
                val randomWord = availableWords.random()
                if (randomWord.word != correctWord.word && !options.contains(randomWord.word)) {
                    options.add(randomWord.word)
                }
            }
            options.shuffle()
            questions.add(ListeningQuestion(correctWord, options, correctWord))
        }
        return questions.shuffled()
    }

    private fun generateClusterQuizQuestions(words: List<Word>, cluster: String): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        val availableWords = words.filter { it.cluster == cluster && !it.bengaliMeaning.isNullOrBlank() }

        if (availableWords.isEmpty()) return emptyList()

        availableWords.forEach { word ->
            val correctAnswer = word.bengaliMeaning!!
            val options = mutableListOf(correctAnswer)

            val distractors = availableWords
                .filter { it.bengaliMeaning != correctAnswer }
                .shuffled()
                .take(3)
                .map { it.bengaliMeaning!! }

            options.addAll(distractors)

            while (options.size < 4) {
                options.add(correctAnswer)
            }
            options.shuffle()

            questions.add(
                QuizQuestion(
                    question = "What is the Bengali meaning of \"${word.word}\"",
                    options = options,
                    correctAnswer = correctAnswer
                )
            )
        }
        return questions.shuffled()
    }
}