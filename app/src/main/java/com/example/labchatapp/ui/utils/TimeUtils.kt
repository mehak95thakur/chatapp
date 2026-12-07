package com.example.labchatapp.ui.utils

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object TimeUtils {
    fun formatTimestamp(timestamp: Timestamp?): String {
        if (timestamp == null) return ""
        val date = timestamp.toDate()
        val now = Calendar.getInstance()
        val msgCal = Calendar.getInstance().apply { time = date }

        return when {
            isSameDay(now, msgCal) -> {
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
            }
            isYesterday(now, msgCal) -> {
                "Yesterday"
            }
            isSameWeek(now, msgCal) -> {
                SimpleDateFormat("EEE", Locale.getDefault()).format(date)
            }
            else -> {
                SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(date)
            }
        }
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return (cal1[Calendar.YEAR] == cal2[Calendar.YEAR]) &&
                (cal1[Calendar.DAY_OF_YEAR] == cal2[Calendar.DAY_OF_YEAR])
    }

    private fun isYesterday(now: Calendar, msg: Calendar): Boolean {
        val yesterday = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return isSameDay(yesterday, msg)
    }

    private fun isSameWeek(now: Calendar, msg: Calendar): Boolean {
        return (now[Calendar.YEAR] == msg[Calendar.YEAR]) &&
                (now[Calendar.WEEK_OF_YEAR] == msg[Calendar.WEEK_OF_YEAR])
    }
}