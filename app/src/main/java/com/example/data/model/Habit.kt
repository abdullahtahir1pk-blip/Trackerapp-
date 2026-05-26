package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val iconName: String, // e.g., "gym", "book", "water", "code", "meditate"
    val colorHex: String, // e.g., "#FF4F81", "#3B82F6", "#10B981"
    val notificationTime: String? = null, // e.g. "08:30 AM" or null
    val frequencyType: String = "Daily", // "Daily", "Weekly", "Custom"
    val customDays: String = "", // e.g., "Mon,Wed,Fri" or empty
    val goalType: String = "Completion", // "Completion", "Numeric"
    val goalValue: Float = 1f, // e.g. 8 for water cups, 1 for simple completion
    val goalUnit: String = "times", // e.g., "cups", "hours", "pages"
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastCompletedDate: String? = null // YYYY-MM-DD
)
