package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object FormatUtils {
    private val arabicLocale = Locale.forLanguageTag("ar")

    fun formatDate(millis: Long): String {
        val formatter = SimpleDateFormat("dd MMM yyyy", arabicLocale)
        return formatter.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        val formatter = SimpleDateFormat("dd MMM yyyy • hh:mm a", arabicLocale)
        return formatter.format(Date(millis))
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "PDF"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
            kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
            else -> "$bytes B"
        }
    }

    fun startOfTodayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun daysUntilLabel(examDateMillis: Long): String {
        val todayStart = startOfTodayMillis()
        val cal = Calendar.getInstance().apply {
            timeInMillis = examDateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffDays = TimeUnit.MILLISECONDS.toDays(cal.timeInMillis - todayStart)
        return when {
            diffDays < 0 -> "انتهى"
            diffDays == 0L -> "اليوم"
            diffDays == 1L -> "غداً"
            diffDays == 2L -> "بعد غد"
            else -> "بعد $diffDays أيام"
        }
    }
}
