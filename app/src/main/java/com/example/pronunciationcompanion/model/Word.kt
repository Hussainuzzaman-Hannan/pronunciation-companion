package com.example.pronunciationcompanion.model

data class Word(
    val id: Int? = null,
    val word: String,
    val cluster: String?,
    val englishPronunciation: String?,
    val bengaliPronunciation: String?,
    val explanation: String?,
    val exampleSentence: String?,
    val useTextToSpeech: Boolean = true,
    val ipa: String? = null,
    val definition: String? = null,
    val bengaliMeaning: String? = null,
    val syllableBreakdown: String? = null,
    val isLearned: Boolean = false
)