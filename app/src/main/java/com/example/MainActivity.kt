package com.example

import android.Manifest
import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.notifications.PrayerNotificationReceiver
import com.example.ui.navigation.NoorixAppShell
import com.example.ui.viewmodel.NoorixViewModel

private data class NotificationAdhanLaunch(
    val seq: Int = 0,
    val shouldOpen: Boolean = false,
    val openPrayerMode: Boolean = false,
    val prayerKey: String = "",
    val prayerTime: String = "",
    val actionRoute: String = ""
)

class MainActivity : ComponentActivity() {
    private var notificationLaunchState = mutableStateOf(NotificationAdhanLaunch())
    private var launchSeq = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory Step 1: Initialize Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        consumeAdhanIntent(intent)
        requestExactAlarmPermissionOnce()

        setContent {
            val viewModel: NoorixViewModel = viewModel()
            val pendingLaunch by notificationLaunchState
            NoorixRoot(
                viewModel = viewModel,
                notificationLaunch = pendingLaunch
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeAdhanIntent(intent)
    }

    private fun consumeAdhanIntent(intent: Intent?) {
        val playAdhan = intent?.getBooleanExtra(PrayerNotificationReceiver.EXTRA_PLAY_ADHAN, false) == true
        val openPrayerMode = intent?.getBooleanExtra(PrayerNotificationReceiver.EXTRA_OPEN_PRAYER_MODE, false) == true
        val prayerKey = intent?.getStringExtra(PrayerNotificationReceiver.EXTRA_PRAYER_KEY).orEmpty()
        val prayerTime = intent?.getStringExtra(PrayerNotificationReceiver.EXTRA_PRAYER_TIME).orEmpty()
        val actionRoute = intent?.getStringExtra(PrayerNotificationReceiver.EXTRA_ACTION_ROUTE).orEmpty()
        if (playAdhan || openPrayerMode || prayerKey.isNotBlank() || actionRoute.isNotBlank()) {
            setPrayerModeLockScreenFlags(enabled = openPrayerMode && prayerKey.isNotBlank())
            launchSeq += 1
            notificationLaunchState.value = NotificationAdhanLaunch(
                seq = launchSeq,
                shouldOpen = true,
                openPrayerMode = openPrayerMode,
                prayerKey = prayerKey,
                prayerTime = prayerTime,
                actionRoute = actionRoute
            )
        }
    }

    internal fun setPrayerModeLockScreenFlags(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            try {
                setShowWhenLocked(enabled)
                setTurnScreenOn(enabled)
            } catch (_: Exception) {
            }
        }
    }

    private fun requestExactAlarmPermissionOnce() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val prefs = getSharedPreferences(PREFS_EXACT_ALARM_PROMPT, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_EXACT_ALARM_ASKED, false)) return
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val canSchedule = try {
            alarmManager.canScheduleExactAlarms()
        } catch (_: Exception) {
            return
        }
        if (canSchedule) return
        try {
            val intent = Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            prefs.edit().putBoolean(KEY_EXACT_ALARM_ASKED, true).apply()
        } catch (_: Exception) {
        }
    }

    companion object {
        private const val PREFS_EXACT_ALARM_PROMPT = "noorix_exact_alarm_prompt"
        private const val KEY_EXACT_ALARM_ASKED = "exact_alarm_permission_asked"
    }
}

@Composable
private fun NoorixRoot(
    viewModel: NoorixViewModel,
    notificationLaunch: NotificationAdhanLaunch
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var canScheduleExactAlarms by remember {
        mutableStateOf(viewModel.canScheduleExactAlarms())
    }
    var isLocationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isLocationGranted = granted
        if (granted) {
            viewModel.detectDeviceLocation()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setPrayerNotificationsEnabled(granted)
    }

    var lastHandledLaunchSeq by remember { mutableIntStateOf(0) }
    LaunchedEffect(notificationLaunch.seq) {
        if (notificationLaunch.shouldOpen && notificationLaunch.seq > lastHandledLaunchSeq) {
            lastHandledLaunchSeq = notificationLaunch.seq
            viewModel.handleNotificationLaunch(
                prayerKey = notificationLaunch.prayerKey,
                prayerTime = notificationLaunch.prayerTime,
                openPrayerMode = notificationLaunch.openPrayerMode
            )
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.fullScreenAdhanState.collect { overlayState ->
            if (!overlayState.isVisible) {
                (context as? MainActivity)?.setPrayerModeLockScreenFlags(false)
            }
        }
    }

    // Re-evaluate prayer schedule & catch up on resume after device sleep
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isLocationGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                canScheduleExactAlarms = viewModel.canScheduleExactAlarms()
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Listen for system timezone, time, and date changes to keep prayer schedule accurate
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                viewModel.onSystemTimeOrTimezoneChanged()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
        }
    }

    val requestLocation: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        isLocationGranted = granted
        if (granted) {
            viewModel.detectDeviceLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val requestNotificationToggle: (Boolean) -> Unit = { enabled ->
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.setPrayerNotificationsEnabled(true)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            viewModel.setPrayerNotificationsEnabled(enabled)
        }
    }

    NoorixAppShell(
        viewModel = viewModel,
        isLocationGranted = isLocationGranted,
        canScheduleExactAlarms = canScheduleExactAlarms,
        onRequestLocation = requestLocation,
        onRequestNotificationToggle = requestNotificationToggle,
        notificationPermissionLauncher = notificationPermissionLauncher,
        showAnimatedSplash = true,
        pendingLaunchRoute = notificationLaunch.actionRoute.takeIf { it.isNotBlank() },
        pendingLaunchSeq = notificationLaunch.seq
    )
}
