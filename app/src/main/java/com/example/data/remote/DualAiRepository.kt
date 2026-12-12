package com.example.data.remote

import android.graphics.Bitmap
import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AiProvider
import com.example.data.model.AiTone
import com.example.data.model.AppLanguage
import com.example.data.model.ThinkingDepth
import com.example.data.model.WorkoutPlanDoc
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "DualAiRepo"
private const val PRIMARY_TIMEOUT_MS = 30_000L
private const val FALLBACK_TIMEOUT_MS = 30_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class VpnConnectivityStatus(
    val isOnline: Boolean,
    val geminiReachable: Boolean,
    val needsVpnWarning: Boolean,
    val detail: String
)

class DualAiRepository {

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .build()
    }

    private fun createGeminiModel(
        modelName: String,
        level: ThinkingLevel,
        temperatureValue: Float? = null,
        systemText: String? = null
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig { thinkingLevel = level }
            temperatureValue?.let { temperature = it.coerceIn(0f, 1.5f) }
        },
        systemInstruction = systemText?.let { content { text(it) } }
    )

    private val pdfWorkoutSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "programTitle" to Schema.string("Overall title of the gym program"),
                "days" to Schema.array(
                    description = "List of workout days extracted from the PDF",
                    items = Schema.obj(
                        properties = mapOf(
                            "dayLabel" to Schema.string("Day label such as شنبه - سینه و جلو بازو"),
                            "exercisesSummary" to Schema.string("Numbered exercises with sets and reps"),
                            "totalSets" to Schema.integer("Total sets count for the day"),
                            "estimatedMinutes" to Schema.integer("Estimated duration in minutes"),
                            "caloriesBurned" to Schema.integer("Estimated calories burned")
                        )
                    )
                )
            )
        )
    }

    private fun pdfConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = pdfWorkoutSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryPdfModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = pdfConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackPdfModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = pdfConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException || e is ResponseStoppedException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun toneInstruction(tone: AiTone, language: AppLanguage): String {
        val langHint = when (language) {
            AppLanguage.FA_FORMAL -> "پاسخ را به زبان فارسی رسمی، شفاف و حرفه‌ای بنویس."
            AppLanguage.FA_CASUAL -> "پاسخ را به فارسی خودمونی، صمیمی و با طنز ورزشی بنویس."
            AppLanguage.EN -> "Respond in clear, energetic English."
        }
        val toneHint = when (tone) {
            AiTone.FORMAL -> "Use a formal sports-science tone."
            AiTone.CREATIVE -> "Use an inspiring, vivid athletic coaching tone."
            AiTone.EDUCATIONAL -> "Explain biomechanics and nutrition step by step."
            AiTone.FUNNY -> "Include light, friendly gym humor."
            AiTone.LITTLE_GIRL -> "Use an extra cheerful, cute, encouraging tone."
            AiTone.LATI -> "Use confident, bold Persian street-gym encouragement (مودبانه اما پرقدرت و لاتی)."
            AiTone.EIGHTIES -> "Use modern Gen-Z / دهه هشتادی energetic slang."
        }
        return "You are the AI fitness & nutrition coach for 'باشگاه چی' (BashgahChi). $langHint $toneHint"
    }

    fun streamPrompt(
        prompt: String,
        provider: AiProvider,
        geminiModelName: String,
        openAiModelName: String,
        depth: ThinkingDepth,
        creativity: Float,
        tone: AiTone,
        language: AppLanguage
    ): Flow<String> = flow {
        val systemText = toneInstruction(tone, language)
        if (provider == AiProvider.OPENAI) {
            val reply = callOpenAi(systemText, prompt, openAiModelName, creativity)
            emit(reply)
            return@flow
        }

        val resolvedPrimary = geminiModelName.takeIf {
            it in listOf("gemini-4-hydrogen", "gemini-3.8-flash", "gemini-3.5-flash-lite")
        } ?: "gemini-4-hydrogen"

        val primaryLevel = when {
            resolvedPrimary == "gemini-3.5-flash-lite" -> ThinkingLevel.MINIMAL
            depth == ThinkingDepth.DEEP -> ThinkingLevel.MEDIUM
            else -> ThinkingLevel.LOW
        }

        val primary = createGeminiModel(resolvedPrimary, primaryLevel, creativity, systemText)
        val fallback = createGeminiModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, creativity, systemText)

        var emittedAny = false
        val buffer = StringBuilder()
        runWithFallback(primary, fallback) { model ->
            buffer.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    emittedAny = true
                    buffer.append(delta)
                }
            }
        }
        if (emittedAny && buffer.isNotBlank()) {
            emit(buffer.toString())
        } else {
            throw IllegalStateException("مدل هوش مصنوعی پاسخ خالی برگرداند.")
        }
    }

    private fun downscaleForAi(bmp: Bitmap, maxEdgePx: Int = 896): Bitmap {
        val maxEdge = maxOf(bmp.width, bmp.height).coerceAtLeast(1)
        if (maxEdge <= maxEdgePx) return bmp
        val ratio = maxEdgePx.toFloat() / maxEdge
        return Bitmap.createScaledBitmap(
            bmp,
            (bmp.width * ratio).toInt().coerceAtLeast(1),
            (bmp.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    suspend fun extractWorkoutsFromPdfPages(
        pages: List<Bitmap>,
        fileName: String,
        language: AppLanguage
    ): Result<List<WorkoutPlanDoc>> = extractWorkoutsFromMedia(
        pages = pages,
        sourceLabel = fileName,
        sourceType = "PDF",
        language = language
    )

    suspend fun extractWorkoutsFromMedia(
        pages: List<Bitmap>,
        sourceLabel: String,
        sourceType: String,
        language: AppLanguage
    ): Result<List<WorkoutPlanDoc>> = try {
        val normalizedSourceType = if (sourceType == "PDF") "PDF" else "AI"
        val preparedPages = pages.take(4).map { downscaleForAi(it, 896) }
        val promptContent = content {
            text(
                "Analyze these gym workout ${if (normalizedSourceType == "PDF") "PDF pages" else "photos"} (source: $sourceLabel) " +
                    "and extract every training day into structured JSON. " +
                    if (language == AppLanguage.EN) "Write labels and exercises in clear English."
                    else "نام روزها و حرکات را خوانا و دقیق به فارسی بنویس (و در صورت وجود نام انگلیسی کنار آن بگذار)."
            )
            preparedPages.forEach { bmp -> image(bmp) }
        }

        val jsonString = runWithFallback(primaryPdfModel, fallbackPdfModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }

        if (jsonString.isBlank()) {
            Result.failure(IllegalStateException("پاسخ استخراج برنامه خالی بود؛ لطفاً صفحه واضح‌تری انتخاب کنید."))
        } else {
            val root = JSONObject(jsonString)
            val fallbackTitle = sourceLabel.removeSuffix(".pdf").ifBlank {
                if (normalizedSourceType == "PDF") "برنامه PDF" else "برنامه اسکن عکس"
            }
            val title = root.optString("programTitle", fallbackTitle).ifBlank { fallbackTitle }
            val daysArray = root.optJSONArray("days") ?: JSONArray()
            val workouts = mutableListOf<WorkoutPlanDoc>()
            for (i in 0 until daysArray.length()) {
                val obj = daysArray.getJSONObject(i)
                workouts += WorkoutPlanDoc(
                    title = "$title - ${obj.optString("dayLabel", "روز ${i + 1}")}".take(120),
                    sourceType = normalizedSourceType,
                    dayLabel = obj.optString("dayLabel", "روز ${i + 1}").take(60),
                    exercisesSummary = obj.optString("exercisesSummary", "حرکات تمرینی استخراج‌شده").take(2000),
                    totalSets = obj.optInt("totalSets", 15).coerceIn(1, 200),
                    estimatedMinutes = obj.optInt("estimatedMinutes", 50).coerceIn(5, 300),
                    caloriesBurned = obj.optInt("caloriesBurned", 350).coerceIn(50, 3000),
                    completed = false
                )
            }
            if (workouts.isEmpty()) {
                Result.failure(IllegalStateException("روز تمرینی معتبری در فایل یا عکس انتخاب‌شده پیدا نشد."))
            } else {
                Result.success(workouts)
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Media workout extraction failed", e)
        val raw = e.localizedMessage.orEmpty()
        val lower = raw.lowercase()
        val friendlyMessage = when {
            "app check" in lower || "403" in lower || "attestation" in lower || "token" in lower ->
                "خطای توکن امنیتی App Check رخ داد (${raw.take(140)}). در نسخه غیرگوگل‌پلی یا بدون توکن دیباگ AI Studio، اعتبارسنجی App Check انجام نمی‌شود. می‌توانید از «ورود برنامه دستی پیشرفته» استفاده کنید."
            e is ResponseStoppedException || "max_tokens" in lower ->
                "حجم متن فایل زیاد بود و به سقف توکن خروجی رسید؛ لطفاً فایل با صفحات کمتر (حداکثر ۴ صفحه) یا عکس واضح‌تر انتخاب کنید."
            else -> raw.ifBlank { "خطا در تحلیل فایل یا تصویر با هوش مصنوعی" }
        }
        Result.failure(IllegalStateException(friendlyMessage, e))
    }

    private suspend fun callOpenAi(
        systemPrompt: String,
        userPrompt: String,
        modelName: String,
        temperature: Float
    ): String = withContext(Dispatchers.IO) {
        val key = BuildConfig.OPENAI_API_KEY
        if (key.isBlank() || key == "MY_OPENAI_API_KEY") {
            throw IllegalStateException(
                "کلید OPENAI_API_KEY در بخش Secrets تنظیم نشده است. لطفاً از گوگل جمینای استفاده کنید یا کلید OpenAI را در AI Studio Secrets ثبت نمایید."
            )
        }
        val payload = JSONObject().apply {
            put("model", modelName)
            put("temperature", temperature.toDouble().coerceIn(0.0, 1.5))
            put("messages", JSONArray().apply {
                put(JSONObject().put("role", "system").put("content", systemPrompt))
                put(JSONObject().put("role", "user").put("content", userPrompt))
            })
        }
        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .addHeader("Authorization", "Bearer $key")
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("خطای OpenAI (${resp.code}): ${body.take(200)}")
            }
            val json = JSONObject(body)
            json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
        }
    }

    suspend fun checkConnectivityAndVpn(): VpnConnectivityStatus = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("https://clients3.google.com/generate_204")
                .head()
                .build()
            val reachable = httpClient.newCall(req).execute().use { it.code in 200..399 }
            VpnConnectivityStatus(
                isOnline = true,
                geminiReachable = reachable,
                needsVpnWarning = !reachable,
                detail = if (reachable) "اتصال پایدار به سرویس‌های ابری برقرار است." else "اختلال در دسترسی به سرورهای هوش مصنوعی؛ در صورت نیاز VPN را بررسی کنید."
            )
        } catch (e: Exception) {
            VpnConnectivityStatus(
                isOnline = false,
                geminiReachable = false,
                needsVpnWarning = true,
                detail = "عدم اتصال پایدار (${e.localizedMessage ?: "Network Error"}) — وضعیت اینترنت یا تحریم‌شکن را بررسی کنید."
            )
        }
    }

    suspend fun fetchLatestGitHubTag(ownerRepo: String = "google-gemini/cookbook"): String = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("https://api.github.com/repos/$ownerRepo/releases/latest")
                .addHeader("Accept", "application/vnd.github+json")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext "v6 (Stable)"
                val obj = JSONObject(resp.body?.string().orEmpty())
                obj.optString("tag_name", "v6")
            }
        } catch (_: Exception) {
            "v6 (Offline)"
        }
    }
}
