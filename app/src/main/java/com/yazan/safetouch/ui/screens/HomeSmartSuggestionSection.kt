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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchBodyText
import com.yazan.safetouch.ui.theme.SafeTouchBrightBlue
import com.yazan.safetouch.ui.theme.SafeTouchDarkText
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue
import com.yazan.safetouch.ui.theme.SafeTouchSuccess

@Composable
fun HomeSmartSuggestionSection(
    isSuggestionAlreadyAdded: Boolean = false,
    onUseSuggestion: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var suggestionAppliedLocally by rememberSaveable {
        mutableStateOf(false)
    }

    val suggestionApplied =
        isSuggestionAlreadyAdded || suggestionAppliedLocally

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Smart suggestion",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = SafeTouchDarkText
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.95f)
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (suggestionApplied) {
                    SafeTouchSuccess.copy(alpha = 0.20f)
                } else {
                    SafeTouchBlue.copy(alpha = 0.14f)
                }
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
                            .size(52.dp)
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
                            text = "AI",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 15.dp)
                    ) {
                        Text(
                            text = if (suggestionApplied) {
                                "Suggestion added"
                            } else {
                                "A good time for your shower"
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = SafeTouchDarkText
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = if (suggestionApplied) {
                                "A shower reminder was added for 7:30 PM."
                            } else {
                                "Your evening routine looks less busy around 7:30 PM."
                            },
                            fontSize = 13.sp,
                            color = SafeTouchBodyText,
                            lineHeight = 18.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (suggestionApplied) {
                                    Color(0xFFE7F7F0)
                                } else {
                                    Color(0xFFF0F7FD)
                                },
                                shape = RoundedCornerShape(50.dp)
                            )
                            .padding(
                                horizontal = 11.dp,
                                vertical = 7.dp
                            )
                    ) {
                        Text(
                            text = if (suggestionApplied) {
                                "Added"
                            } else {
                                "7:30 PM"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (suggestionApplied) {
                                SafeTouchSuccess
                            } else {
                                SafeTouchDeepBlue
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        suggestionAppliedLocally = true
                        onUseSuggestion()
                    },
                    enabled = !suggestionApplied,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SafeTouchDeepBlue,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFE7F7F0),
                        disabledContentColor = SafeTouchSuccess
                    )
                ) {
                    Text(
                        text = if (suggestionApplied) {
                            "Suggestion applied"
                        } else {
                            "Use suggestion"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}