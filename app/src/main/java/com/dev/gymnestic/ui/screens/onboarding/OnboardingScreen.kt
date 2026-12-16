package com.dev.gymnestic.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.ui.theme.AccentCoral
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import kotlin.math.absoluteValue

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel = koinViewModel(),
    onFinished: () -> Unit
) {
    val pages by viewModel.pages.collectAsState()
    if (pages.isEmpty()) return

    // Total 4 steps: 0, 1, 2 (Onboarding Slides) + 3 (Splash Screen 04 Loader)
    val totalSteps = 4
    val pagerState = rememberPagerState(pageCount = { totalSteps })
    val scope = rememberCoroutineScope()
    val isFinalSplashPage = pagerState.currentPage == 3

    // Wave Loader Animation when user reaches Page 4 (Index 3)
    val waveProgress = remember { Animatable(0f) }

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage == 3) {
            waveProgress.snapTo(0f)
            waveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2000, easing = FastOutSlowInEasing)
            )
            delay(250)
            onFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        // 1. Background Gesture Layer (Pages 0..2 Parallax Images, Page 3 Splash 04 Brand Canvas)
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !isFinalSplashPage, // Lock swipe during final loading transition
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            val pageOffset = (
                    (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                    ).coerceIn(-1f, 1f)

            if (pageIndex < pages.size) {
                val page = pages[pageIndex]
                Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                    Image(
                        painter = painterResource(id = page.imageRes),
                        contentDescription = page.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.78f)
                            .graphicsLayer {
                                translationX = pageOffset * size.width * 0.35f
                                val scale = 1f + (pageOffset.absoluteValue * 0.08f)
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (pageOffset.absoluteValue * 0.45f)
                            }
                    )
                }
            } else {
                // Page 4: Exact Splash Screen 04 (Vertical Stripes + Dumbbell + Animated Coral Wave)
                SplashScreen04Layer(
                    waveProgress = waveProgress.value,
                    modifier = Modifier.graphicsLayer {
                        alpha = 1f - (pageOffset.absoluteValue * 0.5f)
                    }
                )
            }
        }

        // 2. Bottom Dark Gradient Overlay (Fades out smoothly on Splash Screen 04)
        AnimatedVisibility(
            visible = !isFinalSplashPage,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(400)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f),
                                Color.Black
                            ),
                            startY = 480f
                        )
                    )
            )
        }

        // 3. Top-Left Back Arrow (Visible only on Page 2 & 3)
        val showBack = pagerState.currentPage in 1..2
        AnimatedVisibility(
            visible = showBack,
            enter = fadeIn(tween(250)) + scaleIn(initialScale = 0.85f),
            exit = fadeOut(tween(200)),
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 10.dp, top = 8.dp)
                .align(Alignment.TopStart)
        ) {
            IconButton(
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(
                            page = (pagerState.currentPage - 1).coerceAtLeast(0),
                            animationSpec = tween(450, easing = FastOutSlowInEasing)
                        )
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // 4. Fixed Bottom Controls Container
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 36.dp, vertical = 38.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Heading & Subtitle (Pages 0..2 only)
            AnimatedVisibility(
                visible = !isFinalSplashPage,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(250))
            ) {
                val safePage = pages[pagerState.currentPage.coerceIn(0, pages.lastIndex)]
                AnimatedContent(
                    targetState = safePage,
                    transitionSpec = {
                        val isForward = targetState.pageIndex > initialState.pageIndex
                        val slideOffset = if (isForward) 28 else -28
                        (slideInVertically(tween(350)) { slideOffset } + fadeIn(tween(350)))
                            .togetherWith(slideOutVertically(tween(250)) { -slideOffset } + fadeOut(tween(250)))
                    },
                    label = "onboardingTextAnim"
                ) { page ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = page.title,
                            color = Color.White,
                            fontSize = 26.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 34.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Be an Inspiration",
                            color = Color.LightGray,
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Anchored 4-Dash Indicators (Works seamlessly across all 4 screens!)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(4) { dotIndex ->
                    val isSelected = dotIndex == pagerState.currentPage
                    val dashWidth by animateDpAsState(
                        targetValue = if (isSelected) 20.dp else 10.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "dashWidth"
                    )
                    val dashColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else Color.Gray.copy(alpha = 0.35f),
                        label = "dashColor"
                    )
                    Box(
                        modifier = Modifier
                            .width(dashWidth)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(dashColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
// Bottom Morphing Area: Button on Pages 0..2 -> "GYMNESTIC" Brand Title on Page 3
            AnimatedContent(
                targetState = isFinalSplashPage,
                transitionSpec = {
                    fadeIn(tween(400)) togetherWith fadeOut(tween(250))
                },
                label = "bottomMorphAnim"
            ) { showBrandFooter ->
                if (showBrandFooter) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = Color.White,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 4.sp
                                    )
                                ) { append("GYMNES") }
                                withStyle(
                                    SpanStyle(
                                        color = AccentCoral,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 4.sp
                                    )
                                ) { append("TIC") }
                            },
                            fontSize = 20.sp
                        )
                    }
                } else {
                    val safePage = pages[pagerState.currentPage.coerceIn(0, pages.lastIndex)]
                    val buttonContainerColor by animateColorAsState(
                        targetValue = if (safePage.isPrimaryButton) AccentCoral else AccentCoral.copy(alpha = 0.08f),
                        animationSpec = tween(350),
                        label = "btnBg"
                    )
                    val buttonTextColor by animateColorAsState(
                        targetValue = if (safePage.isPrimaryButton) Color.White else AccentCoral,
                        animationSpec = tween(350),
                        label = "btnText"
                    )
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = pagerState.currentPage + 1,
                                    animationSpec = tween(480, easing = FastOutSlowInEasing)
                                )
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = buttonContainerColor),
                        border = BorderStroke(1.2.dp, AccentCoral),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = safePage.buttonText,
                            color = buttonTextColor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun SplashScreen04Layer(
    waveProgress: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
// Subtle Vertical Gradient Stripes matching Splash Screen 04
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Brush.verticalGradient(listOf(Color(0xFF1E2226), Color(0xFF121212))))
            )
            Box(modifier = Modifier.weight(0.6f).fillMaxHeight())
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Brush.verticalGradient(listOf(Color(0xFF3A3A3A).copy(alpha = 0.45f), Color(0xFF121212))))
            )
            Box(modifier = Modifier.weight(0.5f).fillMaxHeight())
            Box(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
                    .background(Brush.verticalGradient(listOf(Color(0xFF3B1E1A).copy(alpha = 0.55f), Color(0xFF121212))))
            )
        }
// Center White Dumbbell Outline Vector
        Canvas(
            modifier = Modifier
                .size(110.dp, 64.dp)
                .align(Alignment.Center)
                .offset(y = (-35).dp)
        ) {
            val stroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            val centerY = size.height / 2f
            drawLine(Color.White, Offset(size.width * 0.36f, centerY), Offset(size.width * 0.64f, centerY), strokeWidth = 2.5.dp.toPx())
            drawRoundRect(Color.White, Offset(size.width * 0.04f, size.height * 0.30f), Size(size.width * 0.06f, size.height * 0.40f), CornerRadius(6f, 6f), stroke)
            drawRoundRect(Color.White, Offset(size.width * 0.12f, size.height * 0.18f), Size(size.width * 0.08f, size.height * 0.64f), CornerRadius(8f, 8f), stroke)
            drawRoundRect(Color.White, Offset(size.width * 0.22f, size.height * 0.10f), Size(size.width * 0.12f, size.height * 0.80f), CornerRadius(10f, 10f), stroke)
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
                .offset(y = 90.dp)
        ) {
            val w = size.width
            val h = size.height
            val curvePath = Path().apply {
                moveTo(0f, h * 0.78f)
                cubicTo(w * 0.35f, h * 0.75f, w * 0.55f, h * 0.15f, w, h * 0.10f)
            }
            drawPath(
                path = curvePath,
                color = Color.White.copy(alpha = 0.08f),
                style = Stroke(width = 1.5.dp.toPx())
            )
            val dotX = w * (0.18f + 0.65f * waveProgress)
            val dotY = h * (0.76f - 0.62f * waveProgress)
            drawLine(
                color = AccentCoral.copy(alpha = 0.6f),
                start = Offset(0f, h * 0.78f),
                end = Offset(dotX, dotY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )
            drawCircle(color = AccentCoral.copy(alpha = 0.3f), radius = 12.dp.toPx(), center = Offset(dotX, dotY))
            drawCircle(color = AccentCoral, radius = 5.dp.toPx(), center = Offset(dotX, dotY))
        }
    }
}