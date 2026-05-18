package com.example.pronunciationcompanion.data.mappers

import com.example.pronunciationcompanion.data.local.WordEntity
import com.example.pronunciationcompanion.model.Word

fun WordEntity.toModel(): Word {
    return Word(
        id = this.id,
        word = this.word,
        cluster = this.cluster,
        englishPronunciation = this.englishPronunciation,
        bengaliPronunciation = this.bengaliPronunciation,
        explanation = this.explanation,
        exampleSentence = this.exampleSentence,
        ipa = this.ipa,
        definition = this.definition,
        bengaliMeaning = this.bengaliMeaning,
        syllableBreakdown = this.syllableBreakdown,
        isLearned = this.isLearned
    )
}

fun Word.toEntity(): WordEntity {
    return WordEntity(
        id = this.id ?: 0,
        word = this.word,
        cluster = this.cluster,
        englishPronunciation = this.englishPronunciation,
        bengaliPronunciation = this.bengaliPronunciation,
        explanation = this.explanation,
        exampleSentence = this.exampleSentence,
        ipa = this.ipa,
        definition = this.definition,
        bengaliMeaning = this.bengaliMeaning,
        syllableBreakdown = this.syllableBreakdown,
        isLearned = this.isLearned
    )
}
