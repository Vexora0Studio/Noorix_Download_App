package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.NoorixRepository
import com.example.sensors.CompassAccuracy
import com.example.sensors.CompassState
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private const val KAABA_LAT = 21.422487
private const val KAABA_LNG = 39.826206

@Composable
fun QiblaScreen(
    preferences: UserPreferences,
    isOnline: Boolean,
    compassState: CompassState,
    isLocationPermissionGranted: Boolean,
    locationStatusMessage: String?,
    onStartCompass: () -> Unit,
    onStopCompass: () -> Unit,
    onRequestLocation: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    DisposableEffect(Unit) {
        onStartCompass()
        onDispose { onStopCompass() }
    }

    val isAr = preferences.language == AppLanguage.ARABIC
    val qiblaBearing = NoorixRepository.calculateQiblaBearing(
        preferences.latitude,
        preferences.longitude
    ).toFloat()
    val distanceKm = NoorixRepository.calculateDistanceToMakkahKm(
        preferences.latitude,
        preferences.longitude
    ).roundToInt()

    val relativeAngle = if (compassState.isSensorAvailable) {
        ((qiblaBearing - compassState.azimuthDegrees + 540f) % 360f - 180f)
    } else {
        qiblaBearing
    }
    val isAligned = compassState.isSensorAvailable && abs(relativeAngle) <= 4f

    // Continuous shortest-path targets prevent 359° -> 0° backwards snapping
    var continuousDialTarget by remember { mutableFloatStateOf(0f) }
    var continuousPointerTarget by remember { mutableFloatStateOf(qiblaBearing) }

    LaunchedEffect(compassState.azimuthDegrees, compassState.isSensorAvailable, qiblaBearing) {
        val desiredDial = if (compassState.isSensorAvailable) -compassState.azimuthDegrees else 0f
        val desiredPointer = if (compassState.isSensorAvailable) {
            qiblaBearing - compassState.azimuthDegrees
        } else {
            qiblaBearing
        }
        continuousDialTarget = shortestContinuousAngle(continuousDialTarget, desiredDial)
        continuousPointerTarget = shortestContinuousAngle(continuousPointerTarget, desiredPointer)
    }

    val animatedDialRotation by animateFloatAsState(
        targetValue = continuousDialTarget,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
        label = "dialRotation"
    )
    val animatedQiblaPointer by animateFloatAsState(
        targetValue = continuousPointerTarget,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
        label = "qiblaPointer"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header + GPS Permission Card
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onBack != null) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (isAr) "رجوع" else "Back",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (isAr) "اتجاه القبلة" else "Qibla Compass",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                        Text(
                            text = preferences.customLocationLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                "%.3f°, %.3f°",
                                preferences.latitude,
                                preferences.longitude
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        }
                    }
                    Button(
                        onClick = onRequestLocation,
                        modifier = Modifier.testTag("qibla_location_button")
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAr) "تحديث GPS" else "GPS")
                    }
                }

                if (!isLocationPermissionGranted) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isAr) {
                                        "إذن الموقع (GPS) غير مفعّل. يتم الحساب حالياً على آخر مدينة مختارة (${preferences.customLocationLabel})."
                                    } else {
                                        "GPS permission is not granted. Bearing currently uses ${preferences.customLocationLabel}."
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onRequestLocation,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("qibla_grant_gps_button")
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isAr) "منح إذن الموقع الدقيق" else "Grant GPS Permission")
                            }
                        }
                    }
                } else if (locationStatusMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = locationStatusMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // 2. Geographic Qibla Path Map Card (User -> Kaaba)
        item {
            GlassCard {
                QiblaMapCard(
                    userLat = preferences.latitude,
                    userLng = preferences.longitude,
                    qiblaBearing = qiblaBearing,
                    distanceKm = distanceKm,
                    isOnline = isOnline,
                    isAr = isAr
                )
            }
        }

        // 3. Live Interactive Qibla Compass Card
        item {
            GlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!compassState.isSensorAvailable) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isAr) {
                                        "مستشعر البوصلة غير متوفر على هذا الجهاز. تم عرض زاوية القبلة من الشمال الحقيقي (${qiblaBearing.roundToInt()}°)."
                                    } else {
                                        "Compass hardware sensor unavailable. Showing fixed North-up Qibla bearing (${qiblaBearing.roundToInt()}° from True North)."
                                    },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    } else if (isAligned) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF10B981).copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF059669),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAr) "أنت متجه الآن نحو الكعبة المشرفة" else "Aligned with the Kaaba!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF059669),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    val primaryColor = MaterialTheme.colorScheme.primary
                    val secondaryColor = MaterialTheme.colorScheme.secondary
                    val goldColor = MaterialTheme.colorScheme.tertiary
                    val trackColor = MaterialTheme.colorScheme.outline
                    val textColor = MaterialTheme.colorScheme.onSurface

                    val cardinalPaint = remember(textColor) {
                        Paint().apply {
                            color = textColor.toArgb()
                            textAlign = Paint.Align.CENTER
                            isAntiAlias = true
                            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        }
                    }
                    val northPaint = remember {
                        Paint().apply {
                            color = Color(0xFFEF4444).toArgb()
                            textAlign = Paint.Align.CENTER
                            isAntiAlias = true
                            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .widthIn(max = 310.dp)
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .padding(8.dp)
                            .testTag("qibla_compass_canvas"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f
                            val center = Offset(size.width / 2f, size.height / 2f)

                            // Outer alignment halo
                            drawCircle(
                                color = if (isAligned) Color(0xFF10B981) else primaryColor.copy(alpha = 0.35f),
                                radius = r * 0.95f,
                                center = center,
                                style = Stroke(width = if (isAligned) 6.dp.toPx() else 3.dp.toPx())
                            )
                            drawCircle(
                                color = primaryColor.copy(alpha = 0.08f),
                                radius = r * 0.87f,
                                center = center
                            )

                            // Rotating Compass Rose with degree ticks + N/E/S/W labels
                            rotate(degrees = animatedDialRotation, pivot = center) {
                                for (deg in 0 until 360 step 15) {
                                    val rad = Math.toRadians((deg - 90).toDouble())
                                    val inner = if (deg % 90 == 0) r * 0.74f else if (deg % 45 == 0) r * 0.80f else r * 0.85f
                                    val outer = r * 0.91f
                                    drawLine(
                                        color = if (deg == 0) Color(0xFFEF4444) else trackColor,
                                        start = Offset(
                                            center.x + (inner * cos(rad)).toFloat(),
                                            center.y + (inner * sin(rad)).toFloat()
                                        ),
                                        end = Offset(
                                            center.x + (outer * cos(rad)).toFloat(),
                                            center.y + (outer * sin(rad)).toFloat()
                                        ),
                                        strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }

                                val labelDist = r * 0.61f
                                cardinalPaint.textSize = 15.sp.toPx()
                                northPaint.textSize = 16.sp.toPx()
                                val cardinals = listOf(
                                    "N" to 0f,
                                    "E" to 90f,
                                    "S" to 180f,
                                    "W" to 270f
                                )
                                cardinals.forEach { (label, deg) ->
                                    val rad = Math.toRadians((deg - 90).toDouble())
                                    val lx = center.x + (labelDist * cos(rad)).toFloat()
                                    val ly = center.y + (labelDist * sin(rad)).toFloat() + 5.sp.toPx()
                                    drawContext.canvas.nativeCanvas.drawText(
                                        label,
                                        lx,
                                        ly,
                                        if (label == "N") northPaint else cardinalPaint
                                    )
                                }
                            }

                            // Rotating Qibla Needle pointing directly toward Makkah
                            rotate(degrees = animatedQiblaPointer, pivot = center) {
                                val needleColor = if (isAligned) Color(0xFF10B981) else Color(0xFF059669)
                                val needlePath = Path().apply {
                                    moveTo(center.x, center.y - r * 0.76f)
                                    lineTo(center.x - r * 0.085f, center.y)
                                    lineTo(center.x + r * 0.085f, center.y)
                                    close()
                                }
                                drawPath(path = needlePath, color = needleColor)

                                // Tail
                                val tailPath = Path().apply {
                                    moveTo(center.x, center.y + r * 0.50f)
                                    lineTo(center.x - r * 0.06f, center.y)
                                    lineTo(center.x + r * 0.06f, center.y)
                                    close()
                                }
                                drawPath(path = tailPath, color = secondaryColor.copy(alpha = 0.45f))

                                // Kaaba golden emblem near tip
                                val kaabaSize = r * 0.15f
                                drawRect(
                                    color = Color(0xFF0F172A),
                                    topLeft = Offset(center.x - kaabaSize / 2f, center.y - r * 0.78f),
                                    size = Size(kaabaSize, kaabaSize)
                                )
                                drawLine(
                                    color = goldColor,
                                    start = Offset(center.x - kaabaSize / 2f, center.y - r * 0.73f),
                                    end = Offset(center.x + kaabaSize / 2f, center.y - r * 0.73f),
                                    strokeWidth = 2.2.dp.toPx()
                                )
                            }

                            drawCircle(
                                color = Color.White,
                                radius = 9.dp.toPx(),
                                center = center
                            )
                            drawCircle(
                                color = primaryColor,
                                radius = 6.dp.toPx(),
                                center = center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (compassState.isSensorAvailable) {
                            if (isAr) {
                                "اتجاه الهاتف الحالي: ${compassState.azimuthDegrees.roundToInt()}°"
                            } else {
                                "Device Heading: ${compassState.azimuthDegrees.roundToInt()}°"
                            }
                        } else {
                            if (isAr) "وضع البوصلة الثابتة" else "Static North-Up Mode"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Sensor Status, Permission/Restart & Calibration Instructions
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "دقة البوصلة والمعايرة" else "Sensor Accuracy & Calibration",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onStartCompass,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("qibla_refresh_sensor_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "تنشيط" else "Activate", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val accuracyLabel = when (compassState.accuracy) {
                    CompassAccuracy.HIGH -> if (isAr) "عالية" else "High"
                    CompassAccuracy.MEDIUM -> if (isAr) "متوسطة" else "Medium"
                    CompassAccuracy.LOW -> if (isAr) "منخفضة - يُنصح بالمعايرة" else "Low - Calibration recommended"
                    CompassAccuracy.UNAVAILABLE -> if (isAr) "غير متوفرة" else "Unavailable"
                }
                Text(
                    text = if (isAr) "حالة المستشعر: $accuracyLabel" else "Sensor Status: $accuracyLabel",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isAr) {
                        "لمعايرة البوصلة بدقة: حرّك هاتفك في الهواء على شكل رقم (8) باللغة الإنجليزية ثلاث مرات، وابتعد عن الأجسام المعدنية أو الحافظات المغناطيسية."
                    } else {
                        "To calibrate your compass: gently move your phone in a Figure-8 motion three times away from metal cases, magnets, or electronics."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start
                )
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun QiblaMapCard(
    userLat: Double,
    userLng: Double,
    qiblaBearing: Float,
    distanceKm: Int,
    isOnline: Boolean,
    isAr: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFD8EEFE), Color(0xFFEAF6FF))
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Determine bounding box covering both User and Kaaba with clean padding
                val minLat = min(userLat, KAABA_LAT)
                val maxLat = max(userLat, KAABA_LAT)
                val minLng = min(userLng, KAABA_LNG)
                val maxLng = max(userLng, KAABA_LNG)

                val latSpan = max(14.0, (maxLat - minLat) * 1.9)
                val lngSpan = max(24.0, (maxLng - minLng) * 1.7)
                val centerLat = (minLat + maxLat) / 2.0
                val centerLng = (minLng + maxLng) / 2.0

                fun project(lat: Double, lng: Double): Offset {
                    val nx = ((lng - (centerLng - lngSpan / 2.0)) / lngSpan).toFloat()
                    val ny = (1.0 - (lat - (centerLat - latSpan / 2.0)) / latSpan).toFloat()
                    return Offset(nx * w, ny * h)
                }

                // Subtle map graticule lines
                for (i in 1..4) {
                    val y = h * i / 5f
                    drawLine(
                        color = Color(0xFF93C5FD).copy(alpha = 0.28f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                for (i in 1..5) {
                    val x = w * i / 6f
                    drawLine(
                        color = Color(0xFF93C5FD).copy(alpha = 0.28f),
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Simplified accurate regional landmass polygons for visual geographic context
                val landmassPolygons = listOf(
                    // Arabian Peninsula
                    listOf(
                        32.0 to 34.8, 30.0 to 47.8, 26.0 to 50.5, 22.5 to 59.5,
                        17.0 to 54.0, 12.6 to 43.5, 16.5 to 42.5, 22.0 to 39.0, 29.5 to 34.9
                    ),
                    // North & East Africa (Egypt, Sudan, Libya, Horn of Africa)
                    listOf(
                        37.0 to -6.0, 36.8 to 10.5, 31.5 to 32.5, 22.0 to 36.8,
                        11.5 to 43.2, 11.9 to 51.2, 1.0 to 41.5, -10.0 to 40.0,
                        -25.0 to 33.0, -34.0 to 18.4, 5.0 to -10.0, 21.0 to -17.0
                    ),
                    // Levant, Turkey, Iran, South Asia
                    listOf(
                        41.2 to 26.0, 41.5 to 41.5, 38.0 to 48.5, 37.5 to 61.0,
                        35.5 to 74.0, 28.0 to 96.0, 21.0 to 92.0, 8.0 to 77.5,
                        23.5 to 68.5, 25.2 to 57.0, 30.0 to 48.0, 32.5 to 35.0
                    ),
                    // Europe
                    listOf(
                        36.0 to -9.0, 43.5 to -9.0, 51.0 to 2.0, 58.0 to 10.0,
                        60.0 to 28.0, 46.0 to 36.0, 41.0 to 28.0, 38.0 to 15.0
                    )
                )

                val landColor = Color(0xFFD9E9D2)
                val landBorder = Color(0xFFB7D3AD)
                landmassPolygons.forEach { coords ->
                    val path = Path()
                    coords.forEachIndexed { idx, (lat, lng) ->
                        val pt = project(lat, lng)
                        if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    path.close()
                    drawPath(path = path, color = landColor)
                    drawPath(path = path, color = landBorder, style = Stroke(width = 1.dp.toPx()))
                }

                // Great-circle interpolated geodesic path from User to Kaaba
                val geodesicPoints = interpolateGreatCircle(userLat, userLng, KAABA_LAT, KAABA_LNG, steps = 24)
                val geodesicPath = Path()
                geodesicPoints.forEachIndexed { idx, (lat, lng) ->
                    val pt = project(lat, lng)
                    if (idx == 0) geodesicPath.moveTo(pt.x, pt.y) else geodesicPath.lineTo(pt.x, pt.y)
                }
                drawPath(
                    path = geodesicPath,
                    color = Color(0xFF059669),
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                )

                // User Marker
                val userPt = project(userLat, userLng)
                drawCircle(
                    color = Color(0xFF10B981).copy(alpha = 0.22f),
                    radius = 16.dp.toPx(),
                    center = userPt
                )
                drawCircle(
                    color = Color(0xFF059669),
                    radius = 7.dp.toPx(),
                    center = userPt
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = userPt
                )

                // Kaaba Marker at Makkah
                val kaabaPt = project(KAABA_LAT, KAABA_LNG)
                drawCircle(
                    color = Color(0xFFF59E0B).copy(alpha = 0.25f),
                    radius = 18.dp.toPx(),
                    center = kaabaPt
                )
                val kSize = 18.dp.toPx()
                drawRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(kaabaPt.x - kSize / 2f, kaabaPt.y - kSize / 2f),
                    size = Size(kSize, kSize)
                )
                drawLine(
                    color = Color(0xFFFBBF24),
                    start = Offset(kaabaPt.x - kSize / 2f, kaabaPt.y - kSize * 0.12f),
                    end = Offset(kaabaPt.x + kSize / 2f, kaabaPt.y - kSize * 0.12f),
                    strokeWidth = 2.4.dp.toPx()
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF0F172A).copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = if (isAr) {
                        if (isOnline) "مسار القبلة المباشر إلى الكعبة" else "مسار القبلة (خريطة وحساب أوفلاين)"
                    } else {
                        if (isOnline) "Direct Geodesic Path to Makkah" else "Offline Qibla Vector Map"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isAr) "المسافة إلى مكة" else "Distance to Makkah",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isAr) "$distanceKm كم" else "$distanceKm km",
                    fontFamily = OutfitFontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isAr) "زاوية القبلة" else "Qibla Angle",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${qiblaBearing.roundToInt()}°",
                    fontFamily = OutfitFontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun shortestContinuousAngle(current: Float, target: Float): Float {
    var delta = (target - current) % 360f
    if (delta > 180f) delta -= 360f
    if (delta < -180f) delta += 360f
    return current + delta
}

private fun interpolateGreatCircle(
    lat1Deg: Double,
    lng1Deg: Double,
    lat2Deg: Double,
    lng2Deg: Double,
    steps: Int
): List<Pair<Double, Double>> {
    val lat1 = Math.toRadians(lat1Deg)
    val lon1 = Math.toRadians(lng1Deg)
    val lat2 = Math.toRadians(lat2Deg)
    val lon2 = Math.toRadians(lng2Deg)

    val x1 = cos(lat1) * cos(lon1)
    val y1 = cos(lat1) * sin(lon1)
    val z1 = sin(lat1)

    val x2 = cos(lat2) * cos(lon2)
    val y2 = cos(lat2) * sin(lon2)
    val z2 = sin(lat2)

    val dot = (x1 * x2 + y1 * y2 + z1 * z2).coerceIn(-1.0, 1.0)
    val omega = kotlin.math.acos(dot)
    if (omega < 1e-6) {
        return listOf(lat1Deg to lng1Deg, lat2Deg to lng2Deg)
    }
    val sinOmega = sin(omega)

    return (0..steps).map { i ->
        val t = i.toDouble() / steps.toDouble()
        val a = sin((1.0 - t) * omega) / sinOmega
        val b = sin(t * omega) / sinOmega
        val x = a * x1 + b * x2
        val y = a * y1 + b * y2
        val z = a * z1 + b * z2
        val lat = Math.toDegrees(atan2(z, sqrt(x * x + y * y)))
        val lon = Math.toDegrees(atan2(y, x))
        lat to lon
    }
}
