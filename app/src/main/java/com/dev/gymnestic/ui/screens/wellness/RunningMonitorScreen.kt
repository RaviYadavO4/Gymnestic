package com.dev.gymnestic.ui.screens.wellness

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.ui.theme.AccentCoral
import com.dev.gymnestic.ui.theme.BgDark
import com.dev.gymnestic.ui.theme.DividerDark
import org.koin.androidx.compose.koinViewModel

@Composable
fun RunningMonitorScreen(
    viewModel: WellnessViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.toggleRunningSession()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        // Top Dark Map Canvas Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.55f)
                .background(Color(0xFF2B2B2B))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val roadColor = Color(0xFF3B3B3B)
                drawLine(roadColor, Offset(w * 0.15f, 0f), Offset(w * 0.25f, h), strokeWidth = 10f)
                drawLine(roadColor, Offset(w * 0.72f, 0f), Offset(w * 0.88f, h), strokeWidth = 10f)
                drawLine(roadColor, Offset(0f, h * 0.35f), Offset(w, h * 0.22f), strokeWidth = 10f)
                drawLine(roadColor, Offset(0f, h * 0.70f), Offset(w, h * 0.58f), strokeWidth = 10f)

                val pStart = Offset(w * 0.18f, h * 0.62f)
                val pMid1 = Offset(w * 0.32f, h * 0.74f)
                val pCurrent = Offset(w * 0.66f, h * 0.64f)
                val pTurn = Offset(w * 0.60f, h * 0.34f)
                val pDest = Offset(w * 0.84f, h * 0.25f)

                val completedPath = Path().apply {
                    moveTo(pStart.x, pStart.y)
                    lineTo(pMid1.x, pMid1.y)
                    lineTo(pCurrent.x, pCurrent.y)
                }
                drawPath(completedPath, color = AccentCoral, style = Stroke(width = 10f, cap = StrokeCap.Round))

                val remainingPath = Path().apply {
                    moveTo(pCurrent.x, pCurrent.y)
                    lineTo(pTurn.x, pTurn.y)
                    lineTo(pDest.x, pDest.y)
                }
                drawPath(remainingPath, color = Color.LightGray.copy(alpha = 0.75f), style = Stroke(width = 8f, cap = StrokeCap.Round))

                drawCircle(color = AccentCoral.copy(alpha = 0.28f), radius = 34f, center = pCurrent)
                drawCircle(color = AccentCoral, radius = 14f, center = pCurrent)
            }

            Text("Aestetic store", color = Color.LightGray, fontSize = 12.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 24.dp, start = 60.dp))
            Text("St. Garuda Monata", color = Color.LightGray, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 88.dp, top = 46.dp))
            Text("St. del monte", color = Color.LightGray, fontSize = 12.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 64.dp, bottom = 54.dp))

            Icon(Icons.Default.Flag, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.CenterStart).padding(start = 58.dp, top = 42.dp).size(26.dp))
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = AccentCoral, modifier = Modifier.align(Alignment.TopEnd).padding(end = 48.dp, top = 68.dp).size(28.dp))

            // Top Left Back + Live 120 bpm Pill
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xAA1E1E1E))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xAA4A4A4A))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = AccentCoral, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${state.liveBpm} bpm", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Floating Search Pill ("Where you go today?")
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp)
                    .offset(y = 24.dp)
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF1F1F1F))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = AccentCoral, modifier = Modifier.size(20.dp))
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .width(1.dp)
                            .height(22.dp)
                            .background(DividerDark)
                    )
                    Text(
                        text = if (state.isRunningActive) "Tracking: ${state.distanceKm} km covered" else "Where you go today?",
                        color = if (state.isRunningActive) Color.White else Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Bottom Analytics Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.45f)
                .padding(top = 36.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Average", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Heart rate analytic", color = Color.Gray, fontSize = 12.sp)
                }

                // Start / Pause Live Run Tracking Button
                Button(
                    onClick = {
                        if (!state.isRunningActive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        } else {
                            viewModel.toggleRunningSession()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isRunningActive) Color(0xFF333333) else AccentCoral
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (state.isRunningActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.isRunningActive) "Pause Run" else "Start Run",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Toggle Chips: Live BPM & Live Steps
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricChip(
                    label = "${state.liveBpm} bpm",
                    isSelected = state.selectedMetricTab == 0,
                    onClick = { viewModel.selectMetricTab(0) }
                )
                MetricChip(
                    label = "${state.liveSteps} step",
                    isSelected = state.selectedMetricTab == 1,
                    onClick = { viewModel.selectMetricTab(1) }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
// Dual Line Chart
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val w = size.width
                val h = size.height
                val bpmPoints = listOf(0.18f, 0.35f, 0.18f, 0.62f, 0.78f, 0.40f, 0.85f)
                val stepPoints = listOf(0.28f, 0.25f, 0.28f, 0.38f, 0.42f, 0.56f, 0.32f)
                val stepX = w / (bpmPoints.size - 1)
                val stepPath = Path().apply {
                    moveTo(0f, h * (1f - stepPoints[0]))
                    stepPoints.forEachIndexed { idx, p -> lineTo(idx * stepX, h * (1f - p)) }
                }
                val stepFill = Path().apply {
                    addPath(stepPath)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(stepFill, brush = Brush.verticalGradient(listOf(Color.Gray.copy(0.25f), Color.Transparent)))
                drawPath(stepPath, color = Color.Gray, style = Stroke(width = 4f))
                val bpmPath = Path().apply {
                    moveTo(0f, h * (1f - bpmPoints[0]))
                    bpmPoints.forEachIndexed { idx, p -> lineTo(idx * stepX, h * (1f - p)) }
                }
                val bpmFill = Path().apply {
                    addPath(bpmPath)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(bpmFill, brush = Brush.verticalGradient(listOf(AccentCoral.copy(0.35f), Color.Transparent)))
                drawPath(bpmPath, color = AccentCoral, style = Stroke(width = 5f))
                drawCircle(color = Color.White, radius = 9f, center = Offset(4 * stepX, h * (1f - bpmPoints[4])))
                drawCircle(color = AccentCoral, radius = 6f, center = Offset(4 * stepX, h * (1f - bpmPoints[4])))
                drawCircle(color = Color.White, radius = 9f, center = Offset(4 * stepX, h * (1f - stepPoints[4])))
                drawCircle(color = Color.Gray, radius = 6f, center = Offset(4 * stepX, h * (1f - stepPoints[4])))
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                    Text(text = day, color = Color.LightGray, fontSize = 11.sp)
                }
            }
        }
    }
}
@Composable
private fun MetricChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) AccentCoral else Color(0xFF4A4A4A))
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 6.dp)
    ) {
        Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}