package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [VocabularyEntity::class, UserProfileEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vocabularyDao(): VocabularyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lisan_dictionary_db"
                )
                .addCallback(AppDatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.vocabularyDao())
                }
            }
        }

        suspend fun populateDatabase(dao: VocabularyDao) {
            val defaultProfileId = dao.insertProfile(
                UserProfileEntity(
                    id = 1L,
                    name = "আমার প্রধান শব্দকোষ",
                    icon = "📚"
                )
            )

            val initialWords = listOf(
                VocabularyEntity(
                    word = "كِتَابٌ",
                    language = "ARABIC",
                    banglaMeaning = "বই / গ্রন্থ",
                    transliteration = "কিতাবুন",
                    rootWord = "ك-ت-ب",
                    exampleSentence = "هَذَا كِتَابٌ مُفِيدٌ (এটি একটি দরকারী বই)",
                    wordType = "বিশেষ্য (Noun)",
                    tag = "কুরআন ও নাহু",
                    profileId = defaultProfileId,
                    isMastered = true
                ),
                VocabularyEntity(
                    word = "عِلْمٌ",
                    language = "ARABIC",
                    banglaMeaning = "জ্ঞান / শিক্ষা",
                    transliteration = "ইলমুন",
                    rootWord = "ع-ل-م",
                    exampleSentence = "العِلْمُ نُورٌ (জ্ঞান আলো)",
                    wordType = "বিশেষ্য (Noun)",
                    tag = "সাধারণ",
                    profileId = defaultProfileId,
                    isMastered = false
                ),
                VocabularyEntity(
                    word = "قَلَمٌ",
                    language = "ARABIC",
                    banglaMeaning = "কলম",
                    transliteration = "কলামুন",
                    rootWord = "ق-ل-م",
                    exampleSentence = "أَكْتُبُ بِالقَلَمِ (আমি কলম দিয়ে লিখি)",
                    wordType = "বিশেষ্য (Noun)",
                    tag = "নাহু বই ৩",
                    profileId = defaultProfileId,
                    isMastered = false
                ),
                VocabularyEntity(
                    word = "قَرَأَ",
                    language = "ARABIC",
                    banglaMeaning = "পড়া / পাঠ করা",
                    transliteration = "ক্বরাআ",
                    rootWord = "ق-ر-أ",
                    exampleSentence = "قَرَأَ الطَّالِبُ الكِتَابَ (ছাত্রটি বই পড়েছিল)",
                    wordType = "ক্রিয়া (Verb)",
                    tag = "কুরআন সূরা ইউসুফ",
                    profileId = defaultProfileId,
                    isMastered = true
                ),
                VocabularyEntity(
                    word = "Eloquence",
                    language = "ENGLISH",
                    banglaMeaning = "বাগ্মীতা / সুন্দর বক্তব্য শৈলী",
                    transliteration = "এলোকোয়েন্স",
                    rootWord = null,
                    exampleSentence = "She spoke with great eloquence and charm.",
                    wordType = "Noun",
                    tag = "IELTS Vocab",
                    profileId = defaultProfileId,
                    isMastered = false
                ),
                VocabularyEntity(
                    word = "Perseverance",
                    language = "ENGLISH",
                    banglaMeaning = "অধ্যাবসায় / দৃঢ়তা",
                    transliteration = "পারসিভিয়ারেন্স",
                    rootWord = null,
                    exampleSentence = "Success requires hard work and perseverance.",
                    wordType = "Noun",
                    tag = "IELTS Vocab",
                    profileId = defaultProfileId,
                    isMastered = true
                )
            )

            dao.insertVocabularyBatch(initialWords)
        }
    }
}
