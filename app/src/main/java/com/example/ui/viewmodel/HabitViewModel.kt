package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Habit
import com.example.data.model.CompletionLog
import com.example.data.model.DailyNote
import com.example.data.model.UserSession
import com.example.data.repository.HabitRepository
import com.example.data.repository.UserRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val habitRepository = HabitRepository(database.habitDao)
    private val userRepository = UserRepository(database.habitDao)

    // User session
    val userSession: StateFlow<UserSession> = userRepository.userSession
        .map { it ?: UserSession() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSession()
        )

    // Habits list
    val habits: StateFlow<List<Habit>> = habitRepository.allHabits
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Completion logs
    val completionLogs: StateFlow<List<CompletionLog>> = habitRepository.allCompletionLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Daily notes/reflections
    val dailyNotes: StateFlow<List<DailyNote>> = habitRepository.allDailyNotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Selected date for calendar detail view (default to today)
    private val _selectedCalendarDate = MutableStateFlow(getTodayDateString())
    val selectedCalendarDate: StateFlow<String> = _selectedCalendarDate.asStateFlow()

    // Auth screen states
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            habitRepository.refreshAllStreaks()
            // Ensure we have a default session initialized
            userRepository.getSession()
        }
    }

    // Helper functions
    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun selectCalendarDate(date: String) {
        _selectedCalendarDate.value = date
    }

    // Authentication Actions
    fun login(email: String, password: String, isSignup: Boolean, name: String = "") {
        viewModelScope.launch {
            if (email.isBlank() || password.isBlank() || (isSignup && name.isBlank())) {
                _authError.value = "Please fill in all details."
                return@launch
            }
            if (password.length < 6) {
                _authError.value = "Password must be at least 6 characters."
                return@launch
            }
            _isLoading.value = true
            _authError.value = null
            try {
                if (isSignup) {
                    userRepository.signupWithEmail(email, name)
                } else {
                    userRepository.loginWithEmail(email, name)
                }
            } catch (e: Exception) {
                _authError.value = e.localizedMessage ?: "Authenticating failed."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loginAsGuest() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                userRepository.loginAsGuest()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signInWithGoogle() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                userRepository.signInWithGoogle()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
        }
    }

    // Settings modifications
    fun updateThemeMode(mode: String) {
        viewModelScope.launch {
            userRepository.updateTheme(mode)
        }
    }

    fun updateNotifications(enabled: Boolean, soundEnabled: Boolean) {
        viewModelScope.launch {
            userRepository.updateNotifications(enabled, soundEnabled)
        }
    }

    // Habit management
    fun createHabit(
        title: String,
        description: String,
        iconName: String,
        colorHex: String,
        time: String?,
        frequency: String,
        customDays: String,
        goalType: String,
        goalValue: Float,
        goalUnit: String
    ) {
        viewModelScope.launch {
            val habit = Habit(
                title = title,
                description = description,
                iconName = iconName,
                colorHex = colorHex,
                notificationTime = time,
                frequencyType = frequency,
                customDays = customDays,
                goalType = goalType,
                goalValue = goalValue,
                goalUnit = goalUnit
            )
            habitRepository.insertHabit(habit)
        }
    }

    fun deleteHabitById(habit: Habit) {
        viewModelScope.launch {
            habitRepository.deleteHabit(habit)
        }
    }

    // Toggle daily completion
    fun toggleHabitCompletion(habitId: Int, date: String) {
        viewModelScope.launch {
            habitRepository.toggleHabitCompletion(habitId, date)
        }
    }

    // Save notes
    fun saveDailyJournal(date: String, noteText: String, mood: String, reflectiontext: String) {
        viewModelScope.launch {
            val dailyNote = DailyNote(
                date = date,
                note = noteText,
                moodEmoji = mood,
                reflection = reflectiontext
            )
            habitRepository.saveDailyNote(dailyNote)
        }
    }

    // Analytics Calculation Helper Methods
    val dashboardProgress: StateFlow<Float> = combine(habits, completionLogs) { habitList, logs ->
        val today = getTodayDateString()
        val relevantHabits = habitList.filter { isHabitApplicableForDate(it, today) }
        if (relevantHabits.isEmpty()) return@combine 0f
        
        val todayLogs = logs.filter { it.completedDate == today }
        val completedCount = relevantHabits.count { habit ->
            todayLogs.any { log -> log.habitId == habit.id }
        }
        completedCount.toFloat() / relevantHabits.size.toFloat()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val currentTotalStreak: StateFlow<Int> = habits.map { habitList ->
        if (habitList.isEmpty()) 0 else habitList.maxOf { it.currentStreak }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val bestPerformingHabit: StateFlow<Habit?> = habits.map { habitList ->
        if (habitList.isEmpty()) null else habitList.maxByOrNull { it.longestStreak }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun isHabitApplicableForDate(habit: Habit, dateStr: String): Boolean {
        if (habit.isArchived) return false
        if (habit.frequencyType == "Daily") return true
        
        // Custom days logic, e.g., habit.customDays = "Mon,Wed,Fri"
        val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = df.parse(dateStr) ?: return true
        val calendar = Calendar.getInstance().apply { time = date }
        
        val dayOfWeekName = when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "Sun"
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            else -> ""
        }
        
        if (habit.frequencyType == "Weekly") {
            // Suppose weekly means once a week, or we check custom day selection
            return true
        }
        
        return habit.customDays.contains(dayOfWeekName, ignoreCase = true)
    }
}
