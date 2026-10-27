package com.example.digitalmemento.ui.recipient

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalmemento.data.model.Memento
import com.example.digitalmemento.ui.components.ErrorView
import com.example.digitalmemento.ui.components.LoadingView
import com.example.digitalmemento.ui.components.PrimaryButton
import com.example.digitalmemento.ui.components.SecondaryButton
import com.example.digitalmemento.ui.components.Trophy3DViewer
import com.example.digitalmemento.ui.theme.AccentGold
import com.example.digitalmemento.ui.theme.DarkBackground
import com.example.digitalmemento.ui.theme.DarkSurface
import com.example.digitalmemento.ui.theme.DarkSurfaceBorder
import com.example.digitalmemento.ui.theme.DarkSurfaceElevated
import com.example.digitalmemento.ui.theme.SuccessGreen
import com.example.digitalmemento.ui.theme.TextMuted
import com.example.digitalmemento.ui.theme.TextPrimary
import com.example.digitalmemento.ui.theme.TextSecondary
import com.example.digitalmemento.utils.Constants
import com.example.digitalmemento.utils.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MementoScreen(
    mementoId: String,
    viewModel: RecipientViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToMyMementos: () -> Unit
) {
    val mementoDetailState by viewModel.mementoDetailState.collectAsState()
    val claimState by viewModel.claimState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(mementoId) {
        viewModel.loadMementoDetail(mementoId)
    }

    LaunchedEffect(claimState) {
        when (val state = claimState) {
            is UiState.Success -> {
                snackbarHostState.showSnackbar("Memento successfully claimed & saved to your cabinet!")
                viewModel.resetClaimState()
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.resetClaimState()
            }
            else -> {}
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Personalized Memento", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToHome) {
                        Icon(Icons.Default.Home, contentDescription = "Home", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when (val state = mementoDetailState) {
            is UiState.Loading -> {
                LoadingView(message = "Loading your 3D Memento...", modifier = Modifier.padding(innerPadding))
            }
            is UiState.Error -> {
                ErrorView(
                    message = state.message,
                    onRetry = { viewModel.loadMementoDetail(mementoId) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            is UiState.Success -> {
                val memento = state.data
                val isClaimed = memento.status == Constants.STATUS_CLAIMED

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Claim Status Banner
                    if (isClaimed) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SuccessGreen.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .border(1.dp, SuccessGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp, horizontal = 14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Claimed & Saved in My Mementos",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SuccessGreen
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Main Award Trophy Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = androidx.compose.ui.graphics.SolidColor(DarkSurfaceBorder)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "DIGITAL MEMENTO OF APPRECIATION",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGold,
                                letterSpacing = 1.5.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Interactive 3D Trophy Viewer with Rotate, Zoom, and Reset View
                            Trophy3DViewer(
                                trophyType = memento.trophyModelUrl,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "Presented To",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = memento.recipientName,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = memento.recipientDesignation,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AccentGold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = memento.eventName,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = memento.organizationName,
                                fontSize = 13.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Citation Message
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DarkSurfaceElevated, shape = RoundedCornerShape(12.dp))
                                    .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(12.dp))
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "\"${memento.appreciationMessage}\"",
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                    lineHeight = 19.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Token / ID", fontSize = 11.sp, color = TextMuted)
                                    Text(
                                        memento.id,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentGold
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Status", fontSize = 11.sp, color = TextMuted)
                                    Text(
                                        if (isClaimed) "Verified & Saved" else "Pending Claim",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isClaimed) SuccessGreen else AccentGold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Action Buttons (Claim Memento if not claimed, Share, Cabinet)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isClaimed) {
                            PrimaryButton(
                                text = "Claim & Save Memento",
                                onClick = { viewModel.claimMemento(memento.id) },
                                isLoading = claimState is UiState.Loading,
                                containerColor = AccentGold,
                                contentColor = DarkBackground
                            )
                        }

                        // Native Share Action
                        SecondaryButton(
                            text = "Share Achievement",
                            onClick = {
                                val shareText = buildString {
                                    append("🏆 Proud to receive this Digital Memento!\n\n")
                                    append("Presented To: ${memento.recipientName}\n")
                                    append("Role: ${memento.recipientDesignation}\n")
                                    append("Event: ${memento.eventName}\n")
                                    append("Organization: ${memento.organizationName}\n")
                                    append("Citation: \"${memento.appreciationMessage}\"\n\n")
                                    append("Memento ID: ${memento.id}\n")
                                    append("Verified on Digital Memento Platform.")
                                }
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Digital Memento"))
                            }
                        )

                        if (isClaimed) {
                            SecondaryButton(
                                text = "Go to My Mementos",
                                onClick = onNavigateToMyMementos
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
            else -> {}
        }
    }
}
