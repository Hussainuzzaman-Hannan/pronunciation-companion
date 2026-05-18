package com.example.pronunciationcompanion.data

import android.content.Context
import com.example.pronunciationcompanion.data.local.WordDao
import com.example.pronunciationcompanion.data.local.WordEntity

import com.example.pronunciationcompanion.data.mappers.toModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WordRepository(private val context: Context, private val wordDao: WordDao) {

    suspend fun getWord(word: String): WordEntity? = wordDao.getWord(word)

    fun getAllWords(): Flow<List<WordEntity>> = wordDao.getAllWords()

    fun getAllWordsAsModel(): Flow<List<com.example.pronunciationcompanion.model.Word>> {
        return wordDao.getAllWords().map {
            entities -> entities.map { it.toModel() }
        }
    }

    suspend fun getWordCount(): Int = wordDao.getWordCount()

    suspend fun insertAll(words: List<WordEntity>) = wordDao.insertAll(words)

    suspend fun updateWordEntity(wordEntity: WordEntity) = wordDao.insertWord(wordEntity)
}
