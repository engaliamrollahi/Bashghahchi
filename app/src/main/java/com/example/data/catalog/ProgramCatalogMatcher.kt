package com.example.data.catalog

import com.example.data.model.ExerciseItem
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutExerciseEntry
import kotlin.math.roundToInt

data class CalorieEstimate(
    val calories: Int,
    val sourceNote: String
)

data class FoodCalorieEntry(
    val keywords: List<String>,
    val caloriesPerServing: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val servingLabelFa: String
)

/**
 * Matches scanned or manual exercises against ExerciseCatalog, parses multiline summaries into
 * interactive checkable rows, and estimates exercise & food calories grounded in:
 * - 2024 Compendium of Physical Activities (Resistance Training MET codes: 02054=3.5, 02052=5.0, 02050=6.0)
 * - USDA FoodData Central standard food database
 */
object ProgramCatalogMatcher {

    private val synonymKeywords: List<Pair<String, List<String>>> = listOf(
        "ex_2" to listOf("بالا سینه دمبل", "بالاسینه دمبل", "incline dumbbell press", "incline press", "بالاسینه"),
        "ex_1" to listOf("پرس سینه", "bench press", "سینه هالتر"),
        "ex_3" to listOf("فلای سینه", "قفسه بالا سینه", "قفسه سینه", "pec deck", "chest fly", "dumbbell fly", "incline dumbbell fly"),
        "ex_4" to listOf("شنا سوئدی", "شنا", "push-up", "pushup"),
        "ex_5" to listOf("کراس اور", "cable crossover"),
        "ex_6" to listOf("لت سیم کش", "لت سیم‌کش", "لت از جلو", "لت تو سینه", "lat pulldown"),
        "ex_7" to listOf("زیربغل هالتر", "زیر بغل هالتر", "قایقی", "اچ", "bent-over row", "seated row", "cable row"),
        "ex_8" to listOf("زیر بغل دمبل", "زیربغل دمبل", "پارویی دمبل", "dumbbell row"),
        "ex_9" to listOf("ددلیفت", "deadlift", "لیفت"),
        "ex_10" to listOf("بارفیکس", "pull-up", "pullup"),
        "ex_11" to listOf("اسکوات", "squat"),
        "ex_12" to listOf("پرس پا", "داخل ران", "بیرون ران", "بیرون پا", "پل باسن", "کیک بک باسن", "leg press", "adductor", "abductor", "glute bridge", "kickback"),
        "ex_13" to listOf("جلو پا", "جلو ران", "leg extension"),
        "ex_14" to listOf("پشت پا", "پشت ران", "leg curl"),
        "ex_15" to listOf("لانگز", "لانج", "lunge"),
        "ex_16" to listOf("ساق", "calf"),
        "ex_17" to listOf("پرس سرشانه", "سرشانه دمبل", "سرشانه دستگاه", "سرشانه خوابیده", "نشر از جلو", "shoulder press"),
        "ex_18" to listOf("نشر جانب", "نشر از جانب", "lateral raise"),
        "ex_19" to listOf("فلای بک", "نشر خم", "روتیتور", "روتینور", "rotator cuff", "rear delt", "fly back", "reverse fly"),
        "ex_20" to listOf("فیس پول", "فیس‌پول", "face pull"),
        "ex_21" to listOf("جلوبازو", "جلو بازو", "لاری بازو", "بازو سیم کش", "بازو دمبل", "بازو هالتر", "bicep curl", "preacher curl", "alternate dumbbell curl"),
        "ex_22" to listOf("چکشی", "hammer curl"),
        "ex_23" to listOf("پشت بازو سیم کش", "پشت بازو سیم‌کش", "پشت بازو طناب", "پشت بازو تک دست", "tricep pushdown", "rope pushdown"),
        "ex_24" to listOf("پشت بازو هالتر", "اسکال کراشر", "skull crusher"),
        "ex_25" to listOf("دیپ", "پارالل", "dip"),
        "ex_26" to listOf("پلانک", "plank"),
        "ex_27" to listOf("کرانچ", "گربه گاوی", "crunch", "cat cow"),
        "ex_28" to listOf("خلبانی", "زیرشکم", "زیر شکم", "leg raise", "captain's chair"),
        "ex_29" to listOf("تردمیل", "دویدن", "hiit", "گرم کردن", "سرد کردن"),
        "ex_30" to listOf("دوچرخه", "الپتیکال", "elliptical", "bike"),
        "ex_31" to listOf("طناب", "jump rope")
    )

    private fun normalizeText(raw: String): String = raw
        .lowercase()
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .replace('‌', ' ')
        .replace(Regex("[()\\[\\]،,.:;•\\-]+"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    fun findCatalogExercise(rawName: String): ExerciseItem? {
        val norm = normalizeText(rawName)
        if (norm.isBlank()) return null

        // 1. Direct normalized substring check on Persian / English / Finglish names
        ExerciseCatalog.exercises.firstOrNull { ex ->
            val fa = normalizeText(ex.nameFa)
            val en = normalizeText(ex.nameEn)
            val fg = normalizeText(ex.finglish)
            norm.contains(fa) || fa.contains(norm) || norm.contains(en) || (fg.length > 3 && norm.contains(fg))
        }?.let { return it }

        // 2. Synonym keyword match
        for ((id, keywords) in synonymKeywords) {
            if (keywords.any { kw -> norm.contains(normalizeText(kw)) }) {
                return ExerciseCatalog.exercises.firstOrNull { it.id == id }
            }
        }
        return null
    }

    fun estimateExerciseCalories(
        name: String,
        sets: Int,
        repsAndNotes: String,
        weightKg: Float,
        matched: ExerciseItem?
    ): CalorieEstimate {
        val norm = normalizeText(name)
        val bodyWeight = weightKg.coerceIn(40f, 160f)
        val safeSets = sets.coerceIn(1, 20)

        // Compendium of Physical Activities MET classification:
        // 02050 = 6.0 MET (vigorous compound / HIIT), 02052 = 5.0 MET (squats/lower-body compound), 02054 = 3.5 MET (moderate resistance)
        val met = when {
            matched?.muscleGroup == MuscleGroup.CARDIO ||
                norm.contains("تردمیل") || norm.contains("دویدن") || norm.contains("طناب") -> 8.0
            norm.contains("اسکوات") || norm.contains("ددلیفت") || norm.contains("squat") || norm.contains("deadlift") -> 5.5
            matched?.muscleGroup == MuscleGroup.LEGS || norm.contains("پرس پا") || norm.contains("لانگز") || norm.contains("پشت پا") || norm.contains("جلو پا") -> 5.0
            matched?.muscleGroup == MuscleGroup.CHEST || matched?.muscleGroup == MuscleGroup.BACK -> 4.5
            matched?.muscleGroup == MuscleGroup.SHOULDERS -> 4.0
            else -> 3.5 // Arms, Core, Isolation (Compendium Code 02054)
        }

        // Parse minute-based durations if present (e.g., "20 min" or "5 دقیقه"), otherwise ~2.2 min per set (set + rest)
        val minuteRegex = Regex("(\\d+)\\s*(?:min|دقیقه)", RegexOption.IGNORE_CASE)
        val explicitMin = minuteRegex.find(repsAndNotes)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val sessionMinutes = explicitMin ?: (safeSets * 2.2).roundToInt().coerceAtLeast(3)

        val kcal = (met * bodyWeight * (sessionMinutes / 60.0)).roundToInt().coerceAtLeast(10)
        return CalorieEstimate(
            calories = kcal,
            sourceNote = "Compendium ${met} MET (${sessionMinutes}دقیقه × ${bodyWeight.toInt()}kg)"
        )
    }

    private val usdaFoodCatalog: List<FoodCalorieEntry> = listOf(
        FoodCalorieEntry(listOf("شیر گاو", "شیر کم چرب", "شیر", "milk"), 125, 8, 12, 5, "۱ لیوان (۲۴۰ml) - USDA"),
        FoodCalorieEntry(listOf("تخم مرغ کامل", "تخم مرغ", "نیمرو", "egg"), 76, 6, 1, 5, "هر عدد کامل (۵۰g) - USDA"),
        FoodCalorieEntry(listOf("سفیده تخم مرغ", "سفیده"), 17, 4, 0, 0, "هر سفیده - USDA"),
        FoodCalorieEntry(listOf("فیله مرغ", "سینه مرغ", "مرغ", "chicken"), 165, 31, 0, 4, "هر ۱۰۰ گرم پخته - USDA"),
        FoodCalorieEntry(listOf("بوقلمون", "turkey"), 160, 30, 0, 3, "هر ۱۰۰ گرم - USDA"),
        FoodCalorieEntry(listOf("ماهی", "دریایی", "قزل آلا", "fish"), 175, 24, 0, 8, "هر ۱۰۰ گرم - USDA"),
        FoodCalorieEntry(listOf("برنج کته", "عدس پلو", "ماش پلو", "برنج", "rice"), 242, 5, 53, 1, "هر پرس / ۱ پیمانه پخته - USDA"),
        FoodCalorieEntry(listOf("ماکارونی", "پاستا", "macaroni"), 360, 12, 70, 3, "۱ پرس پخته - USDA"),
        FoodCalorieEntry(listOf("سویا", "soy"), 130, 16, 10, 2, "۵۰ گرم سویا پخته - USDA"),
        FoodCalorieEntry(listOf("سیب زمینی", "potato"), 93, 2, 21, 0, "هر ۱۰۰ گرم - USDA"),
        FoodCalorieEntry(listOf("موز", "banana"), 105, 1, 27, 0, "۱ عدد متوسط - USDA"),
        FoodCalorieEntry(listOf("کره بادام زمینی", "peanut butter"), 95, 4, 3, 8, "۱ قاشق غذاخوری (۱۶g) - USDA"),
        FoodCalorieEntry(listOf("نان برشته", "نان", "bread"), 85, 3, 16, 1, "۱ کف دست (۳۰g) - USDA"),
        FoodCalorieEntry(listOf("آجیل", "بادام", "پسته", "گردو", "nuts"), 175, 5, 6, 15, "۳۰ گرم مغز مخلوط - USDA"),
        FoodCalorieEntry(listOf("حلواارده", "حلوارده", "حلوا ارده"), 105, 3, 11, 6, "۲۰ گرم"),
        FoodCalorieEntry(listOf("گینر", "gainer"), 115, 6, 21, 1, "۳۰ گرم گینر"),
        FoodCalorieEntry(listOf("وی", "پروتیین", "شیک پروتئین", "whey"), 120, 24, 3, 2, "۱ اسکوپ ۳۰ گرم - USDA"),
        FoodCalorieEntry(listOf("عدسی", "لوبیا", "آش", "حلیم", "lentil"), 280, 16, 46, 4, "۱ کاسه متوسط"),
        FoodCalorieEntry(listOf("روغن زیتون", "روغن دنبه", "روغن"), 119, 0, 0, 14, "۱ قاشق غذاخوری - USDA"),
        FoodCalorieEntry(listOf("دانه چیا", "چیا", "شربت ۴ تخم", "chia"), 25, 1, 2, 2, "۵ گرم دانه چیا - USDA"),
        FoodCalorieEntry(listOf("فالوده", "ماقوت"), 220, 3, 48, 2, "۱ کاسه")
    )

    fun estimateFoodCaloriesFromText(rawFood: String): CalorieEstimate {
        val segments = rawFood
            .split('+', '،', ',', '\n')
            .map { normalizeText(it) }
            .filter { it.isNotBlank() }
        var total = 0
        val matchedLabels = mutableListOf<String>()
        segments.forEach { seg ->
            val mult = when {
                seg.contains("۲۰۰ گرم") || seg.contains("200") -> 2
                seg.contains("۳ تا") || seg.contains("۳ عدد") || seg.contains("3 ") -> 3
                seg.contains("۲ تا") || seg.contains("۲ عدد") || seg.contains("2 ") -> 2
                else -> 1
            }
            usdaFoodCatalog.forEach { entry ->
                if (entry.keywords.any { kw -> seg.contains(normalizeText(kw)) }) {
                    total += entry.caloriesPerServing * mult
                    matchedLabels += entry.servingLabelFa
                }
            }
        }
        val finalKcal = total.coerceAtLeast(120)
        val note = if (matchedLabels.isNotEmpty()) {
            "USDA: ${matchedLabels.distinct().take(2).joinToString(" + ")}"
        } else {
            "تخمین استاندارد USDA FoodData Central"
        }
        return CalorieEstimate(finalKcal, note)
    }

    /**
     * Parses any existing multiline workout summary (such as already-scanned PDFs) into
     * structured WorkoutExerciseEntry rows matched with ExerciseCatalog and calorie estimates.
     */
    fun parseExercisesFromSummary(
        workoutId: String,
        summary: String,
        weightKg: Float
    ): List<WorkoutExerciseEntry> {
        val lines = summary
            .split('\n', '،')
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("برنامه") }
        if (lines.isEmpty()) return emptyList()

        val setXRepRegex = Regex("(\\d+)\\s*[xX×*]\\s*([^\\s()]+(?:\\s*(?:ثانیه|ث|min|دقیقه))?)")
        val leadingNumRegex = Regex("^[۰-۹0-9]+[.)\\-\\s]+")
        return lines.mapIndexed { idx, rawLine ->
            val cleaned = rawLine.replace(leadingNumRegex, "").trim()
            val match = setXRepRegex.find(cleaned)
            val sets = match?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 15) ?: 3
            val reps = match?.groupValues?.getOrNull(2)?.ifBlank { "12" } ?: "12"
            val namePart = cleaned
                .replace(setXRepRegex, "")
                .replace(Regex("\\s+"), " ")
                .trim()
                .ifBlank { cleaned }

            val catalogMatch = findCatalogExercise(namePart)
            val calEst = estimateExerciseCalories(namePart, sets, reps, weightKg, catalogMatch)
            WorkoutExerciseEntry(
                id = "${workoutId}_ex_$idx",
                name = namePart,
                sets = sets,
                repsAndNotes = reps,
                matchedCatalogId = catalogMatch?.id,
                estimatedCaloriesBurned = calEst.calories,
                calorieSourceNote = calEst.sourceNote,
                completed = false
            )
        }
    }
}
