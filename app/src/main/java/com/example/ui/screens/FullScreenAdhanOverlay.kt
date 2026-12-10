package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioSourceKind
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.notifications.PrayerProMaxSettings
import com.example.notifications.PrayerRugBackground
import com.example.notifications.ServiceAdhanState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.FullScreenAdhanState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Optional "NOORIX PRAYER MODE" full-screen sanctuary experience.
 * Displays the user's selected Prayer Rug background, emerald/gold translucent scrims,
 * live digital clock (HH:mm:ss), prayer details, calm Ayah reminder, configurable auto-close timer,
 * and Stop Adhan / Close / Qibla / Quran controls.
 */
@Composable
fun FullScreenAdhanOverlay(
    adhanState: FullScreenAdhanState,
    preferences: UserPreferences,
    audioState: AudioPlaybackState,
    proMaxSettings: PrayerProMaxSettings = PrayerProMaxSettings(),
    serviceAdhanState: ServiceAdhanState = ServiceAdhanState(),
    onSetVolume: (Float) -> Unit,
    onSetMuted: (Boolean) -> Unit,
    onStopAdhan: () -> Unit,
    onDismiss: () -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToQibla: () -> Unit
) {
    AnimatedVisibility(
        visible = adhanState.isVisible,
        enter = fadeIn(animationSpec = tween(350)),
        exit = fadeOut(animationSpec = tween(250))
    ) {
        BackHandler(enabled = adhanState.isVisible) {
            onDismiss()
        }

        val isAr = preferences.language == AppLanguage.ARABIC
        var showVolumeControls by remember { mutableStateOf(false) }
        var liveClockText by remember { mutableStateOf(formatCurrentTime()) }
        val totalAutoCloseSeconds = proMaxSettings.prayerModeDurationSeconds
        var remainingSeconds by remember(adhanState.isVisible, totalAutoCloseSeconds) {
            mutableIntStateOf(totalAutoCloseSeconds)
        }

        LaunchedEffect(adhanState.isVisible, totalAutoCloseSeconds) {
            if (!adhanState.isVisible) return@LaunchedEffect
            remainingSeconds = totalAutoCloseSeconds
            while (adhanState.isVisible) {
                liveClockText = formatCurrentTime()
                delay(1000L)
                if (totalAutoCloseSeconds > 0) {
                    remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
                    if (remainingSeconds == 0) {
                        onDismiss()
                        break
                    }
                }
            }
        }

        val infiniteTransition = rememberInfiniteTransition(label = "prayerModeAura")
        val pulseScale by infiniteTransition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseScale"
        )
        val outerPulse by infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(3000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "outerPulse"
        )

        val selectedRug = PrayerRugBackground.fromId(proMaxSettings.prayerModeBackgroundId)
        val isAudioPlaying = (audioState.kind == AudioSourceKind.ADHAN &&
            (audioState.isPlaying || audioState.isPreparing)) || serviceAdhanState.isActive

        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("full_screen_adhan_overlay")
        ) {
            // Photorealistic Islamic Prayer Rug Background
            Image(
                painter = painterResource(id = selectedRug.drawableResId),
                contentDescription = if (isAr) selectedRug.titleAr else selectedRug.titleEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Calm Deep Emerald & Warm Gold Scrim Overlay for high contrast & serenity
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xD9051F18),
                                Color(0x99064E3B),
                                Color(0x883D2B0D),
                                Color(0xEB041510)
                            )
                        )
                    )
            )

            // Subtle Concentric Gold & Emerald Sanctuary Halo behind clock
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.35f)
                val baseRadius = size.width * 0.27f
                drawCircle(
                    color = Color(0xFFFBBF24).copy(alpha = 0.14f),
                    radius = baseRadius * 1.45f * outerPulse,
                    center = center
                )
                drawCircle(
                    color = Color(0xFF10B981).copy(alpha = 0.18f),
                    radius = baseRadius * 1.16f * pulseScale,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = baseRadius * 0.88f,
                    center = center
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar: Volume Controls, Countdown Pill, Close 'X'
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF064E3B).copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f))
                            ) {
                                IconButton(
                                    onClick = { showVolumeControls = !showVolumeControls },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("adhan_overlay_volume_toggle")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = if (isAr) "إعدادات الصوت" else "Audio Settings",
                                        tint = Color(0xFFFDE68A)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF064E3B).copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f))
                            ) {
                                IconButton(
                                    onClick = { onSetMuted(!preferences.isAdhanMuted) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("adhan_overlay_mute_button")
                                ) {
                                    Icon(
                                        imageVector = if (preferences.isAdhanMuted) {
                                            Icons.Default.VolumeOff
                                        } else {
                                            Icons.Default.VolumeUp
                                        },
                                        contentDescription = if (isAr) "كتم الصوت" else "Mute Audio",
                                        tint = Color(0xFFFDE68A)
                                    )
                                }
                            }
                        }

                        if (totalAutoCloseSeconds > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF064E3B).copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = if (isAr) "${remainingSeconds}ث" else "${remainingSeconds}s",
                                    color = Color(0xFFFDE68A),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF064E3B).copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.45f))
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("adhan_overlay_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isAr) "إغلاق وضع الصلاة" else "Close Prayer Mode",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showVolumeControls) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF052E23).copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                Text(
                                    text = if (isAr) {
                                        "مستوى صوت الأذان: ${(preferences.adhanVolume * 100).roundToInt()}%"
                                    } else {
                                        "Adhan Volume: ${(preferences.adhanVolume * 100).roundToInt()}%"
                                    },
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Slider(
                                    value = preferences.adhanVolume,
                                    onValueChange = onSetVolume,
                                    enabled = !preferences.isAdhanMuted,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFFFBBF24),
                                        activeTrackColor = Color(0xFF10B981)
                                    )
                                )
                            }
                        }
                    }
                }

                // Center Prayer Mode Focal Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF064E3B).copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mosque,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (adhanState.isTest) {
                                    if (isAr) "معاينة وضع الصلاة • NOORIX" else "NOORIX PRAYER MODE PREVIEW"
                                } else {
                                    if (isAr) "وضع الصلاة • NOORIX PRAYER MODE" else "NOORIX PRAYER MODE"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFDE68A),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = liveClockText,
                        fontFamily = OutfitFontFamily,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isAr) adhanState.prayerNameAr else adhanState.prayerNameEn,
                        fontFamily = AmiriFontFamily,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${adhanState.prayerTimeFormatted} • ${adhanState.locationLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isAr) adhanState.voiceNameAr else adhanState.voiceNameEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFA7F3D0),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF052E23).copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "﴿ حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَىٰ وَقُومُوا لِلَّهِ قَانِتِينَ ﴾",
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                color = Color(0xFFFEF3C7),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isAr) {
                                    "سورة البقرة: ٢٣٨ • أقبل على صلاتك بخشوع وطمأنينة"
                                } else {
                                    "Al-Baqarah 2:238 • Stand before Allah with calm devotion"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD1FAE5),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (audioState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF991B1B).copy(alpha = 0.88f)
                        ) {
                            Text(
                                text = audioState.errorMessage,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Bottom Action Buttons: Stop Adhan, Close Prayer Mode, Qibla & Quran
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isAudioPlaying) {
                                    onStopAdhan()
                                } else {
                                    onDismiss()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF059669),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("adhan_overlay_stop_button")
                        ) {
                            Text(
                                text = if (isAudioPlaying) {
                                    if (isAr) "إيقاف الأذان" else "Stop Adhan"
                                } else {
                                    if (isAr) "صلّ الآن" else "Pray Now"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onDismiss,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFFDE68A),
                                containerColor = Color(0xFF052E23).copy(alpha = 0.72f)
                            ),
                            border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("prayer_mode_dismiss_button")
                        ) {
                            Text(
                                text = if (isAr) "إغلاق وضع الصلاة" else "Close Prayer Mode",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            onClick = {
                                onDismiss()
                                onNavigateToQibla()
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF052E23).copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("adhan_overlay_qibla_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = if (isAr) "القبلة" else "Qibla",
                                    tint = Color(0xFFFDE68A),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAr) "القبلة" else "Qibla",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                onDismiss()
                                onNavigateToQuran()
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF052E23).copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("adhan_overlay_quran_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = if (isAr) "القرآن الكريم" else "Quran",
                                    tint = Color(0xFFFDE68A),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAr) "القرآن الكريم" else "Quran",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatCurrentTime(): String {
    return SimpleDateFormat("HH:mm:ss", Locale.ENGLISH).format(Calendar.getInstance().time)
}
