package com.example.fajralarm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FajrWakeUpScreen(
    ringingState: FajrActiveRingingState,
    isArabic: Boolean,
    onStopAlarm: () -> Unit,
    onSnoozeAlarm: (Int) -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedSnoozeMinutes by remember(ringingState.alarmId, ringingState.snoozeMinutes) {
        mutableIntStateOf(ringingState.snoozeMinutes.coerceIn(1, 60))
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val clockText = remember(nowMillis) {
        SimpleDateFormat("h:mm", Locale.ENGLISH).format(Date(nowMillis))
    }
    val amPmText = remember(nowMillis) {
        SimpleDateFormat("a", Locale.ENGLISH).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis, isArabic) {
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        SimpleDateFormat("EEEE، d MMMM", locale).format(Date(nowMillis))
    }

    val bg = FajrWakeBackground.fromId(ringingState.wakeBackgroundId)
    val warmGold = Color(0xFFF6D28B)
    val dawnBlueDark = Color(0xFF06111F)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(dawnBlueDark)
    ) {
        Image(
            painter = painterResource(bg.drawableRes),
            contentDescription = if (isArabic) bg.titleAr else bg.titleEn,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xB8040C17),
                            Color(0x96071529),
                            Color(0xEB040912)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Status Badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0x33FFFFFF),
                    border = BorderStroke(1.dp, Color(0x4DFFFFFF))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = null,
                            tint = warmGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when {
                                ringingState.isTestAlarm && isArabic -> "تجربة منبه الفجر • نوريكس"
                                ringingState.isTestAlarm -> "Fajr Alarm Test • Noorix"
                                ringingState.isSnoozeTrigger && isArabic -> "تذكير بعد الغفوة • صلاة الفجر"
                                ringingState.isSnoozeTrigger -> "Snooze Wake-Up • Fajr Prayer"
                                isArabic -> "الصلاة خيرٌ من النوم"
                                else -> "Prayer is Better Than Sleep"
                            },
                            color = warmGold,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = clockText,
                        color = Color.White,
                        fontSize = 68.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                        modifier = Modifier.testTag("fajr_wake_clock_text")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = amPmText,
                        color = warmGold,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                Text(
                    text = dateText,
                    color = Color(0xFFD6E3F0),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Center Wake-up Headline & Fajr Details Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xB809172A)),
                border = BorderStroke(1.dp, Color(0x45F6D28B))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.fajr_wake_up_headline),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("fajr_wake_headline")
                    )

                    Text(
                        text = if (isArabic) {
                            "أذان الفجر اليوم: ${ringingState.fajrTimeFormatted}"
                        } else {
                            "Today's Fajr Adhan: ${ringingState.fajrTimeFormatted}"
                        },
                        color = warmGold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    if (ringingState.locationLabel.isNotBlank()) {
                        Text(
                            text = ringingState.locationLabel,
                            color = Color(0xFFBFD1E5),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color(0xFF93C5FD),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isArabic) {
                                ringingState.soundTitleAr.ifBlank { "صوت الفجر" }
                            } else {
                                ringingState.soundTitleEn.ifBlank { "Fajr Sound" }
                            },
                            color = Color(0xFFDBEAFE),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Bottom Controls: Snooze Duration Picker + Snooze & Stop Actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isArabic) "مدة الغفوة (Snooze)" else "Snooze Duration",
                    color = Color(0xFFE2E8F0),
                    style = MaterialTheme.typography.labelLarge
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FajrAlarmProfile.snoozePresets.forEach { preset ->
                        FilterChip(
                            selected = selectedSnoozeMinutes == preset,
                            onClick = { selectedSnoozeMinutes = preset },
                            label = {
                                Text(
                                    if (isArabic) "$preset د" else "${preset}m",
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0x550F2138),
                                labelColor = Color.White,
                                selectedContainerColor = warmGold,
                                selectedLabelColor = dawnBlueDark
                            ),
                            modifier = Modifier.testTag("fajr_wake_snooze_preset_$preset")
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .background(Color(0x550F2138), RoundedCornerShape(12.dp))
                            .padding(horizontal = 4.dp)
                    ) {
                        IconButton(
                            onClick = { selectedSnoozeMinutes = (selectedSnoozeMinutes - 1).coerceAtLeast(1) },
                            modifier = Modifier
                                .size(48.dp)
                                .semantics {
                                    contentDescription = if (isArabic) "تقليل الغفوة" else "Decrease snooze"
                                }
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = null, tint = Color.White)
                        }
                        Text(
                            text = if (isArabic) "$selectedSnoozeMinutes دقيقة" else "$selectedSnoozeMinutes min",
                            color = warmGold,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { selectedSnoozeMinutes = (selectedSnoozeMinutes + 1).coerceAtMost(60) },
                            modifier = Modifier
                                .size(48.dp)
                                .semantics {
                                    contentDescription = if (isArabic) "زيادة الغفوة" else "Increase snooze"
                                }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSnoozeAlarm(selectedSnoozeMinutes) },
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("fajr_wake_snooze_button"),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, warmGold),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0x660B1C30),
                            contentColor = warmGold
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Snooze,
                            contentDescription = if (isArabic) "غفوة" else "Snooze",
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) {
                                "غفوة ($selectedSnoozeMinutes د)"
                            } else {
                                "Snooze (${selectedSnoozeMinutes}m)"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onStopAlarm,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("fajr_wake_stop_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981),
                            contentColor = Color(0xFF04130D)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AlarmOff,
                            contentDescription = if (isArabic) "إيقاف المنبه" else "Stop Alarm",
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.fajr_stop_alarm),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
