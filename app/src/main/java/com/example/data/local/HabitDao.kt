package com.example.data.local

import androidx.room.*
import com.example.data.model.Habit
import com.example.data.model.CompletionLog
import com.example.data.model.DailyNote
import com.example.data.model.UserSession
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    // Habits
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY createdAt DESC")
    fun getAllHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: Int): Habit?

    @Query("SELECT * FROM habits WHERE id = :id")
    fun getHabitByIdFlow(id: Int): Flow<Habit?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    // Completion Logs
    @Query("SELECT * FROM completion_logs")
    fun getAllCompletionLogs(): Flow<List<CompletionLog>>

    @Query("SELECT * FROM completion_logs WHERE habitId = :habitId")
    fun getCompletionLogsForHabit(habitId: Int): Flow<List<CompletionLog>>

    @Query("SELECT * FROM completion_logs WHERE completedDate = :date")
    fun getCompletionLogsForDate(date: String): Flow<List<CompletionLog>>

    @Query("SELECT * FROM completion_logs WHERE habitId = :habitId AND completedDate = :date LIMIT 1")
    suspend fun getCompletionLog(habitId: Int, date: String): CompletionLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletionLog(log: CompletionLog): Long

    @Query("DELETE FROM completion_logs WHERE habitId = :habitId AND completedDate = :date")
    suspend fun deleteCompletionLog(habitId: Int, date: String)

    @Query("DELETE FROM completion_logs WHERE habitId = :habitId")
    suspend fun deleteCompletionLogsForHabit(habitId: Int)

    // Daily Notes & Reflections
    @Query("SELECT * FROM daily_notes ORDER BY date DESC")
    fun getAllDailyNotes(): Flow<List<DailyNote>>

    @Query("SELECT * FROM daily_notes WHERE date = :date LIMIT 1")
    suspend fun getDailyNoteByDate(date: String): DailyNote?

    @Query("SELECT * FROM daily_notes WHERE date = :date LIMIT 1")
    fun getDailyNoteByDateFlow(date: String): Flow<DailyNote?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyNote(note: DailyNote)

    // User Session
    @Query("SELECT * FROM user_sessions WHERE id = 1 LIMIT 1")
    fun getUserSessionFlow(): Flow<UserSession?>

    @Query("SELECT * FROM user_sessions WHERE id = 1 LIMIT 1")
    suspend fun getUserSession(): UserSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserSession(session: UserSession)
}
