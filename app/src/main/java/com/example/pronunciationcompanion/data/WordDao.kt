
package com.example.pronunciationcompanion.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.pronunciationcompanion.data.local.WordEntity // Assuming Word is your entity class
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for the Word entity.
 * This interface defines the methods that Room uses to interact with the 'words' table.
 */
@Dao
interface WordDao {

    /**
     * Inserts a single new word into the database.
     * If a word with the same primary key (ID) already exists, it will be ignored.
     * This is useful for preventing duplicate entries when manually adding words via "Add New Word".
     *
     * @param word The Word object to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE) // Using IGNORE for single word insertions
    suspend fun insertWord(word: WordEntity) // Assuming Word is your entity class

    /**
     * Inserts multiple words into the database.
     * If a word with the same primary key (ID) already exists, it will be replaced.
     * This is useful for bulk operations, such as initial data population.
     *
     * @param words A list of Word objects to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE) // Using REPLACE for bulk insertions as per your request
    suspend fun insertAll(words: List<WordEntity>) // Assuming Word is your entity class

    /**
     * Retrieves all words from the 'words' table, ordered alphabetically by the word string.
     * Returns a Flow, which means any changes to the data will automatically trigger updates
     * to observers.
     *
     * @return A Flow emitting a list of all Word objects.
     */
    @Query("SELECT * FROM words ORDER BY word ASC") // Keeping ORDER BY for consistent sorting
    fun getAllWords(): Flow<List<WordEntity>> // Assuming Word is your entity class

    /**
     * Retrieves words belonging to a specific cluster from the 'words' table,
     * ordered alphabetically by the word string.
     * Returns a Flow for observing real-time changes. This is crucial for "Practice by Cluster".
     *
     * @param clusterName The name of the cluster to filter by.
     * @return A Flow emitting a list of Word objects for the specified cluster.
     */
    @Query("SELECT * FROM words WHERE cluster = :clusterName ORDER BY word ASC")
    fun getWordsByCluster(clusterName: String): Flow<List<WordEntity>> // Re-added for cluster functionality

    /**
     * Retrieves the total count of words currently in the 'words' table.
     * This is a suspend function as it performs a database operation.
     *
     * @return The number of words in the database.
     */
    @Query("SELECT COUNT(*) FROM words")
    suspend fun getWordCount(): Int

    @Query("SELECT * FROM words WHERE word = :word")
    suspend fun getWord(word: String): WordEntity?

    @Query("UPDATE words SET ipa = :ipa, definition = :definition, bengaliMeaning = :bengaliMeaning, cluster = :cluster, englishPronunciation = :englishPronunciation, bengaliPronunciation = :bengaliPronunciation, explanation = :explanation, exampleSentence = :exampleSentence WHERE word = :word")
    suspend fun updateWord(
        word: String,
        ipa: String?,
        definition: String?,
        bengaliMeaning: String?,
        cluster: String?,
        englishPronunciation: String?,
        bengaliPronunciation: String?,
        explanation: String?,
        exampleSentence: String?
    )
}
