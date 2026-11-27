package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.SalahPostureType
import com.example.data.model.WuduIllustrationType

@Composable
fun WuduStepIllustration(
    type: WuduIllustrationType,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val bgStart = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    val bgEnd = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .size(110.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(bgStart, bgEnd))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val stroke = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

            // Subtle halo circle
            drawCircle(
                color = primary.copy(alpha = 0.12f),
                radius = w * 0.38f,
                center = Offset(cx, cy)
            )

            when (type) {
                WuduIllustrationType.INTENTION -> {
                    // Heart + radiant crescent above
                    val heart = Path().apply {
                        moveTo(cx, cy + h * 0.22f)
                        cubicTo(cx - w * 0.30f, cy + h * 0.02f, cx - w * 0.22f, cy - h * 0.22f, cx, cy - h * 0.06f)
                        cubicTo(cx + w * 0.22f, cy - h * 0.22f, cx + w * 0.30f, cy + h * 0.02f, cx, cy + h * 0.22f)
                    }
                    drawPath(heart, color = primary, style = stroke)
                    drawArc(
                        color = secondary,
                        startAngle = 210f,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.16f, h * 0.10f),
                        size = Size(w * 0.32f, h * 0.18f),
                        style = stroke
                    )
                }

                WuduIllustrationType.HANDS -> {
                    // Open palms + water droplets
                    drawRoundRect(
                        color = primary,
                        topLeft = Offset(cx - w * 0.22f, cy - h * 0.02f),
                        size = Size(w * 0.18f, h * 0.26f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = stroke
                    )
                    drawRoundRect(
                        color = primary,
                        topLeft = Offset(cx + w * 0.04f, cy - h * 0.02f),
                        size = Size(w * 0.18f, h * 0.26f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = stroke
                    )
                    drawWaterDroplet(cx - w * 0.10f, cy - h * 0.22f, w * 0.07f, secondary)
                    drawWaterDroplet(cx + w * 0.10f, cy - h * 0.26f, w * 0.07f, secondary)
                }

                WuduIllustrationType.MOUTH -> {
                    // Face outline + mouth wave + water droplet
                    drawCircle(color = primary, radius = w * 0.24f, center = Offset(cx, cy), style = stroke)
                    drawArc(
                        color = secondary,
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.12f, cy + h * 0.02f),
                        size = Size(w * 0.24f, h * 0.12f),
                        style = stroke
                    )
                    drawWaterDroplet(cx + w * 0.22f, cy - h * 0.18f, w * 0.08f, secondary)
                }

                WuduIllustrationType.NOSE -> {
                    // Profile nose line + rising water arcs
                    val nose = Path().apply {
                        moveTo(cx - w * 0.04f, cy - h * 0.22f)
                        lineTo(cx - w * 0.04f, cy + h * 0.06f)
                        lineTo(cx + w * 0.12f, cy + h * 0.06f)
                    }
                    drawPath(nose, color = primary, style = stroke)
                    drawWaterDroplet(cx + w * 0.06f, cy + h * 0.18f, w * 0.08f, secondary)
                    drawWaterDroplet(cx - w * 0.14f, cy + h * 0.18f, w * 0.06f, secondary)
                }

                WuduIllustrationType.FACE -> {
                    // Full face oval + 3 cascading droplets
                    drawOval(
                        color = primary,
                        topLeft = Offset(cx - w * 0.20f, cy - h * 0.24f),
                        size = Size(w * 0.40f, h * 0.48f),
                        style = stroke
                    )
                    drawWaterDroplet(cx - w * 0.26f, cy - h * 0.10f, w * 0.06f, secondary)
                    drawWaterDroplet(cx + w * 0.26f, cy - h * 0.10f, w * 0.06f, secondary)
                    drawWaterDroplet(cx, cy - h * 0.30f, w * 0.06f, secondary)
                }

                WuduIllustrationType.ARMS -> {
                    // Bent arm to elbow + flowing water
                    val arm = Path().apply {
                        moveTo(cx - w * 0.24f, cy - h * 0.18f)
                        lineTo(cx - w * 0.24f, cy + h * 0.14f)
                        lineTo(cx + w * 0.22f, cy + h * 0.14f)
                    }
                    drawPath(arm, color = primary, style = stroke)
                    drawCircle(color = primary, radius = w * 0.05f, center = Offset(cx - w * 0.24f, cy + h * 0.14f))
                    drawWaterDroplet(cx - w * 0.04f, cy - h * 0.16f, w * 0.07f, secondary)
                    drawWaterDroplet(cx + w * 0.12f, cy - h * 0.10f, w * 0.07f, secondary)
                }

                WuduIllustrationType.HEAD_EARS -> {
                    // Head dome + wiping arc over top
                    drawCircle(color = primary, radius = w * 0.21f, center = Offset(cx, cy + h * 0.04f), style = stroke)
                    drawArc(
                        color = secondary,
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.28f, cy - h * 0.24f),
                        size = Size(w * 0.56f, h * 0.44f),
                        style = stroke
                    )
                }

                WuduIllustrationType.FEET -> {
                    // Foot & ankle silhouette + droplets
                    val foot = Path().apply {
                        moveTo(cx - w * 0.14f, cy - h * 0.24f)
                        lineTo(cx - w * 0.14f, cy + h * 0.14f)
                        lineTo(cx + w * 0.22f, cy + h * 0.14f)
                        arcTo(
                            rect = androidx.compose.ui.geometry.Rect(
                                cx + w * 0.14f, cy + h * 0.04f, cx + w * 0.26f, cy + h * 0.16f
                            ),
                            startAngleDegrees = 90f,
                            sweepAngleDegrees = -180f,
                            forceMoveTo = false
                        )
                        lineTo(cx - w * 0.02f, cy + h * 0.04f)
                        lineTo(cx - w * 0.02f, cy - h * 0.24f)
                    }
                    drawPath(foot, color = primary, style = stroke)
                    drawWaterDroplet(cx + w * 0.16f, cy - h * 0.14f, w * 0.07f, secondary)
                }

                WuduIllustrationType.DUA -> {
                    // Raised palms in Dua + glowing stars
                    val leftHand = Path().apply {
                        moveTo(cx - w * 0.24f, cy + h * 0.10f)
                        quadraticBezierTo(cx - w * 0.14f, cy + h * 0.24f, cx - w * 0.02f, cy + h * 0.14f)
                        lineTo(cx - w * 0.04f, cy - h * 0.02f)
                    }
                    val rightHand = Path().apply {
                        moveTo(cx + w * 0.24f, cy + h * 0.10f)
                        quadraticBezierTo(cx + w * 0.14f, cy + h * 0.24f, cx + w * 0.02f, cy + h * 0.14f)
                        lineTo(cx + w * 0.04f, cy - h * 0.02f)
                    }
                    drawPath(leftHand, color = primary, style = stroke)
                    drawPath(rightHand, color = primary, style = stroke)
                    drawCircle(color = secondary, radius = w * 0.04f, center = Offset(cx, cy - h * 0.20f))
                    drawCircle(color = secondary.copy(alpha = 0.6f), radius = w * 0.025f, center = Offset(cx - w * 0.16f, cy - h * 0.14f))
                    drawCircle(color = secondary.copy(alpha = 0.6f), radius = w * 0.025f, center = Offset(cx + w * 0.16f, cy - h * 0.14f))
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWaterDroplet(
    cx: Float,
    cy: Float,
    r: Float,
    color: Color
) {
    val drop = Path().apply {
        moveTo(cx, cy - r * 1.4f)
        quadraticBezierTo(cx + r * 1.1f, cy + r * 0.2f, cx, cy + r)
        quadraticBezierTo(cx - r * 1.1f, cy + r * 0.2f, cx, cy - r * 1.4f)
        close()
    }
    drawPath(drop, color = color)
}

@Composable
fun SalahPostureIllustration(
    posture: SalahPostureType,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.secondary
    val bgStart = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    val bgEnd = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .size(116.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(bgStart, bgEnd))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val floorY = h * 0.84f

            // Prayer mat floor line
            drawLine(
                color = primary.copy(alpha = 0.35f),
                start = Offset(w * 0.14f, floorY),
                end = Offset(w * 0.86f, floorY),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )

            val headRadius = w * 0.075f

            when (posture) {
                SalahPostureType.QIYAM_NIYYAH, SalahPostureType.ITIDAL -> {
                    val headCenter = Offset(cx, h * 0.22f)
                    drawCircle(primary, headRadius, headCenter, style = stroke)
                    // Torso
                    drawLine(primary, Offset(cx, h * 0.30f), Offset(cx, h * 0.56f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    // Legs
                    drawLine(primary, Offset(cx, h * 0.56f), Offset(cx - w * 0.05f, floorY), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(primary, Offset(cx, h * 0.56f), Offset(cx + w * 0.05f, floorY), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    // Arms
                    if (posture == SalahPostureType.ITIDAL) {
                        drawLine(accent, Offset(cx, h * 0.34f), Offset(cx - w * 0.14f, h * 0.24f), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        drawLine(accent, Offset(cx, h * 0.34f), Offset(cx + w * 0.14f, h * 0.24f), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    } else {
                        drawLine(accent, Offset(cx, h * 0.34f), Offset(cx - w * 0.11f, h * 0.50f), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        drawLine(accent, Offset(cx, h * 0.34f), Offset(cx + w * 0.11f, h * 0.50f), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    }
                }

                SalahPostureType.TAKBIR -> {
                    val headCenter = Offset(cx, h * 0.22f)
                    drawCircle(primary, headRadius, headCenter, style = stroke)
                    drawLine(primary, Offset(cx, h * 0.30f), Offset(cx, h * 0.56f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(primary, Offset(cx, h * 0.56f), Offset(cx - w * 0.05f, floorY), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(primary, Offset(cx, h * 0.56f), Offset(cx + w * 0.05f, floorY), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    // Hands raised beside ears
                    val leftArm = Path().apply {
                        moveTo(cx, h * 0.34f)
                        lineTo(cx - w * 0.16f, h * 0.34f)
                        lineTo(cx - w * 0.16f, h * 0.20f)
                    }
                    val rightArm = Path().apply {
                        moveTo(cx, h * 0.34f)
                        lineTo(cx + w * 0.16f, h * 0.34f)
                        lineTo(cx + w * 0.16f, h * 0.20f)
                    }
                    drawPath(leftArm, color = accent, style = stroke)
                    drawPath(rightArm, color = accent, style = stroke)
                }

                SalahPostureType.QIYAM_RECITATION -> {
                    val headCenter = Offset(cx, h * 0.22f)
                    drawCircle(primary, headRadius, headCenter, style = stroke)
                    drawLine(primary, Offset(cx, h * 0.30f), Offset(cx, h * 0.56f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(primary, Offset(cx, h * 0.56f), Offset(cx - w * 0.05f, floorY), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(primary, Offset(cx, h * 0.56f), Offset(cx + w * 0.05f, floorY), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    // Arms folded over chest
                    val folded = Path().apply {
                        moveTo(cx - w * 0.11f, h * 0.34f)
                        lineTo(cx - w * 0.12f, h * 0.42f)
                        lineTo(cx + w * 0.12f, h * 0.42f)
                        lineTo(cx + w * 0.11f, h * 0.34f)
                    }
                    drawPath(folded, color = accent, style = stroke)
                }

                SalahPostureType.RUKU -> {
                    // Side profile bowing at 90 degrees
                    val hip = Offset(w * 0.36f, h * 0.54f)
                    val shoulder = Offset(w * 0.64f, h * 0.52f)
                    val headCenter = Offset(w * 0.74f, h * 0.50f)
                    val knee = Offset(w * 0.36f, h * 0.70f)
                    val foot = Offset(w * 0.36f, floorY)

                    drawCircle(primary, headRadius, headCenter, style = stroke)
                    drawLine(primary, hip, shoulder, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(primary, hip, foot, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    // Arm reaching down to knee
                    drawLine(accent, shoulder, knee, strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                }

                SalahPostureType.SUJUD -> {
                    // Side profile prostration
                    val headCenter = Offset(w * 0.72f, floorY - headRadius - 2.dp.toPx())
                    val shoulder = Offset(w * 0.62f, h * 0.66f)
                    val hip = Offset(w * 0.38f, h * 0.52f)
                    val knee = Offset(w * 0.32f, floorY - 2.dp.toPx())
                    val foot = Offset(w * 0.18f, floorY - 2.dp.toPx())

                    drawCircle(primary, headRadius, headCenter, style = stroke)
                    drawLine(primary, shoulder, hip, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(primary, hip, knee, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(primary, knee, foot, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(accent, shoulder, Offset(w * 0.68f, floorY - 2.dp.toPx()), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                }

                SalahPostureType.JALSAH, SalahPostureType.TASHAHHUD_TASLEEM -> {
                    // Sitting posture on mat
                    val headCenter = Offset(w * 0.44f, h * 0.32f)
                    val shoulder = Offset(w * 0.44f, h * 0.43f)
                    val hip = Offset(w * 0.42f, h * 0.70f)
                    val knee = Offset(w * 0.68f, floorY - 2.dp.toPx())
                    val foot = Offset(w * 0.24f, floorY - 2.dp.toPx())

                    drawCircle(primary, headRadius, headCenter, style = stroke)
                    drawLine(primary, shoulder, hip, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(primary, hip, knee, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(primary, hip, foot, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                    // Hand resting on thigh (or pointing finger in Tashahhud)
                    val handEnd = if (posture == SalahPostureType.TASHAHHUD_TASLEEM) {
                        Offset(w * 0.66f, h * 0.60f)
                    } else {
                        Offset(w * 0.62f, h * 0.67f)
                    }
                    drawLine(accent, shoulder, handEnd, strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
                }
            }
        }
    }
}
