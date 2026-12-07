package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "adhkar_items")
data class AdhkarEntity(
    @PrimaryKey val id: String,
    val period: String,
    val sortOrder: Int,
    val title: String,
    val arabicText: String,
    val transliteration: String,
    val translation: String,
    val reference: String,
    val targetCount: Int,
    val remainingCount: Int
) {
    val isCompleted: Boolean
        get() = remainingCount <= 0

    val completedCount: Int
        get() = (targetCount - remainingCount).coerceIn(0, targetCount)

    val progressFraction: Float
        get() = if (targetCount > 0) {
            completedCount.toFloat() / targetCount.toFloat()
        } else {
            1f
        }
}
