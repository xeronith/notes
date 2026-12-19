package com.xeronith.notes.ui.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

fun relativeTime(millis: Long, now: Long = System.currentTimeMillis()): String {
    val diff = (now - millis).coerceAtLeast(0L)
    val minute = 60_000L
    val hour = 60 * minute
    val day = 24 * hour
    return when {
        diff < minute -> "Just now"
        diff < hour -> "${diff / minute}m ago"
        diff < day -> "${diff / hour}h ago"
        diff < 2 * day -> "Yesterday"
        diff < 7 * day -> "${diff / day}d ago"
        else -> {
            val then = Calendar.getInstance().apply { timeInMillis = millis }
            val nowCal = Calendar.getInstance().apply { timeInMillis = now }
            val pattern = if (then.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)) "MMM d" else "MMM d, yyyy"
            SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))
        }
    }
}

fun headerDate(now: Long = System.currentTimeMillis()): String =
    SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(now)).uppercase(Locale.getDefault())

fun fullDate(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()).format(Date(millis))

fun wordCount(text: String): Int =
    text.trim().split(Regex("\\s+")).count { it.isNotBlank() }

fun readingMinutes(words: Int): Int = ceil(words / 200.0).toInt().coerceAtLeast(1)
