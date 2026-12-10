package com.example.fajralarm

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.PreferencesRepository
import com.example.ui.theme.NoorixTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Dedicated Lock-Screen Wake-Up Activity launched when NOORIX V6.2 Smart Fajr Alarm triggers
 * (either from background AlarmManager when screen is locked or from "Test Alarm Now").
 */
class FajrWakeUpActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        configureLockScreenWakeWindow()
        super.onCreate(savedInstanceState)

        val store = FajrAlarmStore(this)
        val initialRinging = store.loadActiveRingingState()
        val prefsRepo = PreferencesRepository(this)

        setContent {
            val ringingState by FajrAlarmStore.liveRingingState.collectAsStateWithLifecycle()
            val prefs by prefsRepo.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = UserPreferences()
            )
            val isArabic = prefs.language == AppLanguage.ARABIC
            val effectiveState = if (ringingState.isRinging) ringingState else initialRinging

            LaunchedEffect(ringingState.isRinging) {
                if (!ringingState.isRinging && !initialRinging.isRinging) {
                    finish()
                }
            }

            // Prevent accidental back press from leaving sound ringing invisibly; stop or keep ringing cleanly
            BackHandler {
                handleDismiss(
                    alarmId = effectiveState.alarmId,
                    isTest = effectiveState.isTestAlarm
                )
            }

            CompositionLocalProvider(
                LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                NoorixTheme(darkTheme = true, isArabic = isArabic) {
                    FajrWakeUpScreen(
                        ringingState = effectiveState,
                        isArabic = isArabic,
                        onStopAlarm = {
                            handleDismiss(
                                alarmId = effectiveState.alarmId,
                                isTest = effectiveState.isTestAlarm
                            )
                        },
                        onSnoozeAlarm = { minutes ->
                            handleSnooze(
                                alarmId = effectiveState.alarmId,
                                snoozeMinutes = minutes,
                                isTest = effectiveState.isTestAlarm
                            )
                        }
                    )
                }
            }
        }
    }

    private fun configureLockScreenWakeWindow() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                km?.requestDismissKeyguard(this, null)
            } catch (_: Exception) {
            }
        }
    }

    private fun handleDismiss(alarmId: String, isTest: Boolean) {
        val targetId = alarmId.ifBlank { "fajr_primary" }
        FajrAlarmPlaybackService.stopAlarm(this)
        FajrAlarmStore(this).saveActiveRingingState(FajrActiveRingingState())
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = PreferencesRepository(this@FajrWakeUpActivity).preferencesFlow.first()
            FajrAlarmScheduler(this@FajrWakeUpActivity).dismissAlarm(
                alarmId = targetId,
                isTest = isTest,
                preferences = prefs
            )
        }
        finish()
    }

    private fun handleSnooze(alarmId: String, snoozeMinutes: Int, isTest: Boolean) {
        val targetId = alarmId.ifBlank { "fajr_primary" }
        FajrAlarmPlaybackService.stopAlarm(this)
        FajrAlarmStore(this).saveActiveRingingState(FajrActiveRingingState())
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = PreferencesRepository(this@FajrWakeUpActivity).preferencesFlow.first()
            FajrAlarmScheduler(this@FajrWakeUpActivity).snoozeAlarm(
                alarmId = targetId,
                snoozeMinutes = snoozeMinutes,
                isTest = isTest,
                preferences = prefs
            )
        }
        finish()
    }
}
