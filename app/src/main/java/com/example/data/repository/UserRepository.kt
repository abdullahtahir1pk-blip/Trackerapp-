package com.example.data.repository

import com.example.data.local.HabitDao
import com.example.data.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class UserRepository(private val habitDao: HabitDao) {

    val userSession: Flow<UserSession?> = habitDao.getUserSessionFlow()

    suspend fun getSession(): UserSession {
        return habitDao.getUserSession() ?: UserSession().also {
            habitDao.insertUserSession(it)
        }
    }

    suspend fun updateTheme(mode: String) {
        val current = getSession()
        habitDao.insertUserSession(current.copy(themeMode = mode))
    }

    suspend fun updateNotifications(enabled: Boolean, soundEnabled: Boolean) {
        val current = getSession()
        habitDao.insertUserSession(current.copy(isNotificationEnabled = enabled, customSoundEnabled = soundEnabled))
    }

    suspend fun loginAsGuest() {
        val session = UserSession(
            id = 1,
            email = "",
            username = "Guest Achiever",
            isLoggedIn = true,
            isGuest = true
        )
        habitDao.insertUserSession(session)
    }

    suspend fun loginWithEmail(email: String, username: String) {
        val session = UserSession(
            id = 1,
            email = email,
            username = username.ifBlank { email.substringBefore("@") },
            isLoggedIn = true,
            isGuest = false
        )
        habitDao.insertUserSession(session)
    }

    suspend fun signupWithEmail(email: String, username: String) {
        loginWithEmail(email, username)
    }

    suspend fun signInWithGoogle() {
        val session = UserSession(
            id = 1,
            email = "abdullahtahir1pk@gmail.com", // Pull from user data or simulate
            username = "Abdullah Tahir",
            isLoggedIn = true,
            isGuest = false
        )
        habitDao.insertUserSession(session)
    }

    suspend fun logout() {
        val session = UserSession(
            id = 1,
            email = "",
            username = "Guest User",
            isLoggedIn = false,
            isGuest = true
        )
        habitDao.insertUserSession(session)
    }
}
