package com.example.util

import com.example.data.model.AppLanguage
import java.util.Calendar

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
) {
    fun formatSlash(): String =
        "${year}/${month.toString().padStart(2, '0')}/${day.toString().padStart(2, '0')}"

    fun formatKey(): String =
        "${year}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"

    fun monthName(isEnglish: Boolean): String = if (isEnglish) {
        ENGLISH_MONTH_NAMES.getOrElse(month - 1) { "Farvardin" }
    } else {
        PERSIAN_MONTH_NAMES.getOrElse(month - 1) { "فروردین" }
    }

    companion object {
        val PERSIAN_MONTH_NAMES = listOf(
            "فروردین", "اردیبهشت", "خرداد",
            "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر",
            "دی", "بهمن", "اسفند"
        )

        val ENGLISH_MONTH_NAMES = listOf(
            "Farvardin", "Ordibehesht", "Khordad",
            "Tir", "Mordad", "Shahrivar",
            "Mehr", "Aban", "Azar",
            "Dey", "Bahman", "Esfand"
        )
    }
}

object JalaliCalendar {
    fun today(): JalaliDate {
        val cal = Calendar.getInstance()
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        var gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }

    fun isLeapJalaliYear(year: Int): Boolean {
        val breaks = intArrayOf(-61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178)
        var bl = breaks[0]
        var jp = bl
        var jump = 0
        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp
            if (year < jm) break
            jp = jm
        }
        var n = year - jp
        if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
        var leap = (((n + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4
        return leap == 0
    }

    fun daysInMonth(year: Int, month: Int): Int = when {
        month in 1..6 -> 31
        month in 7..11 -> 30
        month == 12 -> if (isLeapJalaliYear(year)) 30 else 29
        else -> 30
    }

    fun calculateAge(birthYear: Int, birthMonth: Int, birthDay: Int): Int {
        val now = today()
        var age = now.year - birthYear
        if (now.month < birthMonth || (now.month == birthMonth && now.day < birthDay)) {
            age--
        }
        return age.coerceIn(10, 99)
    }
}

fun String.toLocalizedDigits(language: AppLanguage): String {
    if (language == AppLanguage.EN) return this
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(persianDigits[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.toLocalizedString(language: AppLanguage): String = toString().toLocalizedDigits(language)
