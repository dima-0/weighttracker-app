package me.dima.weighttracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.UUID

@Entity(tableName = "daily_entries")
data class DailyEntry(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate = LocalDate.now(),
    val weightKg: Double? = null,
    val kcal: Int? = null
)