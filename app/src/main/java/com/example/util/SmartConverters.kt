package com.example.util

import kotlin.math.roundToInt

object SmartConverters {

    private val finglishToPersianMap = listOf(
        "kh" to "خ", "sh" to "ش", "ch" to "چ", "zh" to "ژ", "gh" to "غ",
        "aa" to "آ", "oo" to "و", "ee" to "ی", "ou" to "و",
        "a" to "ا", "b" to "ب", "p" to "پ", "t" to "ت", "s" to "س",
        "j" to "ج", "h" to "ه", "d" to "د", "r" to "ر", "z" to "ز",
        "f" to "ف", "q" to "ق", "k" to "ک", "g" to "گ", "l" to "ل",
        "m" to "م", "n" to "ن", "v" to "و", "w" to "و", "y" to "ی",
        "i" to "ی", "e" to "ه", "o" to "و", "u" to "و"
    )

    private val persianToFinglishMap = mapOf(
        'آ' to "a", 'ا' to "a", 'ب' to "b", 'پ' to "p", 'ت' to "t", 'ث' to "s",
        'ج' to "j", 'چ' to "ch", 'ح' to "h", 'خ' to "kh", 'د' to "d", 'ذ' to "z",
        'ر' to "r", 'ز' to "z", 'ژ' to "zh", 'س' to "s", 'ش' to "sh", 'ص' to "s",
        'ض' to "z", 'ط' to "t", 'ظ' to "z", 'ع' to "a", 'غ' to "gh", 'ف' to "f",
        'ق' to "gh", 'ک' to "k", 'گ' to "g", 'ل' to "l", 'م' to "m", 'ن' to "n",
        'و' to "o", 'ه' to "h", 'ی' to "i", 'ئ' to "y"
    )

    fun toReverse(input: String): String = input.reversed()

    fun finglishToPersian(input: String): String {
        var result = input.lowercase()
        for ((k, v) in finglishToPersianMap) {
            result = result.replace(k, v)
        }
        return result
    }

    fun persianToFinglish(input: String): String {
        val sb = StringBuilder()
        for (ch in input) {
            sb.append(persianToFinglishMap[ch] ?: ch)
        }
        return sb.toString()
    }

    fun calculateBmi(weightKg: Float, heightCm: Int): Float {
        val hM = (heightCm.coerceAtLeast(100) / 100f)
        return (weightKg / (hM * hM))
    }

    fun calculateTdee(weightKg: Float, heightCm: Int, age: Int, isMale: Boolean, goalDelta: Int): Int {
        val base = (10f * weightKg) + (6.25f * heightCm) - (5f * age) + (if (isMale) 5f else -161f)
        val tdee = (base * 1.45f).roundToInt() + goalDelta
        return tdee.coerceIn(1200, 5000)
    }

    fun calculateOneRepMax(weightKg: Float, reps: Int): Int {
        if (reps <= 1) return weightKg.roundToInt()
        return (weightKg * (1f + reps / 30f)).roundToInt()
    }
}
