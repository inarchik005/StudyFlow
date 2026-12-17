package com.example.studyflow.domain.model

import java.util.Calendar
import java.util.TimeZone

object DueDates {

    const val DAY_MILLIS = 24L * 60 * 60 * 1000

    fun todayMillis(): Long {
        val local = Calendar.getInstance()
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    fun daysFromToday(days: Int): Long = todayMillis() + days * DAY_MILLIS

    fun daysUntil(millis: Long, todayMillis: Long = todayMillis()): Long =
        (millis - todayMillis) / DAY_MILLIS
}
