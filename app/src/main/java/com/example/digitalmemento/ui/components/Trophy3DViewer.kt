package com.example.digitalmemento.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.digitalmemento.ui.theme.AccentGold
import com.example.digitalmemento.ui.theme.DarkBackground
import com.example.digitalmemento.ui.theme.DarkSurfaceBorder
import com.example.digitalmemento.ui.theme.DarkSurfaceElevated
import com.example.digitalmemento.ui.theme.TextPrimary
import com.example.digitalmemento.ui.theme.TextSecondary
import com.example.digitalmemento.utils.Constants

/**
 * Interactive 3D Trophy viewer Composable.
 * Leverages Android WebView to render high fidelity WebGL 3D trophies
 * with touch-based 360-degree orbit rotation, pinch zoom, and Compose action buttons.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Trophy3DViewer(
    trophyType: String,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isAutoRotating by remember { mutableStateOf(true) }

    LaunchedEffect(trophyType, webViewRef) {
        webViewRef?.evaluateJavascript("javascript:window.setTrophyType('$trophyType');", null)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(DarkBackground)
            .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(20.dp))
    ) {
        // WebView 3D Canvas
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(AndroidColor.TRANSPARENT)
                    setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        allowFileAccess = true
                        allowContentAccess = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                    }

                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            isLoading = false
                            view?.evaluateJavascript(
                                "javascript:window.setTrophyType('$trophyType');",
                                null
                            )
                        }
                    }

                    webChromeClient = WebChromeClient()

                    loadUrl("file:///android_asset/trophy_viewer.html")
                    webViewRef = this
                }
            },
            update = { view ->
                view.evaluateJavascript("javascript:window.setTrophyType('$trophyType');", null)
            }
        )

        // Loading overlay
        AnimatedVisibility(
            visible = isLoading,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBackground),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = AccentGold,
                    modifier = Modifier.size(36.dp),
                    strokeWidth = 3.dp
                )
            }
        }

        // Hint overlay at the top right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .background(
                    DarkSurfaceElevated.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(20.dp)
                )
                .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "Touch to Rotate 360°",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }

        // Overlay 3D Controls at the bottom
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Auto Rotate Toggle
            FilledIconButton(
                onClick = {
                    val nextState = !isAutoRotating
                    isAutoRotating = nextState
                    webViewRef?.evaluateJavascript(
                        "javascript:window.toggleAutoRotate($nextState);",
                        null
                    )
                },
                modifier = Modifier.size(38.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = DarkSurfaceElevated.copy(alpha = 0.9f),
                    contentColor = if (isAutoRotating) AccentGold else TextSecondary
                )
            ) {
                Icon(
                    imageVector = if (isAutoRotating) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Toggle Auto Rotation",
                    modifier = Modifier.size(18.dp)
                )
            }

            // Zoom controls and reset
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Zoom Out
                FilledIconButton(
                    onClick = {
                        webViewRef?.evaluateJavascript("javascript:window.zoomOut();", null)
                    },
                    modifier = Modifier.size(38.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = DarkSurfaceElevated.copy(alpha = 0.9f),
                        contentColor = TextPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Zoom Out",
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Zoom In
                FilledIconButton(
                    onClick = {
                        webViewRef?.evaluateJavascript("javascript:window.zoomIn();", null)
                    },
                    modifier = Modifier.size(38.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = DarkSurfaceElevated.copy(alpha = 0.9f),
                        contentColor = TextPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Zoom In",
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Reset View
                FilledIconButton(
                    onClick = {
                        isAutoRotating = true
                        webViewRef?.evaluateJavascript("javascript:window.resetView();", null)
                    },
                    modifier = Modifier.size(38.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = DarkSurfaceElevated.copy(alpha = 0.9f),
                        contentColor = TextPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = "Reset View",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
