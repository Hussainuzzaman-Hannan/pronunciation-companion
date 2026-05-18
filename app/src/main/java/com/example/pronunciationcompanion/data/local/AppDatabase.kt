package com.example.pronunciationcompanion.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.pronunciationcompanion.data.local.WordEntity
import com.example.pronunciationcompanion.data.local.WordDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Room Database class for the Pronunciation Companion app.
 * Defines the database configuration, entities, DAOs, and provides a singleton instance.
 *
 * @property entities The list of data classes that are tables in this database.
 * @property version The database schema version. Increment this when making schema changes.
 * @property exportSchema Set to false to prevent exporting the schema to a folder.
 */
@Database(entities = [WordEntity::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    // Abstract function to get the DAO for Word operations
    abstract fun wordDao(): WordDao

    companion object {
        // Volatile ensures that changes to INSTANCE are immediately visible to all threads
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Migration object from database version 1 to 2.
         * This migration adds new columns to the 'words' table.
         * This ensures that existing user data is preserved when the app is updated.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // SQL commands to alter the 'words' table by adding new columns
                database.execSQL("ALTER TABLE words ADD COLUMN cluster TEXT")
                database.execSQL("ALTER TABLE words ADD COLUMN englishPronunciation TEXT")
                database.execSQL("ALTER TABLE words ADD COLUMN bengaliPronunciation TEXT")
                database.execSQL("ALTER TABLE words ADD COLUMN explanation TEXT")
                database.execSQL("ALTER TABLE words ADD COLUMN exampleSentence TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE words ADD COLUMN isLearned INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * Provides a singleton instance of the AppDatabase.
         * If the database instance already exists, it returns the existing one.
         * Otherwise, it creates a new database instance.
         *
         * @param context The application context.
         * @param scope A CoroutineScope to launch database operations (like initial population).
         * @return The singleton AppDatabase instance.
         */
        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            // If INSTANCE is not null, then return it,
            // otherwise create a new database instance.
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "word_database" // The name of your database file
                )
                    // Add the migration strategy for schema updates
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    // Add a callback to populate the database when it's first created
                    .addCallback(WordDatabaseCallback(scope))
                    .fallbackToDestructiveMigration() // Allow destructive migrations for development
                    .build()
                INSTANCE = instance
                instance
            }
        }

        /**
         * Callback class for Room Database.
         * Used to perform operations when the database is first created.
         */
        private class WordDatabaseCallback(
            private val scope: CoroutineScope // CoroutineScope for background operations
        ) : RoomDatabase.Callback() {
            /**
             * Called when the database is first created.
             * Populates the database with initial words.
             * @param db The SupportSQLiteDatabase instance.
             */
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Launch a coroutine in the IO dispatcher to perform database operations off the main thread
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database.wordDao())
                    }
                }
            }
        }

        /**
         * Populates the database with a predefined list of words.
         * This function is called only when the database is created for the first time.
         *
         * @param wordDao The DAO to use for inserting words.
         */
        suspend fun populateDatabase(wordDao: WordDao) {
            val initialWords = listOf(
                WordEntity(word = "street", cluster = "str", englishPronunciation = "striːt", bengaliPronunciation = "স্ট্রিট", explanation = "a public road in a city or town", exampleSentence = "The children played in the street.", ipa = "striːt", definition = "a public road in a city or town", bengaliMeaning = "স্ট্রিট", syllableBreakdown = "street"),
                WordEntity(word = "strong", cluster = "str", englishPronunciation = "strɒŋ", bengaliPronunciation = "স্ট্রং", explanation = "having great physical power and ability", exampleSentence = "He is a strong swimmer.", ipa = "strɒŋ", definition = "having great physical power and ability", bengaliMeaning = "স্ট্রং", syllableBreakdown = "strong"),
                WordEntity(word = "splash", cluster = "spl", bengaliPronunciation = "স্প্ল্যাশ", explanation = "to cause (liquid) to fly about in drops", exampleSentence = "The car splashed water on my clothes.", ipa = "splæʃ", definition = "to cause (liquid) to fly about in drops", bengaliMeaning = "স্প্ল্যাশ", syllableBreakdown = "splash", englishPronunciation = "splæʃ"),
                WordEntity(word = "split", cluster = "spl", englishPronunciation = "splɪt", bengaliPronunciation = "স্প্লিট", explanation = "to divide into two or more parts", exampleSentence = "They split the pizza.", ipa = "splɪt", definition = "to divide into two or more parts", bengaliMeaning = "স্প্লিট", syllableBreakdown = "split"),
                WordEntity(word = "train", cluster = "tr", englishPronunciation = "treɪn", bengaliPronunciation = "ট্রেইন", explanation = "a series of connected railway carriages", exampleSentence = "I take the train to work.", ipa = "treɪn", definition = "a series of connected railway carriages", bengaliMeaning = "ট্রেইন", syllableBreakdown = "train"),
                WordEntity(word = "travel", cluster = "tr", englishPronunciation = "ˈtrævəl", bengaliPronunciation = "ট্র্যাভেল", explanation = "to go from one place to another", exampleSentence = "She loves to travel.", ipa = "ˈtrævəl", definition = "to go from one place to another", bengaliMeaning = "ট্র্যাভেল", syllableBreakdown = "trav-el"),
                WordEntity(word = "dream", cluster = "dr", englishPronunciation = "driːm", bengaliPronunciation = "ড্রিম", explanation = "a series of thoughts, images, and sensations occurring in a person's mind during sleep", exampleSentence = "I had a strange dream last night.", ipa = "driːm", definition = "a series of thoughts, images, and sensations occurring in a person's mind during sleep", bengaliMeaning = "ড্রিম", syllableBreakdown = "dream"),
                WordEntity(word = "drive", cluster = "dr", englishPronunciation = "draɪv", bengaliPronunciation = "ড্রাইভ", explanation = "to operate and control the direction and speed of a motor vehicle", exampleSentence = "He drives to work every day.", ipa = "draɪv", definition = "to operate and control the direction and speed of a motor vehicle", bengaliMeaning = "ড্রাইভ", syllableBreakdown = "drive"),
                WordEntity(word = "glide", cluster = "gl", englishPronunciation = "ɡlaɪd", bengaliPronunciation = "গ্লাইড", explanation = "to move with a smooth, continuous motion", exampleSentence = "The bird glided through the air.", ipa = "ɡlaɪd", definition = "to move with a smooth, continuous motion", bengaliMeaning = "গ্লাইড", syllableBreakdown = "glide"),
                WordEntity(word = "glove", cluster = "gl", englishPronunciation = "ɡlʌv", bengaliPronunciation = "গ্লাভ", explanation = "a covering for the hand, worn for protection against cold or dirt", exampleSentence = "She put on her gloves.", ipa = "ɡlʌv", definition = "a covering for the hand, worn for protection against cold or dirt", bengaliMeaning = "গ্লাভ", syllableBreakdown = "glove"),
                WordEntity(word = "flower", cluster = "fl", englishPronunciation = "ˈflaʊər", bengaliPronunciation = "ফ্লাওয়ার", explanation = "the blossom of a plant", exampleSentence = "The garden is full of beautiful flowers.", ipa = "ˈflaʊər", definition = "the blossom of a plant", bengaliMeaning = "ফ্লাওয়ার", syllableBreakdown = "flow-er"),
                WordEntity(word = "flight", cluster = "fl", englishPronunciation = "flaɪt", bengaliPronunciation = "ফ্লাইট", explanation = "the action or process of flying through the air", exampleSentence = "The flight was delayed.", ipa = "flaɪt", definition = "the action or process of flying through the air", bengaliMeaning = "ফ্লাইট", syllableBreakdown = "flight"),
                WordEntity(word = "bread", cluster = "br", englishPronunciation = "brɛd", bengaliPronunciation = "ব্রেড", explanation = "food made from flour, water, and yeast mixed together and baked", exampleSentence = "I bought a loaf of bread.", ipa = "brɛd", definition = "food made from flour, water, and yeast mixed together and baked", bengaliMeaning = "ব্রেড", syllableBreakdown = "bread"),
                WordEntity(word = "brave", cluster = "br", englishPronunciation = "breɪv", bengaliPronunciation = "ব্রেভ", explanation = "ready to face and endure danger or pain; showing courage", exampleSentence = "The brave knight fought the dragon.", ipa = "breɪv", definition = "ready to face and endure danger or pain; showing courage", bengaliMeaning = "ব্রেভ", syllableBreakdown = "brave"),
                WordEntity(word = "crane", cluster = "cr", englishPronunciation = "kreɪn", bengaliPronunciation = "ক্রেন", explanation = "a large, tall machine used for moving heavy objects", exampleSentence = "The crane lifted the heavy beam.", ipa = "kreɪn", definition = "a large, tall machine used for moving heavy objects", bengaliMeaning = "ক্রেন", syllableBreakdown = "crane"),
                WordEntity(word = "crawl", cluster = "cr", englishPronunciation = "krɔːl", bengaliPronunciation = "ক্রল", explanation = "to move on one's hands and knees or with the body close to the ground", exampleSentence = "The baby learned to crawl.", ipa = "krɔːl", definition = "to move on one's hands and knees or with the body close to the ground", bengaliMeaning = "ক্রল", syllableBreakdown = "crawl"),
                WordEntity(word = "green", cluster = "gr", englishPronunciation = "ɡriːn", bengaliPronunciation = "গ্রিন", explanation = "of the color between blue and yellow in the spectrum", exampleSentence = "The grass is green.", ipa = "ɡriːn", definition = "of the color between blue and yellow in the spectrum", bengaliMeaning = "গ্রিন", syllableBreakdown = "green"),
                WordEntity(word = "grow", cluster = "gr", englishPronunciation = "ɡroʊ", bengaliPronunciation = "গ্রো", explanation = "to increase in size or amount", exampleSentence = "Plants grow quickly in summer.", ipa = "ɡroʊ", definition = "to increase in size or amount", bengaliMeaning = "গ্রো", syllableBreakdown = "grow"),
                WordEntity(word = "play", cluster = "pl", englishPronunciation = "pleɪ", bengaliPronunciation = "প্লে", explanation = "engage in activity for enjoyment and recreation rather than a serious or practical purpose", exampleSentence = "Let's go play outside.", ipa = "pleɪ", definition = "engage in activity for enjoyment and recreation rather than a serious or practical purpose", bengaliMeaning = "প্লে", syllableBreakdown = "play"),
                WordEntity(word = "plant", cluster = "pl", englishPronunciation = "plænt", bengaliPronunciation = "প্ল্যান্ট", explanation = "a living organism of the kind exemplified by trees, shrubs, herbs, grasses, ferns, and mosses", exampleSentence = "She watered the plant.", ipa = "plænt", definition = "a living organism of the kind exemplified by trees, shrubs, herbs, grasses, ferns, and mosses", bengaliMeaning = "প্ল্যান্ট", syllableBreakdown = "plant"),
                WordEntity(word = "sleep", cluster = "sl", englishPronunciation = "sliːp", bengaliPronunciation = "স্লিপ", explanation = "a condition of body and mind that typically recurs for several hours every night", exampleSentence = "I need more sleep.", ipa = "sliːp", definition = "a condition of body and mind that typically recurs for several hours every night", bengaliMeaning = "স্লিপ", syllableBreakdown = "sleep"),
                WordEntity(word = "slide", cluster = "sl", englishPronunciation = "slaɪd", bengaliPronunciation = "স্লাইড", explanation = "to move along a smooth surface while maintaining continuous contact with it", exampleSentence = "The kids love to slide down the hill.", ipa = "slaɪd", definition = "to move along a smooth surface while maintaining continuous contact with it", bengaliMeaning = "স্লাইড", syllableBreakdown = "slide"),
                WordEntity(word = "swing", cluster = "sw", englishPronunciation = "swɪŋ", bengaliPronunciation = "সুইং", explanation = "move or cause to move back and forth or from side to side while suspended or on a pivot", exampleSentence = "The children played on the swing.", ipa = "swɪŋ", definition = "move or cause to move back and forth or from side to side while suspended or on a pivot", bengaliMeaning = "সুইং", syllableBreakdown = "swing"),
                WordEntity(word = "swim", cluster = "sw", englishPronunciation = "swɪm", bengaliPronunciation = "সুইম", explanation = "propel the body through water by means of the limbs, or (in the case of a fish or other aquatic animal) by means of fins and a tail", exampleSentence = "I like to swim in the ocean.", ipa = "swɪm", definition = "propel the body through water by means of the limbs, or (in the case of a fish or other aquatic animal) by means of fins and a tail", bengaliMeaning = "সুইম", syllableBreakdown = "swim"),
                WordEntity(word = "think", cluster = "th", englishPronunciation = "θɪŋk", bengaliPronunciation = "থিংক", explanation = "have a particular idea or opinion about something", exampleSentence = "What do you think about it?", ipa = "θɪŋk", definition = "have a particular idea or opinion about something", bengaliMeaning = "থিংক", syllableBreakdown = "think"),
                WordEntity(word = "throw", cluster = "th", englishPronunciation = "θroʊ", bengaliPronunciation = "থ্রো", explanation = "propel (something) with force through the air by a rapid movement of the arm and hand", exampleSentence = "He can throw a ball very far.", ipa = "θroʊ", definition = "propel (something) with force through the air by a rapid movement of the arm and hand", bengaliMeaning = "থ্রো", syllableBreakdown = "throw"),
                WordEntity(word = "chair", cluster = "ch", englishPronunciation = "tʃɛər", bengaliPronunciation = "চেয়ার", explanation = "a separate seat for one person, typically with a back and four legs", exampleSentence = "Sit on the chair.", ipa = "tʃɛər", definition = "a separate seat for one person, typically with a back and four legs", bengaliMeaning = "চেয়ার", syllableBreakdown = "chair"),
                WordEntity(word = "chat", cluster = "ch", englishPronunciation = "tʃæt", bengaliPronunciation = "চ্যাট", explanation = "have a friendly and informal conversation", exampleSentence = "We had a long chat.", ipa = "tʃæt", definition = "have a friendly and informal conversation", bengaliMeaning = "চ্যাট", syllableBreakdown = "chat"),
                WordEntity(word = "shoe", cluster = "sh", englishPronunciation = "ʃuː", bengaliPronunciation = "শু", explanation = "a covering for the foot, typically made of leather, having a sturdy sole and not reaching above the ankle", exampleSentence = "My new shoes are comfortable.", ipa = "ʃuː", definition = "a covering for the foot, typically made of leather, having a sturdy sole and not reaching above the ankle", bengaliMeaning = "শু", syllableBreakdown = "shoe"),
                WordEntity(word = "shine", cluster = "sh", englishPronunciation = "ʃaɪn", bengaliPronunciation = "শাইন", explanation = "emit light; glow brightly", exampleSentence = "The sun shines brightly.", ipa = "ʃaɪn", definition = "emit light; glow brightly", bengaliMeaning = "শাইন", syllableBreakdown = "shine"),
                WordEntity(word = "sing", cluster = "ng", englishPronunciation = "sɪŋ", bengaliPronunciation = "সিং", explanation = "make musical sounds with the voice, especially words with a set tune", exampleSentence = "She loves to sing.", ipa = "sɪŋ", definition = "make musical sounds with the voice, especially words with a set tune", bengaliMeaning = "সিং", syllableBreakdown = "sing"),
                WordEntity(word = "ring", cluster = "ng", englishPronunciation = "rɪŋ", bengaliPronunciation = "রিং", explanation = "a small circular band, typically of precious metal and often set with one or more gemstones, worn on a finger as an ornament or a token of marriage, engagement, or authority", bengaliMeaning = "রিং", syllableBreakdown = "ring", ipa = "rɪŋ", definition = "a small circular band, typically of precious metal and often set with one or more gemstones, worn on a finger as an ornament or a token of marriage, engagement, or authority", exampleSentence = "The ring was beautiful.")
            )

            for (word in initialWords) {
                wordDao.insertWord(word) // Use insertWord for initial population (IGNORE strategy)
            }
        }
    }
}
