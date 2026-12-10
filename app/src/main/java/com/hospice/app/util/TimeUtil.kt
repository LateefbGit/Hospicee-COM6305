package com.hospice.app.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeUtil {
    private val zone: ZoneId get() = ZoneId.systemDefault()
    private val prettyDate = DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.UK)
    private val prettyDateTime = DateTimeFormatter.ofPattern("EEE d MMM yyyy HH:mm", Locale.UK)
    private val hhmm = DateTimeFormatter.ofPattern("HH:mm", Locale.UK)

    fun toMillis(date: String, time: String): Long =
        LocalDateTime.of(LocalDate.parse(date.trim()), LocalTime.parse(time.trim()))
            .atZone(zone).toInstant().toEpochMilli()

    private fun at(millis: Long) = Instant.ofEpochMilli(millis).atZone(zone)

    fun dateOf(millis: Long): String = at(millis).toLocalDate().toString()
    fun timeOf(millis: Long): String = at(millis).format(hhmm)
    fun pretty(millis: Long): String = at(millis).format(prettyDate)
    fun prettyWithTime(millis: Long): String = at(millis).format(prettyDateTime)
}
