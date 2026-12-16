package com.dev.gymnestic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dev.gymnestic.data.local.SessionManager
import com.dev.gymnestic.ui.navigation.Screen
import com.dev.gymnestic.ui.screens.auth.LoginScreen
import com.dev.gymnestic.ui.screens.auth.SignUpScreen
import com.dev.gymnestic.ui.screens.main.MainContainerScreen
import com.dev.gymnestic.ui.screens.onboarding.OnboardingScreen
import com.dev.gymnestic.ui.theme.BgDark
import com.dev.gymnestic.ui.theme.GymnesticTheme
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            GymnesticTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgDark
                ) {
                    RootNavigation()
                }
            }
        }
    }
}

@Composable
fun RootNavigation(
    sessionManager: SessionManager = koinInject()
) {
    // DataStore se saved login state read karen (null = abhi load ho raha hai)
    val isLoggedIn by sessionManager.isLoggedIn.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    // Jab tak DataStore check kar raha hai, dark screen dikhayen taaki Onboarding flash na ho
    val loggedInState = isLoggedIn
    if (loggedInState == null) {
        Box(modifier = Modifier.fillMaxSize())
        return
    }

    val navController = rememberNavController()
    val startDestination = if (loggedInState) {
        Screen.MainContainer.route
    } else {
        Screen.Onboarding.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(animationSpec = tween(400)) },
        exitTransition = { fadeOut(animationSpec = tween(400)) }
    ) {
        // 1. Unified 4-Step Onboarding + Splash
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // 2. Login Screen
        composable(
            route = Screen.Login.route,
            enterTransition = { fadeIn(tween(400)) },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(380))
            },
            popEnterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(380))
            }
        ) {
            LoginScreen(
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route)
                },

            )
        }

        // 3. Sign Up Screen
        composable(
            route = Screen.SignUp.route,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(380))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(380))
            }
        ) {
            SignUpScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onSignUpSuccess = {
                    navController.navigate(Screen.MainContainer.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // 4. Main App Shell
        composable(
            route = Screen.MainContainer.route,
            enterTransition = { fadeIn(tween(450)) },
            exitTransition = { fadeOut(tween(350)) }
        ) {
            MainContainerScreen(
                onLogout = {
                    scope.launch {
                        sessionManager.clearSession()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}
