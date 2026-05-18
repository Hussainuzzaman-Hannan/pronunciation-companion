
package com.example.pronunciationcompanion.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val word: String,
    val ipa: String?,
    val definition: String?,
    val bengaliMeaning: String?,
    val cluster: String?,
    val englishPronunciation: String?,
    val bengaliPronunciation: String?,
    val explanation: String?,
    val exampleSentence: String?,
    val syllableBreakdown: String?,
    val isLearned: Boolean = false
)
