package com.example.pronunciationcompanion.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.pronunciationcompanion.data.local.WordDao
import com.example.pronunciationcompanion.data.local.WordEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

@Database(entities = [WordEntity::class], version = 1, exportSchema = false)
abstract class WordDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao

    companion object {
        @Volatile
        private var INSTANCE: WordDatabase? = null

        fun getDatabase(context: Context): WordDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WordDatabase::class.java,
                    "word_database"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Pre-populate the database using a coroutine
                        INSTANCE?.let {
                            CoroutineScope(Dispatchers.IO).launch {
                                prepopulate(context, it.wordDao())
                            }
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun prepopulate(context: Context, wordDao: WordDao) {
            val jsonString = context.assets.open("word_clusters.json").bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)
            for (key in jsonObject.keys()) {
                val jsonArray = jsonObject.getJSONArray(key)
                for (i in 0 until jsonArray.length()) {
                    val wordObject = jsonArray.getJSONObject(i)
                    val word = wordObject.getString("word")
                    val cluster = wordObject.getString("cluster")
                    wordDao.insertWord(WordEntity(word = word, cluster = cluster, ipa = null, definition = null, bengaliMeaning = null, englishPronunciation = null, bengaliPronunciation = null, explanation = null, exampleSentence = null, syllableBreakdown = null))
                }
            }
        }
    }
}
