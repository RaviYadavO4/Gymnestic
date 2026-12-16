package com.dev.gymnestic.ui.screens.onboarding

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.ui.theme.AccentCoral
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    // 2.5 सेकंड का स्मूद लोडर एनिमेशन
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing)
        )
        delay(300)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        // Subtle Vertical Gradient Stripes matching Splash Screen 04
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1E2226), Color(0xFF121212))
                        )
                    )
            )
            Box(modifier = Modifier.weight(0.6f).fillMaxHeight())
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF3A3A3A).copy(alpha = 0.45f), Color(0xFF121212))
                        )
                    )
            )
            Box(modifier = Modifier.weight(0.5f).fillMaxHeight())
            Box(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF3B1E1A).copy(alpha = 0.55f), Color(0xFF121212))
                        )
                    )
            )
        }

        // Center Dumbbell Outline Vector Icon
        Canvas(
            modifier = Modifier
                .size(110.dp, 64.dp)
                .align(Alignment.Center)
                .offset(y = (-30).dp)
        ) {
            val stroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            val centerY = size.height / 2f

            // Center Bar
            drawLine(
                color = Color.White,
                start = Offset(size.width * 0.36f, centerY),
                end = Offset(size.width * 0.64f, centerY),
                strokeWidth = 2.5.dp.toPx()
            )
            // Left Plates
            drawRoundRect(Color.White, Offset(size.width * 0.04f, size.height * 0.30f), Size(size.width * 0.06f, size.height * 0.40f), CornerRadius(6f, 6f), stroke)
            drawRoundRect(Color.White, Offset(size.width * 0.12f, size.height * 0.18f), Size(size.width * 0.08f, size.height * 0.64f), CornerRadius(8f, 8f), stroke)
            drawRoundRect(Color.White, Offset(size.width * 0.22f, size.height * 0.10f), Size(size.width * 0.12f, size.height * 0.80f), CornerRadius(10f, 10f), stroke)

            // Right Plates
            drawRoundRect(Color.White, Offset(size.width * 0.66f, size.height * 0.10f), Size(size.width * 0.12f, size.height * 0.80f), CornerRadius(10f, 10f), stroke)
            drawRoundRect(Color.White, Offset(size.width * 0.80f, size.height * 0.18f), Size(size.width * 0.08f, size.height * 0.64f), CornerRadius(8f, 8f), stroke)
            drawRoundRect(Color.White, Offset(size.width * 0.90f, size.height * 0.30f), Size(size.width * 0.06f, size.height * 0.40f), CornerRadius(6f, 6f), stroke)
        }

        // Animated Coral Dot Wave Curve
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .align(Alignment.Center)
                .offset(y = 95.dp)
        ) {
            val w = size.width
            val h = size.height

            val curvePath = Path().apply {
                moveTo(0f, h * 0.78f)
                cubicTo(w * 0.35f, h * 0.75f, w * 0.55f, h * 0.15f, w, h * 0.10f)
            }

            // Faint Full Curve
            drawPath(
                path = curvePath,
                color = Color.White.copy(alpha = 0.08f),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Dashed Active Trail up to Dot
            val dotX = w * (0.18f + 0.65f * progress.value)
            val dotY = h * (0.76f - 0.62f * progress.value)

            drawLine(
                color = AccentCoral.copy(alpha = 0.6f),
                start = Offset(0f, h * 0.78f),
                end = Offset(dotX, dotY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )

            // Glowing Coral Dot
            drawCircle(color = AccentCoral.copy(alpha = 0.3f), radius = 12.dp.toPx(), center = Offset(dotX, dotY))
            drawCircle(color = AccentCoral, radius = 5.dp.toPx(), center = Offset(dotX, dotY))
        }

        // Bottom 4 Indicators + GYMNESTIC Title
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .width(if (index == 3) 18.dp else 10.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (index == 3) Color.White else Color.Gray.copy(alpha = 0.4f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)) {
                        append("GYMNES")
                    }
                    withStyle(SpanStyle(color = AccentCoral, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)) {
                        append("TIC")
                    }
                },
                fontSize = 18.sp
            )
        }
    }
}
