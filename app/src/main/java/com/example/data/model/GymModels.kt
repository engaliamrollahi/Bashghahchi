package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val labelFa: String, val labelEn: String, val isRtl: Boolean) {
    FA_FORMAL("فارسی رسمی", "Persian (Formal)", true),
    FA_CASUAL("فارسی خودمونی", "Persian (Casual)", true),
    EN("English", "English", false)
}

enum class AppDestination(val titleFa: String, val titleCasual: String, val titleEn: String) {
    HOME("باشگاه چی", "باشگاه‌مون", "BashgahChi"),
    WORKOUT("برنامه ورزشی", "تمرین‌ها", "Workout Plan"),
    NUTRITION("برنامه غذایی", "رژیم و کالری", "Diet Plan"),
    SUPPLEMENTS("مکمل و دارو", "مکمل‌ها", "Supplements"),
    CALENDAR_HEALTH("تقویم و ساعت", "حضور و گام", "Calendar & Health"),
    DATABASE("بانک حرکات", "آموزش و فیلم", "Exercise Bank"),
    PROFILE("پروفایل من", "حساب و آمار", "Profile"),
    GUIDE("راهنما و ابزارها", "چطوری کار کنه؟", "Guide & Tools"),
    SETTINGS("تنظیمات", "دم‌دستی‌ها", "Settings"),
    ABOUT("درباره و آپدیت", "درباره ما", "About & Updates")
}

enum class SettingsCategory(val titleFa: String, val subtitleFa: String, val titleEn: String, val subtitleEn: String) {
    AI_TTS("هوش مصنوعی و گوینده", "انتخاب مدل جمینای/چت‌جی‌پی‌تی، لحن، عمق تفکر و صدای گوینده", "AI Studio & Voice Coach", "Model selection, tone, depth and TTS voice"),
    APPEARANCE("ظاهر، تم و فونت", "۱۱ پالت رنگی، کادر سه‌بعدی، آب‌وهوای زنده و فونت دلخواه", "Appearance, Weather & Fonts", "11 palettes, 3D frames, weather and custom fonts"),
    AUDIO("موسیقی، افکت و لرزش", "۲۱ موزیک باشگاه، ۸ پک افکت صوتی و اسلایدرهای ولوم زنده", "Music, SFX & Haptics", "21 tracks, 8 SFX packs and live volume sliders"),
    SPEED_BATTERY("سرعت، گرافیک و باتری", "سرعت انیمیشن‌ها، حالت سه‌بعدی و ذخیره هوشمند باتری", "Speed, 3D Depth & Battery", "Animation speed, 3D depth and battery saver"),
    LANGUAGE_ALERTS("زبان و یادآورها", "زبان سه‌حالته، ساعت یادآور تمرین و ناتیفیکشن تغذیه", "Language & Notifications", "3-mode language and daily gym/meal alerts"),
    BACKUP_UPDATES("آپدیت تفاضلی و پشتیبان", "پچ کم‌حجم گوگل‌پلی، ارسال APK، پشتیبان و بازنشانی", "Delta Updates & Backup", "Play delta patch, APK share, backup and reset")
}

enum class CardStyle(val labelFa: String, val labelEn: String) {
    QUIZ_BLUE("آبی کوییز درخشان", "Quiz-Blue 3D"),
    SKY_BLUE("آبی آسمانی", "Sky Blue"),
    NAVY_GOLD("سرمه‌ای طلایی", "Navy Gold"),
    LIGHT_GLASS("شیشه‌ای روشن", "Light Glass"),
    THEME_MATCHED("هماهنگ با تم", "Theme Matched")
}

enum class WeatherTheme(val labelFa: String, val labelEn: String) {
    LEAVES("ریزش برگ (سبز)", "Falling Leaves"),
    SUNSHINE("درخشش آفتاب", "Sunshine Rays"),
    RAIN("باران و ابر", "Rainy Clouds"),
    SNOW("برف زمستانی", "Winter Snow"),
    MOONLIGHT("نور ماه در شب", "Night Moonlight"),
    OFF("خاموش", "Off")
}

enum class ThemeModeOption(val labelFa: String, val labelEn: String) {
    DARK("تیره", "Dark"),
    LIGHT("روشن", "Light"),
    SYSTEM("سیستم", "System")
}

enum class AppSpeedLevel(val labelFa: String, val labelEn: String, val multiplier: Float) {
    NORMAL("عادی", "Normal", 1.0f),
    FAST("سریع", "Fast", 0.65f),
    TURBO("توربو", "Turbo", 0.35f)
}

enum class AnimationLevel(val labelFa: String, val labelEn: String) {
    FULL("کامل", "Full"),
    BALANCED("متعادل", "Balanced"),
    OFF("خاموش", "Off")
}

enum class AiProvider(val labelFa: String, val labelEn: String) {
    GEMINI("گوگل جمینای (Firebase AI)", "Google Gemini (Firebase AI)"),
    OPENAI("ChatGPT (OpenAI)", "OpenAI ChatGPT")
}

enum class AiTone(val labelFa: String, val labelEn: String) {
    FORMAL("رسمی و علمی", "Formal & Scientific"),
    CREATIVE("خلاقانه و انگیزشی", "Creative & Motivational"),
    EDUCATIONAL("آموزنده دقیق", "Educational"),
    FUNNY("خنده‌دار و پرانرژی", "Funny & Energetic"),
    LITTLE_GIRL("دختر کوچولو ناز", "Playful Cute"),
    LATI("لاتی و باحالی", "Street / Tough"),
    EIGHTIES("دهه هشتادی باحال", "Gen-Z Trendy")
}

enum class ThinkingDepth(val labelFa: String, val labelEn: String) {
    FAST("سریع", "Fast"),
    BALANCED("متعادل", "Balanced"),
    DEEP("تحلیلی عمیق", "Deep")
}

enum class TtsAccent(val labelFa: String, val labelEn: String, val localeTag: String) {
    PERSIAN("فارسی", "Persian", "fa-IR"),
    EN_US("انگلیسی آمریکایی", "American English", "en-US"),
    EN_GB("انگلیسی بریتانیایی", "British English", "en-GB"),
    EN_IN("انگلیسی هندی", "Indian English", "en-IN")
}

enum class SfxPack(val labelFa: String, val labelEn: String, val baseHz: Int) {
    ARCADE("آرکید ورزشی", "Arcade Gym", 520),
    CRYSTAL("کریستال شفاف", "Crystal", 740),
    IRON("آهن و هالتر", "Iron Plate", 260),
    CYBER("سایبرپانک", "Cyber Neon", 620),
    NATURE("طبیعت زنده", "Nature Chime", 440),
    RETRO("رترو ۸بیتی", "8-Bit Retro", 480),
    MINIMAL("مینیمال نرم", "Soft Minimal", 380),
    PRO("حرفه‌ای استادیوم", "Stadium Pro", 580)
}

enum class MusicGenre(val labelFa: String, val labelEn: String) {
    PHONK_GYM("پامپ و باشگاه", "Gym Pump"),
    AMBIENT("آرامش و ریکاوری", "Recovery Ambient"),
    SYNTHWAVE("سینث‌ویو", "Synthwave"),
    LOFI("لوفای تمرکز", "Lo-Fi Focus"),
    EPIC("حماسی رکورد", "Epic PR")
}

enum class AthleteGender(val labelFa: String, val labelEn: String) {
    MALE("آقا", "Male"),
    FEMALE("خانم", "Female"),
    OTHER("ترجیح می‌دهم نگویم", "Prefer not to say")
}

enum class FitnessGoal(val labelFa: String, val labelEn: String, val calorieDelta: Int) {
    BULK("حجم و عضله‌سازی", "Muscle Bulk", 350),
    CUT("چربی‌سوزی و کات", "Fat Cut", -400),
    STRENGTH("قدرت و رکوردگیری", "Pure Strength", 150),
    FITNESS("تناسب اندام و سلامت", "General Fitness", 0)
}

enum class MuscleGroup(val labelFa: String, val labelEn: String) {
    CHEST("سینه", "Chest"),
    BACK("زیربغل و پشت", "Back"),
    LEGS("پا و باسن", "Legs"),
    SHOULDERS("سرشانه", "Shoulders"),
    ARMS("جلو بازو و پشت بازو", "Arms"),
    CORE("شکم و فیله", "Core"),
    CARDIO("هوازی و استقامت", "Cardio")
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "ورزشکار قهرمان",
    val avatarId: String = "hero_1",
    val gender: String = AthleteGender.MALE.name,
    val birthYear: Int = 1378,
    val birthMonth: Int = 1,
    val birthDay: Int = 1,
    val heightCm: Int = 178,
    val weightKg: Double = 75.0,
    val goal: String = FitnessGoal.FITNESS.name,
    val coins: Int = 120,
    val hearts: Int = 5,
    val coffeeEnergy: Int = 10,
    val xp: Int = 350,
    val level: Int = 1,
    val streakDays: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "displayName" to displayName.take(50).ifBlank { "Athlete" },
        "avatarId" to avatarId.take(40).ifBlank { "hero_1" },
        "gender" to gender,
        "birthYear" to birthYear.coerceIn(1300, 1410),
        "birthMonth" to birthMonth.coerceIn(1, 12),
        "birthDay" to birthDay.coerceIn(1, 31),
        "heightCm" to heightCm.coerceIn(100, 250),
        "weightKg" to weightKg.coerceIn(30.0, 250.0),
        "goal" to goal,
        "coins" to coins.coerceAtLeast(0),
        "hearts" to hearts.coerceAtLeast(0),
        "coffeeEnergy" to coffeeEnergy.coerceIn(0, 25),
        "xp" to xp.coerceAtLeast(0),
        "level" to level.coerceAtLeast(1),
        "streakDays" to streakDays.coerceAtLeast(0),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "displayName" to displayName.take(50).ifBlank { "Athlete" },
        "avatarId" to avatarId.take(40).ifBlank { "hero_1" },
        "gender" to gender,
        "birthYear" to birthYear.coerceIn(1300, 1410),
        "birthMonth" to birthMonth.coerceIn(1, 12),
        "birthDay" to birthDay.coerceIn(1, 31),
        "heightCm" to heightCm.coerceIn(100, 250),
        "weightKg" to weightKg.coerceIn(30.0, 250.0),
        "goal" to goal,
        "coins" to coins.coerceAtLeast(0),
        "hearts" to hearts.coerceAtLeast(0),
        "coffeeEnergy" to coffeeEnergy.coerceIn(0, 25),
        "xp" to xp.coerceAtLeast(0),
        "level" to level.coerceAtLeast(1),
        "streakDays" to streakDays.coerceAtLeast(0),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class WorkoutPlanDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val sourceType: String = "CUSTOM",
    val dayLabel: String = "",
    val exercisesSummary: String = "",
    val totalSets: Int = 12,
    val estimatedMinutes: Int = 45,
    val caloriesBurned: Int = 320,
    val completed: Boolean = false,
    val completedDateJalali: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val base = mutableMapOf<String, Any?>(
            "userId" to uid,
            "title" to title.take(120).ifBlank { "برنامه تمرین" },
            "sourceType" to sourceType.takeIf { it in listOf("PDF", "AI", "CUSTOM", "PRESET") }.orEmpty().ifBlank { "CUSTOM" },
            "dayLabel" to dayLabel.take(60).ifBlank { "روز اول" },
            "exercisesSummary" to exercisesSummary.take(2000).ifBlank { "اسکوات، پرس سینه، زیربغل" },
            "totalSets" to totalSets.coerceIn(1, 200),
            "estimatedMinutes" to estimatedMinutes.coerceIn(5, 300),
            "caloriesBurned" to caloriesBurned.coerceIn(0, 3000),
            "completed" to completed,
            "completedDateJalali" to completedDateJalali?.take(30),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return base.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class MealLogDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val mealType: String = "LUNCH",
    val calories: Int = 0,
    val proteinGrams: Int = 0,
    val carbsGrams: Int = 0,
    val fatGrams: Int = 0,
    val dateKey: String = "",
    @get:Exclude val timingLabel: String = "",
    @get:Exclude val calorieSource: String = "",
    @get:Exclude val consumed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "title" to title.take(100).ifBlank { "وعده غذایی" },
        "mealType" to mealType.takeIf { it in listOf("BREAKFAST", "LUNCH", "DINNER", "SNACK") }.orEmpty().ifBlank { "LUNCH" },
        "calories" to calories.coerceIn(0, 5000),
        "proteinGrams" to proteinGrams.coerceIn(0, 400),
        "carbsGrams" to carbsGrams.coerceIn(0, 600),
        "fatGrams" to fatGrams.coerceIn(0, 300),
        "dateKey" to dateKey.take(20).ifBlank { "1405-09-20" },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class AttendanceLogDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val jalaliDate: String = "",
    val durationMinutes: Int = 60,
    val caloriesBurned: Int = 400,
    val stepsCount: Int = 6000,
    val syncedSource: String = "MANUAL",
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val base = mutableMapOf<String, Any?>(
            "userId" to uid,
            "dateKey" to dateKey.take(20).ifBlank { "1405-09-20" },
            "jalaliDate" to jalaliDate.take(20).ifBlank { "1405/09/20" },
            "durationMinutes" to durationMinutes.coerceIn(1, 360),
            "caloriesBurned" to caloriesBurned.coerceIn(0, 3000),
            "stepsCount" to stepsCount.coerceIn(0, 100000),
            "syncedSource" to syncedSource.takeIf { it in listOf("SENSOR", "GOOGLE_FIT", "MANUAL") }.orEmpty().ifBlank { "MANUAL" },
            "notes" to notes?.take(300),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return base.filterValues { it != null } as Map<String, Any>
    }
}

data class ExerciseItem(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val finglish: String,
    val muscleGroup: MuscleGroup,
    val difficultyFa: String,
    val difficultyEn: String,
    val setsReps: String,
    val caloriesPer10Min: Int,
    val formTipFa: String,
    val formTipEn: String
)

data class FoodPreset(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val mealType: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

data class HeroAvatar(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val genre: String,
    val colorHex: Long
)

data class AchievementItem(
    val id: Int,
    val titleFa: String,
    val titleEn: String,
    val targetCount: Int,
    val category: String
)

data class MusicTrackItem(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val genre: MusicGenre,
    val bpm: Int
)

enum class ExerciseMotionType {
    BENCH_PRESS,
    INCLINE_PRESS,
    FLY,
    PUSH_UP,
    PULL_DOWN,
    ROW,
    DEADLIFT,
    SQUAT,
    LEG_PRESS,
    LUNGE,
    SHOULDER_PRESS,
    LATERAL_RAISE,
    CURL,
    TRICEP_PUSHDOWN,
    PLANK,
    CRUNCH,
    CARDIO
}

data class SupplementLogDoc(
    val id: String = "",
    val name: String = "",
    val dosage: String = "",
    val timingFa: String = "",
    val timingEn: String = "",
    val notes: String = "",
    val takenDateKey: String = "",
    val category: String = "مکمل ورزشی",
    val calories: Int = 0
)

data class SupplementPreset(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val dosage: String,
    val timingFa: String,
    val timingEn: String,
    val benefitFa: String,
    val benefitEn: String
)

data class ManualExerciseDraft(
    val id: Long,
    val name: String = "",
    val sets: Int = 4,
    val reps: String = "10",
    val weightKg: String = "",
    val restSec: Int = 90
)

data class WorkoutExerciseEntry(
    val id: String,
    val name: String,
    val sets: Int = 3,
    val repsAndNotes: String = "12",
    val matchedCatalogId: String? = null,
    val estimatedCaloriesBurned: Int = 35,
    val calorieSourceNote: String = "Compendium 3.5 MET",
    val completed: Boolean = false
)

data class ScannedProgramMetadata(
    val programTitle: String = "",
    val programDate: String = "",
    val athleteName: String = "",
    val age: Int? = null,
    val weightKg: Float? = null,
    val heightCm: Int? = null,
    val dietGuidelines: List<String> = emptyList(),
    val sourceLabel: String = ""
)

data class ScannedProgramBundle(
    val metadata: ScannedProgramMetadata,
    val workouts: List<WorkoutPlanDoc>,
    val workoutItemsByTempTitle: Map<String, List<WorkoutExerciseEntry>>,
    val meals: List<MealLogDoc>,
    val supplements: List<SupplementLogDoc>
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
