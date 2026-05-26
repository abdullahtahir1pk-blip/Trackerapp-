package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_sessions")
data class UserSession(
    @PrimaryKey val id: Int = 1, // Only one active session entry
    val email: String = "",
    val username: String = "Guest User",
    val isLoggedIn: Boolean = false,
    val isGuest: Boolean = true,
    val isNotificationEnabled: Boolean = true,
    val customSoundEnabled: Boolean = false,
    val themeMode: String = "dark" // "light", "dark", "system"
)
