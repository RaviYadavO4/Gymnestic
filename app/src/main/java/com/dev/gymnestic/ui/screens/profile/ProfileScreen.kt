package com.dev.gymnestic.ui.screens.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.ui.theme.AccentCoral
import com.dev.gymnestic.ui.theme.BgDark
import com.dev.gymnestic.ui.theme.CardDeepDark
import com.dev.gymnestic.ui.theme.DividerDark
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Top Bar with Working Edit Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(text = "My Profile", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { viewModel.showEditSheet(true) }) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = AccentCoral)
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Avatar & User Info Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = profile.avatarRes),
                contentDescription = profile.fullName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(105.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, Color.White, CircleShape)
            )

            Spacer(modifier = Modifier.width(20.dp))

            Column {
                Text(text = profile.fullName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = profile.role, color = Color.Gray, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = profile.phone, color = Color.Gray, fontSize = 13.sp)

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardDeepDark)
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Text(text = profile.level, color = AccentCoral, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Sleek Body Metrics & BMI Calculator Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardDeepDark)
                .clickable { viewModel.showEditSheet(true) }
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "BMI Score", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${profile.bmiScore}",
                        color = AccentCoral,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = profile.bmiCategory,
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "${profile.weightKg} kg", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Weight", color = Color.Gray, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "${profile.heightCm.toInt()} cm", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Height", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // About Me
        Text(text = "About me", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = profile.aboutMe, color = Color.Gray, fontSize = 13.sp, lineHeight = 20.sp)

        Spacer(modifier = Modifier.height(24.dp))

        // My Skill
        Text(text = "My Skill", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "10 list skill", color = Color.Gray, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(profile.skills) { skill ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardDeepDark)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(text = skill, color = Color.LightGray, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Social Media & Logout
        Text(text = "Social Media", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "Follow me at", color = Color.Gray, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SocialChipCard(badge = "f", handle = profile.facebookHandle, modifier = Modifier.weight(1f))
            SocialChipCard(badge = "t", handle = profile.twitterHandle, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SocialChipCard(badge = "YT", handle = profile.youtubeHandle, modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardDeepDark)
                    .clickable { onLogout() }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = AccentCoral, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Logout", color = AccentCoral, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Edit Profile & BMI Modal Bottom Sheet
    if (state.isEditSheetVisible) {
        var nameInput by remember { mutableStateOf(profile.fullName) }
        var roleInput by remember { mutableStateOf(profile.role) }
        var aboutInput by remember { mutableStateOf(profile.aboutMe) }
        var weightInput by remember { mutableStateOf(profile.weightKg.toString()) }
        var heightInput by remember { mutableStateOf(profile.heightCm.toInt().toString()) }

        ModalBottomSheet(
            onDismissRequest = { viewModel.showEditSheet(false) },
            containerColor = Color(0xFF1A1A1A)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(text = "Edit Profile & Body Metrics", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                ProfileInputField(value = nameInput, onValueChange = { nameInput = it }, label = "Full Name")
                Spacer(modifier = Modifier.height(10.dp))
                ProfileInputField(value = roleInput, onValueChange = { roleInput = it }, label = "Profession / Role")
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileInputField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = "Weight (kg)",
                        isNumeric = true,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileInputField(
                        value = heightInput,
                        onValueChange = { heightInput = it },
                        label = "Height (cm)",
                        isNumeric = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ProfileInputField(value = aboutInput, onValueChange = { aboutInput = it }, label = "About Me")
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { viewModel.saveProfile(nameInput, roleInput, aboutInput, weightInput, heightInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCoral),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Save & Calculate BMI", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
@Composable
private fun ProfileInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isNumeric: Boolean = false,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.Gray, fontSize = 12.sp) },
        singleLine = true,
        keyboardOptions = if (isNumeric) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = AccentCoral,
            unfocusedBorderColor = DividerDark
        ),
        modifier = modifier
    )
}
@Composable
private fun SocialChipCard(
    badge: String,
    handle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardDeepDark)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = badge, color = Color.Gray, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = handle, color = Color.LightGray, fontSize = 13.sp, maxLines = 1)
    }
}