package com.dev.gymnestic.ui.screens.main

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dev.gymnestic.ui.navigation.Screen
import com.dev.gymnestic.ui.screens.activity.ActivityDetailsScreen
import com.dev.gymnestic.ui.screens.article.ArticleDetailScreen
import com.dev.gymnestic.ui.screens.article.ArticleListScreen
import com.dev.gymnestic.ui.screens.home.HomeScreen
import com.dev.gymnestic.ui.screens.profile.ProfileScreen
import com.dev.gymnestic.ui.screens.statistic.StatisticScreen
import com.dev.gymnestic.ui.screens.wellness.FoodAnalyticsScreen
import com.dev.gymnestic.ui.screens.wellness.MeditationPlayerScreen
import com.dev.gymnestic.ui.screens.wellness.RunningMonitorScreen
import com.dev.gymnestic.ui.theme.AccentCoral
import com.dev.gymnestic.ui.theme.BgDark
import com.dev.gymnestic.ui.theme.CardDark
import com.dev.gymnestic.ui.theme.TextSecondary

@Composable
fun MainContainerScreen(onLogout: () -> Unit) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // केवल इन 4 मुख्य टैब्स पर GymBottomBar दिखेगा;
    // FoodAnalytics, ActivityDetails, ArticleDetails, Meditation, और Running पर अपने आप छिप जाएगा
    val tabRoutes = listOf(
        Screen.Home.route,
        Screen.Statistics.route,
        Screen.Articles.route,
        Screen.Profile.route
    )

    val selectedIndex = tabRoutes.indexOf(currentRoute)
    val showBottomBar = selectedIndex != -1

    Scaffold(
        containerColor = BgDark,
        bottomBar = {
            if (showBottomBar) {
                GymBottomBar(
                    selectedIndex = selectedIndex,
                    onSelectTab = { index ->
                        val targetRoute = tabRoutes[index]
                        if (targetRoute != currentRoute) {
                            navController.navigate(targetRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            // Tab 0: Home
            composable(Screen.Home.route) {
                HomeScreen(
                    onProgramClick = { title ->
                        navController.navigate(Screen.ActivityDetails.createRoute(title))
                    },
                    onOpenFoodAnalytics = {
                        navController.navigate(Screen.FoodAnalytics.route)
                    },
                    onOpenMeditation = {
                        navController.navigate(Screen.MeditationPlayer.route)
                    },
                    onOpenRunning = {
                        navController.navigate(Screen.RunningMonitor.route)
                    }
                )
            }

            // Tab 1: Statistics
            composable(Screen.Statistics.route) {
                StatisticScreen(
                    onBackClick = { navController.navigate(Screen.Home.route) }
                )
            }

            // Tab 2: Articles
            composable(Screen.Articles.route) {
                ArticleListScreen(
                    onBackClick = { navController.navigate(Screen.Home.route) },
                    onArticleClick = { articleId ->
                        navController.navigate(Screen.ArticleDetails.createRoute(articleId))
                    }
                )
            }

            // Tab 3: Profile
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onBackClick = { navController.navigate(Screen.Home.route) },
                    onLogout = onLogout
                )
            }

            // Full-Screen Detail & Wellness Screens (Bottom bar hidden here)
            composable(
                route = Screen.FoodAnalytics.route,
                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(350)) },
                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(350)) }
            ) {
                FoodAnalyticsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.ActivityDetails.route,
                arguments = listOf(navArgument("programName") { type = NavType.StringType }),
                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(350)) },
                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(350)) }
            ) { backStackEntry ->
                val programName = backStackEntry.arguments?.getString("programName") ?: "Build your Body"
                ActivityDetailsScreen(
                    programName = programName,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.ArticleDetails.route,
                arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(350)) },
                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(350)) }
            ) { backStackEntry ->
                val articleId = backStackEntry.arguments?.getString("articleId") ?: "1"
                ArticleDetailScreen(
                    articleId = articleId,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.MeditationPlayer.route,
                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(350)) },
                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(350)) }
            ) {
                MeditationPlayerScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.RunningMonitor.route,
                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(350)) },
                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(350)) }
            ) {
                RunningMonitorScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun GymBottomBar(
    selectedIndex: Int,
    onSelectTab: (Int) -> Unit
) {
    val items = listOf(
        Icons.Outlined.Home to "Home",
        Icons.Outlined.BarChart to "Stats",
        Icons.Outlined.Article to "Articles",
        Icons.Outlined.PersonOutline to "Profile"
    )

    Surface(
        color = CardDark,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, (icon, label) ->
                val isSelected = selectedIndex == index

                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) AccentCoral else TextSecondary,
                    label = "tabTint"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.15f else 1.0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "tabScale"
                )
                val dotSize by animateDpAsState(
                    targetValue = if (isSelected) 6.dp else 0.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "dotSize"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectTab(index) }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier
                            .size(24.dp)
                            .scale(iconScale)
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .clip(CircleShape)
                            .background(AccentCoral)
                    )
                }
            }
        }
    }
}