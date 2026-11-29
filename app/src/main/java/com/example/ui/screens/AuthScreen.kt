package com.example.ui.screens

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.NeoBrutalButton
import com.example.ui.components.NeoBrutalSurface
import com.example.ui.theme.AlertRed
import com.example.ui.theme.BrightYellow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SoftPurple

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = CreamBackground,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            // Decorative Neo-Brutalist geometric pops in the corners
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 36.dp, y = (-20).dp)
                    .size(130.dp)
                    .background(BrightYellow, CircleShape)
                    .border(2.5.dp, InkBlack, CircleShape)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-44).dp, y = 24.dp)
                    .size(150.dp)
                    .background(HotPink, CircleShape)
                    .border(2.5.dp, InkBlack, CircleShape)
            )

            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(LimeGreen, RoundedCornerShape(12.dp))
                            .border(2.5.dp, InkBlack, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = InkBlack,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Text(
                        text = "StreakUp",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkBlack,
                    )
                }

                Text(
                    text = "Your journey\nstarts now.",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp, lineHeight = 44.sp),
                    color = InkBlack,
                )

                Text(
                    text = "Track your daily streaks with live second-by-second counters, bold milestone progress, and automatic cloud backup.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedInk,
                )

                // Neo-Brutalist preview card
                NeoBrutalSurface(
                    backgroundColor = CardSurface,
                    cornerRadius = 20.dp,
                    shadowOffset = 5.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(BrightYellow, RoundedCornerShape(10.dp))
                                    .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "DAY 024",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkBlack,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    ElectricBlue to Icons.Outlined.MenuBook,
                                    HotPink to Icons.Outlined.StarBorder,
                                    LimeGreen to Icons.Outlined.FitnessCenter,
                                ).forEach { (bg, icon) ->
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(bg, RoundedCornerShape(8.dp))
                                            .border(2.dp, InkBlack, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = InkBlack,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                "24" to "Days" to ElectricBlue,
                                "08" to "Hrs" to SoftPurple,
                                "32" to "Min" to LimeGreen,
                                "15" to "Sec" to BrightYellow,
                            ).forEach { (pair, bg) ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(bg.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                        .border(2.dp, InkBlack, RoundedCornerShape(12.dp))
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = pair.first,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = InkBlack,
                                    )
                                    Text(
                                        text = pair.second,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedInk,
                                    )
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HotPink.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .border(2.dp, AlertRed, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkBlack,
                        )
                    }
                }

                if (isLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            color = InkBlack,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                } else {
                    NeoBrutalButton(
                        text = "SIGN IN WITH GOOGLE",
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                },
                            )
                        },
                        containerColor = BrightYellow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_sign_in_button"),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
