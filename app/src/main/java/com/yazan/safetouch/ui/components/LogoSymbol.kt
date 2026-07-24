package com.yazan.safetouch.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.yazan.safetouch.R

@Composable
fun LogoSymbol(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(150.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.safe_touch_logo
            ),
            contentDescription = "Safe Touch logo",
            modifier = Modifier.size(130.dp),
            contentScale = ContentScale.Fit
        )
    }
}