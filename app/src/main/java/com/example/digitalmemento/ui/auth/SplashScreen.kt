package com.example.digitalmemento.ui.auth

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalmemento.ui.theme.AccentGold
import com.example.digitalmemento.ui.theme.DarkBackground
import com.example.digitalmemento.ui.theme.PrimaryBlue
import com.example.digitalmemento.ui.theme.TextPrimary
import com.example.digitalmemento.ui.theme.TextSecondary
import com.example.digitalmemento.utils.Constants
import com.example.digitalmemento.utils.UiState
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: AuthViewModel,
    onNavigateToOrganizer: () -> Unit,
    onNavigateToRecipient: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val splashState by viewModel.splashState.collectAsState()

    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "LogoScale"
    )

    LaunchedEffect(splashState) {
        // Minimum visual splash display time
        delay(900)
        when (val state = splashState) {
            is UiState.Success -> {
                val user = state.data
                if (user != null) {
                    if (user.role == Constants.ROLE_ORGANIZER) {
                        onNavigateToOrganizer()
                    } else {
                        onNavigateToRecipient()
                    }
                } else {
                    onNavigateToLogin()
                }
            }
            is UiState.Error -> {
                onNavigateToLogin()
            }
            is UiState.Loading, UiState.Idle -> {
                // Wait for session check
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Stylized Trophy Emblem
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .scale(scale)
                    .background(PrimaryBlue.copy(alpha = 0.2f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Logo",
                    tint = AccentGold,
                    modifier = Modifier.size(54.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "DIGITAL MEMENTO",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Digital Event Appreciation Platform",
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = AccentGold,
                strokeWidth = 2.5.dp
            )
        }
    }
}
