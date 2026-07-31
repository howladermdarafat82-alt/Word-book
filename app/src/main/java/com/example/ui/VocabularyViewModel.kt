package com.example.ui

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.UserProfileEntity
import com.example.data.VocabularyEntity
import com.example.data.VocabularyRepository
import com.example.network.GeminiService
import com.example.network.TranslationResult
import com.example.util.TextToSpeechManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

sealed interface TranslationUiState {
    object Idle : TranslationUiState
    object Loading : TranslationUiState
    data class Success(val result: TranslationResult) : TranslationUiState
    data class Error(val message: String) : TranslationUiState
}

enum class ReviewRating {
    EASY, MEDIUM, HARD
}

class VocabularyViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = VocabularyRepository(db.vocabularyDao())
    private val geminiService = GeminiService()
    val ttsManager = TextToSpeechManager(application)

    // User Profile State
    val profiles: StateFlow<List<UserProfileEntity>> = repository.getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProfileId = MutableStateFlow(1L)

    // Filters & Search
    val searchQuery = MutableStateFlow("")
    val selectedLanguageFilter = MutableStateFlow("ALL") // "ALL", "ARABIC", "ENGLISH"
    val selectedTagFilter = MutableStateFlow("ALL")
    val selectedLetterFilter = MutableStateFlow("ALL")

    // Theme state (null = system default)
    val darkThemeOverride = MutableStateFlow<Boolean?>(null)

    // Translation State
    private val _translationState = MutableStateFlow<TranslationUiState>(TranslationUiState.Idle)
    val translationState: StateFlow<TranslationUiState> = _translationState.asStateFlow()

    // Words List Flow
    @OptIn(ExperimentalCoroutinesApi::class)
    val vocabularyList: StateFlow<List<VocabularyEntity>> = combine(
        activeProfileId,
        searchQuery,
        selectedLanguageFilter,
        selectedTagFilter,
        selectedLetterFilter
    ) { profileId, query, langFilter, tagFilter, letterFilter ->
        Triple(profileId, query, Triple(langFilter, tagFilter, letterFilter))
    }.flatMapLatest { (profileId, query, filters) ->
        val (langFilter, tagFilter, letterFilter) = filters
        if (query.isNotBlank()) {
            repository.searchVocabulary(profileId, query)
        } else if (tagFilter != "ALL") {
            repository.getVocabularyByTag(profileId, tagFilter)
        } else if (langFilter != "ALL") {
            repository.getVocabularyByLanguage(profileId, langFilter)
        } else {
            repository.getAllVocabulary(profileId)
        }
    }.combine(selectedLetterFilter) { list, letter ->
        if (letter == "ALL") {
            list
        } else {
            list.filter { item ->
                item.word.trim().startsWith(letter, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val addedTodayList: StateFlow<List<VocabularyEntity>> = activeProfileId.flatMapLatest { profileId ->
        repository.getAddedToday(profileId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val dueForReviewList: StateFlow<List<VocabularyEntity>> = activeProfileId.flatMapLatest { profileId ->
        repository.getDueForReview(profileId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val allTags: StateFlow<List<String>> = activeProfileId.flatMapLatest { profileId ->
        repository.getAllTags(profileId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun translateWord(word: String) {
        if (word.isBlank()) return
        viewModelScope.launch {
            _translationState.value = TranslationUiState.Loading
            val result = geminiService.translateWord(word)
            if (result.isSuccess) {
                _translationState.value = TranslationUiState.Success(result)
            } else {
                _translationState.value = TranslationUiState.Error(result.errorMessage ?: "অনুবাদ ব্যর্থ হয়েছে")
            }
        }
    }

    fun clearTranslationState() {
        _translationState.value = TranslationUiState.Idle
    }

    fun saveVocabulary(
        word: String,
        language: String,
        banglaMeaning: String,
        transliteration: String?,
        rootWord: String?,
        exampleSentence: String?,
        wordType: String?,
        tag: String,
        imageUri: String? = null
    ) {
        viewModelScope.launch {
            val entity = VocabularyEntity(
                word = word.trim(),
                language = language,
                banglaMeaning = banglaMeaning.trim(),
                transliteration = transliteration?.takeIf { it.isNotBlank() },
                rootWord = rootWord?.takeIf { it.isNotBlank() },
                exampleSentence = exampleSentence?.takeIf { it.isNotBlank() },
                wordType = wordType?.takeIf { it.isNotBlank() },
                tag = tag.ifBlank { "সাধারণ" },
                profileId = activeProfileId.value,
                imageUri = imageUri
            )
            repository.insertVocabulary(entity)
            clearTranslationState()
        }
    }

    fun updateVocabulary(item: VocabularyEntity) {
        viewModelScope.launch {
            repository.updateVocabulary(item)
        }
    }

    fun toggleMastered(item: VocabularyEntity) {
        viewModelScope.launch {
            repository.updateVocabulary(item.copy(isMastered = !item.isMastered))
        }
    }

    fun deleteVocabulary(item: VocabularyEntity) {
        viewModelScope.launch {
            repository.deleteVocabulary(item)
        }
    }

    fun clearAllVocabulary() {
        viewModelScope.launch {
            repository.clearAllByProfile(activeProfileId.value)
        }
    }

    fun processReviewRating(item: VocabularyEntity, rating: ReviewRating) {
        viewModelScope.launch {
            val newCount = item.reviewCount + 1
            var ease = item.easeFactor
            var interval = item.intervalDays

            when (rating) {
                ReviewRating.EASY -> {
                    ease += 0.15f
                    interval = if (interval == 0) 1 else (interval * ease).toInt().coerceAtLeast(interval + 1)
                }
                ReviewRating.MEDIUM -> {
                    interval = if (interval == 0) 1 else (interval * 1.2f).toInt().coerceAtLeast(1)
                }
                ReviewRating.HARD -> {
                    ease = (ease - 0.2f).coerceAtLeast(1.3f)
                    interval = 1
                }
            }

            val nextReview = System.currentTimeMillis() + (interval.toLong() * 24 * 60 * 60 * 1000)
            val isMasteredNow = item.isMastered || (newCount >= 3 && rating == ReviewRating.EASY)

            repository.updateVocabulary(
                item.copy(
                    reviewCount = newCount,
                    easeFactor = ease,
                    intervalDays = interval,
                    nextReviewDate = nextReview,
                    isMastered = isMasteredNow
                )
            )
        }
    }

    fun speakWord(word: String, language: String) {
        ttsManager.speak(word, language)
    }

    fun switchProfile(profileId: Long) {
        activeProfileId.value = profileId
    }

    fun createProfile(name: String, icon: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newId = repository.insertProfile(
                UserProfileEntity(name = name.trim(), icon = icon.ifBlank { "📚" })
            )
            activeProfileId.value = newId
        }
    }

    fun toggleTheme() {
        darkThemeOverride.value = when (darkThemeOverride.value) {
            true -> false
            false -> null
            null -> true
        }
    }

    fun exportToJsonString(): String {
        val list = vocabularyList.value
        val jsonArray = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("word", item.word)
                put("language", item.language)
                put("banglaMeaning", item.banglaMeaning)
                put("transliteration", item.transliteration)
                put("rootWord", item.rootWord)
                put("exampleSentence", item.exampleSentence)
                put("wordType", item.wordType)
                put("tag", item.tag)
                put("isMastered", item.isMastered)
                put("createdAt", item.createdAt)
            }
            jsonArray.put(obj)
        }
        return jsonArray.toString(2)
    }

    fun importFromJson(jsonString: String, context: Context): Boolean {
        return try {
            val jsonArray = JSONArray(jsonString)
            val items = mutableListOf<VocabularyEntity>()
            val currentProfile = activeProfileId.value

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                items.add(
                    VocabularyEntity(
                        word = obj.getString("word"),
                        language = obj.optString("language", "ARABIC"),
                        banglaMeaning = obj.getString("banglaMeaning"),
                        transliteration = obj.optString("transliteration", null),
                        rootWord = obj.optString("rootWord", null),
                        exampleSentence = obj.optString("exampleSentence", null),
                        wordType = obj.optString("wordType", null),
                        tag = obj.optString("tag", "সাধারণ"),
                        profileId = currentProfile,
                        isMastered = obj.optBoolean("isMastered", false)
                    )
                )
            }

            viewModelScope.launch {
                repository.insertBatch(items)
            }
            Toast.makeText(context, "${items.size}টি শব্দ সফলভাবে ব্যাকআপ থেকে আনা হয়েছে!", Toast.LENGTH_SHORT).show()
            true
        } catch (e: Exception) {
            Toast.makeText(context, "ব্যাকআপ ফাইল সঠিক নয়: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            false
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
