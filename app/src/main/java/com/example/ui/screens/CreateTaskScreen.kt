package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.HabitViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    viewModel: HabitViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("gym") }
    var selectedColor by remember { mutableStateOf("#3B82F6") } // Blue default
    var reminderTime by remember { mutableStateOf<String?>("08:00 AM") }
    var isReminderChecked by remember { mutableStateOf(true) }

    var frequencyType by remember { mutableStateOf("Daily") } // "Daily", "Custom"
    var selectedDays = remember { mutableStateListOf("Mon", "Wed", "Fri") }

    var isNumericGoal by remember { mutableStateOf(false) }
    var goalValue by remember { mutableStateOf("8") }
    var goalUnit by remember { mutableStateOf("cups") }

    val iconsPreset = listOf("gym", "book", "water", "code", "meditate", "star", "sleep", "smoke")
    val colorsPreset = listOf("#3B82F6", "#8B5CF6", "#10B981", "#F59E0B", "#EF4444", "#EC4899")
    val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Habit", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("create_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Text Inputs
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Habit Title", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("e.g. Morning Workout, Read Books") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_title_input")
                )
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("Keep it clear and actionable") },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_desc_input")
                )
            }

            // 2. Icon Selection presets
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Icon", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    iconsPreset.forEach { iconName ->
                        val isSel = selectedIcon == iconName
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                )
                                .clickable { selectedIcon = iconName }
                                .testTag("icon_preset_$iconName"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = getIconVector(iconName),
                                contentDescription = iconName,
                                tint = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // 3. Color Selection presets
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Accent Color", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    colorsPreset.forEach { cHex ->
                        val col = Color(android.graphics.Color.parseColor(cHex))
                        val isSel = selectedColor == cHex
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(col)
                                .clickable { selectedColor = cHex }
                                .testTag("color_preset_$cHex"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSel) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Goal settings
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Goal Target", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Switch(
                        checked = isNumericGoal,
                        onCheckedChange = { isNumericGoal = it },
                        modifier = Modifier.testTag("goal_toggle_switch")
                    )
                }

                if (isNumericGoal) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = goalValue,
                            onValueChange = { goalValue = it },
                            label = { Text("Target Amount") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("goal_value_input")
                        )
                        OutlinedTextField(
                            value = goalUnit,
                            onValueChange = { goalUnit = it },
                            label = { Text("Unit (e.g., cups)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("goal_unit_input")
                        )
                    }
                }
            }

            // 5. Frequency Selection
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Frequency", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val types = listOf("Daily", "Custom")
                    types.forEach { t ->
                        val isSel = frequencyType == t
                        Button(
                            onClick = { frequencyType = t },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("frequency_type_tab_$t"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(t, color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                if (frequencyType == "Custom") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Select Days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDays.forEach { day ->
                            val isSel = selectedDays.contains(day)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable {
                                        if (isSel) selectedDays.remove(day) else selectedDays.add(day)
                                    }
                                    .testTag("day_picker_chip_$day"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    day.take(2),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // 6. Reminder Settings
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Reminder Alert", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Switch(
                        checked = isReminderChecked,
                        onCheckedChange = { isReminderChecked = it },
                        modifier = Modifier.testTag("reminder_toggle_switch")
                    )
                }

                if (isReminderChecked) {
                    OutlinedTextField(
                        value = reminderTime ?: "08:00 AM",
                        onValueChange = { reminderTime = it },
                        label = { Text("Reminder Time") },
                        leadingIcon = { Icon(Icons.Default.AccessTime, "Alarm clock") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_time_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 7. Save Habit
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.createHabit(
                            title = title,
                            description = description,
                            iconName = selectedIcon,
                            colorHex = selectedColor,
                            time = if (isReminderChecked) reminderTime else null,
                            frequency = frequencyType,
                            customDays = if (frequencyType == "Custom") selectedDays.joinToString(",") else "",
                            goalType = if (isNumericGoal) "Numeric" else "Completion",
                            goalValue = goalValue.toFloatOrNull() ?: 1.0f,
                            goalUnit = if (isNumericGoal) goalUnit else "times"
                        )
                        onNavigateBack()
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_habit_button"),
                enabled = title.isNotBlank()
            ) {
                Text("Save Habit", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color.White)
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
