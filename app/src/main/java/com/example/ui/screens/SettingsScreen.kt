package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.auth.signOutUser
import com.example.model.UiState
import com.example.ui.StreakViewModel
import com.example.ui.components.NeoBrutalButton
import com.example.ui.components.NeoBrutalIconButton
import com.example.ui.components.NeoBrutalSurface
import com.example.ui.theme.BrightYellow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.MutedInk
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: StreakViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val showSeconds = profile?.showSeconds ?: true
    val defaultMilestone = profile?.defaultMilestoneDays ?: 30L
    val currentUser = Firebase.auth.currentUser
    val milestoneOptions = listOf(7L, 21L, 30L, 60L, 100L)

    Scaffold(
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    NeoBrutalIconButton(
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button"),
                    )
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkBlack,
                    )
                }

                // Account Card
                NeoBrutalSurface(backgroundColor = CardSurface) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "ACCOUNT",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MutedInk,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            val initial = (currentUser?.displayName?.firstOrNull()
                                ?: currentUser?.email?.firstOrNull()
                                ?: 'S').uppercaseChar()
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(ElectricBlue, CircleShape)
                                    .border(2.5.dp, InkBlack, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = initial.toString(),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkBlack,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser?.displayName ?: "StreakUp Member",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkBlack,
                                )
                                Text(
                                    text = currentUser?.email ?: "Signed in with Google",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedInk,
                                )
                            }
                        }

                        NeoBrutalButton(
                            text = stringResource(R.string.btn_sign_out).uppercase(),
                            leadingIcon = Icons.AutoMirrored.Outlined.Logout,
                            containerColor = HotPink,
                            onClick = {
                                signOutUser(credentialManager = credentialManager, scope = scope)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_out_button"),
                        )
                    }
                }

                // Timer & Display Preferences
                NeoBrutalSurface(backgroundColor = CardSurface) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "PREFERENCES",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MutedInk,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Show Live Seconds",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack,
                                )
                                Text(
                                    text = "Display real-time ticking seconds on the main counter",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedInk,
                                )
                            }
                            Switch(
                                checked = showSeconds,
                                onCheckedChange = { checked ->
                                    viewModel.updatePreferences(checked, defaultMilestone)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = InkBlack,
                                    checkedTrackColor = LimeGreen,
                                    uncheckedThumbColor = InkBlack,
                                    uncheckedTrackColor = CreamBackground,
                                    uncheckedBorderColor = InkBlack,
                                ),
                                modifier = Modifier.testTag("show_seconds_switch"),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Default Milestone Target",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkBlack,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                milestoneOptions.forEach { days ->
                                    val selected = days == defaultMilestone
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) BrightYellow else CreamBackground)
                                            .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
                                            .clickable {
                                                viewModel.updatePreferences(showSeconds, days)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = "$days d",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = InkBlack,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Starter Streaks Helper
                NeoBrutalSurface(backgroundColor = CardSurface) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "STARTER TEMPLATES",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MutedInk,
                        )
                        Text(
                            text = "Add the 4 colorful starter streaks (Study Focus, No Social Media, Fitness, Personal Goals) to your grid.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedInk,
                        )
                        NeoBrutalButton(
                            text = "ADD STARTER STREAKS",
                            leadingIcon = Icons.Outlined.Restore,
                            containerColor = LimeGreen,
                            enabled = !isMutating,
                            onClick = {
                                viewModel.restoreStarterStreaks()
                                onBack()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("restore_starter_streaks_button"),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
