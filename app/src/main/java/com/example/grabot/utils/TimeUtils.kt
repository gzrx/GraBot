package com.example.grabot.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

fun parseTime(time: String): String {
    return try {
        val instant = Instant.parse(time)
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZoneId.systemDefault())
        formatter.format(instant)
    } catch (_: DateTimeParseException) {
        "error: not a valid date"
    }
}

fun getElapsedTime(timestamp: String): String {
    val pastTime = Instant.parse(timestamp)
    val now = Instant.now()

    val minutesDiff = ChronoUnit.MINUTES.between(pastTime, now)

    return when {
        minutesDiff < 1 -> "Just now"
        minutesDiff < 2 -> "A minute ago"
        minutesDiff < 60 -> "${minutesDiff.toInt()} minute(s) ago"
        minutesDiff < 120 -> "An hour ago"
        minutesDiff < 1440 -> "${(minutesDiff / 60).toInt()} hour(s) ago"
        minutesDiff < 2880 -> "A day ago"
        else -> "More than a day ago"
    }
}