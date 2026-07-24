package com.yazan.safetouch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yazan.safetouch.ui.components.LogoSymbol
import com.yazan.safetouch.ui.components.SafeTouchBackButton
import com.yazan.safetouch.ui.components.SafeTouchBackground
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchBodyText
import com.yazan.safetouch.ui.theme.SafeTouchBrightBlue
import com.yazan.safetouch.ui.theme.SafeTouchDarkText
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue
import com.yazan.safetouch.ui.theme.SafeTouchSuccess
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun BraceletSetupScreen(
    onBack: () -> Unit,
    onContinueToDashboard: () -> Unit = {}
) {
    var deviceFound by rememberSaveable {
        mutableStateOf(false)
    }

    var isConnecting by rememberSaveable {
        mutableStateOf(false)
    }

    var isConnected by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        delay(1600.milliseconds)
        deviceFound = true
    }

    LaunchedEffect(isConnecting) {
        if (isConnecting) {
            delay(1400.milliseconds)
            isConnecting = false
            isConnected = true
        }
    }

    SafeTouchBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 24.dp,
                    vertical = 20.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SafeTouchBackButton(
                    onClick = onBack
                )

                Text(
                    text = "Bracelet Setup",
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 48.dp),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeTouchDarkText,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            LogoSymbol()

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (isConnected) {
                    "Your bracelet is connected"
                } else {
                    "Connect your Safe Touch bracelet"
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDeepBlue,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isConnected) {
                    "Safe Touch Band ST-01 is ready to receive your reminders."
                } else {
                    "Keep your bracelet nearby while Safe Touch searches for it."
                },
                modifier = Modifier.padding(horizontal = 8.dp),
                fontSize = 16.sp,
                color = SafeTouchBodyText,
                textAlign = TextAlign.Center,
                lineHeight = 23.sp
            )

            Spacer(modifier = Modifier.height(34.dp))

            when {
                isConnected -> {
                    ConnectedBraceletCard()

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = onContinueToDashboard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SafeTouchDeepBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Continue to Dashboard",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                !deviceFound -> {
                    SearchingCard()
                }

                else -> {
                    FoundBraceletCard(
                        isConnecting = isConnecting,
                        onConnect = {
                            isConnecting = true
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "This connection is simulated for the Safe Touch prototype.",
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 13.sp,
                color = SafeTouchBodyText.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SearchingCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.94f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SafeTouchBlue.copy(alpha = 0.10f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(54.dp),
                color = SafeTouchBlue,
                strokeWidth = 5.dp
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Searching for nearby devices",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDarkText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "This should only take a moment.",
                fontSize = 14.sp,
                color = SafeTouchBodyText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FoundBraceletCard(
    isConnecting: Boolean,
    onConnect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.94f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SafeTouchBlue.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    SafeTouchBlue,
                                    SafeTouchBrightBlue
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ST",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                ) {
                    Text(
                        text = "Safe Touch Band",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SafeTouchDarkText
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "ST-01 • Nearby",
                        fontSize = 14.sp,
                        color = SafeTouchBodyText
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            color = Color(0xFFE7F7F0),
                            shape = RoundedCornerShape(50.dp)
                        )
                        .padding(
                            horizontal = 11.dp,
                            vertical = 7.dp
                        )
                ) {
                    Text(
                        text = "Found",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SafeTouchSuccess
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onConnect,
                enabled = !isConnecting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SafeTouchDeepBlue,
                    contentColor = Color.White,
                    disabledContainerColor = SafeTouchBlue.copy(alpha = 0.55f),
                    disabledContentColor = Color.White
                )
            ) {
                if (isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 3.dp
                    )

                    Spacer(modifier = Modifier.size(10.dp))

                    Text(
                        text = "Connecting...",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "Connect Bracelet",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectedBraceletCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = SafeTouchSuccess.copy(alpha = 0.18f)
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    SafeTouchBlue,
                                    SafeTouchBrightBlue
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ST",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                ) {
                    Text(
                        text = "Safe Touch Band",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SafeTouchDarkText
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "ST-01",
                        fontSize = 14.sp,
                        color = SafeTouchBodyText
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            color = Color(0xFFE7F7F0),
                            shape = RoundedCornerShape(50.dp)
                        )
                        .padding(
                            horizontal = 11.dp,
                            vertical = 7.dp
                        )
                ) {
                    Text(
                        text = "Connected",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SafeTouchSuccess
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BraceletInfoBox(
                    modifier = Modifier.weight(1f),
                    label = "Battery",
                    value = "82%"
                )

                BraceletInfoBox(
                    modifier = Modifier.weight(1f),
                    label = "Signal",
                    value = "Strong"
                )
            }
        }
    }
}

@Composable
private fun BraceletInfoBox(
    modifier: Modifier,
    label: String,
    value: String
) {
    Box(
        modifier = modifier
            .background(
                color = Color(0xFFF0F7FD),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(
                horizontal = 14.dp,
                vertical = 16.dp
            )
    ) {
        Column {
            Text(
                text = label,
                fontSize = 13.sp,
                color = SafeTouchBodyText
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SafeTouchDeepBlue
            )
        }
    }
}