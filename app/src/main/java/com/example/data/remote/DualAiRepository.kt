package com.example.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.BuildConfig
import com.example.data.catalog.ProgramCatalogMatcher
import com.example.data.model.AiProvider
import com.example.data.model.AiTone
import com.example.data.model.AppLanguage
import com.example.data.model.MealLogDoc
import com.example.data.model.ScannedProgramBundle
import com.example.data.model.ScannedProgramMetadata
import com.example.data.model.SupplementLogDoc
import com.example.data.model.ThinkingDepth
import com.example.data.model.WorkoutExerciseEntry
import com.example.data.model.WorkoutPlanDoc
import com.example.firebase.ensureValidAppCheckToken
import com.example.firebase.getActiveAppCheckProviderLabel
import com.example.firebase.getLastAppCheckDiagnostic
import com.example.util.JalaliCalendar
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
private const val PRIMARY_TIMEOUT_MS = 45_000L
private const val FALLBACK_TIMEOUT_MS = 45_000L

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

class DualAiRepository(
    private val appContext: Context? = null
) {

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
                "programDate" to Schema.string("Program date if visible e.g. 1404/12/5, or empty"),
                "athleteName" to Schema.string("Athlete full name if visible, or empty"),
                "age" to Schema.integer("Athlete age in years if visible, else 0"),
                "weightKg" to Schema.integer("Athlete weight in kg if visible, else 0"),
                "heightCm" to Schema.integer("Athlete height in cm if visible, else 0"),
                "dietGuidelines" to Schema.array(
                    description = "General nutrition/hydration rules from the plan",
                    items = Schema.string("Rule in Persian or English")
                ),
                "workoutDays" to Schema.array(
                    description = "Every workout day separated cleanly with individual exercises",
                    items = Schema.obj(
                        properties = mapOf(
                            "dayLabel" to Schema.string("Day label such as روز ۱ - پا و باسن"),
                            "estimatedMinutes" to Schema.integer("Estimated duration in minutes"),
                            "exercises" to Schema.array(
                                description = "Individual exercises in this day",
                                items = Schema.obj(
                                    properties = mapOf(
                                        "name" to Schema.string("Clear Persian exercise name + English if helpful"),
                                        "sets" to Schema.integer("Number of sets (default 3)"),
                                        "repsAndNotes" to Schema.string("Reps, holds or tempo e.g. 3x12 or 1+12+1 (5s pause)")
                                    )
                                )
                            )
                        )
                    )
                ),
                "dietMeals" to Schema.array(
                    description = "Separated food meals (breakfast, snacks, pre/post workout meals, lunch, dinner) EXCLUDING pure pills/supplements unless mixed with food",
                    items = Schema.obj(
                        properties = mapOf(
                            "timingLabel" to Schema.string("Meal slot e.g. صبحانه, میان وعده ۱, ناهار بعد تمرین, شام"),
                            "mealType" to Schema.string("Exactly one of BREAKFAST, LUNCH, DINNER, SNACK"),
                            "title" to Schema.string("Food description with quantities"),
                            "calories" to Schema.integer("Approximate USDA calorie count"),
                            "proteinGrams" to Schema.integer("Approximate protein grams"),
                            "carbsGrams" to Schema.integer("Approximate carbs grams"),
                            "fatGrams" to Schema.integer("Approximate fat grams"),
                            "calorieSource" to Schema.string("Short USDA / nutritional breakdown note")
                        )
                    )
                ),
                "supplementsAndDrugs" to Schema.array(
                    description = "Separated supplements, powders, vitamins, and pharmacy items (creatine, gainer, protein shake, omega3, vitamin D50000, zinc, digestive, curcumex, red ginseng, etc.)",
                    items = Schema.obj(
                        properties = mapOf(
                            "name" to Schema.string("Supplement or drug/vitamin name"),
                            "category" to Schema.string("Either مکمل ورزشی or دارو و ویتامین"),
                            "dosage" to Schema.string("Exact dose e.g. ۵ گرم or ۱ عدد or ۳۰ گرم"),
                            "timingFa" to Schema.string("When to take in Persian e.g. قبل تمرین, ناشتا, همراه ناهار"),
                            "timingEn" to Schema.string("When to take in English"),
                            "calories" to Schema.integer("Calories if caloric e.g. 115 for gainer, else 0"),
                            "notes" to Schema.string("Usage notes or benefit")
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

    private fun isAppCheckFailure(e: Exception): Boolean {
        val msg = e.message.orEmpty().lowercase()
        return "app check" in msg || "attestation" in msg || Regex("\\b403\\b").containsMatchIn(msg)
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        ensureValidAppCheckToken(appContext, forceRefresh = false)
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (isAppCheckFailure(e) && appContext != null) {
                Log.w(TAG, "App Check error on primary attempt; refreshing token and retrying once", e)
                val refreshed = ensureValidAppCheckToken(appContext, forceRefresh = true)
                if (refreshed) {
                    return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
                }
                throw e
            }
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

    suspend fun extractCompleteProgramFromPdfPages(
        pages: List<Bitmap>,
        fileName: String,
        athleteWeightKg: Float,
        language: AppLanguage
    ): Result<ScannedProgramBundle> = extractCompleteProgramFromMedia(
        pages = pages,
        sourceLabel = fileName,
        sourceType = "PDF",
        athleteWeightKg = athleteWeightKg,
        language = language
    )

    suspend fun extractCompleteProgramFromMedia(
        pages: List<Bitmap>,
        sourceLabel: String,
        sourceType: String,
        athleteWeightKg: Float,
        language: AppLanguage
    ): Result<ScannedProgramBundle> = try {
        val normalizedSourceType = if (sourceType == "PDF") "PDF" else "AI"
        val preparedPages = pages.take(6).map { downscaleForAi(it, 896) }
        val promptText = buildString {
            append("Analyze ALL pages of this gym, nutrition, and supplement ${if (normalizedSourceType == "PDF") "PDF" else "photo"} (source: $sourceLabel). ")
            append("1) Extract header metadata if present: programDate (e.g. 1404/12/5), athleteName, age (years, 0 if absent), weightKg (kg, 0 if absent), heightCm (cm, 0 if absent). ")
            append("Note: Persian programs often put numbers like '28+65+180' or '28+65+210' beside the name meaning age/weight/code; infer carefully and only return realistic values (age 12..90, weight 35..200, height 120..230; otherwise 0). ")
            append("2) SEPARATE workoutDays completely from dietMeals and supplementsAndDrugs: ")
            append("- workoutDays: each training day (روز ۱، روز ۲، روز ۳، روز ۴...) with individual exercises array (name, sets, repsAndNotes). ")
            append("- dietGuidelines: general dietary rules (hydration, cooking rules, tea/spices, foods to avoid). ")
            append("- dietMeals: every timed meal (صبح ناشتا، صبحانه، میان وعده، ناهار بعد تمرین، شام، قبل خواب) with accurate USDA FoodData Central approximate calories & macros. ")
            append("- supplementsAndDrugs: every supplement, protein/gainer/creatine, vitamin, or pharmacy tablet/capsule (e.g., کراتین، گینر، وی، امگا۳، زینک پلاس، ویتامین D50000، دایجستیو، کورکومکس، رد جینسینگ) separated cleanly with category ('مکمل ورزشی' or 'دارو و ویتامین'), dosage, timing, and calories. ")
            append(
                if (language == AppLanguage.EN) "Write extracted labels clearly in English."
                else "همه نام‌ها را دقیق و خوانا به فارسی بنویس."
            )
        }

        val promptContent = content {
            text(promptText)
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
            val programTitle = root.optString("programTitle", fallbackTitle).ifBlank { fallbackTitle }
            val programDate = root.optString("programDate").trim()
            val athleteName = root.optString("athleteName").trim()
            val age = root.optInt("age", 0).takeIf { it in 12..90 }
            val extractedWeight = root.optDouble("weightKg", 0.0).toFloat().takeIf { it in 35f..220f }
            val extractedHeight = root.optInt("heightCm", 0).takeIf { it in 120..230 }
            val effectiveWeight = extractedWeight ?: athleteWeightKg.coerceIn(45f, 160f)

            val guidelinesArr = root.optJSONArray("dietGuidelines") ?: JSONArray()
            val guidelines = (0 until guidelinesArr.length()).mapNotNull { idx ->
                guidelinesArr.optString(idx).trim().takeIf { it.isNotBlank() }
            }

            val meta = ScannedProgramMetadata(
                programTitle = programTitle,
                programDate = programDate,
                athleteName = athleteName,
                age = age,
                weightKg = extractedWeight,
                heightCm = extractedHeight,
                dietGuidelines = guidelines,
                sourceLabel = sourceLabel
            )

            // Parse Workout Days & match every exercise with ExerciseCatalog + Compendium MET calories
            val daysArray = root.optJSONArray("workoutDays") ?: JSONArray()
            val workouts = mutableListOf<WorkoutPlanDoc>()
            val itemsMap = mutableMapOf<String, List<WorkoutExerciseEntry>>()
            for (i in 0 until daysArray.length()) {
                val dayObj = daysArray.getJSONObject(i)
                val dayLabel = dayObj.optString("dayLabel", "روز ${i + 1}").ifBlank { "روز ${i + 1}" }.take(60)
                val exArray = dayObj.optJSONArray("exercises") ?: JSONArray()
                val dayEntries = mutableListOf<WorkoutExerciseEntry>()
                for (j in 0 until exArray.length()) {
                    val exObj = exArray.getJSONObject(j)
                    val exName = exObj.optString("name").trim()
                    if (exName.isBlank()) continue
                    val sets = exObj.optInt("sets", 3).coerceIn(1, 15)
                    val reps = exObj.optString("repsAndNotes", "12").ifBlank { "12" }
                    val matched = ProgramCatalogMatcher.findCatalogExercise(exName)
                    val calEst = ProgramCatalogMatcher.estimateExerciseCalories(exName, sets, reps, effectiveWeight, matched)
                    dayEntries += WorkoutExerciseEntry(
                        id = "scan_${System.currentTimeMillis()}_${i}_${j}",
                        name = exName,
                        sets = sets,
                        repsAndNotes = reps,
                        matchedCatalogId = matched?.id,
                        estimatedCaloriesBurned = calEst.calories,
                        calorieSourceNote = calEst.sourceNote,
                        completed = false
                    )
                }
                val totalSets = dayEntries.sumOf { it.sets }.coerceIn(1, 200)
                val totalCalories = dayEntries.sumOf { it.estimatedCaloriesBurned }.coerceIn(40, 3000)
                val estMins = dayObj.optInt("estimatedMinutes", (totalSets * 2.5).toInt()).coerceIn(10, 240)
                val summary = dayEntries.mapIndexed { idx, e ->
                    "${idx + 1}. ${e.name} (${e.sets}×${e.repsAndNotes})"
                }.joinToString("\n").ifBlank { "حرکات روز ${i + 1}" }.take(2000)

                val fullTitle = "$programTitle - $dayLabel".take(120)
                workouts += WorkoutPlanDoc(
                    title = fullTitle,
                    sourceType = normalizedSourceType,
                    dayLabel = dayLabel,
                    exercisesSummary = summary,
                    totalSets = totalSets,
                    estimatedMinutes = estMins,
                    caloriesBurned = totalCalories,
                    completed = false
                )
                itemsMap[fullTitle] = dayEntries
            }

            // Parse Diet Meals
            val todayKey = JalaliCalendar.today().formatKey()
            val mealsArray = root.optJSONArray("dietMeals") ?: JSONArray()
            val meals = mutableListOf<MealLogDoc>()
            for (i in 0 until mealsArray.length()) {
                val mObj = mealsArray.getJSONObject(i)
                val rawTitle = mObj.optString("title").trim()
                if (rawTitle.isBlank()) continue
                val timingLabel = mObj.optString("timingLabel", "وعده").trim()
                val mealType = mObj.optString("mealType", "SNACK").uppercase().let {
                    if (it in listOf("BREAKFAST", "LUNCH", "DINNER", "SNACK")) it else "SNACK"
                }
                val usdaFallback = ProgramCatalogMatcher.estimateFoodCaloriesFromText(rawTitle)
                val calories = mObj.optInt("calories", 0).takeIf { it > 0 } ?: usdaFallback.calories
                val source = mObj.optString("calorieSource").ifBlank { usdaFallback.sourceNote }
                val displayTitle = if (timingLabel.isNotBlank() && !rawTitle.startsWith(timingLabel)) {
                    "$timingLabel: $rawTitle"
                } else rawTitle

                meals += MealLogDoc(
                    title = displayTitle.take(100),
                    mealType = mealType,
                    calories = calories.coerceIn(10, 4000),
                    proteinGrams = mObj.optInt("proteinGrams", (calories * 0.22 / 4).toInt()).coerceIn(0, 300),
                    carbsGrams = mObj.optInt("carbsGrams", (calories * 0.48 / 4).toInt()).coerceIn(0, 500),
                    fatGrams = mObj.optInt("fatGrams", (calories * 0.30 / 9).toInt()).coerceIn(0, 200),
                    dateKey = todayKey,
                    timingLabel = timingLabel,
                    calorieSource = source,
                    consumed = false
                )
            }

            // Parse Supplements & Pharmacy Drugs
            val supArray = root.optJSONArray("supplementsAndDrugs") ?: JSONArray()
            val supplements = mutableListOf<SupplementLogDoc>()
            for (i in 0 until supArray.length()) {
                val sObj = supArray.getJSONObject(i)
                val sName = sObj.optString("name").trim()
                if (sName.isBlank()) continue
                val cat = sObj.optString("category", "مکمل ورزشی").ifBlank { "مکمل ورزشی" }
                supplements += SupplementLogDoc(
                    id = "sup_scan_${System.currentTimeMillis()}_$i",
                    name = sName,
                    dosage = sObj.optString("dosage", "طبق دستور").ifBlank { "طبق دستور" },
                    timingFa = sObj.optString("timingFa", "روزانه").ifBlank { "روزانه" },
                    timingEn = sObj.optString("timingEn", "Daily").ifBlank { "Daily" },
                    notes = sObj.optString("notes", ""),
                    takenDateKey = "",
                    category = cat,
                    calories = sObj.optInt("calories", 0).coerceIn(0, 1500)
                )
            }

            if (workouts.isEmpty() && meals.isEmpty() && supplements.isEmpty()) {
                Result.failure(IllegalStateException("اطلاعات تمرینی، غذایی یا مکمل معتبری در فایل یا عکس پیدا نشد."))
            } else {
                Result.success(
                    ScannedProgramBundle(
                        metadata = meta,
                        workouts = workouts,
                        workoutItemsByTempTitle = itemsMap,
                        meals = meals,
                        supplements = supplements
                    )
                )
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Media complete program extraction failed", e)
        val raw = e.localizedMessage.orEmpty()
        val lower = raw.lowercase()
        val friendlyMessage = when {
            "app check" in lower || "403" in lower || "attestation" in lower || "token" in lower -> {
                val diag = getLastAppCheckDiagnostic()?.let { " | جزئیات: ${it.take(120)}" }.orEmpty()
                val providerInfo = getActiveAppCheckProviderLabel()
                "خطای تایید امنیتی App Check (${raw.take(120)}) • ارائه‌دهنده: $providerInfo$diag. لطفاً اتصال اینترنت/گوگل‌پلی را بررسی کرده و دوباره امتحان کنید یا از «فرم دستی حرکات» استفاده کنید."
            }
            e is ResponseStoppedException || "max_tokens" in lower ->
                "حجم متن فایل زیاد بود و به سقف توکن خروجی رسید؛ لطفاً فایل با صفحات کمتر (حداکثر ۶ صفحه) یا عکس واضح‌تر انتخاب کنید."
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
                if (!resp.isSuccessful) return@withContext "v11 (Stable)"
                val obj = JSONObject(resp.body?.string().orEmpty())
                obj.optString("tag_name", "v11")
            }
        } catch (_: Exception) {
            "v11 (Offline)"
        }
    }
}
