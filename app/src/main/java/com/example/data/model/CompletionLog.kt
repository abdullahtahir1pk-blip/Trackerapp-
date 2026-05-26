package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completion_logs")
data class CompletionLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val habitId: Int,
    val completedDate: String, // YYYY-MM-DD
    val valueCompleted: Float = 1f,
    val completionTimestamp: Long = System.currentTimeMillis()
)
