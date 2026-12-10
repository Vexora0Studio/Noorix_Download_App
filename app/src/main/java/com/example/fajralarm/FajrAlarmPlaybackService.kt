package com.example.fajralarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.audio.AdhanAudioCoordinator
import com.example.audio.AudioFocusController
import com.example.notifications.PrayerNotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "FajrAlarmPlaybackSvc"

/**
 * Dedicated Foreground Service for NOORIX V6.2 Smart Fajr Wake-Up Alarm.
 * Completely isolated from the regular AdhanPlaybackService & regular Adhan notification channel,
 * providing looping USAGE_ALARM playback, optional vibration, full-screen wake-up activity intent,
 * and strict Stop / Snooze / Auto-timeout termination guarantees.
 */
class FajrAlarmPlaybackService : Service() {

    private val playerLock = Any()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioFocusController: AudioFocusController? = null
    private var noisyReceiverRegistered = false
    private var activeTriggerKey: String = ""
    private var baseVolume: Float = 0.90f
    private var isVibrating = false

    private val autoTimeoutRunnable = Runnable {
        Log.i(TAG, "Fajr alarm max duration reached; auto-stopping safely.")
        val alarmId = activeAlarmId
        stopPlaybackAndCleanup()
        if (alarmId.isNotBlank()) {
            val store = FajrAlarmStore(this)
            val current = store.loadActiveRingingState()
            if (current.isRinging && current.alarmId == alarmId) {
                store.saveActiveRingingState(FajrActiveRingingState())
            }
        }
    }

    private var activeAlarmId: String = ""

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                // Keep alarm audible or lower volume gently rather than killing wake alarm unexpectedly;
                // user must explicitly Stop or Snooze a Fajr wake-up alarm.
                Log.i(TAG, "Audio route changed during Fajr wake alarm")
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        PrayerNotificationScheduler.ensureNotificationChannels(
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        )
        ensureFajrAlarmChannel(getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START_FAJR_ALARM
        if (action == ACTION_STOP_FAJR_ALARM) {
            stopPlaybackAndCleanup()
            return START_NOT_STICKY
        }

        val alarmId = intent?.getStringExtra(EXTRA_ALARM_ID).orEmpty().ifBlank { "fajr_primary" }
        val alarmLabel = intent?.getStringExtra(EXTRA_ALARM_LABEL).orEmpty().ifBlank { "منبه الفجر" }
        val triggerKey = intent?.getStringExtra(EXTRA_TRIGGER_KEY).orEmpty()
        val isSnooze = intent?.getBooleanExtra(EXTRA_IS_SNOOZE, false) ?: false
        val isTest = intent?.getBooleanExtra(EXTRA_IS_TEST, false) ?: false
        val fajrTimeFormatted = intent?.getStringExtra(EXTRA_FAJR_TIME).orEmpty().ifBlank { "--:--" }
        val fajrEpochMillis = intent?.getLongExtra(EXTRA_FAJR_EPOCH, 0L) ?: 0L
        val locationLabel = intent?.getStringExtra(EXTRA_LOCATION_LABEL).orEmpty()
        val soundId = intent?.getStringExtra(EXTRA_SOUND_ID).orEmpty().ifBlank { "islamic_dawn_hijaz" }
        val customAudioUri = intent?.getStringExtra(EXTRA_CUSTOM_URI).orEmpty()
        val customAudioName = intent?.getStringExtra(EXTRA_CUSTOM_NAME).orEmpty()
        val volume = (intent?.getFloatExtra(EXTRA_VOLUME, 0.90f) ?: 0.90f).coerceIn(0.05f, 1.0f)
        val vibrationEnabled = intent?.getBooleanExtra(EXTRA_VIBRATION, true) ?: true
        val snoozeMinutes = (intent?.getIntExtra(EXTRA_SNOOZE_MINUTES, 10) ?: 10).coerceIn(1, 60)
        val maxDurationMinutes = (intent?.getIntExtra(EXTRA_MAX_DURATION_MIN, 5) ?: 5).coerceIn(1, 30)
        val backgroundId = intent?.getStringExtra(EXTRA_BACKGROUND_ID).orEmpty()
            .ifBlank { FajrWakeBackground.DAWN_MIHRAB.id }
        val lockScreenWake = intent?.getBooleanExtra(EXTRA_LOCK_SCREEN_WAKE, true) ?: true
        val isArabic = intent?.getBooleanExtra(EXTRA_IS_ARABIC, true) ?: true

        activeAlarmId = alarmId
        baseVolume = volume

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureFajrAlarmChannel(manager)

        val resolvedSound = FajrAlarmAudioLibrary.ensureSoundReady(
            context = this,
            soundId = soundId,
            customUriString = customAudioUri,
            customName = customAudioName
        )

        val notification = buildWakeUpNotification(
            notificationManager = manager,
            alarmId = alarmId,
            alarmLabel = alarmLabel,
            triggerKey = triggerKey,
            fajrTimeFormatted = fajrTimeFormatted,
            snoozeMinutes = snoozeMinutes,
            lockScreenWake = lockScreenWake,
            vibrationEnabled = vibrationEnabled,
            isArabic = isArabic,
            isTest = isTest
        )
        startForegroundCompat(FAJR_NOTIFICATION_ID, notification)

        if (triggerKey.isNotBlank() && triggerKey == activeTriggerKey && _ringingServiceActive.value) {
            return START_NOT_STICKY
        }
        activeTriggerKey = triggerKey

        val store = FajrAlarmStore(this)
        val ringingState = FajrActiveRingingState(
            isRinging = true,
            alarmId = alarmId,
            alarmLabel = alarmLabel,
            triggerKey = triggerKey,
            isSnoozeTrigger = isSnooze,
            isTestAlarm = isTest,
            fajrTimeFormatted = fajrTimeFormatted,
            fajrEpochMillis = fajrEpochMillis,
            locationLabel = locationLabel,
            soundId = resolvedSound.soundId,
            soundTitleAr = resolvedSound.titleAr,
            soundTitleEn = resolvedSound.titleEn,
            snoozeMinutes = snoozeMinutes,
            wakeBackgroundId = backgroundId,
            startedAtMillis = System.currentTimeMillis(),
            usedBuiltInFallback = resolvedSound.usedBuiltInFallback
        )
        store.saveActiveRingingState(ringingState)

        startAlarmAudioAndVibration(
            resolved = resolvedSound,
            volume = volume,
            vibrationEnabled = vibrationEnabled,
            maxDurationMinutes = maxDurationMinutes
        )

        return START_NOT_STICKY
    }

    private fun startForegroundCompat(notificationId: Int, notification: Notification) {
        try {
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            }
            ServiceCompat.startForeground(this, notificationId, notification, type)
        } catch (e: Exception) {
            Log.e(TAG, "startForegroundCompat error", e)
            try {
                startForeground(notificationId, notification)
            } catch (_: Exception) {
            }
        }
    }

    private fun startAlarmAudioAndVibration(
        resolved: ResolvedAlarmSoundSource,
        volume: Float,
        vibrationEnabled: Boolean,
        maxDurationMinutes: Int
    ) {
        // Silence any background Adhan or foreground Quran player so wake-up sound is crystal clear
        AdhanAudioCoordinator.onBackgroundAdhanStarting()
        AdhanAudioCoordinator.onForegroundPlaybackStarting(this)

        acquireWakeLockSafe(maxDurationMinutes)
        registerNoisyReceiverSafe()

        val focusCtrl = AudioFocusController(
            context = this,
            usage = AudioAttributes.USAGE_ALARM,
            onFocusLostPermanent = {
                stopPlaybackAndCleanup()
            },
            onFocusLostTransient = {
                // Lower volume temporarily during incoming phone call, resume cleanly after
                synchronized(playerLock) {
                    try {
                        mediaPlayer?.setVolume(0.15f, 0.15f)
                    } catch (_: Exception) {
                    }
                }
            },
            onDuckRequested = { duck ->
                synchronized(playerLock) {
                    val v = if (duck) (baseVolume * 0.25f) else baseVolume
                    try {
                        mediaPlayer?.setVolume(v, v)
                    } catch (_: Exception) {
                    }
                }
            }
        )
        audioFocusController?.abandonFocus()
        audioFocusController = focusCtrl
        focusCtrl.requestTransientFocus()

        synchronized(playerLock) {
            releasePlayerOnly()
            try {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    if (resolved.customUri != null) {
                        setDataSource(this@FajrAlarmPlaybackService, resolved.customUri)
                    } else if (resolved.localFile != null) {
                        setDataSource(resolved.localFile.absolutePath)
                    }
                    isLooping = true
                    setVolume(volume, volume)
                    setOnPreparedListener { mp ->
                        mp.start()
                        _ringingServiceActive.value = true
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.e(TAG, "Fajr MediaPlayer error what=$what extra=$extra -> trying safe fallback")
                        val fallback = FajrAlarmAudioLibrary.ensureSoundReady(
                            context = this@FajrAlarmPlaybackService,
                            soundId = "islamic_dawn_hijaz"
                        )
                        if (fallback.localFile != null && resolved.customUri != null) {
                            playDirectFallbackLocked(fallback.localFile.absolutePath, volume)
                        } else {
                            stopPlaybackAndCleanup()
                        }
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = player
                _ringingServiceActive.value = true
            } catch (e: Exception) {
                Log.e(TAG, "Failed preparing Fajr MediaPlayer", e)
            }
        }

        if (vibrationEnabled) {
            startVibrationLoop()
        } else {
            stopVibration()
        }

        mainHandler.removeCallbacks(autoTimeoutRunnable)
        mainHandler.postDelayed(autoTimeoutRunnable, maxDurationMinutes * 60_000L)
    }

    private fun playDirectFallbackLocked(path: String, volume: Float) {
        releasePlayerOnly()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(path)
                isLooping = true
                setVolume(volume, volume)
                setOnPreparedListener { it.start() }
                prepareAsync()
            }
            mediaPlayer = mp
            _ringingServiceActive.value = true
        } catch (_: Exception) {
        }
    }

    private fun buildWakeUpNotification(
        notificationManager: NotificationManager,
        alarmId: String,
        alarmLabel: String,
        triggerKey: String,
        fajrTimeFormatted: String,
        snoozeMinutes: Int,
        lockScreenWake: Boolean,
        vibrationEnabled: Boolean,
        isArabic: Boolean,
        isTest: Boolean
    ): Notification {
        val wakeIntent = Intent(this, FajrWakeUpActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_TRIGGER_KEY, triggerKey)
        }
        val wakePi = PendingIntent.getActivity(
            this,
            FAJR_NOTIFICATION_ID,
            wakeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_DISMISS_ALARM
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_TRIGGER_KEY, triggerKey)
            putExtra(EXTRA_IS_TEST, isTest)
        }
        val stopPi = PendingIntent.getBroadcast(
            this,
            FAJR_NOTIFICATION_ID + 1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(this, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_SNOOZE_ALARM
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_TRIGGER_KEY, triggerKey)
            putExtra(EXTRA_SNOOZE_MINUTES, snoozeMinutes)
            putExtra(EXTRA_IS_TEST, isTest)
        }
        val snoozePi = PendingIntent.getBroadcast(
            this,
            FAJR_NOTIFICATION_ID + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isArabic) {
            "حان وقت الاستيقاظ لصلاة الفجر"
        } else {
            "Time to Wake Up for Fajr Prayer"
        }
        val body = if (isArabic) {
            "$alarmLabel • أذان الفجر: $fajrTimeFormatted"
        } else {
            "$alarmLabel • Fajr Adhan: $fajrTimeFormatted"
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_FAJR_ALARM)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setSilent(true) // Audio played directly on USAGE_ALARM MediaPlayer
            .setContentIntent(wakePi)
            .addAction(
                R.mipmap.ic_launcher,
                if (isArabic) "إيقاف المنبه" else "Stop Alarm",
                stopPi
            )
            .addAction(
                R.mipmap.ic_launcher,
                if (isArabic) "غفوة ($snoozeMinutes د)" else "Snooze (${snoozeMinutes}m)",
                snoozePi
            )

        if (!vibrationEnabled) {
            builder.setVibrate(longArrayOf(0L))
        }

        if (lockScreenWake && canUseFullScreenIntent(notificationManager)) {
            builder.setFullScreenIntent(wakePi, true)
        }

        return builder.build()
    }

    private fun canUseFullScreenIntent(manager: NotificationManager): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            try {
                manager.canUseFullScreenIntent()
            } catch (_: Exception) {
                false
            }
        } else {
            true
        }
    }

    private fun startVibrationLoop() {
        try {
            val pattern = longArrayOf(0L, 650L, 450L, 850L, 750L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(VibrationEffect.createWaveform(pattern, 0))
                } else {
                    @Suppress("DEPRECATION")
                    v?.vibrate(pattern, 0)
                }
            }
            isVibrating = true
        } catch (_: Exception) {
        }
    }

    private fun stopVibration() {
        if (!isVibrating) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.cancel()
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                v?.cancel()
            }
        } catch (_: Exception) {
        } finally {
            isVibrating = false
        }
    }

    private fun stopPlaybackAndCleanup() {
        mainHandler.removeCallbacks(autoTimeoutRunnable)
        synchronized(playerLock) {
            releasePlayerOnly()
        }
        stopVibration()
        audioFocusController?.abandonFocus()
        audioFocusController = null
        unregisterNoisyReceiverSafe()
        releaseWakeLockSafe()
        activeTriggerKey = ""
        _ringingServiceActive.value = false
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(FAJR_NOTIFICATION_ID)
        } catch (_: Exception) {
        }
        try {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        } catch (_: Exception) {
        }
        stopSelf()
    }

    private fun releasePlayerOnly() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    private fun acquireWakeLockSafe(maxDurationMinutes: Int) {
        try {
            if (wakeLock == null) {
                val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
                wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "noorix:FajrWakeLock")
                    ?.apply { setReferenceCounted(false) }
            }
            val timeoutMs = (maxDurationMinutes.coerceIn(1, 30) + 1) * 60_000L
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(timeoutMs)
            }
        } catch (_: Exception) {
        }
    }

    private fun releaseWakeLockSafe() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (_: Exception) {
        }
    }

    private fun registerNoisyReceiverSafe() {
        if (noisyReceiverRegistered) return
        try {
            ContextCompat.registerReceiver(
                this,
                becomingNoisyReceiver,
                IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            noisyReceiverRegistered = true
        } catch (_: Exception) {
        }
    }

    private fun unregisterNoisyReceiverSafe() {
        if (!noisyReceiverRegistered) return
        try {
            unregisterReceiver(becomingNoisyReceiver)
        } catch (_: Exception) {
        } finally {
            noisyReceiverRegistered = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacks(autoTimeoutRunnable)
        synchronized(playerLock) {
            releasePlayerOnly()
        }
        stopVibration()
        audioFocusController?.abandonFocus()
        audioFocusController = null
        unregisterNoisyReceiverSafe()
        releaseWakeLockSafe()
        _ringingServiceActive.value = false
    }

    companion object {
        const val CHANNEL_FAJR_ALARM = "noorix_fajr_alarm_v62"
        const val FAJR_NOTIFICATION_ID = 6201

        const val ACTION_START_FAJR_ALARM = "com.example.noorix.fajr.ACTION_START"
        const val ACTION_STOP_FAJR_ALARM = "com.example.noorix.fajr.ACTION_STOP"

        const val EXTRA_ALARM_ID = "extra_fajr_alarm_id"
        const val EXTRA_ALARM_LABEL = "extra_fajr_alarm_label"
        const val EXTRA_TRIGGER_KEY = "extra_fajr_trigger_key"
        const val EXTRA_IS_SNOOZE = "extra_fajr_is_snooze"
        const val EXTRA_IS_TEST = "extra_fajr_is_test"
        const val EXTRA_FAJR_TIME = "extra_fajr_time"
        const val EXTRA_FAJR_EPOCH = "extra_fajr_epoch"
        const val EXTRA_LOCATION_LABEL = "extra_fajr_location"
        const val EXTRA_SOUND_ID = "extra_fajr_sound_id"
        const val EXTRA_CUSTOM_URI = "extra_fajr_custom_uri"
        const val EXTRA_CUSTOM_NAME = "extra_fajr_custom_name"
        const val EXTRA_VOLUME = "extra_fajr_volume"
        const val EXTRA_VIBRATION = "extra_fajr_vibration"
        const val EXTRA_SNOOZE_MINUTES = "extra_fajr_snooze_minutes"
        const val EXTRA_MAX_DURATION_MIN = "extra_fajr_max_duration_min"
        const val EXTRA_BACKGROUND_ID = "extra_fajr_background_id"
        const val EXTRA_LOCK_SCREEN_WAKE = "extra_fajr_lock_screen_wake"
        const val EXTRA_IS_ARABIC = "extra_fajr_is_arabic"

        private val _ringingServiceActive = MutableStateFlow(false)
        val ringingServiceActive: StateFlow<Boolean> = _ringingServiceActive.asStateFlow()

        fun ensureFajrAlarmChannel(manager: NotificationManager) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val existing = manager.getNotificationChannel(CHANNEL_FAJR_ALARM)
            if (existing != null) return
            val channel = NotificationChannel(
                CHANNEL_FAJR_ALARM,
                "Smart Fajr Wake-Up Alarm",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Full-screen high-priority wake-up alert for Noorix Smart Fajr Alarm"
                setSound(null, null)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
            }
            manager.createNotificationChannel(channel)
        }

        fun startAlarm(
            context: Context,
            profile: FajrAlarmProfile,
            triggerKey: String,
            fajrTimeFormatted: String,
            fajrEpochMillis: Long,
            locationLabel: String,
            isSnooze: Boolean,
            isTest: Boolean,
            isArabic: Boolean
        ) {
            val intent = Intent(context, FajrAlarmPlaybackService::class.java).apply {
                action = ACTION_START_FAJR_ALARM
                putExtra(EXTRA_ALARM_ID, profile.id)
                putExtra(EXTRA_ALARM_LABEL, profile.label)
                putExtra(EXTRA_TRIGGER_KEY, triggerKey)
                putExtra(EXTRA_IS_SNOOZE, isSnooze)
                putExtra(EXTRA_IS_TEST, isTest)
                putExtra(EXTRA_FAJR_TIME, fajrTimeFormatted)
                putExtra(EXTRA_FAJR_EPOCH, fajrEpochMillis)
                putExtra(EXTRA_LOCATION_LABEL, locationLabel)
                putExtra(EXTRA_SOUND_ID, profile.soundId)
                putExtra(EXTRA_CUSTOM_URI, profile.customAudioUri)
                putExtra(EXTRA_CUSTOM_NAME, profile.customAudioName)
                putExtra(EXTRA_VOLUME, profile.volume)
                putExtra(EXTRA_VIBRATION, profile.vibrationEnabled)
                putExtra(EXTRA_SNOOZE_MINUTES, profile.snoozeMinutes)
                putExtra(EXTRA_MAX_DURATION_MIN, profile.maxRingDurationMinutes)
                putExtra(EXTRA_BACKGROUND_ID, profile.wakeBackgroundId)
                putExtra(EXTRA_LOCK_SCREEN_WAKE, profile.lockScreenWakeEnabled)
                putExtra(EXTRA_IS_ARABIC, isArabic)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stopAlarm(context: Context) {
            try {
                context.stopService(Intent(context, FajrAlarmPlaybackService::class.java))
            } catch (_: Exception) {
            }
            try {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.cancel(FAJR_NOTIFICATION_ID)
            } catch (_: Exception) {
            }
            _ringingServiceActive.value = false
        }
    }
}
