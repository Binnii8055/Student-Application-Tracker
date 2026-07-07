package com.binal.studenttracker.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    fun formatDate(timeInMillis: Long): String {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return dateFormat.format(Date(timeInMillis))
    }


    fun getDeadlineStatus(deadline: Long): String {
        val diffMillis = deadline - System.currentTimeMillis()
        val days = diffMillis / (1000 * 60 * 60 * 24)

        return when {
            days < 0 -> "Overdue"
            days == 0L -> "Due Today"
            days <= 7 -> "Due in $days days"
            else -> "$days days left"
        }
    }

    fun getDaysLeft(deadline: Long): Long {
        val today = System.currentTimeMillis()
        val diff = deadline - today
        return diff / (1000 * 60 * 60 * 24)
    }

}