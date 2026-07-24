package com.yazan.safetouch.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yazan.safetouch.model.ReminderDay
import com.yazan.safetouch.model.ReminderItem
import com.yazan.safetouch.ui.components.SafeTouchBackButton
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchBodyText
import com.yazan.safetouch.ui.theme.SafeTouchDarkText
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue
import java.util.Calendar
import java.util.Locale

private data class ReminderDayOption(
    val key: String,
    val label: String,
    val reminderDay: ReminderDay
)

private val reminderDayOptions = listOf(
    ReminderDayOption(
        key = "MON",
        label = "Mon",
        reminderDay = ReminderDay.MONDAY
    ),
    ReminderDayOption(
        key = "TUE",
        label = "Tue",
        reminderDay = ReminderDay.TUESDAY
    ),
    ReminderDayOption(
        key = "WED",
        label = "Wed",
        reminderDay = ReminderDay.WEDNESDAY
    ),
    ReminderDayOption(
        key = "THU",
        label = "Thu",
        reminderDay = ReminderDay.THURSDAY
    ),
    ReminderDayOption(
        key = "FRI",
        label = "Fri",
        reminderDay = ReminderDay.FRIDAY
    ),
    ReminderDayOption(
        key = "SAT",
        label = "Sat",
        reminderDay = ReminderDay.SATURDAY
    ),
    ReminderDayOption(
        key = "SUN",
        label = "Sun",
        reminderDay = ReminderDay.SUNDAY
    )
)

@Composable
fun AddReminderScreen(
    onBack: () -> Unit,
    onSaveReminder: (
        title: String,
        selectedDays: List<String>,
        hour: Int,
        minute: Int
    ) -> Unit,
    initialReminder: ReminderItem? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val currentTime = remember {
        Calendar.getInstance()
    }

    val initialScheduledTime =
        initialReminder
            ?.scheduledTimes
            ?.firstOrNull()

    val initialSelectedDayKeysText = remember(
        initialReminder?.id
    ) {
        if (initialReminder == null) {
            reminderDayOptions.joinToString(
                separator = ","
            ) { option ->
                option.key
            }
        } else {
            reminderDayOptions
                .filter { option ->
                    option.reminderDay in initialReminder.activeDays
                }
                .joinToString(
                    separator = ","
                ) { option ->
                    option.key
                }
        }
    }

    var reminderTitle by rememberSaveable(
        initialReminder?.id
    ) {
        mutableStateOf(
            initialReminder?.title.orEmpty()
        )
    }

    var selectedDayKeysText by rememberSaveable(
        initialReminder?.id
    ) {
        mutableStateOf(
            initialSelectedDayKeysText
        )
    }

    var selectedHour by rememberSaveable(
        initialReminder?.id
    ) {
        mutableIntStateOf(
            initialScheduledTime?.hour
                ?: currentTime.get(
                    Calendar.HOUR_OF_DAY
                )
        )
    }

    var selectedMinute by rememberSaveable(
        initialReminder?.id
    ) {
        mutableIntStateOf(
            initialScheduledTime?.minute
                ?: currentTime.get(
                    Calendar.MINUTE
                )
        )
    }

    val isEditing = initialReminder != null

    val selectedDayKeys = remember(
        selectedDayKeysText
    ) {
        if (selectedDayKeysText.isBlank()) {
            emptySet()
        } else {
            selectedDayKeysText
                .split(",")
                .filter { key ->
                    key.isNotBlank()
                }
                .toSet()
        }
    }

    val selectedDayLabels = reminderDayOptions
        .filter { option ->
            option.key in selectedDayKeys
        }
        .map { option ->
            option.label
        }

    val repeatSummary = when {
        selectedDayKeys.size ==
                reminderDayOptions.size -> {
            "Every day"
        }

        selectedDayKeys == setOf(
            "MON",
            "TUE",
            "WED",
            "THU",
            "FRI"
        ) -> {
            "Weekdays"
        }

        selectedDayKeys == setOf(
            "SAT",
            "SUN"
        ) -> {
            "Weekends"
        }

        selectedDayLabels.isEmpty() -> {
            "Select at least one day"
        }

        else -> {
            selectedDayLabels.joinToString(
                separator = ", "
            )
        }
    }

    val formattedTime = formatReminderFormTime(
        hour = selectedHour,
        minute = selectedMinute
    )

    val canSaveReminder =
        reminderTitle.isNotBlank() &&
                selectedDayKeys.isNotEmpty()

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            selectedHour = hour
            selectedMinute = minute
        },
        selectedHour,
        selectedMinute,
        false
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing
            )
            .verticalScroll(
                rememberScrollState()
            )
            .padding(
                horizontal = 24.dp,
                vertical = 20.dp
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            SafeTouchBackButton(
                onClick = onBack
            )

            Text(
                text = if (isEditing) {
                    "Edit Reminder"
                } else {
                    "Add Reminder"
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 48.dp),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDeepBlue,
                textAlign = TextAlign.Center
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(
            text = if (isEditing) {
                "Update this reminder to better fit your routine."
            } else {
                "Create a reminder that fits your personal routine."
            },
            fontSize = 15.sp,
            color = SafeTouchBodyText,
            lineHeight = 21.sp
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        ReminderFormCard(
            title = "Reminder details"
        ) {
            Text(
                text = "Reminder name",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDarkText
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            OutlinedTextField(
                value = reminderTitle,
                onValueChange = { newTitle ->
                    reminderTitle = newTitle
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "For example: Take vitamins"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedTextColor =
                            SafeTouchDarkText,
                        unfocusedTextColor =
                            SafeTouchDarkText,
                        focusedContainerColor =
                            Color.White,
                        unfocusedContainerColor =
                            Color.White,
                        focusedPlaceholderColor =
                            SafeTouchBodyText,
                        unfocusedPlaceholderColor =
                            SafeTouchBodyText,
                        focusedBorderColor =
                            SafeTouchBlue,
                        unfocusedBorderColor =
                            SafeTouchBlue.copy(
                                alpha = 0.25f
                            ),
                        cursorColor =
                            SafeTouchDeepBlue
                    )
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        ReminderFormCard(
            title = "Repeat days"
        ) {
            Text(
                text = "Choose when this reminder should repeat.",
                fontSize = 13.sp,
                color = SafeTouchBodyText,
                lineHeight = 19.sp
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                reminderDayOptions
                    .take(4)
                    .forEach { option ->
                        ReminderDayButton(
                            label = option.label,
                            isSelected =
                                option.key in
                                        selectedDayKeys,
                            onClick = {
                                selectedDayKeysText =
                                    toggleSelectedDay(
                                        currentSelection =
                                            selectedDayKeys,
                                        dayKey =
                                            option.key
                                    )
                            },
                            modifier =
                                Modifier.weight(1f)
                        )
                    }
            }

            Spacer(
                modifier = Modifier.height(9.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                reminderDayOptions
                    .drop(4)
                    .forEach { option ->
                        ReminderDayButton(
                            label = option.label,
                            isSelected =
                                option.key in
                                        selectedDayKeys,
                            onClick = {
                                selectedDayKeysText =
                                    toggleSelectedDay(
                                        currentSelection =
                                            selectedDayKeys,
                                        dayKey =
                                            option.key
                                    )
                            },
                            modifier =
                                Modifier.weight(1f)
                        )
                    }

                Spacer(
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Text(
                text = repeatSummary,
                fontSize = 13.sp,
                fontWeight =
                    FontWeight.SemiBold,
                color =
                    if (selectedDayKeys.isEmpty()) {
                        SafeTouchBodyText
                    } else {
                        SafeTouchDeepBlue
                    }
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        ReminderFormCard(
            title = "Reminder time"
        ) {
            Text(
                text = "Choose the time the bracelet should display this reminder.",
                fontSize = 13.sp,
                color = SafeTouchBodyText,
                lineHeight = 19.sp
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            OutlinedButton(
                onClick = {
                    timePickerDialog.show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = SafeTouchBlue.copy(
                        alpha = 0.35f
                    )
                ),
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        contentColor =
                            SafeTouchDeepBlue
                    )
            ) {
                Text(
                    text = formattedTime,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(
            modifier = Modifier.height(22.dp)
        )

        Button(
            onClick = {
                onSaveReminder(
                    reminderTitle.trim(),
                    selectedDayLabels,
                    selectedHour,
                    selectedMinute
                )
            },
            enabled = canSaveReminder,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor =
                    SafeTouchDeepBlue,
                contentColor = Color.White,
                disabledContainerColor =
                    SafeTouchBlue.copy(
                        alpha = 0.30f
                    ),
                disabledContentColor =
                    Color.White.copy(
                        alpha = 0.75f
                    )
            )
        ) {
            Text(
                text = if (isEditing) {
                    "Save Changes"
                } else {
                    "Save Reminder"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(28.dp)
        )
    }
}

@Composable
private fun ReminderFormCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                Color.White.copy(
                    alpha = 0.95f
                )
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SafeTouchBlue.copy(
                alpha = 0.12f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDarkText
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            content()
        }
    }
}

@Composable
private fun ReminderDayButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(46.dp)
            .background(
                color = if (isSelected) {
                    SafeTouchBlue
                } else {
                    Color(0xFFF0F7FD)
                },
                shape = RoundedCornerShape(14.dp)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) {
                    SafeTouchBlue
                } else {
                    SafeTouchBlue.copy(
                        alpha = 0.18f
                    )
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) {
                Color.White
            } else {
                SafeTouchDeepBlue
            }
        )
    }
}

private fun toggleSelectedDay(
    currentSelection: Set<String>,
    dayKey: String
): String {
    val updatedSelection =
        if (dayKey in currentSelection) {
            currentSelection - dayKey
        } else {
            currentSelection + dayKey
        }

    return reminderDayOptions
        .filter { option ->
            option.key in updatedSelection
        }
        .joinToString(
            separator = ","
        ) { option ->
            option.key
        }
}

private fun formatReminderFormTime(
    hour: Int,
    minute: Int
): String {
    val period = if (hour >= 12) {
        "PM"
    } else {
        "AM"
    }

    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }

    return String.format(
        Locale.ENGLISH,
        "%d:%02d %s",
        displayHour,
        minute,
        period
    )
}