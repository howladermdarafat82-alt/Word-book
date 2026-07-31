package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabularyDao {
    @Query("SELECT * FROM vocabulary WHERE profileId = :profileId ORDER BY word ASC")
    fun getAllVocabulary(profileId: Long): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE profileId = :profileId AND language = :language ORDER BY word ASC")
    fun getVocabularyByLanguage(profileId: Long, language: String): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE profileId = :profileId AND (word LIKE '%' || :query || '%' OR banglaMeaning LIKE '%' || :query || '%' OR tag LIKE '%' || :query || '%' OR rootWord LIKE '%' || :query || '%') ORDER BY word ASC")
    fun searchVocabulary(profileId: Long, query: String): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE profileId = :profileId AND tag = :tag ORDER BY word ASC")
    fun getVocabularyByTag(profileId: Long, tag: String): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE profileId = :profileId AND createdAt >= :startOfDayTimestamp ORDER BY createdAt DESC")
    fun getAddedToday(profileId: Long, startOfDayTimestamp: Long): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE profileId = :profileId AND nextReviewDate <= :currentTime ORDER BY isMastered ASC, nextReviewDate ASC")
    fun getDueForReview(profileId: Long, currentTime: Long): Flow<List<VocabularyEntity>>

    @Query("SELECT DISTINCT tag FROM vocabulary WHERE profileId = :profileId ORDER BY tag ASC")
    fun getAllTags(profileId: Long): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabulary(item: VocabularyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabularyBatch(items: List<VocabularyEntity>)

    @Update
    suspend fun updateVocabulary(item: VocabularyEntity)

    @Delete
    suspend fun deleteVocabulary(item: VocabularyEntity)

    @Query("DELETE FROM vocabulary WHERE id = :id")
    suspend fun deleteVocabularyById(id: Long)

    @Query("DELETE FROM vocabulary WHERE profileId = :profileId")
    suspend fun clearAllByProfile(profileId: Long)

    // User Profile Queries
    @Query("SELECT * FROM user_profiles ORDER BY id ASC")
    fun getAllProfiles(): Flow<List<UserProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity): Long

    @Delete
    suspend fun deleteProfile(profile: UserProfileEntity)
}
