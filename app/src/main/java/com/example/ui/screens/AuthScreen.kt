package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.firebase.AuthResult
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.findActivity
import com.example.data.firebase.onGoogleSignInClicked
import com.example.ui.components.ErrorBanner
import com.example.ui.components.NrePanelCard
import com.example.ui.components.NreStatusBadge
import com.example.ui.theme.NreBlack
import com.example.ui.theme.NreBorder
import com.example.ui.theme.NreBorderGold
import com.example.ui.theme.NreCrimson
import com.example.ui.theme.NreCyan
import com.example.ui.theme.NreGold
import com.example.ui.theme.NreGoldSoft
import com.example.ui.theme.NrePanel
import com.example.ui.theme.NreSuccess
import com.example.ui.theme.NreTextMuted
import com.example.ui.theme.NreVoid
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    auth: FirebaseAuth,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activity) {
        if (activity != null && auth.currentUser == null) {
            isSigningIn = true
            when (val res = attemptAutoSignIn(activity, auth)) {
                is AuthResult.Success -> Unit
                is AuthResult.Cancelled, AuthResult.NoCredentials -> Unit
                is AuthResult.Error -> authError = res.message
            }
            isSigningIn = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NreVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = NrePanel,
                border = BorderStroke(1.dp, NreBorderGold)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_engine_1797136276536),
                        contentDescription = "Not Real Engine platform visual",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        NreBlack.copy(alpha = 0.4f),
                                        NreVoid.copy(alpha = 0.88f),
                                        NreVoid
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(NreCrimson, NreGold))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "N",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                            NreStatusBadge(label = "CLOUD SYNC", color = NreCyan)
                        }
                        Text(
                            text = "Not Real Engine",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Build. Fix. Run. Grow. One Engine. Sign in with Google to sync your Launch Road, Blueprints, CRM pipeline, and AI studio across devices.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NreTextMuted
                        )
                    }
                }
            }

            NrePanelCard(accentBorder = NreBorder) {
                Text(
                    text = "INCLUDED IN YOUR WORKSPACE",
                    style = MaterialTheme.typography.labelSmall,
                    color = NreGold
                )
                Spacer(Modifier.height(8.dp))
                listOf(
                    "7-Step Founder Launch Road & Asset Vault",
                    "Gemini AI Business Fixer, Blueprint Builder & 7-Mode Chat",
                    "CRM Leads & Projects Pipeline with Cloud Sync",
                    "Service Requests, Manual Checkout & Support Desk"
                ).forEach { feature ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NreSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = feature,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (!authError.isNullOrBlank()) {
                ErrorBanner(
                    message = authError!!,
                    onRetry = {
                        authError = null
                        if (activity != null && !isSigningIn) {
                            scope.launch {
                                isSigningIn = true
                                when (val res = onGoogleSignInClicked(activity, auth)) {
                                    is AuthResult.Success -> authError = null
                                    is AuthResult.Cancelled -> Unit
                                    is AuthResult.NoCredentials -> authError = "No Google account found on device."
                                    is AuthResult.Error -> authError = res.message
                                }
                                isSigningIn = false
                            }
                        }
                    }
                )
            }

            Button(
                onClick = {
                    if (activity == null) {
                        authError = "Unable to access sign-in activity."
                        return@Button
                    }
                    scope.launch {
                        authError = null
                        isSigningIn = true
                        when (val res = onGoogleSignInClicked(activity, auth)) {
                            is AuthResult.Success -> authError = null
                            is AuthResult.Cancelled -> Unit
                            is AuthResult.NoCredentials -> authError = "No Google account available. Add a Google account in device settings."
                            is AuthResult.Error -> authError = res.message
                        }
                        isSigningIn = false
                    }
                },
                enabled = !isSigningIn,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NreGold,
                    contentColor = NreBlack,
                    disabledContainerColor = NreGold.copy(alpha = 0.4f),
                    disabledContentColor = NreBlack
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(52.dp)
                    .testTag("google_sign_in_btn")
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = NreBlack,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Signing in...", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                } else {
                    Text("Continue with Google", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = NreGoldSoft,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Private user-scoped Cloud Firestore workspace",
                    style = MaterialTheme.typography.labelSmall,
                    color = NreTextMuted
                )
            }
        }
    }
}
