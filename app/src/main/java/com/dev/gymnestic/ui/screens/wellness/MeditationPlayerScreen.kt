package com.dev.gymnestic.ui.screens.wellness

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.gymnestic.R
import com.dev.gymnestic.ui.theme.AccentCoral
import com.dev.gymnestic.ui.theme.BgDark
import org.koin.androidx.compose.koinViewModel

@Composable
fun MeditationPlayerScreen(
    viewModel: WellnessViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val remaining = (state.totalSeconds - state.elapsedSeconds).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF222222))
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(text = "Meditation Time", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1.3f))
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Real Meditation Illustration from res/drawable
        Image(
            painter = painterResource(id = R.drawable.img_meditation_pose),
            contentDescription = "Meditation Illustration",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "%02d : %02d".format(remaining / 60, remaining % 60),
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "“Rilex your mind and take\na slow breathe”",
            color = Color.Gray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Slider(
            value = state.elapsedSeconds.toFloat() / state.totalSeconds.toFloat(),
            onValueChange = viewModel::seekTo,
            colors = SliderDefaults.colors(
                thumbColor = AccentCoral,
                activeTrackColor = AccentCoral,
                inactiveTrackColor = Color(0xFF333333)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "%02d:%02d".format(state.elapsedSeconds / 60, state.elapsedSeconds % 60), color = Color.Gray, fontSize = 12.sp)
            Text(text = "%02d:%02d".format(state.totalSeconds / 60, state.totalSeconds % 60), color = Color.Gray, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = viewModel::skipBackward,
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFD9D9D9))
            ) {
                Icon(Icons.Default.FastRewind, contentDescription = "Rewind", tint = BgDark)
            }

            Box(
                modifier = Modifier.size(92.dp).clip(CircleShape).background(Color(0xFF262626)),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = viewModel::togglePlayPause,
                    modifier = Modifier.size(72.dp).clip(CircleShape).background(Color(0xFFE0E0E0))
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = BgDark,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            IconButton(
                onClick = viewModel::skipForward,
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFD9D9D9))
            ) {
                Icon(Icons.Default.FastForward, contentDescription = "Forward", tint = BgDark)
            }
        }
    }
}
