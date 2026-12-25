package com.example.data.catalog

import com.example.data.model.AchievementItem
import com.example.data.model.ExerciseItem
import com.example.data.model.ExerciseMotionType
import com.example.data.model.FoodPreset
import com.example.data.model.HeroAvatar
import com.example.data.model.MuscleGroup
import com.example.data.model.MusicGenre
import com.example.data.model.MusicTrackItem
import com.example.data.model.SupplementPreset
import com.example.data.model.WorkoutPlanDoc
import java.net.URLEncoder

object ExerciseCatalog {

    val exercises: List<ExerciseItem> = listOf(
        ExerciseItem("ex_1", "پرس سینه هالتر", "Barbell Bench Press", "pors sine halter", MuscleGroup.CHEST, "متوسط", "Intermediate", "4×10", 85, "آرنج‌ها زاویه ۴۵ درجه، کتف‌ها قفل روی نیمکت", "Keep shoulder blades retracted, 45-deg elbows"),
        ExerciseItem("ex_2", "پرس بالاسینه دمبل", "Incline Dumbbell Press", "pors balasine dambel", MuscleGroup.CHEST, "متوسط", "Intermediate", "4×12", 80, "زاویه نیمکت ۳۰ درجه، کنترل در بخش منفی حرکت", "30-degree bench incline, slow eccentric"),
        ExerciseItem("ex_3", "قفسه سینه دستگاه پک‌دک", "Pec Deck Fly", "ghafase sine", MuscleGroup.CHEST, "مبتدی", "Beginner", "3×15", 65, "مکث ۱ ثانیه‌ای در اوج انقباض", "Pause 1s at peak contraction"),
        ExerciseItem("ex_4", "شنا سوئدی", "Push-Ups", "shena soedi", MuscleGroup.CHEST, "مبتدی", "Beginner", "4×15", 75, "بدن کاملاً صاف، شکم منقبض", "Straight plank line, brace core"),
        ExerciseItem("ex_5", "کراس اور سیم‌کش", "Cable Crossover", "cross over", MuscleGroup.CHEST, "پیشرفته", "Advanced", "3×12", 70, "کمی خم به جلو، تمرکز روی خط میانی سینه", "Slight forward lean, squeeze lower chest"),

        ExerciseItem("ex_6", "لت سیم‌کش دست باز", "Wide-Grip Lat Pulldown", "lat simkesh", MuscleGroup.BACK, "مبتدی", "Beginner", "4×12", 75, "میله را تا بالای سینه بکشید، از کمر قوس نگیرید", "Pull bar to upper chest, avoid swinging"),
        ExerciseItem("ex_7", "زیربغل هالتر خم", "Barbell Bent-Over Row", "zirbaghal halter kham", MuscleGroup.BACK, "پیشرفته", "Advanced", "4×10", 95, "پشت صاف، هالتر را به سمت ناف بکشید", "Flat back, pull barbell toward navel"),
        ExerciseItem("ex_8", "پارویی دمبل تک دست", "Single-Arm Dumbbell Row", "paroee dambel", MuscleGroup.BACK, "متوسط", "Intermediate", "3×12", 80, "کشش کامل زیربغل در پایین حرکت", "Full stretch at bottom, drive elbow back"),
        ExerciseItem("ex_9", "ددلیفت کلاسیک", "Conventional Deadlift", "deadlift", MuscleGroup.BACK, "پیشرفته", "Advanced", "4×6", 120, "ستون فقرات خنثی، میله چسبیده به ساق پا", "Neutral spine, bar close to shins"),
        ExerciseItem("ex_10", "بارفیکس", "Pull-Ups", "barfix", MuscleGroup.BACK, "پیشرفته", "Advanced", "4×8", 90, "بالا رفتن با قدرت کتف نه تاب دادن پا", "Initiate with scapular depression"),

        ExerciseItem("ex_11", "اسکوات هالتر", "Barbell Back Squat", "squat halter", MuscleGroup.LEGS, "پیشرفته", "Advanced", "4×8", 115, "زانوها هم‌راستای پنجه، عمق تا موازی زمین", "Knees track toes, hit parallel depth"),
        ExerciseItem("ex_12", "پرس پا دستگاه", "Leg Press", "pors pa", MuscleGroup.LEGS, "مبتدی", "Beginner", "4×12", 95, "زانو را در بالا قفل نکنید", "Do not lock knees at top"),
        ExerciseItem("ex_13", "جلو ران دستگاه", "Leg Extension", "jelo ran", MuscleGroup.LEGS, "مبتدی", "Beginner", "3×15", 65, "کنترل کامل هنگام پایین آمدن وزنه", "Controlled eccentric lowering"),
        ExerciseItem("ex_14", "پشت ران خوابیده", "Lying Leg Curl", "posht ran", MuscleGroup.LEGS, "مبتدی", "Beginner", "3×12", 65, "باسن را از روی تشک بلند نکنید", "Keep hips pressed onto pad"),
        ExerciseItem("ex_15", "لانگز دمبل راه رفتنی", "Walking Dumbbell Lunges", "langes", MuscleGroup.LEGS, "متوسط", "Intermediate", "3×20", 100, "گام بلند و تنه عمود بر زمین", "Long stride, torso upright"),
        ExerciseItem("ex_16", "ساق پا ایستاده", "Standing Calf Raise", "sagh pa", MuscleGroup.LEGS, "مبتدی", "Beginner", "4×20", 55, "مکث در پایین و اوج انقباض", "Full stretch and peak pause"),

        ExerciseItem("ex_17", "سرشانه دمبل نشسته", "Seated Dumbbell Shoulder Press", "sarshane dambel", MuscleGroup.SHOULDERS, "متوسط", "Intermediate", "4×10", 80, "کمر چسبیده به پشتی، کنترل کامل", "Keep back supported, smooth press"),
        ExerciseItem("ex_18", "نشر از جانب دمبل", "Dumbbell Lateral Raise", "nashr janeb", MuscleGroup.SHOULDERS, "مبتدی", "Beginner", "4×15", 60, "آرنج‌ها کمی خم، تا سطح شانه بالا ببرید", "Soft elbows, raise to shoulder height"),
        ExerciseItem("ex_19", "نشر خم دمبل", "Rear Delt Fly", "nashr kham", MuscleGroup.SHOULDERS, "متوسط", "Intermediate", "3×15", 60, "تمرکز روی دلتوئید خلفی", "Focus on rear delts, avoid momentum"),
        ExerciseItem("ex_20", "فیس‌پول سیم‌کش", "Cable Face Pull", "face pull", MuscleGroup.SHOULDERS, "مبتدی", "Beginner", "3×15", 55, "کشش طناب به سمت پیشانی با چرخش خارجی", "Pull rope to forehead with external rotation"),

        ExerciseItem("ex_21", "جلوبازو هالتر ایستاده", "Barbell Bicep Curl", "jelobazo halter", MuscleGroup.ARMS, "مبتدی", "Beginner", "4×10", 60, "آرنج‌ها ثابت کنار بدن", "Lock elbows at sides"),
        ExerciseItem("ex_22", "جلوبازو دمبل چکشی", "Hammer Curl", "jelobazo chakoshy", MuscleGroup.ARMS, "مبتدی", "Beginner", "3×12", 58, "گرفتن دمبل به صورت خنثی برای ضخامت بازو", "Neutral grip for brachialis thickness"),
        ExerciseItem("ex_23", "پشت بازو سیم‌کش طناب", "Tricep Rope Pushdown", "posht bazo tanab", MuscleGroup.ARMS, "مبتدی", "Beginner", "4×12", 60, "در پایین طناب را به دو طرف باز کنید", "Split rope at the bottom"),
        ExerciseItem("ex_24", "پشت بازو هالتر خوابیده (اسکال کراشر)", "Skull Crushers", "posht bazo halter", MuscleGroup.ARMS, "متوسط", "Intermediate", "3×10", 65, "آرنج‌ها رو به سقف ثابت بمانند", "Keep upper arms stationary"),
        ExerciseItem("ex_25", "دیپ پارالل", "Parallel Bar Dips", "dip", MuscleGroup.ARMS, "متوسط", "Intermediate", "3×12", 85, "بدن عمود برای تمرکز بر پشت بازو", "Upright torso targets triceps"),

        ExerciseItem("ex_26", "پلانک استاندارد", "Forearm Plank", "plank", MuscleGroup.CORE, "مبتدی", "Beginner", "3×60s", 50, "خط صاف از سر تا پاشنه، باسن بالا نرود", "Straight line head to heels"),
        ExerciseItem("ex_27", "کرانچ سیم‌کش", "Cable Crunch", "crunch", MuscleGroup.CORE, "متوسط", "Intermediate", "4×15", 65, "خم کردن ستون فقرات با انقباض شکم", "Flex spine using abs, not hips"),
        ExerciseItem("ex_28", "زیرشکم آویزان", "Hanging Leg Raise", "zir shekam", MuscleGroup.CORE, "پیشرفته", "Advanced", "3×12", 75, "بدون تاب دادن بدن، زانوها یا پاها را بالا ببرید", "No swing, curl pelvis up"),

        ExerciseItem("ex_29", "دویدن اینتروال روی تردمیل (HIIT)", "Treadmill HIIT Sprint", "treadmill hiit", MuscleGroup.CARDIO, "متوسط", "Intermediate", "20 min", 145, "۳۰ ثانیه سرعت بالا + ۶۰ ثانیه پیاده‌روی", "30s sprint / 60s brisk walk"),
        ExerciseItem("ex_30", "الپتیکال یا دوچرخه ثابت", "Stationary Bike / Elliptical", "docharkhe", MuscleGroup.CARDIO, "مبتدی", "Beginner", "30 min", 110, "ضربان قلب در ناحیه چربی‌سوزی ۶۵-۷۵٪", "Keep HR in 65-75% aerobic zone"),
        ExerciseItem("ex_31", "طناب‌زنی ریتمیک", "Jump Rope Cardio", "tanab", MuscleGroup.CARDIO, "متوسط", "Intermediate", "15 min", 130, "فرود نرم روی پنجه پا", "Light bounce on balls of feet")
    )

    val foodPresets: List<FoodPreset> = listOf(
        FoodPreset("f_1", "جو دوسر + شیر + موز + عسل", "Oatmeal, Milk & Banana", "BREAKFAST", 420, 18, 68, 8),
        FoodPreset("f_2", "۴ سفیده تخم‌مرغ + ۲ کامل + نان سنگک", "Eggs & Whole Wheat Bread", "BREAKFAST", 360, 28, 32, 12),
        FoodPreset("f_3", "سینه مرغ گریل (۲۰۰ گرم) + برنج کته (۱۵۰ گرم)", "Grilled Chicken & Rice", "LUNCH", 520, 48, 56, 9),
        FoodPreset("f_4", "جوجه کباب رژیمی + سالاد فصل", "Diet Joojeh Kabab & Salad", "LUNCH", 490, 44, 24, 16),
        FoodPreset("f_5", "ماهی قزل‌آلا گریل + سیب‌زمینی تنوری", "Grilled Trout & Baked Potato", "DINNER", 480, 42, 38, 15),
        FoodPreset("f_6", "عدسی پروتئینی با لیمو ترش", "High-Protein Lentil Bowl", "DINNER", 340, 22, 52, 4),
        FoodPreset("f_7", "شیک وی پروتئین + کره بادام‌زمینی", "Whey Shake & Peanut Butter", "SNACK", 290, 30, 12, 12),
        FoodPreset("f_8", "ماست یونانی + مغز بادام و گردو", "Greek Yogurt & Nuts", "SNACK", 260, 18, 12, 16),
        FoodPreset("f_9", "خوراک لوبیا چیتی + تخم‌مرغ", "Pinto Beans & Boiled Egg", "LUNCH", 390, 24, 50, 9),
        FoodPreset("f_10", "سیب + ۲۰ گرم بادام خام", "Apple & Raw Almonds", "SNACK", 190, 5, 22, 10)
    )

    val starterWorkouts: List<WorkoutPlanDoc> = listOf(
        WorkoutPlanDoc(
            id = "preset_push",
            title = "برنامه قدرتی روز اول: سینه، سرشانه و پشت بازو (Push)",
            sourceType = "PRESET",
            dayLabel = "شنبه و سه‌شنبه",
            exercisesSummary = "۱. پرس سینه هالتر ۴×۱۰\n۲. پرس بالاسینه دمبل ۴×۱۲\n۳. سرشانه دمبل نشسته ۴×۱۰\n۴. نشر از جانب دمبل ۴×۱۵\n۵. پشت بازو سیم‌کش طناب ۴×۱۲",
            totalSets = 20,
            estimatedMinutes = 55,
            caloriesBurned = 410,
            completed = false
        ),
        WorkoutPlanDoc(
            id = "preset_pull",
            title = "برنامه روز دوم: زیربغل، پشت و جلوبازو (Pull)",
            sourceType = "PRESET",
            dayLabel = "یک‌شنبه و چهارشنبه",
            exercisesSummary = "۱. لت سیم‌کش دست باز ۴×۱۲\n۲. زیربغل هالتر خم ۴×۱۰\n۳. پارویی دمبل تک دست ۳×۱۲\n۴. فیس‌پول سیم‌کش ۳×۱۵\n۵. جلوبازو هالتر ایستاده ۴×۱۰",
            totalSets = 18,
            estimatedMinutes = 50,
            caloriesBurned = 390,
            completed = false
        ),
        WorkoutPlanDoc(
            id = "preset_legs",
            title = "برنامه روز سوم: پا، ساق و شکم (Legs & Core)",
            sourceType = "PRESET",
            dayLabel = "دوشنبه و پنج‌شنبه",
            exercisesSummary = "۱. اسکوات هالتر ۴×۸\n۲. پرس پا دستگاه ۴×۱۲\n۳. جلو ران و پشت ران سوپرست ۳×۱۲\n۴. ساق پا ایستاده ۴×۲۰\n۵. پلانک ۳×۶۰ ثانیه",
            totalSets = 18,
            estimatedMinutes = 60,
            caloriesBurned = 480,
            completed = false
        )
    )

    // Curated catalog inspired by iconic action, strategy, and adventure hero archetypes (93 total slots across 3 genres)
    val heroAvatars: List<HeroAvatar> = buildList {
        val actionNames = listOf(
            "تایتان آهنین" to "Iron Titan", "شکارچی سایه" to "Shadow Hunter", "رعد آریا" to "Aria Thunder",
            "عقرب طلایی" to "Gold Scorpion", "گرگ آلفا" to "Alpha Wolf", "شیر پارس" to "Persian Lion",
            "مشت نئون" to "Neon Fist", "کاپیتان اسپارت" to "Spartan Captain", "فولادین" to "Steel Forge",
            "ببر سفید" to "White Tiger", "صاعقه سرخ" to "Crimson Bolt", "نبردگر سایبر" to "Cyber Brawler",
            "آرش کمانگیر" to "Arash Archer", "رستم پهلوان" to "Rostam Champion", "جنگجوی نور" to "Light Striker",
            "گارد جاوید" to "Immortal Guard", "طوفان یخ" to "Frost Storm", "چکش آسمان" to "Sky Hammer",
            "سریع‌السیر" to "Velocity Ace", "سایه نینجا" to "Shadow Ninja", "شوالیه آبی" to "Blue Knight",
            "عقاب نقره‌ای" to "Silver Eagle", "شعله ابدی" to "Eternal Flame", "شمشیرزن" to "Blade Master",
            "مبارز کویر" to "Desert Fighter", "تکاور کوه" to "Mountain Ranger", "مهاجم پلاسما" to "Plasma Raider",
            "قهرمان رینگ" to "Ring Champion", "فینیکس آتش" to "Fire Phoenix", "برق آسمانی" to "Sky Spark",
            "گوریل قدرت" to "Power Kong"
        )
        val strategyNames = listOf(
            "معمار تمرین" to "Plan Architect", "فرمانده ریکاوری" to "Recovery Cmdr", "استاد کالری" to "Macro Master",
            "مغز متفکر" to "Tactician Prime", "ناظر نبض" to "Pulse Sentinel", "ژنرال استقامت" to "Endurance Gen",
            "حکیم باشگاه" to "Gym Sage", "پژوهشگر پروتئین" to "Protein Analyst", "دکتر متابولیک" to "Metabolic Doc",
            "سردار ست‌ها" to "Set Strategist", "مهندس فرم" to "Form Engineer", "ناخدای تمرکز" to "Focus Captain",
            "شطرنج‌باز آهن" to "Iron Grandmaster", "مربی داده" to "Data Coach", "فرماندار نظم" to "Discipline Lord",
            "راهدار رکورد" to "PR Navigator", "متخصص هوازی" to "Cardio Strategist", "پادشاه روتین" to "Routine King",
            "الماس تمرکز" to "Diamond Mind", "حافظ تعادل" to "Balance Keeper", "معمار عضله" to "Muscle Builder",
            "افسر خواب" to "Sleep Officer", "استاد زمان" to "Tempo Wizard", "کاپیتان ضربان" to "BPM Captain",
            "مغز دیجیتال" to "Digital Mind", "تنظیم‌گر نبض" to "Heart Tuner", "مشاور هوشمند" to "AI Strategist",
            "پرفسور کات" to "Cut Professor", "استاد حجم" to "Bulk Tactician", "رهبر تیم" to "Squad Leader",
            "حسابگر دقیق" to "Macro Oracle"
        )
        val adventureNames = listOf(
            "کوهنورد افسانه‌ای" to "Summit Legend", "مسافر صحرا" to "Dune Explorer", "کاوشگر جنگل" to "Jungle Explorer",
            "غواص اقیانوس" to "Deep Diver", "راهنمای قله" to "Peak Guide", "جهانگرد تندپا" to "Swift Nomad",
            "سوار بر باد" to "Wind Rider", "نگهبان آبشار" to "Falls Guardian", "پروازگر آسمان" to "Sky Glider",
            "ستاره‌شناس شب" to "Star Voyager", "دونده ماراتن" to "Marathon Runner", "شکارچی طلوع" to "Dawn Seeker",
            "سفرنامه طلایی" to "Gold Voyager", "رهگذر البرز" to "Alborz Trekker", "دریانورد دلیر" to "Brave Sailor",
            "نوردیک برفی" to "Nordic Trail", "باغبان انرژی" to "Vitality Keeper", "آتش‌نشان کوه" to "Trailblazer",
            "مسیرساز سبز" to "Green Pathfinder", "ماجراجوی نور" to "Light Explorer", "ساحل‌نورد" to "Coast Runner",
            "شهاب‌سنگ" to "Meteor Runner", "افق بی‌کران" to "Horizon Walker", "قایقران تنداب" to "Rapid Rower",
            "چترباز ابرها" to "Cloud Jumper", "جنگلبان قوی" to "Forest Warden", "پیک سحر" to "Sunrise Courier",
            "فاتح دماوند" to "Damavand Hero", "دونده کویر" to "Canyon Sprinter", "رهسپار فضا" to "Orbit Runner",
            "طلوع قهرمان" to "Heroic Dawn"
        )
        val palette = listOf(0xFF1565C0, 0xFF00838F, 0xFFE65100, 0xFF6A1B9A, 0xFF2E7D32, 0xFFC62828, 0xFFAD1457, 0xFF283593)
        actionNames.forEachIndexed { idx, (fa, en) ->
            add(HeroAvatar("hero_${idx + 1}", fa, en, "اکشن / Action", palette[idx % palette.size]))
        }
        strategyNames.forEachIndexed { idx, (fa, en) ->
            add(HeroAvatar("hero_${idx + 32}", fa, en, "استراتژیک / Strategy", palette[(idx + 2) % palette.size]))
        }
        adventureNames.forEachIndexed { idx, (fa, en) ->
            add(HeroAvatar("hero_${idx + 63}", fa, en, "ماجراجویی / Adventure", palette[(idx + 4) % palette.size]))
        }
    }

    val achievements: List<AchievementItem> = (1..100).map { i ->
        val (cat, fa, en) = when {
            i <= 25 -> Triple("Workout", "قهرمان تمرین شماره $i (${i * 2} جلسه)", "Workout Hero #$i (${i * 2} sessions)")
            i <= 50 -> Triple("PDF & AI", "هوشمندساز برنامه شماره ${i - 25}", "AI & PDF Strategist #${i - 25}")
            i <= 75 -> Triple("Nutrition", "استاد تغذیه و کالری شماره ${i - 50}", "Nutrition Master #${i - 50}")
            else -> Triple("Health Sync", "رکورددار گام و ساعت هوشمند ${i - 75}", "Health Sync Legend #${i - 75}")
        }
        AchievementItem(i, fa, en, targetCount = (i % 10 + 1) * 5, category = cat)
    }

    val badges: List<Pair<String, String>> = listOf(
        "نشان پهلوان آهن" to "Iron Titan Badge",
        "نشان استمرار ۳۰ روزه" to "30-Day Streak Badge",
        "نشان کالری‌سنج دقیق" to "Precision Macro Badge",
        "نشان PDF اسکنر حرفه‌ای" to "PDF Analyzer Pro Badge",
        "نشان همگام ساعت هوشمند" to "Smartwatch Sync Badge",
        "نشان مربی هوش مصنوعی" to "AI Coach Partner Badge",
        "نشان سحرخیزی باشگاه" to "Early Bird Gym Badge",
        "نشان قهرمان سطح ۱۰+" to "Level 10+ Legend Badge"
    )

    val musicTracks: List<MusicTrackItem> = listOf(
        MusicTrackItem("m1", "انرژی هالتر", "Barbell Energy", MusicGenre.PHONK_GYM, 132),
        MusicTrackItem("m2", "ریتم سنگین پا", "Heavy Leg Day", MusicGenre.PHONK_GYM, 138),
        MusicTrackItem("m3", "ضربان اوج", "Peak BPM", MusicGenre.PHONK_GYM, 142),
        MusicTrackItem("m4", "پامپ طلایی", "Golden Pump", MusicGenre.PHONK_GYM, 128),
        MusicTrackItem("m5", "فولاد درخشان", "Shining Steel", MusicGenre.PHONK_GYM, 135),
        MusicTrackItem("m6", "نفس عمیق ریکاوری", "Deep Recovery", MusicGenre.AMBIENT, 72),
        MusicTrackItem("m7", "آرامش بعد تمرین", "Post-Workout Calm", MusicGenre.AMBIENT, 68),
        MusicTrackItem("m8", "سایه سبز کوهستان", "Emerald Valley", MusicGenre.AMBIENT, 76),
        MusicTrackItem("m9", "باران شب باشگاه", "Night Rain", MusicGenre.AMBIENT, 70),
        MusicTrackItem("m10", "امواج نئون آبی", "Neon Blue Waves", MusicGenre.SYNTHWAVE, 118),
        MusicTrackItem("m11", "جاده شبانه ۱۹۸۶", "Night Drive 86", MusicGenre.SYNTHWAVE, 115),
        MusicTrackItem("m12", "افق سایبری", "Cyber Horizon", MusicGenre.SYNTHWAVE, 122),
        MusicTrackItem("m13", "توربو استار", "Turbo Star", MusicGenre.SYNTHWAVE, 126),
        MusicTrackItem("m14", "مطالعه فرم حرکت", "Form Study", MusicGenre.LOFI, 84),
        MusicTrackItem("m15", "قهوه قبل تمرین", "Pre-Workout Coffee", MusicGenre.LOFI, 88),
        MusicTrackItem("m16", "دفترچه تغذیه", "Macro Notebook", MusicGenre.LOFI, 80),
        MusicTrackItem("m17", "صبحانه سالم", "Healthy Morning", MusicGenre.LOFI, 86),
        MusicTrackItem("m18", "نبرد رکورد جدید", "New PR Battle", MusicGenre.EPIC, 145),
        MusicTrackItem("m19", "صعود به دماوند", "Damavand Ascent", MusicGenre.EPIC, 136),
        MusicTrackItem("m20", "قهرمان فینال", "Final Champion", MusicGenre.EPIC, 140),
        MusicTrackItem("m21", "طوفان اراده", "Willpower Storm", MusicGenre.EPIC, 148)
    )

    val promoRewards: Map<String, String> = mapOf(
        "new" to "+۱۰۰ سکه طلا + ۵ قلب + ۱۰۰ XP هدیه خوش‌آمدگویی!",
        "bashgah" to "+۸۰ سکه طلا + ۳ قهوه انرژی باشگاه چی!",
        "gold100" to "+۱۰۰ سکه طلا برای خرید آواتار و انرژی!",
        "coffee10" to "+۵ انرژی قهوه برای تمرین‌های پرفشار!",
        "vipfit" to "+۱۵۰ سکه + ۵ قلب + ۳۰۰ XP ویژه ورزشکاران حرفه‌ای!"
    )

    val supplementPresets: List<SupplementPreset> = listOf(
        SupplementPreset("sup_whey", "وی پروتئین ایزوله / کنسانتره", "Whey Protein", "۳۰ گرم (۱ اسکوپ)", "بلافاصله بعد تمرین", "Post-Workout", "ریکاوری سریع و سنتز پروتئین عضلات", "Fast muscle recovery & protein synthesis"),
        SupplementPreset("sup_creatine", "کراتین مونوهیدرات", "Creatine Monohydrate", "۵ گرم روزانه", "بعد از تمرین با آب", "Daily Post-Workout", "افزایش قدرت انفجاری، استقامت و حجم سلولی", "Boosts strength, power & muscle fullness"),
        SupplementPreset("sup_omega3", "امگا ۳ خالص (EPA/DHA)", "Omega-3 Fish Oil", "۲ کپسول (۲۰۰۰mg)", "همراه وعده ناهار", "With Lunch", "کاهش التهاب مفاصل و سلامت قلب", "Joint recovery & cardiovascular support"),
        SupplementPreset("sup_multi", "مولتی‌ویتامین مینرال ورزشی", "Sports Multivitamin", "۱ قرص", "همراه صبحانه", "With Breakfast", "تأمین ریزمغذی‌ها و انرژی روزانه", "Daily micronutrients & immune boost"),
        SupplementPreset("sup_pre", "پمپ و کافئین قبل تمرین", "Pre-Workout / Caffeine", "۱ اسکوپ یا ۲۰۰mg", "۲۰ دقیقه قبل تمرین", "20m Pre-Workout", "افزایش تمرکز، پمپاژ خون و انرژی", "Focus, blood flow & training intensity"),
        SupplementPreset("sup_bcaa", "آمینواسید شاخه‌دار (BCAA / EAA)", "BCAA / EAA", "۷ تا ۱۰ گرم", "حین تمرین با آب خنک", "Intra-Workout", "جلوگیری از کاتابولیسم در تمرین‌های سنگین", "Prevents muscle breakdown during sets"),
        SupplementPreset("sup_zma", "زینک + منیزیم + B6 (ZMA)", "ZMA Recovery", "۲ کپسول", "۳۰ دقیقه قبل خواب", "Before Sleep", "بهبود کیفیت خواب عمیق و ریکاوری عصبی", "Deeper sleep & overnight recovery"),
        SupplementPreset("sup_carnitine", "ال-کارنیتین مایع / کپسول", "L-Carnitine", "۱۵۰۰mg", "۳۰ دقیقه قبل هوازی", "Pre-Cardio", "کمک به انتقال چربی و انرژی هوازی", "Supports fat transport & cardio endurance")
    )

    fun motionTypeForExercise(ex: ExerciseItem): ExerciseMotionType = when (ex.id) {
        "ex_1" -> ExerciseMotionType.BENCH_PRESS
        "ex_2" -> ExerciseMotionType.INCLINE_PRESS
        "ex_3", "ex_5", "ex_19" -> ExerciseMotionType.FLY
        "ex_4", "ex_25" -> ExerciseMotionType.PUSH_UP
        "ex_6", "ex_10" -> ExerciseMotionType.PULL_DOWN
        "ex_7", "ex_8", "ex_20" -> ExerciseMotionType.ROW
        "ex_9" -> ExerciseMotionType.DEADLIFT
        "ex_11" -> ExerciseMotionType.SQUAT
        "ex_12", "ex_13", "ex_14", "ex_16" -> ExerciseMotionType.LEG_PRESS
        "ex_15" -> ExerciseMotionType.LUNGE
        "ex_17" -> ExerciseMotionType.SHOULDER_PRESS
        "ex_18" -> ExerciseMotionType.LATERAL_RAISE
        "ex_21", "ex_22" -> ExerciseMotionType.CURL
        "ex_23", "ex_24" -> ExerciseMotionType.TRICEP_PUSHDOWN
        "ex_26" -> ExerciseMotionType.PLANK
        "ex_27", "ex_28" -> ExerciseMotionType.CRUNCH
        else -> ExerciseMotionType.CARDIO
    }

    fun videoSearchUrl(ex: ExerciseItem): String {
        val q = URLEncoder.encode("${ex.nameEn} proper form bodybuilding tutorial", "UTF-8")
        return "https://www.youtube.com/results?search_query=$q"
    }

    val sixteenKeyFeatures: List<Pair<String, String>> = listOf(
        "۱. تفکیک خودکار PDF و عکس (ورزش، تغذیه، مکمل و دارو)" to "استخراج هم‌زمان روزهای تمرین، وعده‌های غذایی، مکمل‌ها، داروها، تاریخ برنامه، سن، وزن و قد از فایل مربی.",
        "۲. چک‌لیست تعاملی حرکات با لینک به بانک حرکات" to "تیک‌زدن تک‌تک حرکات، وعده‌های غذایی و مکمل‌ها با دکمه پخش عکس و فیلم آموزشی برای هر حرکت.",
        "۳. کالری‌شمار علمی تمرین (Compendium MET) و غذا (USDA)" to "تخمین دقیق کالری سوزانده‌شده هر حرکت و کالری دریافتی هر غذا (شیر، مرغ، برنج، تخم‌مرغ، گینر...) با نمایش منبع.",
        "۴. فرم پیشرفته ثبت دستی حرکات" to "ساخت برنامه دلخواه با انتخاب نام حرکت، تعداد ست، تکرار، وزنه و استراحت هر حرکت.",
        "۵. تقویم شمسی حضور در باشگاه و همگام‌سازی خودکار پروفایل" to "ثبت سابقه روزهای باشگاه‌رفتن و به‌روزرسانی خودکار سن/وزن/قد از برنامه اسکن‌شده.",
        "۶. همگام‌سازی گام‌شمار و ساعت هوشمند" to "شمارش زنده گام با سنسور گوشی و اتصال به گوگل فیت و Health Connect.",
        "۷. اطلاع‌رسانی و یادآور ناتیفیکشن" to "ارسال یادآور تمرین، نوشیدن آب و وعده غذایی با کانال اختصاصی.",
        "۸. رابط کاربری سه‌بعدی (3D Beveled UI)" to "۵ سبک کادر، افکت فشرده شدن، درخشش Shimmer و حالت سه‌بعدی قابل کنترل.",
        "۹. نوار HUD ۴تایی اقتصاد ورزش" to "مدیریت سکه، قلب، نوار ۱۰تایی قهوه انرژی و نوار پیشرفت سطح XP.",
        "۱۰. ۶ منظره و آب‌وهوای زنده Canvas" to "ریزش برگ، آفتاب، باران، برف زمستانی، نور ماه و حالت خاموش.",
        "۱۱. استودیو هوش مصنوعی دوگانه" to "پشتیبانی از گوگل جمینای (Firebase AI Logic) و ChatGPT با ۷ لحن گفتگو.",
        "۱۲. گوینده صوتی داخلی (AI Coach Voice)" to "خواندن فارسی و انگلیسی با سرعت قابل تنظیم و خوش‌آمدگویی هوشمند.",
        "۱۳. استودیو کامل ظاهر و فونت" to "۱۱ پالت رنگی + انتخاب‌گر رنگ زنده + ۶ فونت + ایمپورت فونت .ttf/.otf.",
        "۱۴. سیستم صوتی ۸ پک و ۲۰+ موزیک" to "اسلایدرهای زنده ۰ تا ۱۰۰٪ موسیقی و افکت با شبیه‌ساز صوتی بدون لگ.",
        "۱۵. ۳ زبان و لحن (رسمی، خودمونی، انگلیسی)" to "تغییر آنی زبان و راست‌به‌چپ / چپ‌به‌راست بدون نیاز به ری‌استارت.",
        "۱۶. ورود اختیاری گوگل و کش آفلاین" to "اجرای فوری بدون ورود اجباری + ذخیره آفلاین DataStore و همگام‌سازی ابری اختیاری در تب پروفایل."
    )

    val changelogCategories: List<Pair<String, String>> = listOf(
        "نسخه ۱۱ - مستندات مصور README با گالری اسکرین‌شات بخش‌های اصلی" to "افزودن گالری اسکرین‌شات‌های بخش‌های اصلی برنامه (منوی یکپارچه، برنامه ورزشی، تغذیه، مکمل و بانک حرکات) به فایل README.md خارج از منابع APK جهت حفظ حجم کم آپدیت‌های تفاضلی و به‌روزرسانی کامل درباره، راهنما و تنظیمات.",
        "نسخه ۱۰ - حذف نوار تب‌ها، منوی اصلی یکپارچه و تنظیمات داخل هر بخش" to "حذف کامل تب‌های پایین/کناری و تب‌های افقی داخلی؛ جمع‌آوری مرتب تمام بخش‌ها در صفحه اصلی (منوی دو‌ستونه + ردیف ابزارها) به همراه دکمه چرخ‌دنده تنظیمات اختصاصی داخل هر بخش، دسته‌بندی منظم تنظیمات و به‌روزرسانی کامل راهنما، درباره و README.",
        "نسخه ۹ - رفع کامل خطای توکن App Check و بازیابی خودکار اسکن هوشمند" to "پشتیبانی کامل از توکن reCAPTCHA Enterprise در بیلدهای نصب‌شده روی گوشی واقعی و بیلدهای گوگل‌پلی، بازیابی خودکار توکن پس از اتصال اینترنت/VPN، بهینه‌سازی قوانین R8 و آماده‌سازی انتشار نسخه ۹.",
        "نسخه ۸ - تفکیک هوشمند برنامه کامل، چک‌لیست تعاملی و کالری علمی" to "استخراج خودکار تاریخ/سن/وزن/قد، جداسازی کامل برنامه ورزشی، رژیم غذایی و مکمل/داروها از PDF و عکس، تطبیق تک‌تک حرکات با بانک حرکات و پخش فیلم، چک‌لیست کنار هر حرکت/غذا/مکمل و تخمین کالری بر اساس Compendium MET و USDA.",
        "نسخه ۷ - آماده‌سازی انتشار گوگل‌پلی و پایداری بیلد نهایی" to "ارتقای کد نسخه به ۷ برای انتشار در گوگل‌پلی، بررسی کامل بیلد R8 Release و هماهنگی سراسری شماره نسخه طبیعی در تمام تب‌ها.",
        "نسخه ۶ - شماره‌گذاری طبیعی نسخه‌ها و به‌روزرسانی کامل تب‌ها" to "تغییر ساختار نسخه‌گذاری برنامه به اعداد طبیعی (نسخه ۶ به جای اعداد ممیزی) و به‌روزرسانی کامل محتوای درباره، تنظیمات، راهنما و README.",
        "نسخه ۵ - اسکن عکس، رفع خطای توکن PDF و تفکیک ۳ بخش" to "رفع خطای توکن App Check و MAX_TOKENS در اسکن PDF، افزودن اسکن عکس برنامه، تفکیک کامل برنامه ورزشی / غذایی / مکمل با تصاویر واقعی، فرم پیشرفته ثبت حرکت و پخش فیلم و عکس تمرین‌ها.",
        "نسخه ۴ - حذف ورود اجباری و انتقال به پروفایل" to "باز شدن فوری برنامه بدون صفحه لاگین اجباری، پشتیبانی کامل آفلاین و قرارگیری دکمه ورود/خروج گوگل در تب پروفایل با انتقال خودکار داده‌ها.",
        "نسخه ۳ - آپدیت کم‌حجم تفاضلی (Play Delta Patch)" to "ادغام Google Play In-App Updates (پچ تفاضلی Flexible/Immediate) با نمایش پیشرفت و کاهش ۶۸٪ حجم دریافتی.",
        "نسخه ۳ - بهینه‌سازی R8 و Resource Shrinking" to "فعال‌سازی فشرده‌سازی R8 و حذف منابع بلااستفاده برای کمترین حجم AAB/APK و پچ‌های بعدی.",
        "نسخه ۳ - اشتراک‌گذاری سریع APK کم‌حجم" to "ارسال امن فایل نصبی پایه (Quick Share) بدون مجوزهای اضافی همراه با نمایش آمار Split.",
        "نسخه ۲ - تحلیل PDF با هوش مصنوعی" to "افزوده شدن اسکنر PDF برنامه باشگاه و تبدیل خودکار صفحات به برنامه تمرینی ساخت‌یافته.",
        "نسخه ۲ - کالری‌شمار و تغذیه" to "بانک غذاهای ایرانی و ورزشی، محاسبه ماکروها و پیشنهاد برنامه غذایی با AI.",
        "نسخه ۲ - تقویم شمسی حضور" to "تقویم کامل شمسی برای ثبت روزهای تمرین، سن ورزشکار و آمار ماهانه.",
        "نسخه ۱ - هسته هوشمند، همگام‌سازی سلامت و استودیو AI" to "گام‌شمار، گوگل فیت و Health Connect، پشتیبانی از Gemini و ChatGPT، ۶ فونت فارسی/انگلیسی و موتور صوتی بدون لگ."
    )
}
