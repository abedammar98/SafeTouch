package com.yazan.safetouch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchDeepBlue

@Composable
fun SafeTouchBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .shadow(
                elevation = 2.dp,
                shape = CircleShape,
                ambientColor = SafeTouchBlue.copy(alpha = 0.12f),
                spotColor = SafeTouchBlue.copy(alpha = 0.12f)
            )
            .clip(CircleShape)
            .background(
                color = Color.White.copy(alpha = 0.92f)
            )
            .border(
                width = 1.dp,
                color = SafeTouchBlue.copy(alpha = 0.22f),
                shape = CircleShape
            )
    ) {
        Text(
            text = "←",
            modifier = Modifier.offset(y = (-1).dp),
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = SafeTouchDeepBlue,
            textAlign = TextAlign.Center
        )
    }
}