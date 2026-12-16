package com.dev.gymnestic.ui.screens.statistic

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.ui.theme.AccentCoral
import com.dev.gymnestic.ui.theme.AccentOrange
import com.dev.gymnestic.ui.theme.BgDark
import com.dev.gymnestic.ui.theme.CardDark
import com.dev.gymnestic.ui.theme.CardDeepDark
import com.dev.gymnestic.ui.theme.DividerDark
import org.koin.androidx.compose.koinViewModel

@Composable
fun StatisticScreen(
    viewModel: StatisticViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val stats = state ?: return

    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animProgress.animateTo(1f, animationSpec = tween(1000))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(text = "Building Progress", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { }) {
                Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Top Circular Progress Card (89 Percent)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardDeepDark)
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(125.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 14.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                        drawArc(
                            color = DividerDark,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(diameter, diameter),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        val sweep = (stats.percentage / 100f) * 360f * animProgress.value
                        drawArc(
                            brush = Brush.sweepGradient(listOf(AccentCoral, AccentOrange, AccentCoral)),
                            startAngle = -90f,
                            sweepAngle = -sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(diameter, diameter),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(stats.percentage * animProgress.value).toInt()}",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = "Percent", color = Color.Gray, fontSize = 11.sp)
                    }
                }

                Column(modifier = Modifier.padding(end = 12.dp)) {
                    Text(text = "Total Activity", color = Color.LightGray, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = AccentCoral, fontSize = 26.sp, fontWeight = FontWeight.Bold)) {
                                append("${stats.completedActivities}")
                            }
                            withStyle(SpanStyle(color = Color.Gray, fontSize = 13.sp)) {
                                append(" /${stats.totalActivities}")
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Calories Burned", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "${stats.totalCalories} KKal", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Two Small Stat Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MiniStatCard(
                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                mainValue = "${stats.distanceDone}",
                subValue = " /${stats.distanceGoal} Km",
                calories = "${stats.distanceCalories} KKal",
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                icon = Icons.Outlined.NightlightRound,
                mainValue = "${stats.sleepHours}",
                subValue = " /${stats.sleepGoal} hrs",
                calories = "${stats.sleepCalories} KKal",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Monitoring", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(text = "Daily progress", color = Color.Gray, fontSize = 13.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Daily Progress Bar Chart Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardDeepDark)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                stats.weeklyBars.forEach { bar ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (bar.labelValue != null) {
                            Text(text = "${bar.labelValue}", color = AccentCoral, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height((110 * bar.value * animProgress.value).dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = if (bar.isHighlighted) {
                                            listOf(AccentCoral, Color.Transparent)
                                        } else {
                                            listOf(Color(0xFFD9D9D9), Color.Transparent)
                                        }
                                    )
                                )
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = bar.day, color = Color.LightGray, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
@Composable
private fun MiniStatCard(
    icon: ImageVector,
    mainValue: String,
    subValue: String,
    calories: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CardDeepDark)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CardDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AccentCoral, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = AccentCoral, fontSize = 20.sp, fontWeight = FontWeight.Bold)) {
                        append(mainValue)
                    }
                    withStyle(SpanStyle(color = Color.Gray, fontSize = 12.sp)) {
                        append(subValue)
                    }
                }
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(text = "Calories Burned", color = Color.Gray, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = calories, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}