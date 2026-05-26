package com.example.data.repository

import com.example.data.local.HabitDao
import com.example.data.model.Habit
import com.example.data.model.CompletionLog
import com.example.data.model.DailyNote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class HabitRepository(private val habitDao: HabitDao) {

    val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()
    val allCompletionLogs: Flow<List<CompletionLog>> = habitDao.getAllCompletionLogs()
    val allDailyNotes: Flow<List<DailyNote>> = habitDao.getAllDailyNotes()

    fun getHabitByIdFlow(id: Int): Flow<Habit?> = habitDao.getHabitByIdFlow(id)
    fun getCompletionLogsForHabit(habitId: Int): Flow<List<CompletionLog>> = habitDao.getCompletionLogsForHabit(habitId)
    fun getDailyNoteByDateFlow(date: String): Flow<DailyNote?> = habitDao.getDailyNoteByDateFlow(date)

    suspend fun getHabitById(id: Int): Habit? = habitDao.getHabitById(id)
    suspend fun getDailyNoteByDate(date: String): DailyNote? = habitDao.getDailyNoteByDate(date)

    suspend fun insertHabit(habit: Habit): Long = habitDao.insertHabit(habit)
    suspend fun updateHabit(habit: Habit) = habitDao.updateHabit(habit)
    suspend fun deleteHabit(habit: Habit) {
        habitDao.deleteCompletionLogsForHabit(habit.id)
        habitDao.deleteHabit(habit)
    }

    suspend fun saveDailyNote(note: DailyNote) = habitDao.insertDailyNote(note)

    /**
     * Toggles the completion status of a habit for a given date.
     * Integrates streak calculations instantly.
     */
    suspend fun toggleHabitCompletion(habitId: Int, date: String): Boolean {
        val existingLog = habitDao.getCompletionLog(habitId, date)
        if (existingLog != null) {
            // Delete log (Toggle off)
            habitDao.deleteCompletionLog(habitId, date)
            recalculateStreak(habitId)
            return false
        } else {
            // Add log (Toggle on)
            val habit = habitDao.getHabitById(habitId) ?: return false
            val log = CompletionLog(habitId = habitId, completedDate = date, valueCompleted = habit.goalValue)
            habitDao.insertCompletionLog(log)
            recalculateStreak(habitId)
            return true
        }
    }

    /**
     * Main streak counter engine
     */
    suspend fun recalculateStreak(habitId: Int) {
        val habit = habitDao.getHabitById(habitId) ?: return
        val logs = habitDao.getCompletionLogsForHabit(habitId).first().map { it.completedDate }.toSet()

        if (logs.isEmpty()) {
            val updated = habit.copy(currentStreak = 0, lastCompletedDate = null)
            habitDao.updateHabit(updated)
            return
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())
        
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStr = dateFormat.format(calendar.time)

        val completedToday = logs.contains(todayStr)
        val completedYesterday = logs.contains(yesterdayStr)

        var currentStreak = 0
        var lastCompletedStr: String? = null

        if (completedToday || completedYesterday) {
            val startChecker = Calendar.getInstance()
            if (!completedToday && completedYesterday) {
                startChecker.add(Calendar.DAY_OF_YEAR, -1)
            }
            
            var checkStr = dateFormat.format(startChecker.time)
            lastCompletedStr = if (completedToday) todayStr else yesterdayStr
            
            while (logs.contains(checkStr)) {
                currentStreak++
                startChecker.add(Calendar.DAY_OF_YEAR, -1)
                checkStr = dateFormat.format(startChecker.time)
            }
        } else {
            // No completions today or yesterday: streak is broken
            currentStreak = 0
            // Highlight the most recent completed date in logs
            val sortedLogs = logs.sortedDescending()
            lastCompletedStr = if (sortedLogs.isNotEmpty()) sortedLogs.first() else null
        }

        val fileMaxStreak = maxOf(habit.longestStreak, currentStreak)

        val updated = habit.copy(
            currentStreak = currentStreak,
            longestStreak = fileMaxStreak,
            lastCompletedDate = lastCompletedStr
        )
        habitDao.updateHabit(updated)
    }

    /**
     * Background utility to enforce streak checks (e.g., call on app startup)
     */
    suspend fun refreshAllStreaks() {
        val habitsList = habitDao.getAllHabits().first()
        for (habit in habitsList) {
            recalculateStreak(habit.id)
        }
    }
}
