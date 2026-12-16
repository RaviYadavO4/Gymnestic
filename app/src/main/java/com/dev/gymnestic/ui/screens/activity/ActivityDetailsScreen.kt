package com.dev.gymnestic.ui.screens.activity

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.domain.model.DailyGoal
import com.dev.gymnestic.domain.model.Gender
import com.dev.gymnestic.ui.theme.AccentCoral
import com.dev.gymnestic.ui.theme.BgDark
import com.dev.gymnestic.ui.theme.CardDeepDark
import com.dev.gymnestic.ui.theme.DividerDark
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityDetailsScreen(
    programName: String,
    viewModel: ActivityDetailsViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {
    LaunchedEffect(programName) {
        viewModel.setProgramTitle(programName)
    }

    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = BgDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddDialog(true) },
                containerColor = AccentCoral,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Daily Goal")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = state.programTitle,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { viewModel.showAddDialog(true) }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gender Selector Row (MALE / FEMALE)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GenderCard(
                    label = "MALE",
                    icon = Icons.Default.Man,
                    isSelected = state.selectedGender == Gender.MALE,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectGender(Gender.MALE) }
                )
                GenderCard(
                    label = "FEMALE",
                    icon = Icons.Default.Woman,
                    isSelected = state.selectedGender == Gender.FEMALE,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectGender(Gender.FEMALE) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Compact Rest / Set Countdown Timer Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardDeepDark)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = AccentCoral, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "Rest Timer", color = Color.Gray, fontSize = 11.sp)
                        Text(
                            text = "00 : %02d".format(state.timerSeconds),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = viewModel::toggleTimer,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AccentCoral)
                    ) {
                        Icon(
                            imageVector = if (state.isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Start/Pause Timer",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = viewModel::resetTimer,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF242424))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Daily Goals Header
            Text(text = "Daily Goals", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = state.subtitle, color = Color.Gray, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(16.dp))

            // Goals List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 84.dp)
            ) {
                items(state.goals, key = { it.id }) { goal ->
                    DailyGoalItem(
                        goal = goal,
                        onToggle = { viewModel.toggleGoal(goal.id) }
                    )
                }
            }
        }

        // Modal Bottom Sheet for Adding a New Goal
        if (state.isAddDialogVisible) {
            var timeInput by remember { mutableStateOf("14:30") }
            var taskInput by remember { mutableStateOf("") }

            ModalBottomSheet(
                onDismissRequest = { viewModel.showAddDialog(false) },
                containerColor = Color(0xFF1A1A1A)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Add New Daily Goal",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = timeInput,
                        onValueChange = { timeInput = it },
                        label = { Text("Time (e.g. 06:30)", color = Color.Gray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentCoral,
                            unfocusedBorderColor = DividerDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = taskInput,
                        onValueChange = { taskInput = it },
                        label = { Text("Workout or Meal Task", color = Color.Gray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentCoral,
                            unfocusedBorderColor = DividerDark
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { viewModel.addNewGoal(timeInput, taskInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCoral),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Save Goal", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
@Composable
private fun GenderCard(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) AccentCoral else Color.Gray,
        animationSpec = tween(300),
        label = "genderColor"
    )
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardDeepDark)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = label, color = contentColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
@Composable
private fun DailyGoalItem(
    goal: DailyGoal,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardDeepDark)
            .clickable { onToggle() }
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = goal.time, color = Color.LightGray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .width(1.dp)
                .height(26.dp)
                .background(DividerDark)
        )
        Text(text = goal.task, color = Color.LightGray, fontSize = 13.sp, modifier = Modifier.weight(1f))
        if (goal.isCompleted) {
            Icon(imageVector = Icons.Default.Check, contentDescription = "Completed", tint = AccentCoral, modifier = Modifier.size(22.dp))
        } else {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(2.5.dp, Color.Gray, CircleShape)
            )
        }
    }
}