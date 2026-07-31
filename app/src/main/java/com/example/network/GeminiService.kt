package com.example.network

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

data class TranslationResult(
    val word: String,
    val language: String, // "ARABIC" or "ENGLISH"
    val banglaMeaning: String,
    val transliteration: String? = null,
    val rootWord: String? = null,
    val exampleSentence: String? = null,
    val wordType: String? = null,
    val isSuccess: Boolean = true,
    val errorMessage: String? = null
)

object LanguageDetector {
    private val ARABIC_PATTERN = Pattern.compile("[\\u0600-\\u06FF\\u0750-\\u077F\\u08A0-\\u08FF]")

    fun detectLanguage(text: String): String {
        return if (ARABIC_PATTERN.matcher(text).find()) {
            "ARABIC"
        } else {
            "ENGLISH"
        }
    }
}

class GeminiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun translateWord(inputWord: String): TranslationResult = withContext(Dispatchers.IO) {
        val trimmed = inputWord.trim()
        if (trimmed.isEmpty()) {
            return@withContext TranslationResult(
                word = "",
                language = "ENGLISH",
                banglaMeaning = "",
                isSuccess = false,
                errorMessage = "শব্দটি খালি রাখা যাবে না"
            )
        }

        val detectedLang = LanguageDetector.detectLanguage(trimmed)
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Offline/Fallback mode when key is not set
            return@withContext createFallbackResult(trimmed, detectedLang, "Gemini API key configured at runtime will activate AI auto-definitions.")
        }

        try {
            val prompt = """
                You are a concise Arabic/English to Bangla dictionary API.
                Target Word: "$trimmed"
                Detected Script Language: $detectedLang

                Provide a concise dictionary entry in raw JSON format with exact keys:
                {
                  "language": "$detectedLang",
                  "banglaMeaning": "সংক্ষিপ্ত অভিধান উপযোগী বাংলা অর্থ (১-৩টি অর্থ)",
                  "transliteration": "বাংলায় উচ্চারণ",
                  "rootWord": "মূল শব্দ/Root (যদি আরবি হয়, যেমন: ك-ت-ب)",
                  "exampleSentence": "একটি ছোট প্রয়োগিক বাক্য ও তার বাংলা অর্থ",
                  "wordType": "বিশেষ্য/ক্রিয়া/বিশেষণ (Noun/Verb/Adjective)"
                }

                Rules:
                1. banglaMeaning MUST be in clear, natural Bangla. Do NOT give a long story. Just brief dictionary meanings separated by comma or semicolon.
                2. If the word is Arabic, provide transliteration in Bangla (বাংলায় উচ্চারণ) and root letters if applicable.
                3. Return ONLY valid JSON, no markdown formatting block tags if possible.
            """.trimIndent()

            val jsonPayload = JSONObject().apply {
                put("contents", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        })
                    })
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                val errorStr = response.body?.string() ?: ""
                return@withContext createFallbackResult(trimmed, detectedLang, "Gemini API error (${response.code})")
            }

            val responseBody = response.body?.string() ?: ""
            val jsonResp = JSONObject(responseBody)
            val candidates = jsonResp.optJSONArray("candidates")
            val candidate = candidates?.optJSONObject(0)
            val content = candidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val text = parts?.optJSONObject(0)?.optString("text") ?: ""

            parseGeminiResponse(trimmed, detectedLang, text)
        } catch (e: Exception) {
            createFallbackResult(trimmed, detectedLang, "অনুবাদ করতে সমস্যা হয়েছে: ${e.localizedMessage}")
        }
    }

    private fun parseGeminiResponse(trimmed: String, detectedLang: String, rawText: String): TranslationResult {
        return try {
            var cleanJson = rawText.trim()
            if (cleanJson.startsWith("```json")) {
                cleanJson = cleanJson.substringAfter("```json").substringBeforeLast("```").trim()
            } else if (cleanJson.startsWith("```")) {
                cleanJson = cleanJson.substringAfter("```").substringBeforeLast("```").trim()
            }

            val obj = JSONObject(cleanJson)
            TranslationResult(
                word = trimmed,
                language = obj.optString("language", detectedLang),
                banglaMeaning = obj.optString("banglaMeaning", ""),
                transliteration = obj.optString("transliteration", null),
                rootWord = obj.optString("rootWord", null),
                exampleSentence = obj.optString("exampleSentence", null),
                wordType = obj.optString("wordType", null),
                isSuccess = true
            )
        } catch (e: Exception) {
            TranslationResult(
                word = trimmed,
                language = detectedLang,
                banglaMeaning = rawText.take(150),
                transliteration = null,
                rootWord = null,
                exampleSentence = null,
                wordType = null,
                isSuccess = true
            )
        }
    }

    private fun createFallbackResult(word: String, lang: String, note: String): TranslationResult {
        val fallbackMeaning = if (lang == "ARABIC") {
            "বাংলা অর্থ লিখুন..."
        } else {
            "বাংলা অর্থ টাইপ করুন..."
        }
        return TranslationResult(
            word = word,
            language = lang,
            banglaMeaning = fallbackMeaning,
            transliteration = if (lang == "ARABIC") word else null,
            rootWord = null,
            exampleSentence = null,
            wordType = null,
            isSuccess = true,
            errorMessage = note
        )
    }
}
