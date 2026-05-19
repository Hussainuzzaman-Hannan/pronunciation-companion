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
                // str
                WordEntity(word = "strong",   cluster = "str", englishPronunciation = "strɒŋ",    bengaliPronunciation = "স্ট্রং",    explanation = "The 'str' sounds like স্ট্র", exampleSentence = "He is a strong man.",           ipa = "strɒŋ",    definition = "having great physical power",              bengaliMeaning = "শক্তিশালী",      syllableBreakdown = "strong"),
                WordEntity(word = "street",   cluster = "str", englishPronunciation = "striːt",    bengaliPronunciation = "স্ট্রিট",   explanation = "The 'str' sounds like স্ট্র", exampleSentence = "Walk down the street.",         ipa = "striːt",   definition = "a public road in a city",                  bengaliMeaning = "রাস্তা",          syllableBreakdown = "street"),
                WordEntity(word = "stream",   cluster = "str", englishPronunciation = "striːm",    bengaliPronunciation = "স্ট্রিম",   explanation = "The 'str' sounds like স্ট্র", exampleSentence = "Fish swim in the stream.",      ipa = "striːm",   definition = "a small narrow river",                     bengaliMeaning = "ঝরনা",            syllableBreakdown = "stream"),
                WordEntity(word = "stretch",  cluster = "str", englishPronunciation = "strɛtʃ",    bengaliPronunciation = "স্ট্রেচ",   explanation = "The 'str' sounds like স্ট্র", exampleSentence = "Stretch your arms wide.",       ipa = "strɛtʃ",   definition = "to extend one's body or limbs",            bengaliMeaning = "প্রসারিত করা",   syllableBreakdown = "stretch"),
                WordEntity(word = "string",   cluster = "str", englishPronunciation = "strɪŋ",     bengaliPronunciation = "স্ট্রিং",   explanation = "The 'str' sounds like স্ট্র", exampleSentence = "Tie it with a string.",         ipa = "strɪŋ",    definition = "a thin cord or thread",                    bengaliMeaning = "সুতো",            syllableBreakdown = "string"),
                // spl
                WordEntity(word = "split",    cluster = "spl", englishPronunciation = "splɪt",     bengaliPronunciation = "স্প্লিট",   explanation = "The 'spl' sounds like স্প্ল্", exampleSentence = "Split the apple in half.",     ipa = "splɪt",    definition = "to divide into parts",                     bengaliMeaning = "ভাগ করা",        syllableBreakdown = "split"),
                WordEntity(word = "splash",   cluster = "spl", englishPronunciation = "splæʃ",     bengaliPronunciation = "স্প্ল্যাশ", explanation = "The 'spl' sounds like স্প্ল্", exampleSentence = "Don't splash water on me.",    ipa = "splæʃ",    definition = "to scatter liquid noisily",                bengaliMeaning = "ছিটকানো",        syllableBreakdown = "splash"),
                WordEntity(word = "splendid", cluster = "spl", englishPronunciation = "ˈsplɛndɪd", bengaliPronunciation = "স্প্লেন্ডিড", explanation = "The 'spl' sounds like স্প্ল্", exampleSentence = "What a splendid view!",       ipa = "ˈsplɛndɪd", definition = "magnificent; very impressive",             bengaliMeaning = "অসাধারণ",        syllableBreakdown = "splen-did"),
                WordEntity(word = "splice",   cluster = "spl", englishPronunciation = "splaɪs",    bengaliPronunciation = "স্প্লাইস",  explanation = "The 'spl' sounds like স্প্ল্", exampleSentence = "Splice the two ropes.",        ipa = "splaɪs",   definition = "to join by interweaving strands",          bengaliMeaning = "জোড়া লাগানো",   syllableBreakdown = "splice"),
                // tr
                WordEntity(word = "train",    cluster = "tr",  englishPronunciation = "treɪn",     bengaliPronunciation = "ট্রেন",     explanation = "The 'tr' sounds like ট্র",    exampleSentence = "The train is late.",            ipa = "treɪn",    definition = "a series of railway carriages",            bengaliMeaning = "ট্রেন",           syllableBreakdown = "train"),
                WordEntity(word = "travel",   cluster = "tr",  englishPronunciation = "ˈtrævəl",   bengaliPronunciation = "ট্র্যাভেল", explanation = "The 'tr' sounds like ট্র",    exampleSentence = "She loves to travel.",          ipa = "ˈtrævəl",  definition = "to go from one place to another",          bengaliMeaning = "ভ্রমণ করা",      syllableBreakdown = "trav-el"),
                WordEntity(word = "tree",     cluster = "tr",  englishPronunciation = "triː",      bengaliPronunciation = "ট্রি",      explanation = "The 'tr' sounds like ট্র",    exampleSentence = "The tree is very tall.",        ipa = "triː",     definition = "a tall plant with a wooden trunk",         bengaliMeaning = "গাছ",             syllableBreakdown = "tree"),
                WordEntity(word = "truck",    cluster = "tr",  englishPronunciation = "trʌk",      bengaliPronunciation = "ট্রাক",     explanation = "The 'tr' sounds like ট্র",    exampleSentence = "The truck carries goods.",      ipa = "trʌk",     definition = "a large heavy road vehicle",               bengaliMeaning = "ট্রাক",           syllableBreakdown = "truck"),
                WordEntity(word = "trophy",   cluster = "tr",  englishPronunciation = "ˈtroʊfi",   bengaliPronunciation = "ট্রোফি",    explanation = "The 'tr' sounds like ট্র",    exampleSentence = "She won the trophy.",           ipa = "ˈtroʊfi",  definition = "a prize awarded for winning",              bengaliMeaning = "ট্রফি / পুরস্কার", syllableBreakdown = "tro-phy"),
                // dr
                WordEntity(word = "drink",    cluster = "dr",  englishPronunciation = "drɪŋk",     bengaliPronunciation = "ড্রিংক",    explanation = "The 'dr' sounds like ড্র্",   exampleSentence = "Drink a glass of water.",       ipa = "drɪŋk",    definition = "a liquid to be consumed",                  bengaliMeaning = "পান করা",        syllableBreakdown = "drink"),
                WordEntity(word = "dream",    cluster = "dr",  englishPronunciation = "driːm",     bengaliPronunciation = "ড্রিম",     explanation = "The 'dr' sounds like ড্র্",   exampleSentence = "I had a strange dream.",        ipa = "driːm",    definition = "images seen during sleep",                 bengaliMeaning = "স্বপ্ন",         syllableBreakdown = "dream"),
                WordEntity(word = "drive",    cluster = "dr",  englishPronunciation = "draɪv",     bengaliPronunciation = "ড্রাইভ",    explanation = "The 'dr' sounds like ড্র্",   exampleSentence = "He can drive a car.",           ipa = "draɪv",    definition = "to operate a vehicle",                     bengaliMeaning = "গাড়ি চালানো",   syllableBreakdown = "drive"),
                WordEntity(word = "drop",     cluster = "dr",  englishPronunciation = "drɒp",      bengaliPronunciation = "ড্রপ",      explanation = "The 'dr' sounds like ড্র্",   exampleSentence = "Don't drop the cup.",           ipa = "drɒp",     definition = "to let something fall",                    bengaliMeaning = "ফেলে দেওয়া",    syllableBreakdown = "drop"),
                WordEntity(word = "draw",     cluster = "dr",  englishPronunciation = "drɔː",      bengaliPronunciation = "ড্র",       explanation = "The 'dr' sounds like ড্র্",   exampleSentence = "Draw a picture.",               ipa = "drɔː",     definition = "to make a picture with a pencil",          bengaliMeaning = "আঁকা",            syllableBreakdown = "draw"),
                // gl
                WordEntity(word = "glove",    cluster = "gl",  englishPronunciation = "ɡlʌv",      bengaliPronunciation = "গ্লাভ",     explanation = "The 'gl' sounds like গ্ল্",   exampleSentence = "She wore a warm glove.",        ipa = "ɡlʌv",     definition = "a covering for the hand",                  bengaliMeaning = "দস্তানা",        syllableBreakdown = "glove"),
                WordEntity(word = "glass",    cluster = "gl",  englishPronunciation = "ɡlæs",      bengaliPronunciation = "গ্লাস",     explanation = "The 'gl' sounds like গ্ল্",   exampleSentence = "Pour water in the glass.",      ipa = "ɡlæs",     definition = "a transparent vessel for drinking",        bengaliMeaning = "গ্লাস",           syllableBreakdown = "glass"),
                WordEntity(word = "glide",    cluster = "gl",  englishPronunciation = "ɡlaɪd",     bengaliPronunciation = "গ্লাইড",    explanation = "The 'gl' sounds like গ্ল্",   exampleSentence = "Eagles glide in the sky.",      ipa = "ɡlaɪd",    definition = "to move smoothly through the air",         bengaliMeaning = "ভেসে চলা",       syllableBreakdown = "glide"),
                WordEntity(word = "glow",     cluster = "gl",  englishPronunciation = "ɡloʊ",      bengaliPronunciation = "গ্লো",      explanation = "The 'gl' sounds like গ্ল্",   exampleSentence = "Stars glow at night.",          ipa = "ɡloʊ",     definition = "to emit a steady light",                   bengaliMeaning = "জ্বলজ্বল করা",  syllableBreakdown = "glow"),
                WordEntity(word = "glad",     cluster = "gl",  englishPronunciation = "ɡlæd",      bengaliPronunciation = "গ্ল্যাড",   explanation = "The 'gl' sounds like গ্ল্",   exampleSentence = "I am glad to see you.",         ipa = "ɡlæd",     definition = "feeling pleased or happy",                 bengaliMeaning = "খুশি",            syllableBreakdown = "glad"),
                // fl
                WordEntity(word = "flame",    cluster = "fl",  englishPronunciation = "fleɪm",     bengaliPronunciation = "ফ্লেম",     explanation = "The 'fl' sounds like ফ্ল্",   exampleSentence = "The candle had a small flame.", ipa = "fleɪm",    definition = "a hot glowing body of fire",               bengaliMeaning = "আগুনের শিখা",   syllableBreakdown = "flame"),
                WordEntity(word = "flower",   cluster = "fl",  englishPronunciation = "ˈflaʊər",   bengaliPronunciation = "ফ্লাওয়ার", explanation = "The 'fl' sounds like ফ্ল্",   exampleSentence = "The flower smells sweet.",      ipa = "ˈflaʊər",  definition = "the blossom of a plant",                   bengaliMeaning = "ফুল",             syllableBreakdown = "flow-er"),
                WordEntity(word = "fly",      cluster = "fl",  englishPronunciation = "flaɪ",      bengaliPronunciation = "ফ্লাই",     explanation = "The 'fl' sounds like ফ্ল্",   exampleSentence = "Birds can fly in the sky.",     ipa = "flaɪ",     definition = "to move through the air",                  bengaliMeaning = "উড়া",            syllableBreakdown = "fly"),
                WordEntity(word = "floor",    cluster = "fl",  englishPronunciation = "flɔːr",     bengaliPronunciation = "ফ্লোর",     explanation = "The 'fl' sounds like ফ্ল্",   exampleSentence = "Sweep the floor clean.",        ipa = "flɔːr",    definition = "the lower surface of a room",              bengaliMeaning = "মেঝে",            syllableBreakdown = "floor"),
                WordEntity(word = "flag",     cluster = "fl",  englishPronunciation = "flæɡ",      bengaliPronunciation = "ফ্ল্যাগ",   explanation = "The 'fl' sounds like ফ্ল্",   exampleSentence = "Wave the national flag.",       ipa = "flæɡ",     definition = "a piece of cloth used as a symbol",        bengaliMeaning = "পতাকা",           syllableBreakdown = "flag"),
                // br
                WordEntity(word = "brick",    cluster = "br",  englishPronunciation = "brɪk",      bengaliPronunciation = "ব্রিক",     explanation = "The 'br' sounds like ব্র্",   exampleSentence = "The house is made of brick.",   ipa = "brɪk",     definition = "a block of baked clay for building",       bengaliMeaning = "ইট",              syllableBreakdown = "brick"),
                WordEntity(word = "bread",    cluster = "br",  englishPronunciation = "brɛd",      bengaliPronunciation = "ব্রেড",     explanation = "The 'br' sounds like ব্র্",   exampleSentence = "I eat bread for breakfast.",    ipa = "brɛd",     definition = "a food made from baked dough",             bengaliMeaning = "রুটি",            syllableBreakdown = "bread"),
                WordEntity(word = "bridge",   cluster = "br",  englishPronunciation = "brɪdʒ",     bengaliPronunciation = "ব্রিজ",     explanation = "The 'br' sounds like ব্র্",   exampleSentence = "We crossed the bridge.",        ipa = "brɪdʒ",    definition = "a structure built over a river",           bengaliMeaning = "সেতু",            syllableBreakdown = "bridge"),
                WordEntity(word = "brave",    cluster = "br",  englishPronunciation = "breɪv",     bengaliPronunciation = "ব্রেভ",     explanation = "The 'br' sounds like ব্র্",   exampleSentence = "She was very brave.",           ipa = "breɪv",    definition = "showing courage; not afraid",              bengaliMeaning = "সাহসী",           syllableBreakdown = "brave"),
                WordEntity(word = "brown",    cluster = "br",  englishPronunciation = "braʊn",     bengaliPronunciation = "ব্রাউন",    explanation = "The 'br' sounds like ব্র্",   exampleSentence = "The dog has brown fur.",        ipa = "braʊn",    definition = "a colour like wood or earth",              bengaliMeaning = "বাদামি রঙ",      syllableBreakdown = "brown"),
                // cr
                WordEntity(word = "crane",    cluster = "cr",  englishPronunciation = "kreɪn",     bengaliPronunciation = "ক্রেন",     explanation = "The 'cr' sounds like ক্র্",   exampleSentence = "A crane lifted the load.",      ipa = "kreɪn",    definition = "a machine that moves heavy objects",       bengaliMeaning = "ক্রেন",           syllableBreakdown = "crane"),
                WordEntity(word = "crawl",    cluster = "cr",  englishPronunciation = "krɔːl",     bengaliPronunciation = "ক্রল",      explanation = "The 'cr' sounds like ক্র্",   exampleSentence = "The baby began to crawl.",      ipa = "krɔːl",    definition = "to move on hands and knees",               bengaliMeaning = "হামাগুড়ি দেওয়া", syllableBreakdown = "crawl"),
                WordEntity(word = "crown",    cluster = "cr",  englishPronunciation = "kraʊn",     bengaliPronunciation = "ক্রাউন",    explanation = "The 'cr' sounds like ক্র্",   exampleSentence = "The king wore a golden crown.", ipa = "kraʊn",    definition = "a circular ornament worn on the head",     bengaliMeaning = "মুকুট",           syllableBreakdown = "crown"),
                WordEntity(word = "cry",      cluster = "cr",  englishPronunciation = "kraɪ",      bengaliPronunciation = "ক্রাই",     explanation = "The 'cr' sounds like ক্র্",   exampleSentence = "Don't cry, be happy.",          ipa = "kraɪ",     definition = "to shed tears",                            bengaliMeaning = "কাঁদা",           syllableBreakdown = "cry"),
                WordEntity(word = "crop",     cluster = "cr",  englishPronunciation = "krɒp",      bengaliPronunciation = "ক্রপ",      explanation = "The 'cr' sounds like ক্র্",   exampleSentence = "Farmers grow their crops.",     ipa = "krɒp",     definition = "a plant grown on a farm",                  bengaliMeaning = "ফসল",             syllableBreakdown = "crop"),
                // gr
                WordEntity(word = "grass",    cluster = "gr",  englishPronunciation = "ɡræs",      bengaliPronunciation = "গ্রাস",     explanation = "The 'gr' sounds like গ্র্",   exampleSentence = "The grass is green.",           ipa = "ɡræs",     definition = "a common green plant",                     bengaliMeaning = "ঘাস",             syllableBreakdown = "grass"),
                WordEntity(word = "green",    cluster = "gr",  englishPronunciation = "ɡriːn",     bengaliPronunciation = "গ্রিন",     explanation = "The 'gr' sounds like গ্র্",   exampleSentence = "The leaves are green.",         ipa = "ɡriːn",    definition = "the colour of grass",                      bengaliMeaning = "সবুজ",            syllableBreakdown = "green"),
                WordEntity(word = "grow",     cluster = "gr",  englishPronunciation = "ɡroʊ",      bengaliPronunciation = "গ্রো",      explanation = "The 'gr' sounds like গ্র্",   exampleSentence = "Plants grow in sunlight.",      ipa = "ɡroʊ",     definition = "to increase in size",                      bengaliMeaning = "বড় হওয়া",       syllableBreakdown = "grow"),
                WordEntity(word = "grape",    cluster = "gr",  englishPronunciation = "ɡreɪp",     bengaliPronunciation = "গ্রেপ",     explanation = "The 'gr' sounds like গ্র্",   exampleSentence = "I love eating grapes.",         ipa = "ɡreɪp",    definition = "a small fruit in clusters",                bengaliMeaning = "আঙুর",            syllableBreakdown = "grape"),
                WordEntity(word = "great",    cluster = "gr",  englishPronunciation = "ɡreɪt",     bengaliPronunciation = "গ্রেট",     explanation = "The 'gr' sounds like গ্র্",   exampleSentence = "She did a great job.",          ipa = "ɡreɪt",    definition = "much above normal; excellent",             bengaliMeaning = "দারুণ",           syllableBreakdown = "great"),
                // pl
                WordEntity(word = "plate",    cluster = "pl",  englishPronunciation = "pleɪt",     bengaliPronunciation = "প্লেট",     explanation = "The 'pl' sounds like প্ল্",   exampleSentence = "Put food on the plate.",        ipa = "pleɪt",    definition = "a flat dish for eating",                   bengaliMeaning = "থালা",            syllableBreakdown = "plate"),
                WordEntity(word = "play",     cluster = "pl",  englishPronunciation = "pleɪ",      bengaliPronunciation = "প্লে",      explanation = "The 'pl' sounds like প্ল্",   exampleSentence = "Children love to play.",        ipa = "pleɪ",     definition = "to engage in activity for fun",            bengaliMeaning = "খেলা করা",       syllableBreakdown = "play"),
                WordEntity(word = "plant",    cluster = "pl",  englishPronunciation = "plænt",     bengaliPronunciation = "প্ল্যান্ট", explanation = "The 'pl' sounds like প্ল্",   exampleSentence = "Water the plant daily.",        ipa = "plænt",    definition = "a living organism like a tree or flower",  bengaliMeaning = "গাছপালা",        syllableBreakdown = "plant"),
                WordEntity(word = "place",    cluster = "pl",  englishPronunciation = "pleɪs",     bengaliPronunciation = "প্লেস",     explanation = "The 'pl' sounds like প্ল্",   exampleSentence = "This is a nice place.",         ipa = "pleɪs",    definition = "a particular position or area",            bengaliMeaning = "জায়গা",          syllableBreakdown = "place"),
                WordEntity(word = "plan",     cluster = "pl",  englishPronunciation = "plæn",      bengaliPronunciation = "প্ল্যান",   explanation = "The 'pl' sounds like প্ল্",   exampleSentence = "What is your plan?",            ipa = "plæn",     definition = "a detailed proposal for doing something",  bengaliMeaning = "পরিকল্পনা",      syllableBreakdown = "plan"),
                // sl
                WordEntity(word = "sleep",    cluster = "sl",  englishPronunciation = "sliːp",     bengaliPronunciation = "স্লিপ",     explanation = "The 'sl' sounds like স্ল্",   exampleSentence = "I need to sleep early.",        ipa = "sliːp",    definition = "a natural state of rest",                  bengaliMeaning = "ঘুমানো",         syllableBreakdown = "sleep"),
                WordEntity(word = "slide",    cluster = "sl",  englishPronunciation = "slaɪd",     bengaliPronunciation = "স্লাইড",    explanation = "The 'sl' sounds like স্ল্",   exampleSentence = "Kids love to slide.",           ipa = "slaɪd",    definition = "to move smoothly on a surface",            bengaliMeaning = "পিছলানো",        syllableBreakdown = "slide"),
                WordEntity(word = "slow",     cluster = "sl",  englishPronunciation = "sloʊ",      bengaliPronunciation = "স্লো",      explanation = "The 'sl' sounds like স্ল্",   exampleSentence = "The turtle is very slow.",      ipa = "sloʊ",     definition = "not moving quickly",                       bengaliMeaning = "ধীর",             syllableBreakdown = "slow"),
                WordEntity(word = "slim",     cluster = "sl",  englishPronunciation = "slɪm",      bengaliPronunciation = "স্লিম",     explanation = "The 'sl' sounds like স্ল্",   exampleSentence = "She has a slim figure.",        ipa = "slɪm",     definition = "thin; slender",                            bengaliMeaning = "পাতলা",           syllableBreakdown = "slim"),
                // sw
                WordEntity(word = "swim",     cluster = "sw",  englishPronunciation = "swɪm",      bengaliPronunciation = "সুইম",      explanation = "The 'sw' sounds like সু",     exampleSentence = "I love to swim.",               ipa = "swɪm",     definition = "to move through water",                    bengaliMeaning = "সাঁতার কাটা",   syllableBreakdown = "swim"),
                WordEntity(word = "swing",    cluster = "sw",  englishPronunciation = "swɪŋ",      bengaliPronunciation = "সুইং",      explanation = "The 'sw' sounds like সু",     exampleSentence = "Children play on the swing.",   ipa = "swɪŋ",     definition = "to move back and forth",                   bengaliMeaning = "দোলানো",         syllableBreakdown = "swing"),
                WordEntity(word = "sweet",    cluster = "sw",  englishPronunciation = "swiːt",     bengaliPronunciation = "সুইট",      explanation = "The 'sw' sounds like সু",     exampleSentence = "Mangoes are very sweet.",       ipa = "swiːt",    definition = "having a pleasant sugary taste",           bengaliMeaning = "মিষ্টি",         syllableBreakdown = "sweet"),
                WordEntity(word = "sweep",    cluster = "sw",  englishPronunciation = "swiːp",     bengaliPronunciation = "সুইপ",      explanation = "The 'sw' sounds like সু",     exampleSentence = "Sweep the floor clean.",        ipa = "swiːp",    definition = "to clean by brushing",                     bengaliMeaning = "ঝাড়ু দেওয়া",   syllableBreakdown = "sweep"),
                WordEntity(word = "swift",    cluster = "sw",  englishPronunciation = "swɪft",     bengaliPronunciation = "সুইফট",     explanation = "The 'sw' sounds like সু",     exampleSentence = "A swift bird flew by.",         ipa = "swɪft",    definition = "moving fast",                              bengaliMeaning = "দ্রুত",           syllableBreakdown = "swift"),
                // th
                WordEntity(word = "thumb",    cluster = "th",  englishPronunciation = "θʌm",       bengaliPronunciation = "থাম্ব",     explanation = "The 'th' sounds like থ",      exampleSentence = "He gave a thumbs up.",          ipa = "θʌm",      definition = "the short thick first digit of the hand",  bengaliMeaning = "বুড়ো আঙুল",    syllableBreakdown = "thumb"),
                WordEntity(word = "think",    cluster = "th",  englishPronunciation = "θɪŋk",      bengaliPronunciation = "থিংক",      explanation = "The 'th' sounds like থ",      exampleSentence = "Think before you speak.",       ipa = "θɪŋk",     definition = "to have an opinion or idea",               bengaliMeaning = "চিন্তা করা",    syllableBreakdown = "think"),
                WordEntity(word = "throw",    cluster = "th",  englishPronunciation = "θroʊ",      bengaliPronunciation = "থ্রো",      explanation = "The 'th' sounds like থ",      exampleSentence = "Throw the ball to me.",         ipa = "θroʊ",     definition = "to propel something through the air",      bengaliMeaning = "ছোঁড়া",         syllableBreakdown = "throw"),
                WordEntity(word = "thick",    cluster = "th",  englishPronunciation = "θɪk",       bengaliPronunciation = "থিক",       explanation = "The 'th' sounds like থ",      exampleSentence = "This book is very thick.",      ipa = "θɪk",      definition = "having great depth",                       bengaliMeaning = "মোটা",            syllableBreakdown = "thick"),
                WordEntity(word = "three",    cluster = "th",  englishPronunciation = "θriː",      bengaliPronunciation = "থ্রি",      explanation = "The 'th' sounds like থ",      exampleSentence = "I have three cats.",            ipa = "θriː",     definition = "the number 3",                             bengaliMeaning = "তিন",             syllableBreakdown = "three"),
                // ch
                WordEntity(word = "chair",    cluster = "ch",  englishPronunciation = "tʃɛər",     bengaliPronunciation = "চেয়ার",    explanation = "The 'ch' sounds like চ",      exampleSentence = "Sit on the chair.",             ipa = "tʃɛər",    definition = "a seat with a back for one person",        bengaliMeaning = "চেয়ার",          syllableBreakdown = "chair"),
                WordEntity(word = "chat",     cluster = "ch",  englishPronunciation = "tʃæt",      bengaliPronunciation = "চ্যাট",     explanation = "The 'ch' sounds like চ",      exampleSentence = "Let us chat for a while.",      ipa = "tʃæt",     definition = "to talk in a friendly informal way",       bengaliMeaning = "গল্প করা",       syllableBreakdown = "chat"),
                WordEntity(word = "child",    cluster = "ch",  englishPronunciation = "tʃaɪld",    bengaliPronunciation = "চাইল্ড",    explanation = "The 'ch' sounds like চ",      exampleSentence = "Every child loves to play.",    ipa = "tʃaɪld",   definition = "a young human being",                      bengaliMeaning = "শিশু",            syllableBreakdown = "child"),
                WordEntity(word = "choose",   cluster = "ch",  englishPronunciation = "tʃuːz",     bengaliPronunciation = "চুজ",       explanation = "The 'ch' sounds like চ",      exampleSentence = "Choose your favourite colour.", ipa = "tʃuːz",    definition = "to pick out or select",                    bengaliMeaning = "বেছে নেওয়া",    syllableBreakdown = "choose"),
                WordEntity(word = "chest",    cluster = "ch",  englishPronunciation = "tʃɛst",     bengaliPronunciation = "চেস্ট",     explanation = "The 'ch' sounds like চ",      exampleSentence = "He has a strong chest.",        ipa = "tʃɛst",    definition = "the upper front part of the body",         bengaliMeaning = "বুক",             syllableBreakdown = "chest"),
                // sh
                WordEntity(word = "ship",     cluster = "sh",  englishPronunciation = "ʃɪp",       bengaliPronunciation = "শিপ",       explanation = "The 'sh' sounds like শ",      exampleSentence = "The ship sailed away.",         ipa = "ʃɪp",      definition = "a large boat for sea travel",              bengaliMeaning = "জাহাজ",           syllableBreakdown = "ship"),
                WordEntity(word = "shoe",     cluster = "sh",  englishPronunciation = "ʃuː",       bengaliPronunciation = "শু",         explanation = "The 'sh' sounds like শ",      exampleSentence = "Put on your shoes.",            ipa = "ʃuː",      definition = "a covering worn on the foot",              bengaliMeaning = "জুতা",            syllableBreakdown = "shoe"),
                WordEntity(word = "shine",    cluster = "sh",  englishPronunciation = "ʃaɪn",      bengaliPronunciation = "শাইন",      explanation = "The 'sh' sounds like শ",      exampleSentence = "The sun shines every day.",     ipa = "ʃaɪn",     definition = "to emit or reflect light",                 bengaliMeaning = "চকচক করা",       syllableBreakdown = "shine"),
                WordEntity(word = "shop",     cluster = "sh",  englishPronunciation = "ʃɒp",       bengaliPronunciation = "শপ",         explanation = "The 'sh' sounds like শ",      exampleSentence = "I went to the shop.",           ipa = "ʃɒp",      definition = "a place where goods are sold",             bengaliMeaning = "দোকান",           syllableBreakdown = "shop"),
                WordEntity(word = "share",    cluster = "sh",  englishPronunciation = "ʃɛər",      bengaliPronunciation = "শেয়ার",     explanation = "The 'sh' sounds like শ",      exampleSentence = "Share your food with others.",  ipa = "ʃɛər",     definition = "to give a part to others",                 bengaliMeaning = "ভাগ করে নেওয়া", syllableBreakdown = "share"),
                // ng
                WordEntity(word = "sing",     cluster = "ng",  englishPronunciation = "sɪŋ",       bengaliPronunciation = "সিং",        explanation = "The 'ng' sounds like ং",      exampleSentence = "She loves to sing.",            ipa = "sɪŋ",      definition = "to make musical sounds with the voice",    bengaliMeaning = "গান গাওয়া",    syllableBreakdown = "sing"),
                WordEntity(word = "ring",     cluster = "ng",  englishPronunciation = "rɪŋ",       bengaliPronunciation = "রিং",        explanation = "The 'ng' sounds like ং",      exampleSentence = "The ring is beautiful.",        ipa = "rɪŋ",      definition = "a circular band worn on the finger",       bengaliMeaning = "আংটি",            syllableBreakdown = "ring"),
                WordEntity(word = "king",     cluster = "ng",  englishPronunciation = "kɪŋ",       bengaliPronunciation = "কিং",        explanation = "The 'ng' sounds like ং",      exampleSentence = "The king ruled the land.",      ipa = "kɪŋ",      definition = "a male ruler of a kingdom",                bengaliMeaning = "রাজা",            syllableBreakdown = "king"),
                WordEntity(word = "wing",     cluster = "ng",  englishPronunciation = "wɪŋ",       bengaliPronunciation = "উইং",        explanation = "The 'ng' sounds like ং",      exampleSentence = "Birds have two wings.",         ipa = "wɪŋ",      definition = "a limb used for flying",                   bengaliMeaning = "ডানা",            syllableBreakdown = "wing"),
                WordEntity(word = "song",     cluster = "ng",  englishPronunciation = "sɒŋ",       bengaliPronunciation = "সং",         explanation = "The 'ng' sounds like ং",      exampleSentence = "She sang a beautiful song.",    ipa = "sɒŋ",      definition = "a piece of music with words",              bengaliMeaning = "গান",             syllableBreakdown = "song")
            )

            for (word in initialWords) {
                wordDao.insertWord(word)
            }
        }
    }
}
