package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RANK_TIERS
import com.example.model.calculateUserRank
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.GlassBorderBottom
import com.example.ui.theme.GlassBorderTop
import com.example.ui.theme.GlassFillBottom
import com.example.ui.theme.GlassFillTop
import com.example.ui.theme.GlassSurfaceSolid
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RingGreen

@Composable
fun RankSidebar(
    isOpen: Boolean,
    currentBestDays: Long,
    accentColor: Color = RingGreen,
    onClose: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateNewStreak: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateSettings: () -> Unit,
) {
    val activeRank = calculateUserRank(currentBestDays)

    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .clickable(onClick = onClose),
        ) {
            AnimatedVisibility(
                visible = isOpen,
                enter = slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ),
                exit = slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = spring(
                        dampingRatio = 0.9f,
                        stiffness = Spring.StiffnessMedium,
                    ),
                ),
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                val panelShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)
                Column(
                    modifier = Modifier
                        .width(304.dp)
                        .fillMaxHeight()
                        .clip(panelShape)
                        .background(GlassSurfaceSolid.copy(alpha = 0.95f))
                        .background(Brush.verticalGradient(listOf(GlassFillTop, GlassFillBottom)))
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(listOf(GlassBorderTop, GlassBorderBottom)),
                            shape = panelShape,
                        )
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(20.dp)
                        .clickable(enabled = false) {},
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = 0.2f))
                                    .border(1.dp, accentColor.copy(alpha = 0.45f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(activeRank.emoji, fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "DAYZERO",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp,
                                    ),
                                    color = PureWhite,
                                )
                                Text(
                                    text = "${activeRank.title} • $currentBestDays days",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                )
                            }
                        }

                        LiquidGlassIconButton(
                            icon = Icons.Outlined.Close,
                            contentDescription = "Close sidebar",
                            onClick = onClose,
                            testTag = "sidebar_close_button",
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = "RANK PROGRESSION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                        ),
                        color = GlassTextMuted,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(RANK_TIERS) { tier ->
                            val unlocked = currentBestDays >= tier.requiredDays
                            val isCurrent = tier.title == activeRank.title
                            LiquidGlassCard(
                                cornerRadius = 16.dp,
                                accentRim = if (isCurrent) accentColor else null,
                                elevated = isCurrent,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (unlocked) accentColor.copy(alpha = 0.18f)
                                                else CharcoalElevated.copy(alpha = 0.8f),
                                            )
                                            .border(
                                                1.dp,
                                                if (unlocked) accentColor.copy(alpha = 0.45f) else GlassBorderBottom,
                                                CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(tier.emoji, fontSize = 18.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tier.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = if (unlocked) GlassTextPrimary else GlassTextMuted,
                                        )
                                        Text(
                                            text = "${tier.requiredDays}+ Days",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (unlocked) accentColor else GlassTextMuted,
                                        )
                                    }
                                    if (isCurrent) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(accentColor.copy(alpha = 0.2f))
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                        ) {
                                            Text(
                                                text = "NOW",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = accentColor,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "NAVIGATION",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.6.sp,
                                ),
                                color = GlassTextMuted,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        item {
                            SidebarNavLink(
                                icon = Icons.Outlined.Home,
                                label = "Home",
                                accentColor = accentColor,
                                onClick = {
                                    onClose()
                                    onNavigateHome()
                                },
                                testTag = "sidebar_nav_home",
                            )
                        }
                        item {
                            SidebarNavLink(
                                icon = Icons.Outlined.Add,
                                label = "Start New Streak",
                                accentColor = accentColor,
                                onClick = {
                                    onClose()
                                    onNavigateNewStreak()
                                },
                                testTag = "sidebar_nav_new_streak",
                            )
                        }
                        item {
                            SidebarNavLink(
                                icon = Icons.Outlined.History,
                                label = "Streak History",
                                accentColor = accentColor,
                                onClick = {
                                    onClose()
                                    onNavigateHistory()
                                },
                                testTag = "sidebar_nav_history",
                            )
                        }
                        item {
                            SidebarNavLink(
                                icon = Icons.Outlined.Settings,
                                label = "Settings & Ring",
                                accentColor = accentColor,
                                onClick = {
                                    onClose()
                                    onNavigateSettings()
                                },
                                testTag = "sidebar_nav_settings",
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SidebarNavLink(
    icon: ImageVector,
    label: String,
    accentColor: Color = RingGreen,
    onClick: () -> Unit,
    testTag: String = "",
) {
    LiquidGlassCard(
        cornerRadius = 14.dp,
        onClick = onClick,
        modifier = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = GlassTextPrimary,
            )
        }
    }
}
