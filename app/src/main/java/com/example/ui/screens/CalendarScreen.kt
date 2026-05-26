package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.data.model.Habit
import com.example.data.model.CompletionLog
import com.example.ui.viewmodel.HabitViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarScreen(
    viewModel: HabitViewModel,
    modifier: Modifier = Modifier
) {
    val habits by viewModel.habits.collectAsState()
    val logs by viewModel.completionLogs.collectAsState()
    val selectedDate by viewModel.selectedCalendarDate.collectAsState()

    var calendarMonth by remember { mutableStateOf(Calendar.getInstance()) }
    val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }

    // Generate days of the selected month
    val daysInMonth = remember(calendarMonth, logs) {
        val daysList = ArrayList<CalendarDayModel>()
        val tempCal = calendarMonth.clone() as Calendar
        tempCal.set(Calendar.DAY_OF_MONTH, 1)
        val maxDays = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val monthStr = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(tempCal.time)

        for (i in 1..maxDays) {
            val dateStr = String.format(Locale.getDefault(), "%s-%02d", monthStr, i)
            val dayLogs = logs.filter { it.completedDate == dateStr }
            val completedCount = dayLogs.size
            daysList.add(
                CalendarDayModel(
                    dateString = dateStr,
                    dayNumber = i,
                    completedCount = completedCount,
                    logsOnDay = dayLogs
                )
            )
        }
        daysList
    }

    val monthlyCompletionPercentage = remember(daysInMonth, habits) {
        if (daysInMonth.isEmpty() || habits.isEmpty()) 0
        else {
            val totalPossiblecompletions = daysInMonth.size * habits.size
            val actualCompletions = daysInMonth.sumOf { it.completedCount }
            ((actualCompletions.toFloat() / totalPossiblecompletions.toFloat()) * 100).toInt()
        }
    }

    // Load completed habits of selected date
    val habitsCompletedOnSelectedDate = remember(selectedDate, habits, logs) {
        val selectedLogs = logs.filter { it.completedDate == selectedDate }
        habits.filter { habit -> selectedLogs.any { it.habitId == habit.id } }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper month navigation
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    val cloned = calendarMonth.clone() as Calendar
                    cloned.add(Calendar.MONTH, -1)
                    calendarMonth = cloned
                }) {
                    Icon(Icons.Default.ChevronLeft, "Previous month")
                }

                Text(
                    text = monthYearFormat.format(calendarMonth.time),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                IconButton(onClick = {
                    val cloned = calendarMonth.clone() as Calendar
                    cloned.add(Calendar.MONTH, 1)
                    calendarMonth = cloned
                }) {
                    Icon(Icons.Default.ChevronRight, "Next month")
                }
            }
        }

        // Monthly Stats Row
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Monthly Completion",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$monthlyCompletionPercentage% of goals met",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Check", tint = Color.White)
                }
            }
        }

        // GitHub-style contribution grid label
        Text(
            text = "Consistency Map",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // contribution Grid Row (GitHub-style)
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Weeks Layout Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .testTag("contribution_grid")
                ) {
                    items(daysInMonth) { day ->
                        val isSel = day.dateString == selectedDate
                        val colorIntensity = getContributionColor(day.completedCount, habits.size)
                        
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(colorIntensity)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { viewModel.selectCalendarDate(day.dateString) }
                                .testTag("contrib_day_${day.dayNumber}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.dayNumber.toString(),
                                fontSize = 11.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Small legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Missed ", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Box(modifier = Modifier.size(10.dp).background(Color(0xFF2C2B30)).clip(RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(modifier = Modifier.size(10.dp).background(Color(0xFF4C3E72)).clip(RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(modifier = Modifier.size(10.dp).background(Color(0xFF7C62C0)).clip(RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(modifier = Modifier.size(10.dp).background(Color(0xFFD0BCFF)).clip(RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(" Completed", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        }

        // Daily completed sub-tasks detail pane
        Text(
            text = "Details on ${selectedDate.substringAfter("-")}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("selected_day_details_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            if (habitsCompletedOnSelectedDate.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "No tasks completed",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No habits checked-in on this date.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(habitsCompletedOnSelectedDate) { habit ->
                        val hColor = try {
                            Color(android.graphics.Color.parseColor(habit.colorHex))
                        } catch (e: Exception) {
                            PrimaryDark
                        }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(hColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = getIconVector(habit.iconName),
                                contentDescription = habit.iconName,
                                tint = hColor,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = habit.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

// Visual contribution intensity map
fun getContributionColor(count: Int, total: Int): Color {
    if (count == 0 || total == 0) return Color(0xFF2C2B30) // Obsidian Grey
    val percentage = count.toFloat() / total.toFloat()
    return when {
        percentage <= 0.34f -> Color(0xFF4C3E72) // Muted deep purple
        percentage <= 0.67f -> Color(0xFF7C62C0) // Medium violet/lavender
        else -> Color(0xFFD0BCFF) // Bold Lavender
    }
}

data class CalendarDayModel(
    val dateString: String,
    val dayNumber: Int,
    val completedCount: Int,
    val logsOnDay: List<CompletionLog>
)
