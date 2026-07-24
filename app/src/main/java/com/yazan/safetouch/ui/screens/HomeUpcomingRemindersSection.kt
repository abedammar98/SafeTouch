package com.yazan.safetouch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yazan.safetouch.model.ReminderItem
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchBodyText
import com.yazan.safetouch.ui.theme.SafeTouchDarkText
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue
import com.yazan.safetouch.utils.findUpcomingReminderOccurrences
import com.yazan.safetouch.utils.formatOccurrenceLabel
import java.util.Calendar

@Composable
fun HomeUpcomingRemindersSection(
    reminders: List<ReminderItem>? = null,
    currentCalendar: Calendar = Calendar.getInstance(),
    modifier: Modifier = Modifier
) {
    /*
     * The first occurrence is already displayed in the
     * "Next reminder" card.
     *
     * We request four occurrences, remove the first one,
     * and display the following three.
     */
    val upcomingOccurrences = reminders
        ?.let { reminderList ->
            findUpcomingReminderOccurrences(
                reminders = reminderList,
                limit = 4,
                now = currentCalendar
            )
        }
        ?.drop(1)
        ?.take(3)
        .orEmpty()

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Upcoming reminders",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SafeTouchDarkText
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(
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
            when {
                /*
                 * Temporary fallback while HomeDashboardContent
                 * is still calling this section without reminders.
                 */
                reminders == null -> {
                    LegacyUpcomingRemindersContent()
                }

                upcomingOccurrences.isEmpty() -> {
                    EmptyUpcomingRemindersContent()
                }

                else -> {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = 18.dp,
                            vertical = 8.dp
                        )
                    ) {
                        upcomingOccurrences.forEachIndexed {
                                index,
                                occurrence ->

                            UpcomingReminderRow(
                                badgeText =
                                    occurrence.reminder.badgeText,
                                title =
                                    occurrence.reminder.title,
                                description =
                                    occurrence.reminder.description,
                                timeText =
                                    formatOccurrenceLabel(
                                        occurrence = occurrence,
                                        now = currentCalendar
                                    )
                            )

                            if (
                                index <
                                upcomingOccurrences.lastIndex
                            ) {
                                ReminderSeparator()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegacyUpcomingRemindersContent() {
    Column(
        modifier = Modifier.padding(
            horizontal = 18.dp,
            vertical = 8.dp
        )
    ) {
        UpcomingReminderRow(
            badgeText = "W",
            title = "Drink water",
            description = "Stay hydrated throughout the evening.",
            timeText = "9:15 PM"
        )

        ReminderSeparator()

        UpcomingReminderRow(
            badgeText = "T",
            title = "Brush teeth",
            description = "Complete your nighttime dental routine.",
            timeText = "10:00 PM"
        )

        ReminderSeparator()

        UpcomingReminderRow(
            badgeText = "M",
            title = "Morning medicine",
            description = "Take your scheduled morning medicine.",
            timeText = "Tomorrow\n8:00 AM"
        )
    }
}

@Composable
private fun EmptyUpcomingRemindersContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 24.dp,
                vertical = 30.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(
                    color = SafeTouchBlue.copy(
                        alpha = 0.10f
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✓",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDeepBlue
            )
        }

        Spacer(modifier = Modifier.height(13.dp))

        Text(
            text = "No more upcoming reminders",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = SafeTouchDarkText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "You have nothing else scheduled after your next reminder.",
            fontSize = 13.sp,
            color = SafeTouchBodyText,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun UpcomingReminderRow(
    badgeText: String,
    title: String,
    description: String,
    timeText: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = SafeTouchBlue.copy(
                        alpha = 0.12f
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeText,
                fontSize = if (badgeText.length > 2) {
                    11.sp
                } else {
                    17.sp
                },
                fontWeight = FontWeight.Bold,
                color = SafeTouchDeepBlue
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(
                    start = 14.dp,
                    end = 10.dp
                )
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDarkText
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                fontSize = 12.sp,
                color = SafeTouchBodyText,
                lineHeight = 17.sp
            )
        }

        Box(
            modifier = Modifier
                .background(
                    color = Color(0xFFF0F7FD),
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(
                    horizontal = 10.dp,
                    vertical = 7.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = timeText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDeepBlue,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun ReminderSeparator() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                color = SafeTouchBlue.copy(
                    alpha = 0.09f
                )
            )
    )
}