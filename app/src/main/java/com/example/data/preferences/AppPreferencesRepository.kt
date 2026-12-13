package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AiProvider
import com.example.data.model.AiTone
import com.example.data.model.AnimationLevel
import com.example.data.model.AppLanguage
import com.example.data.model.AppSpeedLevel
import com.example.data.model.AthleteGender
import com.example.data.model.AttendanceLogDoc
import com.example.data.model.CardStyle
import com.example.data.model.FitnessGoal
import com.example.data.model.MealLogDoc
import com.example.data.model.MusicGenre
import com.example.data.model.ScannedProgramMetadata
import com.example.data.model.SfxPack
import com.example.data.model.SupplementLogDoc
import com.example.data.model.ThemeModeOption
import com.example.data.model.ThinkingDepth
import com.example.data.model.TtsAccent
import com.example.data.model.WeatherTheme
import com.example.data.model.WorkoutExerciseEntry
import com.example.data.model.WorkoutPlanDoc
import com.example.ui.theme.AppFontOption
import com.example.util.JalaliCalendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.gymDataStore: DataStore<Preferences> by preferencesDataStore(name = "bashgahchi_prefs")

data class AppSettingsState(
    val language: AppLanguage = AppLanguage.FA_FORMAL,
    val paletteId: String = "quiz_blue",
    val customColorHex: Long? = null,
    val themeMode: ThemeModeOption = ThemeModeOption.DARK,
    val cardStyle: CardStyle = CardStyle.QUIZ_BLUE,
    val is3DEnabled: Boolean = true,
    val cornerRadiusDp: Int = 18,
    val weatherTheme: WeatherTheme = WeatherTheme.LEAVES,
    val fontOption: AppFontOption = AppFontOption.VAZIRMATN,
    val customFontPath: String? = null,
    val textScale: Float = 1.0f,

    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val musicVolume: Float = 0.35f,
    val sfxVolume: Float = 0.70f,
    val musicGenre: MusicGenre = MusicGenre.PHONK_GYM,
    val musicTrackId: String = "m1",
    val sfxPack: SfxPack = SfxPack.ARCADE,
    val hapticsEnabled: Boolean = true,

    val speedLevel: AppSpeedLevel = AppSpeedLevel.NORMAL,
    val animationLevel: AnimationLevel = AnimationLevel.FULL,
    val highQualityGraphics: Boolean = true,
    val smartBatterySaver: Boolean = false,

    val aiProvider: AiProvider = AiProvider.GEMINI,
    val geminiModelName: String = "gemini-4-hydrogen",
    val openAiModelName: String = "gpt-4o-mini",
    val thinkingDepth: ThinkingDepth = ThinkingDepth.BALANCED,
    val aiCreativity: Float = 0.65f,
    val aiTone: AiTone = AiTone.CREATIVE,

    val ttsEnabled: Boolean = true,
    val ttsAccent: TtsAccent = TtsAccent.PERSIAN,
    val ttsFemaleVoice: Boolean = false,
    val ttsSpeed: Float = 1.0f,
    val ttsPauseBetweenLines: Boolean = true,

    val notificationsEnabled: Boolean = true,
    val workoutReminderHour: Int = 17,
    val workoutReminderMinute: Int = 30,
    val mealReminderEnabled: Boolean = true,

    val dailyResetKey: String = "",
    val bronzeClaimed: Boolean = false,
    val silverClaimed: Boolean = false,
    val goldClaimed: Boolean = false,
    val redeemedPromos: String = "",
    val lastEnergyRefillMillis: Long = System.currentTimeMillis(),
    val energyRecoveryIntervalStep: Int = 0,

    val customPhotoUri: String? = null,
    val displayName: String = "ورزشکار قهرمان",
    val avatarId: String = "hero_1",
    val gender: AthleteGender = AthleteGender.MALE,
    val birthYear: Int = 1378,
    val birthMonth: Int = 1,
    val birthDay: Int = 1,
    val heightCm: Int = 178,
    val weightKg: Float = 75f,
    val goal: FitnessGoal = FitnessGoal.FITNESS,
    val coins: Int = 120,
    val hearts: Int = 5,
    val coffeeEnergy: Int = 10,
    val xp: Int = 350,
    val level: Int = 1,
    val streakDays: Int = 1,
    val dailyCalorieGoal: Int = 2400,
    val preferImmediateUpdate: Boolean = false
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val PALETTE_ID = stringPreferencesKey("palette_id")
        val CUSTOM_COLOR = longPreferencesKey("custom_color")
        val HAS_CUSTOM_COLOR = booleanPreferencesKey("has_custom_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CARD_STYLE = stringPreferencesKey("card_style")
        val IS_3D = booleanPreferencesKey("is_3d")
        val CORNER_RADIUS = intPreferencesKey("corner_radius")
        val WEATHER = stringPreferencesKey("weather")
        val FONT_OPTION = stringPreferencesKey("font_option")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val TEXT_SCALE = floatPreferencesKey("text_scale")

        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MUSIC_GENRE = stringPreferencesKey("music_genre")
        val MUSIC_TRACK = stringPreferencesKey("music_track")
        val SFX_PACK = stringPreferencesKey("sfx_pack")
        val HAPTICS = booleanPreferencesKey("haptics")

        val SPEED_LEVEL = stringPreferencesKey("speed_level")
        val ANIM_LEVEL = stringPreferencesKey("anim_level")
        val HIGH_GFX = booleanPreferencesKey("high_gfx")
        val BATTERY_SAVER = booleanPreferencesKey("battery_saver")

        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val GEMINI_MODEL = stringPreferencesKey("gemini_model")
        val OPENAI_MODEL = stringPreferencesKey("openai_model")
        val THINKING_DEPTH = stringPreferencesKey("thinking_depth")
        val AI_CREATIVITY = floatPreferencesKey("ai_creativity")
        val AI_TONE = stringPreferencesKey("ai_tone")

        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val TTS_ACCENT = stringPreferencesKey("tts_accent")
        val TTS_FEMALE = booleanPreferencesKey("tts_female")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val TTS_PAUSE = booleanPreferencesKey("tts_pause")

        val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_min")
        val MEAL_REMINDER = booleanPreferencesKey("meal_reminder")

        val DAILY_RESET_KEY = stringPreferencesKey("daily_reset_key")
        val BRONZE_CLAIMED = booleanPreferencesKey("bronze_claimed")
        val SILVER_CLAIMED = booleanPreferencesKey("silver_claimed")
        val GOLD_CLAIMED = booleanPreferencesKey("gold_claimed")
        val REDEEMED_PROMOS = stringPreferencesKey("redeemed_promos")
        val LAST_REFILL_MS = longPreferencesKey("last_refill_ms")
        val RECOVERY_STEP = intPreferencesKey("recovery_step")

        val PHOTO_URI = stringPreferencesKey("photo_uri")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val AVATAR_ID = stringPreferencesKey("avatar_id")
        val GENDER = stringPreferencesKey("gender")
        val BIRTH_YEAR = intPreferencesKey("birth_year")
        val BIRTH_MONTH = intPreferencesKey("birth_month")
        val BIRTH_DAY = intPreferencesKey("birth_day")
        val HEIGHT_CM = intPreferencesKey("height_cm")
        val WEIGHT_KG = floatPreferencesKey("weight_kg")
        val GOAL = stringPreferencesKey("goal")
        val COINS = intPreferencesKey("coins")
        val HEARTS = intPreferencesKey("hearts")
        val COFFEE_ENERGY = intPreferencesKey("coffee_energy")
        val XP = intPreferencesKey("xp")
        val LEVEL = intPreferencesKey("level")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val CALORIE_GOAL = intPreferencesKey("calorie_goal")
        val PREFER_IMMEDIATE_UPDATE = booleanPreferencesKey("prefer_immediate_update")
        val LOCAL_WORKOUTS_JSON = stringPreferencesKey("local_workouts_json")
        val LOCAL_MEALS_JSON = stringPreferencesKey("local_meals_json")
        val LOCAL_ATTENDANCE_JSON = stringPreferencesKey("local_attendance_json")
        val LOCAL_SUPPLEMENTS_JSON = stringPreferencesKey("local_supplements_json")
        val SCANNED_META_JSON = stringPreferencesKey("scanned_meta_json")
        val WORKOUT_EXERCISES_MAP_JSON = stringPreferencesKey("workout_exercises_map_json")
        val CHECKED_EXERCISE_IDS_JSON = stringPreferencesKey("checked_exercise_ids_json")
        val CHECKED_MEAL_IDS_JSON = stringPreferencesKey("checked_meal_ids_json")
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: default

    val settingsFlow: Flow<AppSettingsState> = context.gymDataStore.data.map { prefs ->
        val todayKey = JalaliCalendar.today().formatKey()
        val storedKey = prefs[Keys.DAILY_RESET_KEY] ?: todayKey
        val isSameDay = storedKey == todayKey
        AppSettingsState(
            language = enumOrDefault(prefs[Keys.LANGUAGE], AppLanguage.FA_FORMAL),
            paletteId = prefs[Keys.PALETTE_ID] ?: "quiz_blue",
            customColorHex = if (prefs[Keys.HAS_CUSTOM_COLOR] == true) prefs[Keys.CUSTOM_COLOR] else null,
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeModeOption.DARK),
            cardStyle = enumOrDefault(prefs[Keys.CARD_STYLE], CardStyle.QUIZ_BLUE),
            is3DEnabled = prefs[Keys.IS_3D] ?: true,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS] ?: 18,
            weatherTheme = enumOrDefault(prefs[Keys.WEATHER], WeatherTheme.LEAVES),
            fontOption = enumOrDefault(prefs[Keys.FONT_OPTION], AppFontOption.VAZIRMATN),
            customFontPath = prefs[Keys.CUSTOM_FONT_PATH],
            textScale = prefs[Keys.TEXT_SCALE] ?: 1.0f,

            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.35f,
            sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.70f,
            musicGenre = enumOrDefault(prefs[Keys.MUSIC_GENRE], MusicGenre.PHONK_GYM),
            musicTrackId = prefs[Keys.MUSIC_TRACK] ?: "m1",
            sfxPack = enumOrDefault(prefs[Keys.SFX_PACK], SfxPack.ARCADE),
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,

            speedLevel = enumOrDefault(prefs[Keys.SPEED_LEVEL], AppSpeedLevel.NORMAL),
            animationLevel = enumOrDefault(prefs[Keys.ANIM_LEVEL], AnimationLevel.FULL),
            highQualityGraphics = prefs[Keys.HIGH_GFX] ?: true,
            smartBatterySaver = prefs[Keys.BATTERY_SAVER] ?: false,

            aiProvider = enumOrDefault(prefs[Keys.AI_PROVIDER], AiProvider.GEMINI),
            geminiModelName = prefs[Keys.GEMINI_MODEL] ?: "gemini-4-hydrogen",
            openAiModelName = prefs[Keys.OPENAI_MODEL] ?: "gpt-4o-mini",
            thinkingDepth = enumOrDefault(prefs[Keys.THINKING_DEPTH], ThinkingDepth.BALANCED),
            aiCreativity = prefs[Keys.AI_CREATIVITY] ?: 0.65f,
            aiTone = enumOrDefault(prefs[Keys.AI_TONE], AiTone.CREATIVE),

            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: true,
            ttsAccent = enumOrDefault(prefs[Keys.TTS_ACCENT], TtsAccent.PERSIAN),
            ttsFemaleVoice = prefs[Keys.TTS_FEMALE] ?: false,
            ttsSpeed = prefs[Keys.TTS_SPEED] ?: 1.0f,
            ttsPauseBetweenLines = prefs[Keys.TTS_PAUSE] ?: true,

            notificationsEnabled = prefs[Keys.NOTIF_ENABLED] ?: true,
            workoutReminderHour = prefs[Keys.REMINDER_HOUR] ?: 17,
            workoutReminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 30,
            mealReminderEnabled = prefs[Keys.MEAL_REMINDER] ?: true,

            dailyResetKey = todayKey,
            bronzeClaimed = if (isSameDay) prefs[Keys.BRONZE_CLAIMED] ?: false else false,
            silverClaimed = if (isSameDay) prefs[Keys.SILVER_CLAIMED] ?: false else false,
            goldClaimed = if (isSameDay) prefs[Keys.GOLD_CLAIMED] ?: false else false,
            redeemedPromos = prefs[Keys.REDEEMED_PROMOS] ?: "",
            lastEnergyRefillMillis = prefs[Keys.LAST_REFILL_MS] ?: System.currentTimeMillis(),
            energyRecoveryIntervalStep = prefs[Keys.RECOVERY_STEP] ?: 0,

            customPhotoUri = prefs[Keys.PHOTO_URI],
            displayName = prefs[Keys.DISPLAY_NAME] ?: "ورزشکار قهرمان",
            avatarId = prefs[Keys.AVATAR_ID] ?: "hero_1",
            gender = enumOrDefault(prefs[Keys.GENDER], AthleteGender.MALE),
            birthYear = prefs[Keys.BIRTH_YEAR] ?: 1378,
            birthMonth = prefs[Keys.BIRTH_MONTH] ?: 1,
            birthDay = prefs[Keys.BIRTH_DAY] ?: 1,
            heightCm = prefs[Keys.HEIGHT_CM] ?: 178,
            weightKg = prefs[Keys.WEIGHT_KG] ?: 75f,
            goal = enumOrDefault(prefs[Keys.GOAL], FitnessGoal.FITNESS),
            coins = prefs[Keys.COINS] ?: 120,
            hearts = prefs[Keys.HEARTS] ?: 5,
            coffeeEnergy = prefs[Keys.COFFEE_ENERGY] ?: 10,
            xp = prefs[Keys.XP] ?: 350,
            level = prefs[Keys.LEVEL] ?: 1,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 1,
            dailyCalorieGoal = prefs[Keys.CALORIE_GOAL] ?: 2400,
            preferImmediateUpdate = prefs[Keys.PREFER_IMMEDIATE_UPDATE] ?: false
        )
    }

    suspend fun update(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.gymDataStore.edit(block)
    }

    suspend fun setLanguage(language: AppLanguage) = update { it[Keys.LANGUAGE] = language.name }
    suspend fun setPalette(paletteId: String) = update {
        it[Keys.PALETTE_ID] = paletteId
        it[Keys.HAS_CUSTOM_COLOR] = false
    }
    suspend fun setCustomColor(hex: Long) = update {
        it[Keys.CUSTOM_COLOR] = hex
        it[Keys.HAS_CUSTOM_COLOR] = true
    }
    suspend fun setThemeMode(mode: ThemeModeOption) = update { it[Keys.THEME_MODE] = mode.name }
    suspend fun setCardStyle(style: CardStyle) = update { it[Keys.CARD_STYLE] = style.name }
    suspend fun set3DEnabled(enabled: Boolean) = update { it[Keys.IS_3D] = enabled }
    suspend fun setCornerRadius(dp: Int) = update { it[Keys.CORNER_RADIUS] = dp }
    suspend fun setWeather(weather: WeatherTheme) = update { it[Keys.WEATHER] = weather.name }
    suspend fun setFontOption(option: AppFontOption, customPath: String? = null) = update {
        it[Keys.FONT_OPTION] = option.name
        if (customPath != null) it[Keys.CUSTOM_FONT_PATH] = customPath
    }
    suspend fun setTextScale(scale: Float) = update { it[Keys.TEXT_SCALE] = scale }

    suspend fun setMusicEnabled(enabled: Boolean) = update { it[Keys.MUSIC_ENABLED] = enabled }
    suspend fun setSfxEnabled(enabled: Boolean) = update { it[Keys.SFX_ENABLED] = enabled }
    suspend fun setMusicVolume(vol: Float) = update { it[Keys.MUSIC_VOLUME] = vol }
    suspend fun setSfxVolume(vol: Float) = update { it[Keys.SFX_VOLUME] = vol }
    suspend fun setMusicTrack(genre: MusicGenre, trackId: String) = update {
        it[Keys.MUSIC_GENRE] = genre.name
        it[Keys.MUSIC_TRACK] = trackId
    }
    suspend fun setSfxPack(pack: SfxPack) = update { it[Keys.SFX_PACK] = pack.name }
    suspend fun setHaptics(enabled: Boolean) = update { it[Keys.HAPTICS] = enabled }

    suspend fun setSpeedLevel(level: AppSpeedLevel) = update { it[Keys.SPEED_LEVEL] = level.name }
    suspend fun setAnimationLevel(level: AnimationLevel) = update { it[Keys.ANIM_LEVEL] = level.name }
    suspend fun setHighQualityGraphics(enabled: Boolean) = update { it[Keys.HIGH_GFX] = enabled }
    suspend fun setSmartBatterySaver(enabled: Boolean) = update {
        it[Keys.BATTERY_SAVER] = enabled
        if (enabled) {
            it[Keys.ANIM_LEVEL] = AnimationLevel.BALANCED.name
            it[Keys.WEATHER] = WeatherTheme.OFF.name
        }
    }

    suspend fun setAiConfig(
        provider: AiProvider? = null,
        geminiModel: String? = null,
        openAiModel: String? = null,
        depth: ThinkingDepth? = null,
        creativity: Float? = null,
        tone: AiTone? = null
    ) = update { prefs ->
        provider?.let { prefs[Keys.AI_PROVIDER] = it.name }
        geminiModel?.let { prefs[Keys.GEMINI_MODEL] = it }
        openAiModel?.let { prefs[Keys.OPENAI_MODEL] = it }
        depth?.let { prefs[Keys.THINKING_DEPTH] = it.name }
        creativity?.let { prefs[Keys.AI_CREATIVITY] = it }
        tone?.let { prefs[Keys.AI_TONE] = it.name }
    }

    suspend fun setTtsConfig(
        enabled: Boolean? = null,
        accent: TtsAccent? = null,
        female: Boolean? = null,
        speed: Float? = null,
        pauseLines: Boolean? = null
    ) = update { prefs ->
        enabled?.let { prefs[Keys.TTS_ENABLED] = it }
        accent?.let { prefs[Keys.TTS_ACCENT] = it.name }
        female?.let { prefs[Keys.TTS_FEMALE] = it }
        speed?.let { prefs[Keys.TTS_SPEED] = it }
        pauseLines?.let { prefs[Keys.TTS_PAUSE] = it }
    }

    suspend fun setNotificationConfig(enabled: Boolean, hour: Int, minute: Int, mealEnabled: Boolean) = update {
        it[Keys.NOTIF_ENABLED] = enabled
        it[Keys.REMINDER_HOUR] = hour
        it[Keys.REMINDER_MINUTE] = minute
        it[Keys.MEAL_REMINDER] = mealEnabled
    }

    suspend fun updateProfile(
        displayName: String,
        avatarId: String,
        gender: AthleteGender,
        birthYear: Int,
        birthMonth: Int,
        birthDay: Int,
        heightCm: Int,
        weightKg: Float,
        goal: FitnessGoal,
        calorieGoal: Int,
        photoUri: String?
    ) = update {
        it[Keys.DISPLAY_NAME] = displayName
        it[Keys.AVATAR_ID] = avatarId
        it[Keys.GENDER] = gender.name
        it[Keys.BIRTH_YEAR] = birthYear
        it[Keys.BIRTH_MONTH] = birthMonth
        it[Keys.BIRTH_DAY] = birthDay
        it[Keys.HEIGHT_CM] = heightCm
        it[Keys.WEIGHT_KG] = weightKg
        it[Keys.GOAL] = goal.name
        it[Keys.CALORIE_GOAL] = calorieGoal
        if (photoUri != null) it[Keys.PHOTO_URI] = photoUri
    }

    suspend fun updateHud(
        coins: Int? = null,
        hearts: Int? = null,
        coffeeEnergy: Int? = null,
        xp: Int? = null,
        level: Int? = null,
        streakDays: Int? = null,
        lastRefillMs: Long? = null,
        recoveryStep: Int? = null
    ) = update { prefs ->
        coins?.let { prefs[Keys.COINS] = it.coerceAtLeast(0) }
        hearts?.let { prefs[Keys.HEARTS] = it.coerceAtLeast(0) }
        coffeeEnergy?.let { prefs[Keys.COFFEE_ENERGY] = it.coerceIn(0, 25) }
        xp?.let { prefs[Keys.XP] = it.coerceAtLeast(0) }
        level?.let { prefs[Keys.LEVEL] = it.coerceAtLeast(1) }
        streakDays?.let { prefs[Keys.STREAK_DAYS] = it.coerceAtLeast(0) }
        lastRefillMs?.let { prefs[Keys.LAST_REFILL_MS] = it }
        recoveryStep?.let { prefs[Keys.RECOVERY_STEP] = it }
    }

    suspend fun markDailyPackClaimed(packIndex: Int, todayKey: String) = update { prefs ->
        prefs[Keys.DAILY_RESET_KEY] = todayKey
        when (packIndex) {
            0 -> prefs[Keys.BRONZE_CLAIMED] = true
            1 -> prefs[Keys.SILVER_CLAIMED] = true
            2 -> prefs[Keys.GOLD_CLAIMED] = true
        }
    }

    suspend fun addRedeemedPromo(code: String) = update { prefs ->
        val existing = prefs[Keys.REDEEMED_PROMOS] ?: ""
        val list = existing.split(",").filter { it.isNotBlank() }.toMutableSet()
        list.add(code.lowercase())
        prefs[Keys.REDEEMED_PROMOS] = list.joinToString(",")
    }

    suspend fun setPreferImmediateUpdate(enabled: Boolean) = update {
        it[Keys.PREFER_IMMEDIATE_UPDATE] = enabled
    }

    val localWorkoutsFlow: Flow<List<WorkoutPlanDoc>> = context.gymDataStore.data.map { prefs ->
        parseWorkoutsJson(prefs[Keys.LOCAL_WORKOUTS_JSON].orEmpty())
    }

    val localMealsFlow: Flow<List<MealLogDoc>> = context.gymDataStore.data.map { prefs ->
        parseMealsJson(prefs[Keys.LOCAL_MEALS_JSON].orEmpty())
    }

    val localAttendanceFlow: Flow<List<AttendanceLogDoc>> = context.gymDataStore.data.map { prefs ->
        parseAttendanceJson(prefs[Keys.LOCAL_ATTENDANCE_JSON].orEmpty())
    }

    val localSupplementsFlow: Flow<List<SupplementLogDoc>> = context.gymDataStore.data.map { prefs ->
        parseSupplementsJson(prefs[Keys.LOCAL_SUPPLEMENTS_JSON].orEmpty())
    }

    val scannedProgramMetaFlow: Flow<ScannedProgramMetadata?> = context.gymDataStore.data.map { prefs ->
        parseScannedMetaJson(prefs[Keys.SCANNED_META_JSON].orEmpty())
    }

    val workoutExercisesMapFlow: Flow<Map<String, List<WorkoutExerciseEntry>>> = context.gymDataStore.data.map { prefs ->
        parseWorkoutExercisesMapJson(prefs[Keys.WORKOUT_EXERCISES_MAP_JSON].orEmpty())
    }

    val checkedExerciseIdsFlow: Flow<Set<String>> = context.gymDataStore.data.map { prefs ->
        parseStringSetJson(prefs[Keys.CHECKED_EXERCISE_IDS_JSON].orEmpty())
    }

    val checkedMealIdsFlow: Flow<Set<String>> = context.gymDataStore.data.map { prefs ->
        parseStringSetJson(prefs[Keys.CHECKED_MEAL_IDS_JSON].orEmpty())
    }

    suspend fun saveLocalWorkouts(items: List<WorkoutPlanDoc>) = update { prefs ->
        val arr = JSONArray()
        items.forEach { w ->
            arr.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("title", w.title)
                    put("sourceType", w.sourceType)
                    put("dayLabel", w.dayLabel)
                    put("exercisesSummary", w.exercisesSummary)
                    put("totalSets", w.totalSets)
                    put("estimatedMinutes", w.estimatedMinutes)
                    put("caloriesBurned", w.caloriesBurned)
                    put("completed", w.completed)
                    if (w.completedDateJalali != null) put("completedDateJalali", w.completedDateJalali)
                }
            )
        }
        prefs[Keys.LOCAL_WORKOUTS_JSON] = arr.toString()
    }

    suspend fun saveLocalMeals(items: List<MealLogDoc>) = update { prefs ->
        val arr = JSONArray()
        items.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("title", m.title)
                    put("mealType", m.mealType)
                    put("calories", m.calories)
                    put("proteinGrams", m.proteinGrams)
                    put("carbsGrams", m.carbsGrams)
                    put("fatGrams", m.fatGrams)
                    put("dateKey", m.dateKey)
                    put("timingLabel", m.timingLabel)
                    put("calorieSource", m.calorieSource)
                    put("consumed", m.consumed)
                }
            )
        }
        prefs[Keys.LOCAL_MEALS_JSON] = arr.toString()
    }

    suspend fun saveLocalAttendance(items: List<AttendanceLogDoc>) = update { prefs ->
        val arr = JSONArray()
        items.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("dateKey", a.dateKey)
                    put("jalaliDate", a.jalaliDate)
                    put("durationMinutes", a.durationMinutes)
                    put("caloriesBurned", a.caloriesBurned)
                    put("stepsCount", a.stepsCount)
                    put("syncedSource", a.syncedSource)
                    if (a.notes != null) put("notes", a.notes)
                }
            )
        }
        prefs[Keys.LOCAL_ATTENDANCE_JSON] = arr.toString()
    }

    suspend fun saveLocalSupplements(items: List<SupplementLogDoc>) = update { prefs ->
        val arr = JSONArray()
        items.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("dosage", s.dosage)
                    put("timingFa", s.timingFa)
                    put("timingEn", s.timingEn)
                    put("notes", s.notes)
                    put("takenDateKey", s.takenDateKey)
                    put("category", s.category)
                    put("calories", s.calories)
                }
            )
        }
        prefs[Keys.LOCAL_SUPPLEMENTS_JSON] = arr.toString()
    }

    suspend fun saveScannedProgramMeta(meta: ScannedProgramMetadata) = update { prefs ->
        val obj = JSONObject().apply {
            put("programTitle", meta.programTitle)
            put("programDate", meta.programDate)
            put("athleteName", meta.athleteName)
            meta.age?.let { put("age", it) }
            meta.weightKg?.let { put("weightKg", it.toDouble()) }
            meta.heightCm?.let { put("heightCm", it) }
            put("sourceLabel", meta.sourceLabel)
            put("dietGuidelines", JSONArray(meta.dietGuidelines))
        }
        prefs[Keys.SCANNED_META_JSON] = obj.toString()
    }

    suspend fun saveWorkoutExercisesMap(map: Map<String, List<WorkoutExerciseEntry>>) = update { prefs ->
        val root = JSONObject()
        map.forEach { (workoutKey, list) ->
            val arr = JSONArray()
            list.forEach { ex ->
                arr.put(
                    JSONObject().apply {
                        put("id", ex.id)
                        put("name", ex.name)
                        put("sets", ex.sets)
                        put("repsAndNotes", ex.repsAndNotes)
                        if (ex.matchedCatalogId != null) put("matchedCatalogId", ex.matchedCatalogId)
                        put("estimatedCaloriesBurned", ex.estimatedCaloriesBurned)
                        put("calorieSourceNote", ex.calorieSourceNote)
                        put("completed", ex.completed)
                    }
                )
            }
            root.put(workoutKey, arr)
        }
        prefs[Keys.WORKOUT_EXERCISES_MAP_JSON] = root.toString()
    }

    suspend fun saveCheckedExerciseIds(ids: Set<String>) = update { prefs ->
        prefs[Keys.CHECKED_EXERCISE_IDS_JSON] = JSONArray(ids.toList()).toString()
    }

    suspend fun saveCheckedMealIds(ids: Set<String>) = update { prefs ->
        prefs[Keys.CHECKED_MEAL_IDS_JSON] = JSONArray(ids.toList()).toString()
    }

    suspend fun clearLocalGuestRecords() = update { prefs ->
        prefs.remove(Keys.LOCAL_WORKOUTS_JSON)
        prefs.remove(Keys.LOCAL_MEALS_JSON)
        prefs.remove(Keys.LOCAL_ATTENDANCE_JSON)
    }

    private fun parseWorkoutsJson(raw: String): List<WorkoutPlanDoc> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                WorkoutPlanDoc(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    sourceType = o.optString("sourceType", "CUSTOM"),
                    dayLabel = o.optString("dayLabel"),
                    exercisesSummary = o.optString("exercisesSummary"),
                    totalSets = o.optInt("totalSets", 12),
                    estimatedMinutes = o.optInt("estimatedMinutes", 45),
                    caloriesBurned = o.optInt("caloriesBurned", 320),
                    completed = o.optBoolean("completed", false),
                    completedDateJalali = if (o.has("completedDateJalali")) o.optString("completedDateJalali") else null
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun parseMealsJson(raw: String): List<MealLogDoc> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                MealLogDoc(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    mealType = o.optString("mealType", "LUNCH"),
                    calories = o.optInt("calories", 0),
                    proteinGrams = o.optInt("proteinGrams", 0),
                    carbsGrams = o.optInt("carbsGrams", 0),
                    fatGrams = o.optInt("fatGrams", 0),
                    dateKey = o.optString("dateKey"),
                    timingLabel = o.optString("timingLabel"),
                    calorieSource = o.optString("calorieSource"),
                    consumed = o.optBoolean("consumed", false)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun parseAttendanceJson(raw: String): List<AttendanceLogDoc> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                AttendanceLogDoc(
                    id = o.optString("id"),
                    dateKey = o.optString("dateKey"),
                    jalaliDate = o.optString("jalaliDate"),
                    durationMinutes = o.optInt("durationMinutes", 60),
                    caloriesBurned = o.optInt("caloriesBurned", 400),
                    stepsCount = o.optInt("stepsCount", 0),
                    syncedSource = o.optString("syncedSource", "MANUAL"),
                    notes = if (o.has("notes")) o.optString("notes") else null
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun parseSupplementsJson(raw: String): List<SupplementLogDoc> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                SupplementLogDoc(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    dosage = o.optString("dosage"),
                    timingFa = o.optString("timingFa"),
                    timingEn = o.optString("timingEn"),
                    notes = o.optString("notes"),
                    takenDateKey = o.optString("takenDateKey"),
                    category = o.optString("category", "مکمل ورزشی"),
                    calories = o.optInt("calories", 0)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun parseScannedMetaJson(raw: String): ScannedProgramMetadata? {
        if (raw.isBlank()) return null
        return runCatching {
            val o = JSONObject(raw)
            val guidelinesArr = o.optJSONArray("dietGuidelines") ?: JSONArray()
            val guidelines = (0 until guidelinesArr.length()).mapNotNull { idx ->
                guidelinesArr.optString(idx).takeIf { it.isNotBlank() }
            }
            ScannedProgramMetadata(
                programTitle = o.optString("programTitle"),
                programDate = o.optString("programDate"),
                athleteName = o.optString("athleteName"),
                age = if (o.has("age")) o.optInt("age").takeIf { it in 10..99 } else null,
                weightKg = if (o.has("weightKg")) o.optDouble("weightKg").toFloat().takeIf { it in 30f..250f } else null,
                heightCm = if (o.has("heightCm")) o.optInt("heightCm").takeIf { it in 100..250 } else null,
                dietGuidelines = guidelines,
                sourceLabel = o.optString("sourceLabel")
            )
        }.getOrNull()
    }

    private fun parseWorkoutExercisesMapJson(raw: String): Map<String, List<WorkoutExerciseEntry>> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val map = mutableMapOf<String, List<WorkoutExerciseEntry>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val arr = root.optJSONArray(k) ?: continue
                val list = (0 until arr.length()).map { idx ->
                    val o = arr.getJSONObject(idx)
                    WorkoutExerciseEntry(
                        id = o.optString("id"),
                        name = o.optString("name"),
                        sets = o.optInt("sets", 3),
                        repsAndNotes = o.optString("repsAndNotes", "12"),
                        matchedCatalogId = if (o.has("matchedCatalogId")) o.optString("matchedCatalogId").takeIf { it.isNotBlank() } else null,
                        estimatedCaloriesBurned = o.optInt("estimatedCaloriesBurned", 35),
                        calorieSourceNote = o.optString("calorieSourceNote", "Compendium 3.5 MET"),
                        completed = o.optBoolean("completed", false)
                    )
                }
                map[k] = list
            }
            map
        }.getOrDefault(emptyMap())
    }

    private fun parseStringSetJson(raw: String): Set<String> {
        if (raw.isBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }.toSet()
        }.getOrDefault(emptySet())
    }

    suspend fun resetAll() = update { it.clear() }
}
