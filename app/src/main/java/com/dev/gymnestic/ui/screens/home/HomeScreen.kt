package com.dev.gymnestic.ui.screens.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.domain.model.ActivityProgram
import com.dev.gymnestic.domain.model.HomeDashboard
import com.dev.gymnestic.ui.theme.AccentCoral
import com.dev.gymnestic.ui.theme.BgDark
import com.dev.gymnestic.ui.theme.CardDark
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
    onProgramClick: (String) -> Unit,
    onOpenFoodAnalytics: () -> Unit,
    onOpenMeditation: () -> Unit,
    onOpenRunning: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var menuExpanded by remember { mutableStateOf(false) }

    val dashboard = state ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Welcome, ${dashboard.userName} !",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dashboard.currentDate,
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                }

                // 3-Dots Quick Menu for Extra Screens (Food, Meditation, Running)
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.White)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = CardDark
                    ) {
                        DropdownMenuItem(
                            text = { Text("Food Analytics", color = Color.White) },
                            onClick = { menuExpanded = false; onOpenFoodAnalytics() }
                        )
                        DropdownMenuItem(
                            text = { Text("Meditation Player", color = Color.White) },
                            onClick = { menuExpanded = false; onOpenMeditation() }
                        )
                        DropdownMenuItem(
                            text = { Text("Running Monitor", color = Color.White) },
                            onClick = { menuExpanded = false; onOpenRunning() }
                        )
                    }
                }
            }
        }

        // Current Status Card with Animated Wave Chart
        item {
            CurrentStatusCard(dashboard)
        }

        // Activity Section Title
        item {
            Column {
                Text(
                    text = "Activity",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Choose your program",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }

        // Activity Cards with Real Drawable Images
        items(dashboard.programs, key = { it.id }) { program ->
            ActivityCard(
                program = program,
                onClick = {
                    if (program.id == "3") onOpenRunning()
                    else onProgramClick(program.title.replace("\n", " "))
                }
            )
        }
    }
}

@Composable
fun CurrentStatusCard(dashboard: HomeDashboard) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        animProgress.animateTo(1f, animationSpec = tween(1000))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(modifier = Modifier.padding(vertical = 18.dp)) {
            Text(
                text = "Current Status",
                color = Color.LightGray,
                fontSize = 15.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Smooth Wave Graph
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                val width = size.width
                val height = size.height
                val points = dashboard.statusPoints
                val stepX = width / (points.size - 1)

                val path = Path().apply {
                    moveTo(0f, height * (1f - points[0] * animProgress.value))
                    for (i in 0 until points.size - 1) {
                        val x1 = i * stepX
                        val y1 = height * (1f - points[i] * animProgress.value)
                        val x2 = (i + 1) * stepX
                        val y2 = height * (1f - points[i + 1] * animProgress.value)
                        val midX = (x1 + x2) / 2f
                        cubicTo(midX, y1, midX, y2, x2, y2)
                    }
                }

                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(AccentCoral.copy(alpha = 0.45f), Color.Transparent)
                    )
                )

                drawPath(
                    path = path,
                    color = AccentCoral,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Day Labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("day 1", "day 2", "day 3", "day 4", "day 5").forEach { day ->
                    Text(text = day, color = Color.Gray, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Stats (78 BPM, 340 KKAL, 120 Weight)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatMetric(value = "${dashboard.bpm}", label = "BPM")
                StatMetric(value = "${dashboard.kkal}", label = "KKAL")
                StatMetric(value = "${dashboard.weight}", label = "Weight")
            }
        }
    }
}

@Composable
private fun StatMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun ActivityCard(program: ActivityProgram, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(145.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF262626))
            .clickable { onClick() }
    ) {
        // Real Background Photo from res/drawable
        Image(
            painter = painterResource(id = program.imageRes),
            contentDescription = program.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle Dark Gradient Overlay for Text Readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)
                    )
                )
        )

        // Bottom-left frosted overlay box matching your Figma UI
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.58f)
                .background(Color(0xCC2C2C2C))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = program.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 18.sp
                )
                Row {
                    for (i in 1..3) {
                        Icon(
                            imageVector = if (i <= program.rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = null,
                            tint = AccentCoral,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}