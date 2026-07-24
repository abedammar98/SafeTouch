package com.yazan.safetouch.navigation

import androidx.annotation.DrawableRes
import com.yazan.safetouch.R

enum class DashboardTab(
    val title: String,
    @DrawableRes val iconResource: Int
) {
    HOME(
        title = "Home",
        iconResource = R.drawable.ic_home
    ),

    REMINDERS(
        title = "Reminders",
        iconResource = R.drawable.ic_reminders
    ),

    BRACELET(
        title = "Bracelet",
        iconResource = R.drawable.ic_bracelet
    ),

    PROFILE(
        title = "Profile",
        iconResource = R.drawable.ic_profile
    )
}