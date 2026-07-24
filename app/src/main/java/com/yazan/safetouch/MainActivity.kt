package com.yazan.safetouch

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.yazan.safetouch.notifications.canScheduleExactSafeTouchAlarms
import com.yazan.safetouch.notifications.createSafeTouchNotificationChannels
import com.yazan.safetouch.notifications.showSafeTouchTestNotification
import com.yazan.safetouch.ui.screens.SafeTouchWelcomeScreen
import com.yazan.safetouch.ui.theme.SafeTouchTheme

class MainActivity : ComponentActivity() {

    private var exactAlarmSettingsRequested = false

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { permissionGranted ->
            if (permissionGranted) {
                showSafeTouchTestNotification(
                    context = this
                )

                requestExactAlarmAccessIfNeeded()
            }
        }

    private val exactAlarmAccessLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            // Exact-alarm access is checked in onResume()
            // after the user returns from system settings.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createSafeTouchNotificationChannels(
            context = this
        )

        enableEdgeToEdge()

        setContent {
            SafeTouchTheme {
                SafeTouchApp()
            }
        }

        requestNotificationPermissionOrContinue()
    }

    override fun onResume() {
        super.onResume()

        if (exactAlarmSettingsRequested) {
            exactAlarmSettingsRequested = false

            val exactAlarmAccessGranted =
                canScheduleExactSafeTouchAlarms(
                    context = this
                )

            val resultMessage =
                if (exactAlarmAccessGranted) {
                    "Exact reminder timing is enabled."
                } else {
                    "Exact reminder timing is still disabled."
                }

            Toast.makeText(
                this,
                resultMessage,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun requestNotificationPermissionOrContinue() {
        val notificationPermissionRequired =
            Build.VERSION.SDK_INT >=
                    Build.VERSION_CODES.TIRAMISU

        if (!notificationPermissionRequired) {
            showSafeTouchTestNotification(
                context = this
            )

            requestExactAlarmAccessIfNeeded()
            return
        }

        val notificationPermissionGranted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        if (notificationPermissionGranted) {
            showSafeTouchTestNotification(
                context = this
            )

            requestExactAlarmAccessIfNeeded()
        } else {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }

    private fun requestExactAlarmAccessIfNeeded() {
        if (
            Build.VERSION.SDK_INT <
            Build.VERSION_CODES.S
        ) {
            return
        }

        if (
            canScheduleExactSafeTouchAlarms(
                context = this
            )
        ) {
            return
        }

        val exactAlarmSettingsIntent =
            Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
            ).apply {
                data =
                    Uri.parse(
                        "package:$packageName"
                    )
            }

        try {
            exactAlarmSettingsRequested = true

            exactAlarmAccessLauncher.launch(
                exactAlarmSettingsIntent
            )
        } catch (_: ActivityNotFoundException) {
            exactAlarmSettingsRequested = false

            Toast.makeText(
                this,
                "The Alarms and reminders settings could not be opened.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun SafeTouchWelcomeScreenPreview() {
    SafeTouchTheme {
        SafeTouchWelcomeScreen(
            onGetStarted = {}
        )
    }
}