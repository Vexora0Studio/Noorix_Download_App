package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.TtsPlaybackState
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioSourceKind
import com.example.data.cloud.CloudSyncStatus
import com.example.data.model.AppLanguage
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IslamicGeometricBackground(
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
    enabled: Boolean = true
) {
    if (!enabled) return
    Canvas(modifier = modifier) {
        val cellSize = 72.dp.toPx()
        val cols = (size.width / cellSize).toInt() + 2
        val rows = (size.height / cellSize).toInt() + 2
        val r = cellSize * 0.34f
        val stroke = Stroke(width = 1.1.dp.toPx())

        for (row in 0..rows) {
            for (col in 0..cols) {
                val cx = col * cellSize + if (row % 2 == 1) cellSize * 0.5f else 0f
                val cy = row * cellSize
                val path = Path()
                for (i in 0 until 8) {
                    val angle = Math.toRadians(i * 45.0)
                    val radius = if (i % 2 == 0) r else r * 0.48f
                    val px = cx + (radius * cos(angle)).toFloat()
                    val py = cy + (radius * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path = path, color = lineColor, style = stroke)
                drawCircle(
                    color = lineColor.copy(alpha = lineColor.alpha * 0.65f),
                    radius = r * 0.22f,
                    center = Offset(cx, cy),
                    style = stroke
                )
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val baseModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Surface(
        modifier = baseModifier,
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun NoorixTopHeader(
    language: AppLanguage,
    darkTheme: Boolean,
    isOnline: Boolean,
    unreadNotificationsCount: Int = 0,
    cloudSyncStatus: CloudSyncStatus = CloudSyncStatus.LOCAL_ONLY,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenDownloadCenter: () -> Unit,
    onOpenNotifications: () -> Unit = {}
) {
    val isAr = language == AppLanguage.ARABIC
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.noorix_logo),
                contentDescription = "Noorix Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        RoundedCornerShape(13.dp)
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (isAr) "نوريكس" else "Noorix",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isOnline) {
                            Color(0xFF10B981).copy(alpha = 0.14f)
                        } else {
                            Color(0xFFF59E0B).copy(alpha = 0.16f)
                        },
                        modifier = Modifier.testTag("connection_status_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (isOnline) Icons.Default.Wifi else Icons.Default.CloudOff,
                                contentDescription = if (isOnline) "Online" else "Offline",
                                tint = if (isOnline) Color(0xFF059669) else Color(0xFFD97706),
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = if (isOnline) {
                                    if (isAr) "متصل" else "Online"
                                } else {
                                    if (isAr) "أوفلاين" else "Offline"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOnline) Color(0xFF059669) else Color(0xFFD97706),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (isAr) "تجربة إسلامية رسمية من استوديو فيكسورا" else "By Vexora Studio",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (cloudSyncStatus != CloudSyncStatus.LOCAL_ONLY) {
                        val (syncLabel, syncColor) = when (cloudSyncStatus) {
                            CloudSyncStatus.SYNCING -> (if (isAr) "مزامنة..." else "Syncing") to Color(0xFF0284C7)
                            CloudSyncStatus.SYNCED -> (if (isAr) "متزامن" else "Synced") to Color(0xFF059669)
                            CloudSyncStatus.ERROR -> (if (isAr) "خطأ مزامنة" else "Sync Err") to Color(0xFFD97706)
                            CloudSyncStatus.OFFLINE -> (if (isAr) "غير متصل" else "Offline") to Color(0xFFD97706)
                            CloudSyncStatus.LOCAL_ONLY -> "" to Color.Transparent
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = syncColor.copy(alpha = 0.14f),
                            modifier = Modifier.testTag("cloud_sync_status_pill")
                        ) {
                            Text(
                                text = syncLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = syncColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f))
                    .testTag("header_notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotificationsCount > 0) {
                            Badge {
                                Text(
                                    text = if (unreadNotificationsCount > 9) "9+" else "$unreadNotificationsCount",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = if (isAr) "الإشعارات الداخلية" else "In-App Notifications",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            IconButton(
                onClick = onOpenDownloadCenter,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                    .testTag("header_download_center_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = if (isAr) "مركز التحميل والأوفلاين" else "Offline & Download Center",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onToggleLanguage)
                    .testTag("language_toggle_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Switch Language",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isAr) "EN" else "عربي",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
                    .testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Toggle Theme",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ActiveAudioAndTtsBanner(
    audioState: AudioPlaybackState,
    ttsState: TtsPlaybackState,
    isArabic: Boolean,
    onToggleAudioPlayPause: () -> Unit,
    onStopAudio: () -> Unit,
    onStopTts: () -> Unit,
    onDismissError: () -> Unit
) {
    val showAudio = audioState.kind != AudioSourceKind.NONE || audioState.errorMessage != null
    val showTts = ttsState !is TtsPlaybackState.Idle

    AnimatedVisibility(visible = showAudio || showTts) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (showAudio) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = audioState.errorMessage ?: audioState.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (audioState.errorMessage != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (audioState.subtitle.isNotBlank() && audioState.errorMessage == null) {
                                Text(
                                    text = audioState.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (audioState.isPreparing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else if (audioState.errorMessage == null) {
                            IconButton(onClick = onToggleAudioPlayPause) {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (audioState.isPlaying) "Pause" else "Play"
                                )
                            }
                        }
                        IconButton(onClick = {
                            onStopAudio()
                            onDismissError()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop Audio"
                            )
                        }
                    }
                }
            }

            if (showTts) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        val statusText = when (ttsState) {
                            is TtsPlaybackState.Loading -> if (isArabic) {
                                "جاري تحضير الصوت: ${ttsState.label}..."
                            } else {
                                "Generating Gemini TTS: ${ttsState.label}..."
                            }
                            is TtsPlaybackState.Speaking -> if (isArabic) {
                                "يتم التشغيل: ${ttsState.label}"
                            } else {
                                "Speaking: ${ttsState.label}"
                            }
                            is TtsPlaybackState.Error -> ttsState.message
                            TtsPlaybackState.Idle -> ""
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (ttsState is TtsPlaybackState.Error) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (ttsState is TtsPlaybackState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        IconButton(onClick = {
                            onStopTts()
                            onDismissError()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Stop Gemini TTS"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VexoraFooter(isArabic: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    )
                )
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (isArabic) {
                "نوريكس • تجربة إسلامية رسمية من استوديو فيكسورا"
            } else {
                "Noorix • An official Islamic experience by Vexora Studio"
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (isArabic) {
                "مواقيت الصلاة • القرآن الكريم • القبلة • تعليم الصلاة • الأذكار"
            } else {
                "Prayer Times • Holy Quran • Qibla • Salah Guide • Daily Adhkar"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
