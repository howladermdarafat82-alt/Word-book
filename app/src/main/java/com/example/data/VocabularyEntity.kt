package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocabulary")
data class VocabularyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val word: String,
    val language: String, // "ARABIC" or "ENGLISH"
    val banglaMeaning: String,
    val transliteration: String? = null,
    val rootWord: String? = null,
    val exampleSentence: String? = null,
    val wordType: String? = null,
    val tag: String = "সাধারণ", // Book / Chapter / Category tag
    val profileId: Long = 1L,
    val isMastered: Boolean = false,
    val reviewCount: Int = 0,
    val nextReviewDate: Long = System.currentTimeMillis(),
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 0,
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String = "📚",
    val createdAt: Long = System.currentTimeMillis()
)
