package com.yazan.safetouch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yazan.safetouch.model.ReminderItem
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchBodyText
import com.yazan.safetouch.ui.theme.SafeTouchBrightBlue
import com.yazan.safetouch.ui.theme.SafeTouchDarkText
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue
import com.yazan.safetouch.ui.theme.SafeTouchSuccess
import com.yazan.safetouch.utils.ReminderOccurrence
import com.yazan.safetouch.utils.calculateTodayReminderProgress
import com.yazan.safetouch.utils.findNextReminderOccurrence
import com.yazan.safetouch.utils.formatOccurrenceLabel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private const val SHOWER_SUGGESTION_REMINDER_ID =
    "shower_suggestion"

@Composable
fun HomeDashboardContent(
    reminders: List<ReminderItem> = emptyList(),
    onAddReminder: () -> Unit = {},
    onViewSchedule: () -> Unit = {},
    onMarkReminderCompleted: (String) -> Unit = {},
    onUseSuggestion: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var currentTimeMillis by remember {
        mutableStateOf(
            System.currentTimeMillis()
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)

            currentTimeMillis =
                System.currentTimeMillis()
        }
    }

    val currentCalendar = remember(
        currentTimeMillis
    ) {
        Calendar.getInstance().apply {
            timeInMillis = currentTimeMillis
        }
    }

    val currentDate = remember(
        currentTimeMillis
    ) {
        Date(currentTimeMillis)
    }

    val greeting = remember(
        currentTimeMillis
    ) {
        when (
            currentCalendar.get(
                Calendar.HOUR_OF_DAY
            )
        ) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val formattedDate = remember(
        currentDate
    ) {
        SimpleDateFormat(
            "EEEE, MMMM d",
            Locale.ENGLISH
        ).format(currentDate)
    }

    val todayProgress = remember(
        reminders,
        currentTimeMillis
    ) {
        calculateTodayReminderProgress(
            reminders = reminders,
            now = currentCalendar
        )
    }

    val nextReminderOccurrence = remember(
        reminders,
        currentTimeMillis
    ) {
        findNextReminderOccurrence(
            reminders = reminders,
            now = currentCalendar
        )
    }

    val isSuggestionAlreadyAdded =
        reminders.any { reminder ->
            reminder.id ==
                    SHOWER_SUGGESTION_REMINDER_ID
        }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(
                horizontal = 24.dp,
                vertical = 24.dp
            )
    ) {
        Text(
            text = greeting,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = SafeTouchDeepBlue
        )

        Spacer(
            modifier = Modifier.height(5.dp)
        )

        Text(
            text = formattedDate,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = SafeTouchBodyText
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = "Here is your Safe Touch overview.",
            fontSize = 16.sp,
            color = SafeTouchDarkText
        )

        Spacer(
            modifier = Modifier.height(26.dp)
        )

        Text(
            text = "Your bracelet",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SafeTouchDarkText
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        ConnectedBraceletSummaryCard()

        Spacer(
            modifier = Modifier.height(26.dp)
        )

        Text(
            text = "Today's progress",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SafeTouchDarkText
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        TodayProgressCard(
            completedOccurrences =
                todayProgress.completedOccurrences,
            totalOccurrences =
                todayProgress.totalOccurrences
        )

        Spacer(
            modifier = Modifier.height(26.dp)
        )

        Text(
            text = "Next reminder",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SafeTouchDarkText
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        NextReminderCard(
            occurrence = nextReminderOccurrence,
            currentCalendar = currentCalendar,
            onMarkAsDone = {
                val reminderId =
                    nextReminderOccurrence
                        ?.reminder
                        ?.id

                if (reminderId != null) {
                    onMarkReminderCompleted(
                        reminderId
                    )
                }
            }
        )

        Spacer(
            modifier = Modifier.height(26.dp)
        )

        Text(
            text = "Quick actions",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SafeTouchDarkText
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        HomeQuickActionsSection(
            onAddReminder = onAddReminder,
            onViewSchedule = onViewSchedule
        )

        Spacer(
            modifier = Modifier.height(26.dp)
        )

        HomeUpcomingRemindersSection(
            reminders = reminders,
            currentCalendar = currentCalendar
        )

        Spacer(
            modifier = Modifier.height(26.dp)
        )

        HomeSmartSuggestionSection(
            isSuggestionAlreadyAdded =
                isSuggestionAlreadyAdded,
            onUseSuggestion =
                onUseSuggestion
        )

        Spacer(
            modifier = Modifier.height(28.dp)
        )
    }
}

@Composable
private fun ConnectedBraceletSummaryCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                Color.White.copy(
                    alpha = 0.95f
                )
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SafeTouchSuccess.copy(
                alpha = 0.18f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(
                            brush =
                                Brush.linearGradient(
                                    colors = listOf(
                                        SafeTouchBlue,
                                        SafeTouchBrightBlue
                                    )
                                ),
                            shape = CircleShape
                        ),
                    contentAlignment =
                        Alignment.Center
                ) {
                    Text(
                        text = "ST",
                        fontSize = 19.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 15.dp)
                ) {
                    Text(
                        text =
                            "Safe Touch Band",
                        fontSize = 18.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            SafeTouchDarkText
                    )

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    Text(
                        text =
                            "ST-01 • Ready for reminders",
                        fontSize = 13.sp,
                        color =
                            SafeTouchBodyText
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            color =
                                Color(0xFFE7F7F0),
                            shape =
                                RoundedCornerShape(
                                    50.dp
                                )
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        )
                ) {
                    Text(
                        text = "Connected",
                        fontSize = 11.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            SafeTouchSuccess
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(
                        12.dp
                    )
            ) {
                BraceletStatusBox(
                    modifier =
                        Modifier.weight(1f),
                    label = "Battery",
                    value = "82%"
                )

                BraceletStatusBox(
                    modifier =
                        Modifier.weight(1f),
                    label = "Signal",
                    value = "Strong"
                )
            }
        }
    }
}

@Composable
private fun BraceletStatusBox(
    modifier: Modifier,
    label: String,
    value: String
) {
    Box(
        modifier = modifier
            .background(
                color = Color(0xFFF0F7FD),
                shape =
                    RoundedCornerShape(
                        16.dp
                    )
            )
            .padding(
                horizontal = 14.dp,
                vertical = 14.dp
            )
    ) {
        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                color = SafeTouchBodyText
            )

            Spacer(
                modifier =
                    Modifier.height(4.dp)
            )

            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDeepBlue
            )
        }
    }
}

@Composable
private fun TodayProgressCard(
    completedOccurrences: Int,
    totalOccurrences: Int
) {
    val progressFraction =
        if (totalOccurrences > 0) {
            (
                    completedOccurrences.toFloat() /
                            totalOccurrences.toFloat()
                    ).coerceIn(
                    minimumValue = 0f,
                    maximumValue = 1f
                )
        } else {
            0f
        }

    val progressPercentage =
        (progressFraction * 100).toInt()

    val progressMessage = when {
        totalOccurrences == 0 -> {
            "No timed reminders are scheduled for today."
        }

        completedOccurrences >=
                totalOccurrences -> {
            "You completed every reminder occurrence today."
        }

        completedOccurrences == 0 -> {
            "Your first reminder is ready when you are."
        }

        else -> {
            "You are making great progress today."
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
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
            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {
                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {
                    Text(
                        text =
                            "$completedOccurrences of $totalOccurrences completed",
                        fontSize = 18.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            SafeTouchDarkText
                    )

                    Spacer(
                        modifier =
                            Modifier.height(5.dp)
                    )

                    Text(
                        text = progressMessage,
                        fontSize = 14.sp,
                        color =
                            SafeTouchBodyText
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            color =
                                SafeTouchBlue.copy(
                                    alpha = 0.11f
                                ),
                            shape =
                                RoundedCornerShape(
                                    50.dp
                                )
                        )
                        .padding(
                            horizontal = 12.dp,
                            vertical = 7.dp
                        )
                ) {
                    Text(
                        text =
                            "$progressPercentage%",
                        fontSize = 14.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            SafeTouchDeepBlue
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(
                        color =
                            Color(0xFFE3EEF7),
                        shape =
                            RoundedCornerShape(
                                50.dp
                            )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(
                            progressFraction
                        )
                        .height(12.dp)
                        .background(
                            brush =
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        SafeTouchBlue,
                                        SafeTouchBrightBlue
                                    )
                                ),
                            shape =
                                RoundedCornerShape(
                                    50.dp
                                )
                        )
                )
            }
        }
    }
}

@Composable
private fun NextReminderCard(
    occurrence: ReminderOccurrence?,
    currentCalendar: Calendar,
    onMarkAsDone: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                Color.White.copy(
                    alpha = 0.95f
                )
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SafeTouchBlue.copy(
                alpha = 0.14f
            )
        )
    ) {
        if (occurrence == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            color =
                                Color(0xFFE7F7F0),
                            shape = CircleShape
                        ),
                    contentAlignment =
                        Alignment.Center
                ) {
                    Text(
                        text = "✓",
                        fontSize = 23.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            SafeTouchSuccess
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(14.dp)
                )

                Text(
                    text =
                        "No upcoming reminders",
                    fontSize = 18.sp,
                    fontWeight =
                        FontWeight.Bold,
                    color =
                        SafeTouchDarkText,
                    textAlign =
                        TextAlign.Center
                )

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                Text(
                    text =
                        "You are all caught up for now.",
                    fontSize = 13.sp,
                    color =
                        SafeTouchBodyText,
                    textAlign =
                        TextAlign.Center
                )
            }

            return@Card
        }

        val reminder = occurrence.reminder

        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            color =
                                SafeTouchBlue.copy(
                                    alpha = 0.11f
                                ),
                            shape = CircleShape
                        ),
                    contentAlignment =
                        Alignment.Center
                ) {
                    Text(
                        text =
                            reminder.badgeText,
                        fontSize =
                            if (
                                reminder.badgeText
                                    .length > 2
                            ) {
                                11.sp
                            } else {
                                15.sp
                            },
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            SafeTouchDeepBlue
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 15.dp)
                ) {
                    Text(
                        text = reminder.title,
                        fontSize = 18.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            SafeTouchDarkText
                    )

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    Text(
                        text =
                            reminder.description,
                        fontSize = 13.sp,
                        color =
                            SafeTouchBodyText,
                        lineHeight = 18.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            color =
                                Color(0xFFF0F7FD),
                            shape =
                                RoundedCornerShape(
                                    50.dp
                                )
                        )
                        .padding(
                            horizontal = 11.dp,
                            vertical = 7.dp
                        ),
                    contentAlignment =
                        Alignment.Center
                ) {
                    Text(
                        text =
                            formatOccurrenceLabel(
                                occurrence =
                                    occurrence,
                                now =
                                    currentCalendar
                            ),
                        fontSize = 12.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            SafeTouchDeepBlue,
                        textAlign =
                            TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )

            Button(
                onClick = onMarkAsDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape =
                    RoundedCornerShape(
                        16.dp
                    ),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            SafeTouchDeepBlue,
                        contentColor =
                            Color.White
                    )
            ) {
                Text(
                    text = "Mark as done",
                    fontSize = 15.sp,
                    fontWeight =
                        FontWeight.Bold
                )
            }
        }
    }
}