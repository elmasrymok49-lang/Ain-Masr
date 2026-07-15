package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Moshi Data Classes for Gemini API ---

data class GeminiPart(
    val text: String
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiRequest(
    val contents: List<GeminiContent>
)

data class GeminiCandidate(
    val content: GeminiContent?
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

// --- Retrofit Interface ---

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// --- Gemini Client ---

object GeminiClient {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    /**
     * Generates a structured Arabic summary for a news article.
     */
    suspend fun summarizeArticle(title: String, content: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "⚠️ عذراً، لم يتم العثور على مفتاح API الخاص بـ Gemini في إعدادات التطبيق. يرجى تهيئة المفتاح من لوحة التحكم لتفعيل الميزات الذكية."
        }

        val prompt = """
            أنت مساعد ذكي ومحرر أخبار محترف في وكالة "عين مصر الإخبارية".
            قم بكتابة ملخص تنفيذي ذكي وموجز باللغة العربية الفصحى للمقال التالي.
            استخدم نقاطاً واضحة وجذابة (Bullet points) بأسلوب أنيق وفاخر.
            
            عنوان المقال: $title
            نص المقال: $content
            
            الملخص المطلوب:
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            )
        )

        try {
            val response = api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "عذراً، لم نتمكن من تلخيص المقال حالياً."
        } catch (e: Exception) {
            "فشل الاتصال بـ Gemini AI: ${e.localizedMessage ?: "خطأ غير معروف"}"
        }
    }

    /**
     * Answers general Arabic user queries using political, technological, and economic context.
     */
    suspend fun getAiNewsSuggestions(query: String, existingNewsTitles: List<String>): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "⚠️ ميزة الذكاء الاصطناعي معطلة حالياً لعدم تكوين مفتاح API المعتمد."
        }

        val titlesString = existingNewsTitles.joinToString("\n- ")
        val prompt = """
            أنت المحرر الافتراضي المدعوم بالذكاء الاصطناعي لوكالة "عين مصر الإخبارية".
            أجب عن الاستفسار التالي باللغة العربية بأسلوب راقٍ ومقنع وموثق.
            
            استفسار المستخدم: $query
            
            الأخبار المتاحة حالياً في التطبيق لدينا:
            - $titlesString
            
            بناءً على الأخبار المتاحة واستفسار المستخدم، قدم رداً متكاملاً وتوصيات ذكية للأخبار التي قد تثير اهتمامه.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            )
        )

        try {
            val response = api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "عذراً، لم نتمكن من صياغة إجابة حالياً."
        } catch (e: Exception) {
            "فشل الاتصال بـ Gemini AI: ${e.localizedMessage ?: "خطأ غير معروف"}"
        }
    }
}
