package com.yazan.safetouch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yazan.safetouch.ui.theme.SafeTouchBlue
import com.yazan.safetouch.ui.theme.SafeTouchCyan

@Composable
fun SafeTouchBackground(
    content: @Composable () -> Unit
) {
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFF4FAFF),
            Color(0xFFEAF5FF),
            Color(0xFFF2F8FF)
        )
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
        ) {
            BackgroundDecoration()
            content()
        }
    }
}

@Composable
private fun BackgroundDecoration() {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(
                    x = 75.dp,
                    y = (-90).dp
                )
                .size(230.dp)
                .background(
                    color = SafeTouchCyan.copy(alpha = 0.08f),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(
                    x = (-90).dp,
                    y = 90.dp
                )
                .size(240.dp)
                .background(
                    color = SafeTouchBlue.copy(alpha = 0.06f),
                    shape = CircleShape
                )
        )
    }
}