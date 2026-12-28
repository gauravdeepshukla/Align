package com.example.network

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini Request / Response models using Moshi ---

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content?
)

// --- Retrofit API Service ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}

// --- Gemini Client Implementation ---

object GeminiClient {

    suspend fun generateIcebreakers(
        userName: String,
        userHeadline: String,
        userSkills: List<String>,
        targetName: String,
        targetHeadline: String,
        targetSkills: List<String>,
        isMentorConnection: Boolean
    ): List<String> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Fallback gracefully to high-quality localized millennial-themed professional icebreakers
            return getFallbackIcebreakers(targetName, targetHeadline, targetSkills, isMentorConnection)
        }

        val prompt = if (isMentorConnection) {
            """
            Generate exactly 3 professional mentorship conversation starters/icebreakers.
            You are facilitating a connection between:
            Mentee (Me): $userName, working as $userHeadline (Skills: ${userSkills.joinToString()})
            Mentor (Them): $targetName, working as $targetHeadline (Expertise: ${targetSkills.joinToString()})
            
            Keep them very concise (max 120 characters each), direct, high value, strictly professional. No emoji or generic greeting.
            Incorporate elements of their specific skills and background. 
            Format exactly as a bullet points starting with "-" and ending with a newline.
            """.trimIndent()
        } else {
            """
            Generate exactly 3 professional networking icebreakers/conversation starters.
            Facilitate a connection between two high-quality professionals:
            Professional A (Me): $userName, working as $userHeadline (Skills: ${userSkills.joinToString()})
            Professional B (Them): $targetName, working as $targetHeadline (Skills: ${targetSkills.joinToString()})
            
            Make them Millennial/Gen-Z centric (clear, fresh, focused on direct value and synergy, absolutely no LinkedIn fluff or "hope you are well").
            Keep each under 120 characters.
            Format exactly as bullet points starting with "-" and ending with a newline.
            """.trimIndent()
        }

        try {
            val request = GenerateContentRequest(
                contents = listOf(
                    Content(parts = listOf(Part(text = prompt)))
                ),
                generationConfig = GenerationConfig(
                    temperature = 0.7f,
                    maxOutputTokens = 250
                ),
                systemInstruction = Content(
                    parts = listOf(Part(text = "You are a matchmaking AI inside Align, a ultra-premium professional networking app. You write direct, hyper-personalized, ultra-high-conviction icebreakers without standard pleasantries."))
                )
            )

            val response = RetrofitClient.service.generateContent(apiKey, request)
            val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!generatedText.isNullOrBlank()) {
                val list = generatedText.lines()
                    .map { it.replace(Regex("^\\s*-\\s*"), "").trim() }
                    .filter { it.isNotBlank() && it.length > 5 }
                    .take(3)
                if (list.size >= 2) return list
            }
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                android.util.Log.e("GeminiClient", "Error generating icebreakers", e)
            }
        }

        return getFallbackIcebreakers(targetName, targetHeadline, targetSkills, isMentorConnection)
    }

    private fun getFallbackIcebreakers(
        targetName: String,
        targetHeadline: String,
        targetSkills: List<String>,
        isMentorConnection: Boolean
    ): List<String> {
        val skillToken = targetSkills.firstOrNull() ?: "industry leadership"
        return if (isMentorConnection) {
            listOf(
                "Hey $targetName, I noticed your focus on $skillToken. What was your biggest pivot point transitioning to $targetHeadline?",
                "Hi $targetName! I'm scaling my expertise in $skillToken. What's one framework you suggest I master first?",
                "Really inspired by your journey to $targetHeadline. Could I get your 10-minute perspective on upcoming trends in $skillToken?"
            )
        } else {
            listOf(
                "Loved your work in $skillToken. Are you seeing any team roadblocks with it lately?",
                "Hey $targetName, both of us are building in $skillToken. Let's exchange one high-impact learning from this quarter?",
                "Sleek profile. Let's skip the small talk—are you working on any sidelight projects or collaborations right now?"
            )
        }
    }
}
