package me.dima.weighttracker.ui.utils

import java.time.format.DateTimeFormatter

class DateUtils {
    companion object {
        val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    }
}