package com.example.notifications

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
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.AdhanAudioCoordinator
import com.example.audio.AudioFocusController
import com.example.audio.OfflineChimeAudioProvider
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

private const val TAG = "AdhanPlaybackService"

data class ServiceAdhanState(
    val isActive: Boolean = false,
    val prayerKey: String = "",
    val voiceId: String = "",
    val soundMode: AdhanSoundMode = AdhanSoundMode.FULL_ADHAN,
    val usedBuiltInFallback: Boolean = false,
    val lastInterruptedByFocusLoss: Boolean = false
)

/**
 * ForegroundService (mediaPlayback) ensuring reliable background and screen-off Adhan audio playback
 * without being killed mid-call when a BroadcastReceiver exits goAsync().
 */
class AdhanPlaybackService : Service() {

    private val playerLock = Any()
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioFocusController: AudioFocusController? = null
    private var noisyReceiverRegistered = false
    private var activeNotificationId: Int = DEFAULT_NOTIFICATION_ID
    private var baseVolume: Float = 0.85f
    private var currentTriggerKey: String = ""

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                Log.i(TAG, "Audio becoming noisy, stopping Adhan safely")
                stopPlaybackAndFinish(interruptedByFocus = true)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        AdhanAudioCoordinator.registerBackgroundStopper { ctx ->
            BackgroundAdhanController.stop(ctx ?: this)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_PLAY_ADHAN
        if (action == ACTION_STOP_ADHAN) {
            stopPlaybackAndFinish(interruptedByFocus = false)
            return START_NOT_STICKY
        }

        val notifId = intent?.getIntExtra(EXTRA_NOTIFICATION_ID, DEFAULT_NOTIFICATION_ID)
            ?: DEFAULT_NOTIFICATION_ID
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "Noorix Prayer Alert"
        val body = intent?.getStringExtra(EXTRA_BODY) ?: "It is time for prayer."
        val voiceId = intent?.getStringExtra(EXTRA_VOICE_ID) ?: "makkah"
        val volume = intent?.getFloatExtra(EXTRA_VOLUME, 0.85f) ?: 0.85f
        val isMuted = intent?.getBooleanExtra(EXTRA_MUTED, false) ?: false
        val soundModeName = intent?.getStringExtra(EXTRA_SOUND_MODE) ?: AdhanSoundMode.FULL_ADHAN.name
        val soundMode = AdhanSoundMode.entries.firstOrNull { it.name == soundModeName }
            ?: AdhanSoundMode.FULL_ADHAN
        val prayerKey = intent?.getStringExtra(EXTRA_PRAYER_KEY).orEmpty()
        val prayerTime = intent?.getStringExtra(EXTRA_PRAYER_TIME).orEmpty()
        val prayerModeEnabled = intent?.getBooleanExtra(EXTRA_PRAYER_MODE_ENABLED, true) ?: true
        val lockScreenVisible = intent?.getBooleanExtra(EXTRA_LOCK_SCREEN_VISIBLE, true) ?: true
        val vibrationEnabled = intent?.getBooleanExtra(EXTRA_VIBRATION_ENABLED, true) ?: true
        val isArabic = intent?.getBooleanExtra(EXTRA_IS_ARABIC, true) ?: true
        val triggerKey = intent?.getStringExtra(EXTRA_TRIGGER_KEY).orEmpty()

        activeNotificationId = notifId
        baseVolume = volume.coerceIn(0f, 1f)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        PrayerNotificationScheduler.ensureNotificationChannels(notificationManager)

        // Post foreground notification immediately to satisfy Android 8-16 5s FGS contract
        val fgsNotification = buildAdhanNotification(
            notificationManager = notificationManager,
            notificationId = notifId,
            title = title,
            body = body,
            prayerKey = prayerKey,
            prayerTime = prayerTime,
            prayerModeEnabled = prayerModeEnabled,
            lockScreenVisible = lockScreenVisible,
            vibrationEnabled = vibrationEnabled,
            isArabic = isArabic
        )
        startForegroundCompat(notifId, fgsNotification)

        if (isMuted) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (triggerKey.isNotBlank() &&
            triggerKey == currentTriggerKey &&
            _serviceState.value.isActive
        ) {
            return START_NOT_STICKY
        }
        currentTriggerKey = triggerKey

        startOfflineAdhanPlayback(
            voiceId = voiceId,
            soundMode = soundMode,
            volume = baseVolume,
            prayerKey = prayerKey
        )

        return START_NOT_STICKY
    }

    private fun startForegroundCompat(notificationId: Int, notification: android.app.Notification) {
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

    private fun buildAdhanNotification(
        notificationManager: NotificationManager,
        notificationId: Int,
        title: String,
        body: String,
        prayerKey: String,
        prayerTime: String,
        prayerModeEnabled: Boolean,
        lockScreenVisible: Boolean,
        vibrationEnabled: Boolean,
        isArabic: Boolean
    ): android.app.Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(PrayerNotificationReceiver.EXTRA_PLAY_ADHAN, true)
            putExtra(PrayerNotificationReceiver.EXTRA_OPEN_PRAYER_MODE, prayerModeEnabled)
            putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_KEY, prayerKey)
            putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_TIME, prayerTime)
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AdhanPlaybackService::class.java).apply {
            action = ACTION_STOP_ADHAN
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            notificationId + 700,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, PrayerNotificationScheduler.CHANNEL_ADHAN_ALERT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(
                if (lockScreenVisible) {
                    NotificationCompat.VISIBILITY_PUBLIC
                } else {
                    NotificationCompat.VISIBILITY_PRIVATE
                }
            )
            .setOngoing(true)
            .setAutoCancel(false)
            .setSilent(true) // Audio comes from MediaPlayer / AudioFocus engine, not duplicate notification sound
            .setContentIntent(openPendingIntent)
            .addAction(
                R.mipmap.ic_launcher,
                if (isArabic) "إيقاف الأذان" else "Stop Adhan",
                stopPendingIntent
            )
            .addAction(
                R.mipmap.ic_launcher,
                if (isArabic) "فتح وضع الصلاة" else "Prayer Mode",
                openPendingIntent
            )

        if (!vibrationEnabled) {
            builder.setVibrate(longArrayOf(0L))
        }

        if (prayerModeEnabled) {
            val canFsi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                try {
                    notificationManager.canUseFullScreenIntent()
                } catch (_: Exception) {
                    false
                }
            } else {
                true
            }
            if (canFsi) {
                builder.setFullScreenIntent(openPendingIntent, true)
            }
        }

        return builder.build()
    }

    private fun startOfflineAdhanPlayback(
        voiceId: String,
        soundMode: AdhanSoundMode,
        volume: Float,
        prayerKey: String
    ) {
        // Stop any active foreground Quran / preview / TTS audio so players never overlap
        AdhanAudioCoordinator.onBackgroundAdhanStarting()

        val resolvedSource: Pair<File, Boolean> = when (soundMode) {
            AdhanSoundMode.SHORT_ALERT -> {
                OfflineChimeAudioProvider.ensureShortChimeFile(this) to true
            }
            AdhanSoundMode.FULL_ADHAN -> {
                val cachedVoice = BackgroundAdhanController.resolveVerifiedLocalFile(this, voiceId)
                if (cachedVoice != null) {
                    cachedVoice to false
                } else {
                    // Guaranteed zero-network offline fallback chime when MP3 hasn't been cached yet
                    OfflineChimeAudioProvider.ensureShortChimeFile(this) to true
                }
            }
        }

        val audioFile = resolvedSource.first
        val usedFallback = resolvedSource.second

        acquireWakeLockSafe()
        registerNoisyReceiverSafe()

        val focusCtrl = AudioFocusController(
            context = this,
            usage = AudioAttributes.USAGE_ALARM,
            onFocusLostPermanent = {
                Log.i(TAG, "AudioFocus lost permanently -> stopping Adhan")
                stopPlaybackAndFinish(interruptedByFocus = true)
            },
            onFocusLostTransient = {
                Log.i(TAG, "AudioFocus lost transiently (e.g. phone call) -> stopping Adhan cleanly")
                stopPlaybackAndFinish(interruptedByFocus = true)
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
                    setDataSource(audioFile.absolutePath)
                    setVolume(volume, volume)
                    setOnPreparedListener { mp ->
                        mp.start()
                        _serviceState.value = ServiceAdhanState(
                            isActive = true,
                            prayerKey = prayerKey,
                            voiceId = voiceId,
                            soundMode = soundMode,
                            usedBuiltInFallback = usedFallback,
                            lastInterruptedByFocusLoss = false
                        )
                    }
                    setOnCompletionListener {
                        stopPlaybackAndFinish(interruptedByFocus = false)
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.e(TAG, "Service MediaPlayer error what=$what extra=$extra")
                        stopPlaybackAndFinish(interruptedByFocus = false)
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = player
                _serviceState.value = ServiceAdhanState(
                    isActive = true,
                    prayerKey = prayerKey,
                    voiceId = voiceId,
                    soundMode = soundMode,
                    usedBuiltInFallback = usedFallback,
                    lastInterruptedByFocusLoss = false
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed starting MediaPlayer in AdhanPlaybackService", e)
                stopPlaybackAndFinish(interruptedByFocus = false)
            }
        }
    }

    /**
     * Exposed internally for Robolectric tests to verify phone call interruption behavior cleanly.
     */
    internal fun simulateAudioFocusChange(focusChange: Int) {
        audioFocusController?.focusChangeListener?.onAudioFocusChange(focusChange)
    }

    private fun stopPlaybackAndFinish(interruptedByFocus: Boolean) {
        synchronized(playerLock) {
            releasePlayerOnly()
        }
        audioFocusController?.abandonFocus()
        audioFocusController = null
        unregisterNoisyReceiverSafe()
        releaseWakeLockSafe()
        currentTriggerKey = ""
        _serviceState.value = _serviceState.value.copy(
            isActive = false,
            lastInterruptedByFocusLoss = interruptedByFocus
        )
        try {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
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

    private fun acquireWakeLockSafe() {
        try {
            if (wakeLock == null) {
                val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
                wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "noorix:AdhanWakeLock")
                    ?.apply { setReferenceCounted(false) }
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(6 * 60 * 1000L) // Safe 6-minute maximum cap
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
        synchronized(playerLock) {
            releasePlayerOnly()
        }
        audioFocusController?.abandonFocus()
        audioFocusController = null
        unregisterNoisyReceiverSafe()
        releaseWakeLockSafe()
        _serviceState.value = _serviceState.value.copy(isActive = false)
    }

    companion object {
        const val ACTION_PLAY_ADHAN = "com.example.noorix.service.ACTION_PLAY_ADHAN"
        const val ACTION_STOP_ADHAN = "com.example.noorix.service.ACTION_STOP_ADHAN"
        const val DEFAULT_NOTIFICATION_ID = 4101

        const val EXTRA_NOTIFICATION_ID = "extra_service_notification_id"
        const val EXTRA_TITLE = "extra_service_title"
        const val EXTRA_BODY = "extra_service_body"
        const val EXTRA_VOICE_ID = "extra_service_voice_id"
        const val EXTRA_VOLUME = "extra_service_volume"
        const val EXTRA_MUTED = "extra_service_muted"
        const val EXTRA_SOUND_MODE = "extra_service_sound_mode"
        const val EXTRA_PRAYER_KEY = "extra_service_prayer_key"
        const val EXTRA_PRAYER_TIME = "extra_service_prayer_time"
        const val EXTRA_PRAYER_MODE_ENABLED = "extra_service_prayer_mode_enabled"
        const val EXTRA_LOCK_SCREEN_VISIBLE = "extra_service_lock_screen_visible"
        const val EXTRA_VIBRATION_ENABLED = "extra_service_vibration_enabled"
        const val EXTRA_IS_ARABIC = "extra_service_is_arabic"
        const val EXTRA_TRIGGER_KEY = "extra_service_trigger_key"

        private val _serviceState = MutableStateFlow(ServiceAdhanState())
        val serviceState: StateFlow<ServiceAdhanState> = _serviceState.asStateFlow()

        fun startAdhan(
            context: Context,
            notificationId: Int,
            title: String,
            body: String,
            voiceId: String,
            volume: Float,
            isMuted: Boolean,
            soundMode: AdhanSoundMode,
            prayerKey: String,
            prayerTime: String,
            prayerModeEnabled: Boolean,
            lockScreenVisible: Boolean,
            vibrationEnabled: Boolean,
            isArabic: Boolean,
            triggerKey: String
        ) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_PLAY_ADHAN
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_VOICE_ID, voiceId)
                putExtra(EXTRA_VOLUME, volume)
                putExtra(EXTRA_MUTED, isMuted)
                putExtra(EXTRA_SOUND_MODE, soundMode.name)
                putExtra(EXTRA_PRAYER_KEY, prayerKey)
                putExtra(EXTRA_PRAYER_TIME, prayerTime)
                putExtra(EXTRA_PRAYER_MODE_ENABLED, prayerModeEnabled)
                putExtra(EXTRA_LOCK_SCREEN_VISIBLE, lockScreenVisible)
                putExtra(EXTRA_VIBRATION_ENABLED, vibrationEnabled)
                putExtra(EXTRA_IS_ARABIC, isArabic)
                putExtra(EXTRA_TRIGGER_KEY, triggerKey)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stopAdhan(context: Context) {
            try {
                val stopIntent = Intent(context, AdhanPlaybackService::class.java).apply {
                    action = ACTION_STOP_ADHAN
                }
                context.stopService(stopIntent)
            } catch (_: Exception) {
            }
            _serviceState.value = _serviceState.value.copy(isActive = false)
        }
    }
}
