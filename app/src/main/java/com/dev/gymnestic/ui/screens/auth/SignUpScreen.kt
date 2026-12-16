package com.dev.gymnestic.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.ui.theme.AccentCoral
import com.dev.gymnestic.ui.theme.BgDark
import org.koin.androidx.compose.koinViewModel

@Composable
fun SignUpScreen(
    viewModel: AuthViewModel = koinViewModel(),
    onNavigateToLogin: () -> Unit,
    onSignUpSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isAuthenticated) {
        if (state.isAuthenticated) onSignUpSuccess()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        AuthBackgroundWatermarks()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // White Dumbbell Logo + Serif GYMNESTIC + Italic Subtitle
            GymnesticBrandLogo()

            Spacer(modifier = Modifier.height(48.dp))

            // 1. Username
            AuthPillTextField(
                value = state.fullName,
                onValueChange = viewModel::onFullNameChange,
                placeholder = "Username",
                leadingIcon = Icons.Default.Person
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 2. Password
            AuthPillTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                placeholder = "Password",
                leadingIcon = Icons.Default.Lock,
                isPassword = true
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Email Address
            AuthPillTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                placeholder = "Email Address",
                leadingIcon = Icons.Default.Email,
                keyboardType = KeyboardType.Email
            )

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.errorMessage!!,
                    color = AccentCoral,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Coral Pill "Sign Up" Button
            Button(
                onClick = viewModel::signUp,
                enabled = !state.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = AccentCoral),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text(
                        text = "Sign Up",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom "Have an Account? Login" matching Figma
            Row(modifier = Modifier.padding(bottom = 36.dp)) {
                Text(text = "Have an Account? ", color = Color.White, fontSize = 14.sp)
                Text(
                    text = "Login",
                    color = Color(0xFF4285F4),
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onNavigateToLogin() }
                )
            }
        }
    }
}