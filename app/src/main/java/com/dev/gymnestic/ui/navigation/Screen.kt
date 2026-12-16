package com.dev.gymnestic.ui.navigation

sealed class Screen(val route: String) {
    // Auth & Onboarding
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object SignUp : Screen("signup")

    // Main Bottom Bar Container
    object MainContainer : Screen("main_container")

    // Bottom Bar Tabs
    object Home : Screen("home")
    object Profile : Screen("profile")
    object Articles : Screen("articles")
    object Statistics : Screen("statistics")

    // Detail & Feature Screens
    object ActivityDetails : Screen("activity_details/{programName}") {
        fun createRoute(programName: String) = "activity_details/$programName"
    }
    object ArticleDetails : Screen("article_details/{articleId}") {
        fun createRoute(articleId: String) = "article_details/$articleId"
    }
    object FoodAnalytics : Screen("food_analytics")
    object MeditationPlayer : Screen("meditation_player")
    object RunningMonitor : Screen("running_monitor")
}
