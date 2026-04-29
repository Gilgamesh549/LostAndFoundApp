package com.example.lostandfoundapp

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateTimeUtils {
    private val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    fun formatTimestamp(timestamp: Long): String {
        return formatter.format(Date(timestamp))
    }
}
