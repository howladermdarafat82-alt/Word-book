package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class VocabularyRepository(private val dao: VocabularyDao) {

    fun getAllVocabulary(profileId: Long): Flow<List<VocabularyEntity>> =
        dao.getAllVocabulary(profileId)

    fun getVocabularyByLanguage(profileId: Long, language: String): Flow<List<VocabularyEntity>> =
        dao.getVocabularyByLanguage(profileId, language)

    fun searchVocabulary(profileId: Long, query: String): Flow<List<VocabularyEntity>> =
        dao.searchVocabulary(profileId, query)

    fun getVocabularyByTag(profileId: Long, tag: String): Flow<List<VocabularyEntity>> =
        dao.getVocabularyByTag(profileId, tag)

    fun getAddedToday(profileId: Long): Flow<List<VocabularyEntity>> {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return dao.getAddedToday(profileId, calendar.timeInMillis)
    }

    fun getDueForReview(profileId: Long): Flow<List<VocabularyEntity>> =
        dao.getDueForReview(profileId, System.currentTimeMillis())

    fun getAllTags(profileId: Long): Flow<List<String>> =
        dao.getAllTags(profileId)

    suspend fun insertVocabulary(item: VocabularyEntity): Long =
        dao.insertVocabulary(item)

    suspend fun updateVocabulary(item: VocabularyEntity) =
        dao.updateVocabulary(item)

    suspend fun deleteVocabulary(item: VocabularyEntity) =
        dao.deleteVocabulary(item)

    suspend fun deleteVocabularyById(id: Long) =
        dao.deleteVocabularyById(id)

    suspend fun clearAllByProfile(profileId: Long) =
        dao.clearAllByProfile(profileId)

    // User Profile methods
    fun getAllProfiles(): Flow<List<UserProfileEntity>> =
        dao.getAllProfiles()

    suspend fun insertProfile(profile: UserProfileEntity): Long =
        dao.insertProfile(profile)

    suspend fun deleteProfile(profile: UserProfileEntity) =
        dao.deleteProfile(profile)

    suspend fun insertBatch(items: List<VocabularyEntity>) =
        dao.insertVocabularyBatch(items)
}
