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
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioSourceKind
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.FullScreenAdhanState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FullScreenAdhanOverlay(
    adhanState: FullScreenAdhanState,
    preferences: UserPreferences,
    audioState: AudioPlaybackState,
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

        LaunchedEffect(adhanState.isVisible) {
            while (adhanState.isVisible) {
                liveClockText = formatCurrentTime()
                delay(1000L)
            }
        }

        val infiniteTransition = rememberInfiniteTransition(label = "adhanAura")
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

        val skyBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF071A30),
                Color(0xFF0E345A),
                Color(0xFF1D6296),
                Color(0xFF5FA8D3)
            )
        )

        val isAudioPlaying = audioState.kind == AudioSourceKind.ADHAN &&
            (audioState.isPlaying || audioState.isPreparing)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(skyBrush)
                .testTag("full_screen_adhan_overlay")
        ) {
            // Custom Mosque Silhouette & Atmospheric Rings Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Soft decorative stars
                val starPoints = listOf(
                    0.15f to 0.14f, 0.28f to 0.22f, 0.72f to 0.12f,
                    0.85f to 0.20f, 0.42f to 0.10f, 0.62f to 0.25f,
                    0.12f to 0.34f, 0.89f to 0.35f
                )
                starPoints.forEach { (px, py) ->
                    drawCircle(
                        color = Color.White.copy(alpha = 0.38f),
                        radius = 2.dp.toPx(),
                        center = Offset(w * px, h * py)
                    )
                }

                // Concentric glowing circles around the digital clock area
                val clockCenter = Offset(w / 2f, h * 0.33f)
                val baseRadius = w * 0.26f
                drawCircle(
                    color = Color(0xFF7DD3FC).copy(alpha = 0.12f),
                    radius = baseRadius * 1.45f * outerPulse,
                    center = clockCenter
                )
                drawCircle(
                    color = Color(0xFFBAE6FD).copy(alpha = 0.18f),
                    radius = baseRadius * 1.18f * pulseScale,
                    center = clockCenter
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = baseRadius * 0.88f,
                    center = clockCenter
                )

                // Left & Right Minarets
                val mosqueBaseY = h * 0.72f
                val domeCenterX = w / 2f
                val domeWidth = w * 0.54f

                fun drawMinaret(cx: Float, minaretHeight: Float) {
                    val mw = w * 0.065f
                    val topY = mosqueBaseY - minaretHeight
                    // Shaft
                    drawRoundRect(
                        color = Color(0xFFE0F2FE).copy(alpha = 0.88f),
                        topLeft = Offset(cx - mw / 2f, topY + mw * 1.4f),
                        size = Size(mw, minaretHeight - mw * 1.4f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Balcony
                    drawRoundRect(
                        color = Color(0xFFBAE6FD),
                        topLeft = Offset(cx - mw * 0.72f, topY + mw * 1.8f),
                        size = Size(mw * 1.44f, mw * 0.35f),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                    // Minaret Cupola
                    val capPath = Path().apply {
                        moveTo(cx, topY)
                        quadraticTo(cx - mw * 0.6f, topY + mw * 0.8f, cx - mw * 0.45f, topY + mw * 1.4f)
                        lineTo(cx + mw * 0.45f, topY + mw * 1.4f)
                        quadraticTo(cx + mw * 0.6f, topY + mw * 0.8f, cx, topY)
                        close()
                    }
                    drawPath(capPath, color = Color(0xFFF0F9FF))
                    // Finial spire
                    drawLine(
                        color = Color(0xFFFBBF24),
                        start = Offset(cx, topY),
                        end = Offset(cx, topY - 12.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                }

                drawMinaret(cx = w * 0.14f, minaretHeight = h * 0.27f)
                drawMinaret(cx = w * 0.86f, minaretHeight = h * 0.27f)

                // Main Mosque Dome
                val domeBottomY = mosqueBaseY - h * 0.04f
                val domePeakY = h * 0.44f
                val domePath = Path().apply {
                    moveTo(domeCenterX, domePeakY)
                    cubicTo(
                        domeCenterX - domeWidth * 0.56f, domePeakY + (domeBottomY - domePeakY) * 0.28f,
                        domeCenterX - domeWidth * 0.56f, domeBottomY - 18.dp.toPx(),
                        domeCenterX - domeWidth * 0.46f, domeBottomY
                    )
                    lineTo(domeCenterX + domeWidth * 0.46f, domeBottomY)
                    cubicTo(
                        domeCenterX + domeWidth * 0.56f, domeBottomY - 18.dp.toPx(),
                        domeCenterX + domeWidth * 0.56f, domePeakY + (domeBottomY - domePeakY) * 0.28f,
                        domeCenterX, domePeakY
                    )
                    close()
                }
                drawPath(
                    path = domePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFF8FAFC),
                            Color(0xFFE0F2FE),
                            Color(0xFF93C5FD).copy(alpha = 0.85f)
                        ),
                        startX = domeCenterX - domeWidth * 0.5f,
                        endX = domeCenterX + domeWidth * 0.5f
                    )
                )

                // Dome Finial & Crescent
                drawLine(
                    color = Color(0xFFFDE68A),
                    start = Offset(domeCenterX, domePeakY),
                    end = Offset(domeCenterX, domePeakY - 22.dp.toPx()),
                    strokeWidth = 2.5.dp.toPx()
                )
                drawCircle(
                    color = Color(0xFFFDE68A),
                    radius = 5.dp.toPx(),
                    center = Offset(domeCenterX, domePeakY - 26.dp.toPx())
                )

                // Mosque Base Facade + Central Archway
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF0F9FF).copy(alpha = 0.96f),
                            Color(0xFFCBD5E1).copy(alpha = 0.96f),
                            Color(0xFF0F2942)
                        ),
                        startY = domeBottomY,
                        endY = h
                    ),
                    topLeft = Offset(0f, domeBottomY),
                    size = Size(w, h - domeBottomY)
                )

                // Central Dark Mosque Arch
                val archW = w * 0.34f
                val archTop = domeBottomY + h * 0.04f
                val archPath = Path().apply {
                    moveTo(domeCenterX - archW / 2f, h)
                    lineTo(domeCenterX - archW / 2f, archTop + archW * 0.45f)
                    quadraticTo(domeCenterX, archTop - 16.dp.toPx(), domeCenterX + archW / 2f, archTop + archW * 0.45f)
                    lineTo(domeCenterX + archW / 2f, h)
                    close()
                }
                drawPath(
                    path = archPath,
                    color = Color(0xFF0B2239).copy(alpha = 0.88f)
                )
            }

            // Foreground UI Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar: Volume / Settings on Start, Close 'X' on End
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f)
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
                                        tint = Color.White
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f)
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
                                        tint = Color.White
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("adhan_overlay_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isAr) "إغلاق شاشة الأذان" else "Close Adhan Screen",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showVolumeControls) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF0A2540).copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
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
                                        thumbColor = Color(0xFF38BDF8),
                                        activeTrackColor = Color(0xFF38BDF8)
                                    )
                                )
                            }
                        }
                    }
                }

                // Center Clock & Prayer Name inside Glowing Ring
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (adhanState.isTest) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF38BDF8).copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = if (isAr) "تجربة شاشة الأذان" else "ADHAN PREVIEW",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text(
                        text = liveClockText,
                        fontFamily = OutfitFontFamily,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isAr) adhanState.prayerNameAr else adhanState.prayerNameEn,
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${adhanState.prayerTimeFormatted} • ${adhanState.locationLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE0F2FE),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isAr) adhanState.voiceNameAr else adhanState.voiceNameEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFBAE6FD),
                        textAlign = TextAlign.Center
                    )

                    if (audioState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF991B1B).copy(alpha = 0.85f)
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

                // Bottom Action Buttons: Prominent Green Stop Adhan + Quran / Qibla Shortcuts
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("adhan_overlay_stop_button")
                    ) {
                        Text(
                            text = if (isAudioPlaying) {
                                if (isAr) "إيقاف الأذان • صلّ الآن" else "Stop Adhan • Pray Now"
                            } else {
                                if (isAr) "صلّ الآن • إغلاق" else "Pray Now • Close"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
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
                            color = Color(0xFF0A2540).copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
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
                                    tint = Color.White,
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
                            color = Color(0xFF0A2540).copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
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
                                    tint = Color.White,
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
    return SimpleDateFormat("h:mm", Locale.ENGLISH).format(Calendar.getInstance().time)
}
