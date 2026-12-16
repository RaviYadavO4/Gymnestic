package com.dev.gymnestic.ui.screens.wellness

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.ui.theme.AccentCoral
import com.dev.gymnestic.ui.theme.BgDark
import com.dev.gymnestic.ui.theme.CardDeepDark
import com.dev.gymnestic.ui.theme.DividerDark
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun FoodAnalyticsScreen(
    viewModel: WellnessViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    if (state.foodItems.isEmpty()) return

    val pagerState = rememberPagerState(
        initialPage = state.selectedFoodIndex,
        pageCount = { state.foodItems.size }
    )
    val scope = rememberCoroutineScope()

    // Sync ViewModel when user swipes horizontally
    LaunchedEffect(pagerState.currentPage) {
        viewModel.selectFood(pagerState.currentPage)
    }

    val currentFood = state.foodItems[pagerState.currentPage]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. Top Black Section with Decorative Orbs & Swipeable Food Image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .background(Color.Black)
        ) {
            // Figma Decorative Background Circles
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Main Center Radial Glow behind Fruit
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF262626), Color.Black)
                    ),
                    radius = 120.dp.toPx(),
                    center = Offset(size.width * 0.5f, size.height * 0.54f)
                )

                // Top-Left Small Floating Circle
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF2C2C2C), Color.Transparent)
                    ),
                    radius = 22.dp.toPx(),
                    center = Offset(size.width * 0.19f, size.height * 0.25f)
                )

                // Bottom-Right Small Overlapping Circles
                drawCircle(
                    color = Color(0xFF1A1A1A),
                    radius = 18.dp.toPx(),
                    center = Offset(size.width * 0.85f, size.height * 0.78f)
                )
                drawCircle(
                    color = Color(0xFF222222).copy(alpha = 0.7f),
                    radius = 18.dp.toPx(),
                    center = Offset(size.width * 0.90f, size.height * 0.78f)
                )
            }

            // Top App Bar (Chevron '<' + Centered Title)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Food Analytics",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1.35f))
            }

            // Swipeable Food Image Pager (No extra chips needed—just swipe or tap Compare!)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 48.dp)
            ) { page ->
                val food = state.foodItems[page]
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = food.imageRes),
                        contentDescription = food.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(185.dp)
                    )
                }
            }
        }

        // 2. Bottom Dark Card ("Contains", GOOD/BAD Badge, Bullets, Full Compare Pill)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDark)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp, vertical = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Contains",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Analytic generator",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }

                // Exact Rectangular GOOD / BAD Badge
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .height(30.dp)
                        .background(if (currentFood.status == "GOOD") AccentCoral else Color(0xFF888888)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentFood.status,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Two-Column Nutrients List
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    currentFood.leftNutrients.forEach { NutrientBulletRow(text = it) }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    currentFood.rightNutrients.forEach { NutrientBulletRow(text = it) }
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Exact Elevated Pill Compare Button (Never squished!)
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .height(54.dp)
                    .align(Alignment.CenterHorizontally)
                    .shadow(8.dp, RoundedCornerShape(27.dp))
                    .clip(RoundedCornerShape(27.dp))
                    .background(CardDeepDark)
                    .clickable {
                        val nextPage = (pagerState.currentPage + 1) % state.foodItems.size
                        scope.launch { pagerState.animateScrollToPage(nextPage) }
                    }
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Compare",
                    tint = Color.Gray,
                    modifier = Modifier.size(22.dp)
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .width(1.dp)
                        .height(24.dp)
                        .background(DividerDark)
                )
                Text(
                    text = "Compare",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun NutrientBulletRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(AccentCoral)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            color = Color.LightGray,
            fontSize = 13.sp
        )
    }
}