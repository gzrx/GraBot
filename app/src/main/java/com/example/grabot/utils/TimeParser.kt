package com.example.grabot.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TimeParser {

    fun convert(time: String): String {
        return try {
            val instant = Instant.parse(time)
            val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                .withZone(ZoneId.systemDefault())
            formatter.format(instant)
        } catch (e: DateTimeParseException) {
            "error: not a valid date"
        }
    }
}