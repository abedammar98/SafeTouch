package com.yazan.safetouch.ui.screens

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yazan.safetouch.ui.components.SafeTouchBackground
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchBodyText
import com.yazan.safetouch.ui.theme.SafeTouchBrightBlue
import com.yazan.safetouch.ui.theme.SafeTouchCyan
import com.yazan.safetouch.ui.theme.SafeTouchDarkText
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue
import com.yazan.safetouch.ui.theme.SafeTouchSuccess

@Composable
fun ProfileScreen(
    isGuest: Boolean = true,
    displayName: String? = null,
    email: String? = null,
    providerName: String? = null,
    accountStatus: String? = null,
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val resolvedDisplayName =
        displayName
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: if (isGuest) {
                "Guest User"
            } else {
                "SafeTouch User"
            }

    val resolvedEmail =
        email
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: if (isGuest) {
                "No account connected"
            } else {
                "Email unavailable"
            }

    val resolvedProviderName =
        providerName
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: if (isGuest) {
                "Guest"
            } else {
                "SafeTouch account"
            }

    val resolvedAccountStatus =
        accountStatus
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: if (isGuest) {
                "Guest mode"
            } else {
                "Signed in"
            }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(
                state = rememberScrollState()
            )
            .padding(
                horizontal = 20.dp,
                vertical = 24.dp
            )
    ) {
        ProfilePageHeader()

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        ProfileIdentityCard(
            isGuest = isGuest,
            displayName = resolvedDisplayName,
            email = resolvedEmail,
            accountStatus = resolvedAccountStatus
        )

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        ProfileSectionTitle(
            title = "Personal preferences"
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        ProfileSectionCard {
            ProfileInformationRow(
                label = "Language",
                value = "English"
            )

            ProfileDivider()

            ProfileInformationRow(
                label = "Time format",
                value = "12-hour"
            )

            ProfileDivider()

            ProfileInformationRow(
                label = "Daily overview",
                value = "Enabled"
            )
        }

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        ProfileSectionTitle(
            title = "Reminder preferences"
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        ProfileSectionCard {
            ProfileInformationRow(
                label = "Reminder schedule",
                value = "Managed in Reminders"
            )

            ProfileDivider()

            ProfileInformationRow(
                label = "Completion tracking",
                value = "Enabled"
            )

            ProfileDivider()

            ProfileInformationRow(
                label = "Smart suggestions",
                value = "Available"
            )
        }

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        ProfileSectionTitle(
            title = "Bracelet"
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        BraceletSummaryCard()

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        ProfileSectionTitle(
            title = "Privacy and data"
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        PrivacySummaryCard(
            isGuest = isGuest
        )

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        ProfileSectionTitle(
            title = "Account"
        )

        Spacer(
            modifier = Modifier.height(10.dp)
        )

        AccountActionsCard(
            isGuest = isGuest,
            providerName = resolvedProviderName,
            email = resolvedEmail,
            onSignOut = onSignOut
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text =
                if (isGuest) {
                    "You are using SafeTouch in guest mode. Profile and reminder data are currently kept locally."
                } else {
                    "Your SafeTouch authentication account is connected. Profile and reminder cloud storage will be added in a later step."
                },
            modifier = Modifier.fillMaxWidth(),
            color = SafeTouchBodyText,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )
    }
}

@Composable
private fun ProfilePageHeader() {
    Column {
        Text(
            text = "Profile",
            color = SafeTouchDeepBlue,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(
            text = "Manage your SafeTouch account, preferences, and connected care experience.",
            color = SafeTouchBodyText,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
    }
}

@Composable
private fun ProfileIdentityCard(
    isGuest: Boolean,
    displayName: String,
    email: String,
    accountStatus: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            color = SafeTouchBlue.copy(
                                alpha = 0.13f
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = createProfileInitials(
                            displayName = displayName,
                            isGuest = isGuest
                        ),
                        color = SafeTouchDeepBlue,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(
                    modifier = Modifier.size(16.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = displayName,
                        color = SafeTouchDarkText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = email,
                        color = SafeTouchBodyText,
                        fontSize = 14.sp
                    )

                    Spacer(
                        modifier = Modifier.height(9.dp)
                    )

                    ProfileStatusBadge(
                        text = accountStatus
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Text(
                text =
                    if (isGuest) {
                        "You are currently using SafeTouch without a connected account."
                    } else {
                        "Your profile is connected to your authenticated SafeTouch account."
                    },
                color = SafeTouchBodyText,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun ProfileStatusBadge(
    text: String
) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = SafeTouchCyan.copy(
            alpha = 0.18f
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(
                        color = SafeTouchSuccess,
                        shape = CircleShape
                    )
            )

            Spacer(
                modifier = Modifier.size(7.dp)
            )

            Text(
                text = text,
                color = SafeTouchDeepBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ProfileSectionTitle(
    title: String
) {
    Text(
        text = title,
        color = SafeTouchDeepBlue,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun ProfileSectionCard(
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 18.dp,
                vertical = 6.dp
            )
        ) {
            content()
        }
    }
}

@Composable
private fun ProfileInformationRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                vertical = 14.dp
            ),
        horizontalArrangement = Arrangement.spacedBy(
            16.dp
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = SafeTouchDarkText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = value,
            color = SafeTouchBodyText,
            fontSize = 13.sp,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun ProfileDivider() {
    HorizontalDivider(
        color = SafeTouchBlue.copy(
            alpha = 0.09f
        )
    )
}

@Composable
private fun BraceletSummaryCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = SafeTouchBrightBlue.copy(
                                alpha = 0.14f
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "B",
                        color = SafeTouchDeepBlue,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(
                    modifier = Modifier.size(13.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "SafeTouch Bracelet",
                        color = SafeTouchDarkText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(3.dp)
                    )

                    Text(
                        text = "Simulated connection",
                        color = SafeTouchBodyText,
                        fontSize = 13.sp
                    )
                }

                Text(
                    text = "Connected",
                    color = SafeTouchSuccess,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            ProfileInformationRow(
                label = "Device status",
                value = "Ready"
            )

            ProfileDivider()

            ProfileInformationRow(
                label = "Reminder sync",
                value = "Simulated"
            )
        }
    }
}

@Composable
private fun PrivacySummaryCard(
    isGuest: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text =
                    if (isGuest) {
                        "Your data stays local for now"
                    } else {
                        "Your account is authenticated"
                    },
                color = SafeTouchDarkText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(7.dp)
            )

            Text(
                text =
                    if (isGuest) {
                        "You are using SafeTouch as a guest. Profile and reminder cloud storage is not connected."
                    } else {
                        "Firebase Authentication is connected. Profile and reminder cloud storage has not been added yet."
                    },
                color = SafeTouchBodyText,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SafeTouchBlue.copy(
                    alpha = 0.07f
                )
            ) {
                Text(
                    text =
                        if (isGuest) {
                            "No authenticated Firebase account is connected to this guest session."
                        } else {
                            "Firebase currently handles authentication only. SafeTouch profile and reminder data are not yet stored in Firestore."
                        },
                    modifier = Modifier.padding(14.dp),
                    color = SafeTouchDeepBlue,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun AccountActionsCard(
    isGuest: Boolean,
    providerName: String,
    email: String,
    onSignOut: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            if (isGuest) {
                Text(
                    text = "Guest session",
                    color = SafeTouchDarkText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text = "You continued without signing in. No Firebase account is connected to this session.",
                    color = SafeTouchBodyText,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            } else {
                ProfileInformationRow(
                    label = "Signed in with",
                    value = providerName
                )

                ProfileDivider()

                ProfileInformationRow(
                    label = "Account",
                    value = email
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                Button(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD32F2F),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Sign out",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun createProfileInitials(
    displayName: String,
    isGuest: Boolean
): String {
    if (isGuest) {
        return "GU"
    }

    val nameParts =
        displayName
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }

    return when {
        nameParts.isEmpty() -> {
            "ST"
        }

        nameParts.size == 1 -> {
            nameParts
                .first()
                .take(2)
                .uppercase()
        }

        else -> {
            "${nameParts.first().first()}${nameParts.last().first()}"
                .uppercase()
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun ProfileScreenPreview() {
    SafeTouchBackground {
        ProfileScreen()
    }
}