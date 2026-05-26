package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_notes")
data class DailyNote(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val note: String = "",
    val moodEmoji: String = "😊", // 😊, 🔥, 🎯, 💤, 😔, etc.
    val reflection: String = ""
)
