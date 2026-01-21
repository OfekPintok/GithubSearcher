package com.onestep.interviewapp.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
    private val displayFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)

    fun formatDate(isoDateString: String): String {
        return try {
            val date = isoFormat.parse(isoDateString)
            date?.let { displayFormat.format(it) } ?: isoDateString
        } catch (e: Exception) {
            isoDateString
        }
    }

    fun formatRelativeTime(isoDateString: String): String {
        return try {
            val date = isoFormat.parse(isoDateString) ?: return isoDateString
            val now = Date()
            val diff = now.time - date.time
            val seconds = diff / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val days = hours / 24

            when {
                days > 30 -> formatDate(isoDateString)
                days > 0 -> "$days day${if (days > 1) "s" else ""} ago"
                hours > 0 -> "$hours hour${if (hours > 1) "s" else ""} ago"
                minutes > 0 -> "$minutes minute${if (minutes > 1) "s" else ""} ago"
                else -> "just now"
            }
        } catch (e: Exception) {
            isoDateString
        }
    }
}
