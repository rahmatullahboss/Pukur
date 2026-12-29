package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object BanglaUtils {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBn(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toBn(value: Int): String = toBn(value.toString())

    fun toBn(value: Long): String = toBn(value.toString())

    fun formatDecimal(value: Double, decimals: Int = 1): String {
        val formatted = if (decimals <= 0) {
            value.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.${decimals}f", value).trimEnd('0').trimEnd('.')
        }
        return toBn(formatted)
    }

    fun formatWeightGrams(grams: Double): String {
        return if (grams >= 1000.0) {
            "${formatDecimal(grams / 1000.0, 2)} কেজি"
        } else {
            "${formatDecimal(grams, 0)} গ্রাম"
        }
    }

    fun formatCurrency(amount: Double): String {
        val rounded = amount.roundToInt()
        return "৳ ${toBn(rounded)}"
    }

    fun formatDateBn(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val months = arrayOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val day = toBn(cal.get(Calendar.DAY_OF_MONTH))
        val month = months[cal.get(Calendar.MONTH)]
        val year = toBn(cal.get(Calendar.YEAR))
        return "$day $month $year"
    }

    fun formatShortDateBn(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM", Locale.US)
        return toBn(sdf.format(Date(millis)))
    }

    fun formatTimeBn(millis: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.US)
        val raw = sdf.format(Date(millis))
            .replace("AM", "সকাল")
            .replace("PM", "বিকাল/রাত")
        return toBn(raw)
    }

    fun isPeakWinterStockingRisk(): Boolean {
        val month = Calendar.getInstance().get(Calendar.MONTH) // 0=Jan, 11=Dec
        return month == Calendar.DECEMBER || month == Calendar.JANUARY
    }

    fun isNovemberWinterPrep(): Boolean {
        val month = Calendar.getInstance().get(Calendar.MONTH)
        return month == Calendar.OCTOBER || month == Calendar.NOVEMBER
    }
}
