package com.dev.gymnestic.ui.screens.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.ui.theme.AccentCoral
import com.dev.gymnestic.ui.theme.BgDark
import com.dev.gymnestic.ui.theme.CardDeepDark
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel = koinViewModel(),
    onNavigateToSignUp: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isAuthenticated) {
        if (state.isAuthenticated) onLoginSuccess()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        // Subtle Background Watermark Dumbbells matching Figma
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

            // Pill Username Field
            AuthPillTextField(
                value = state.fullName,
                onValueChange = viewModel::onFullNameChange,
                placeholder = "Username",
                leadingIcon = Icons.Default.Person
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Pill Password Field
            AuthPillTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                placeholder = "Password",
                leadingIcon = Icons.Default.Lock,
                isPassword = true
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

            // Coral Pill "Login" Button
            Button(
                onClick = {
                    // Use username field for login
                    viewModel.onEmailChange(state.fullName)
                    viewModel.login()
                },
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
                        text = "Login",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(42.dp))

            // "login with" + 3 Circular Social Icons (f, g+, bird)
            Text(
                text = "login with",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SocialLoginCircle(label = "f", onClick = onLoginSuccess)
                SocialLoginCircle(label = "g⁺", onClick = onLoginSuccess)
                SocialLoginCircle(label = "𝕏", onClick = onLoginSuccess)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Underlined "Forgot Password?" & Sign Up Link
            Text(
                text = "Forgot Password?",
                color = Color.White,
                fontSize = 14.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .clickable { onNavigateToSignUp() }
            )

            Row(modifier = Modifier.padding(bottom = 26.dp)) {
                Text(text = "Don't have an Account? ", color = Color.Gray, fontSize = 13.sp)
                Text(
                    text = "Sign Up",
                    color = Color(0xFF4285F4),
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onNavigateToSignUp() }
                )
            }
        }
    }
}

@Composable
internal fun GymnesticBrandLogo() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // White Outline Dumbbell matching Figma
        Canvas(modifier = Modifier.size(100.dp, 56.dp)) {
            drawDumbbellIcon(Color.White, strokeWidthPx = 2.4.dp.toPx())
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = Color.White,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )
                ) { append("GYMNES") }
                withStyle(
                    SpanStyle(
                        color = AccentCoral,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )
                ) { append("TIC") }
            },
            fontSize = 22.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Be an Inspiration",
            color = Color.Gray,
            fontSize = 14.sp,
            fontStyle = FontStyle.Italic
        )
    }
}

@Composable
internal fun AuthPillTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = { Text(text = placeholder, color = Color(0xFF6E6E6E), fontSize = 14.sp) },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = Color(0xFF6E6E6E),
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(20.dp)
            )
        },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CardDeepDark,
            unfocusedContainerColor = CardDeepDark,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = AccentCoral,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(28.dp))
    )
}

@Composable
private fun SocialLoginCircle(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFF3A3A3A))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = BgDark,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
internal fun AuthBackgroundWatermarks() {
    Canvas(modifier = Modifier.fillMaxSize()) {
// Left Faint Dumbbell
        drawContext.canvas.save()
        drawContext.canvas.translate(-20.dp.toPx(), size.height * 0.21f)
        drawDumbbellOutlineBox(Color.White.copy(alpha = 0.08f), 70.dp.toPx(), 42.dp.toPx())
        drawContext.canvas.restore()
// Right Faint Dumbbell
        drawContext.canvas.save()
        drawContext.canvas.translate(size.width - 55.dp.toPx(), size.height * 0.28f)
        drawDumbbellOutlineBox(Color.White.copy(alpha = 0.08f), 85.dp.toPx(), 50.dp.toPx())
        drawContext.canvas.restore()
    }
}
private fun DrawScope.drawDumbbellIcon(color: Color, strokeWidthPx: Float) {
    val stroke = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
    val centerY = size.height / 2f
    drawLine(color, Offset(size.width * 0.36f, centerY), Offset(size.width * 0.64f, centerY), strokeWidth = strokeWidthPx)
    drawRoundRect(color, Offset(size.width * 0.06f, size.height * 0.28f), Size(size.width * 0.06f, size.height * 0.44f), CornerRadius(5f, 5f), stroke)
    drawRoundRect(color, Offset(size.width * 0.14f, size.height * 0.16f), Size(size.width * 0.08f, size.height * 0.68f), CornerRadius(7f, 7f), stroke)
    drawRoundRect(color, Offset(size.width * 0.24f, size.height * 0.08f), Size(size.width * 0.10f, size.height * 0.84f), CornerRadius(9f, 9f), stroke)
    drawRoundRect(color, Offset(size.width * 0.66f, size.height * 0.08f), Size(size.width * 0.10f, size.height * 0.84f), CornerRadius(9f, 9f), stroke)
    drawRoundRect(color, Offset(size.width * 0.78f, size.height * 0.16f), Size(size.width * 0.08f, size.height * 0.68f), CornerRadius(7f, 7f), stroke)
    drawRoundRect(color, Offset(size.width * 0.88f, size.height * 0.28f), Size(size.width * 0.06f, size.height * 0.44f), CornerRadius(5f, 5f), stroke)
}
private fun DrawScope.drawDumbbellOutlineBox(color: Color, w: Float, h: Float) {
    val stroke = Stroke(width = 2.dp.toPx())
    val cy = h / 2f
    drawLine(color, Offset(w * 0.36f, cy), Offset(w * 0.64f, cy), strokeWidth = 2.dp.toPx())
    drawRoundRect(color, Offset(w * 0.06f, h * 0.28f), Size(w * 0.06f, h * 0.44f), CornerRadius(4f, 4f), stroke)
    drawRoundRect(color, Offset(w * 0.15f, h * 0.15f), Size(w * 0.08f, h * 0.70f), CornerRadius(6f, 6f), stroke)
    drawRoundRect(color, Offset(w * 0.25f, h * 0.08f), Size(w * 0.09f, h * 0.84f), CornerRadius(8f, 8f), stroke)
    drawRoundRect(color, Offset(w * 0.66f, h * 0.08f), Size(w * 0.09f, h * 0.84f), CornerRadius(8f, 8f), stroke)
    drawRoundRect(color, Offset(w * 0.77f, h * 0.15f), Size(w * 0.08f, h * 0.70f), CornerRadius(6f, 6f), stroke)
    drawRoundRect(color, Offset(w * 0.88f, h * 0.28f), Size(w * 0.06f, h * 0.44f), CornerRadius(4f, 4f), stroke)
}