package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FeedPostItem
import com.example.data.ReelItem
import com.example.data.UserMembership
import com.example.data.UserProfile
import com.example.ui.components.TunisAvatarRing
import com.example.ui.components.TunisPhotoImage
import com.example.ui.components.VerifiedBlue
import com.example.ui.theme.AppStyleIconBadge
import com.example.ui.theme.LiquidGlassSettings
import com.example.ui.theme.LocalAccountModeSettings
import com.example.ui.theme.LocalAppIconStyle
import com.example.ui.theme.LocalLiquidGlassSettings
import com.example.ui.theme.liquidGlassSurface

@Composable
fun ProfileScreen(
    profile: UserProfile,
    membership: UserMembership?,
    verifiedBadge: Boolean,
    userPosts: List<FeedPostItem>,
    userReels: List<ReelItem>,
    savedPosts: List<FeedPostItem>,
    totalLikesReceived: Long,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit,
    onCreateFirstPost: () -> Unit,
    onCreateFirstReel: () -> Unit,
    onPostClicked: (FeedPostItem) -> Unit,
    onReelClicked: (ReelItem) -> Unit,
    onOpenGlassSettings: () -> Unit,
    onUpdateGlassSettings: (LiquidGlassSettings) -> Unit,
    onOpenVerificationSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlassSettings.current
    val appIconStyle = LocalAppIconStyle.current
    val accountMode = LocalAccountModeSettings.current

    var selectedTab by remember { mutableIntStateOf(0) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = if (glass.enabled) 108.dp else 28.dp),
        horizontalArrangement = Arrangement.spacedBy(if (glass.enabled) 4.dp else 2.dp),
        verticalArrangement = Arrangement.spacedBy(if (glass.enabled) 4.dp else 2.dp)
    ) {
        // Profile Header Block
        item(span = { GridItemSpan(3) }, key = "profile_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (glass.enabled) 10.dp else 0.dp, vertical = if (glass.enabled) 6.dp else 0.dp)
                    .then(
                        if (glass.enabled) {
                            Modifier.liquidGlassSurface(shape = RoundedCornerShape(24.dp), elevated = true)
                        } else {
                            Modifier.background(MaterialTheme.colorScheme.surface)
                        }
                    )
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    // Top bar with lock (if Private), @username, Verified badge + Settings button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (accountMode.isPrivateAccount) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = stringResource(R.string.settings_private_account_title),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = "@${profile.username}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (verifiedBadge) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = stringResource(R.string.verified_active_badge),
                                    tint = VerifiedBlue,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenGlassSettings,
                            modifier = Modifier.testTag("profile_liquid_glass_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.settings_sheet_title),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Instagram-style Avatar + Stats Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TunisAvatarRing(
                            avatarPreset = profile.avatarPreset,
                            contentDescription = "${profile.displayName} profile avatar",
                            size = 84.dp,
                            hasActiveStory = true
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileStatItem(value = userPosts.size.toString(), label = "Posts")
                            ProfileStatItem(value = userReels.size.toString(), label = "Reels")
                            ProfileStatItem(value = totalLikesReceived.toString(), label = "Likes")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (accountMode.isPrivateAccount) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Private",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Professional Account Category Label (Instagram style right under display name)
                    if (accountMode.isProfessionalAccount) {
                        Text(
                            text = accountMode.professionalCategory,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    if (profile.neighborhood.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (profile.neighborhood.equals("Msaken", ignoreCase = true)) {
                                    "Msaken, Tunisia"
                                } else {
                                    "${profile.neighborhood}, Tunis"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (profile.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = profile.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Professional Dashboard Card when Compte Professionnel is ON
                    if (accountMode.isProfessionalAccount) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenGlassSettings)
                                .testTag("profile_pro_dashboard_card")
                        ) {
                            val estimatedReach = (userPosts.size * 145L) + (userReels.size * 380L) + (totalLikesReceived * 9L) + 120L
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Insights,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = stringResource(R.string.profile_pro_dashboard_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "$estimatedReach accounts reached across Msaken & Tunis",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Instagram-style Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onEditProfile,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("edit_profile_button")
                        ) {
                            Text(
                                text = stringResource(R.string.profile_edit),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_sign_out))
                        }
                    }
                }
            }
        }

        // TunisGram Verified Subscription Card
        item(span = { GridItemSpan(3) }, key = "verified_subscription_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .liquidGlassSurface(shape = RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenVerificationSheet)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("profile_verified_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = VerifiedBlue,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (verifiedBadge) {
                                    stringResource(R.string.verified_active_badge)
                                } else {
                                    stringResource(R.string.verified_title)
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (verifiedBadge) {
                                    "${membership?.priceTnd ?: "Active"} • ${membership?.category ?: "Creator"}"
                                } else {
                                    "Blue checkmark & creator perks from 19.90 TND/mo"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    FilledTonalButton(
                        onClick = onOpenVerificationSheet,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("profile_get_verified_button")
                    ) {
                        Text(
                            text = stringResource(
                                if (verifiedBadge) R.string.verified_manage else R.string.verified_get_badge
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Settings Quick Card: App Icon Style (Msaken) + Account Privacy/Pro + Liquid Glass
        item(span = { GridItemSpan(3) }, key = "app_settings_summary_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .liquidGlassSurface(shape = RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenGlassSettings)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("profile_app_settings_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        AppStyleIconBadge(style = appIconStyle, size = 38.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${appIconStyle.title} • ${accountMode.summaryLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "App Icon Style, Private & Professional Account",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.settings_sheet_title),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Inline Liquid Glass ON/OFF & Level Control Panel right inside Profile
        item(span = { GridItemSpan(3) }, key = "liquid_glass_inline_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .liquidGlassSurface(shape = RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.liquid_glass_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (glass.enabled) {
                                        "${glass.tierLabel} • ${glass.percent}%"
                                    } else {
                                        "Classic Solid Instagram Style"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = glass.enabled,
                            onCheckedChange = { enabled ->
                                onUpdateGlassSettings(glass.copy(enabled = enabled))
                            },
                            modifier = Modifier.testTag("profile_liquid_glass_switch")
                        )
                    }

                    if (glass.enabled) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.liquid_glass_level_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${glass.percent}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = glass.level,
                                onValueChange = { level ->
                                    onUpdateGlassSettings(glass.copy(level = level))
                                },
                                valueRange = 0.1f..1.0f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_liquid_glass_slider")
                            )
                        }
                    }
                }
            }
        }

        // Classic Instagram 3-Tab Strip: Posts | Reels | Saved
        item(span = { GridItemSpan(3) }, key = "profile_tabs") {
            Column(modifier = Modifier.fillMaxWidth()) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface.copy(
                        alpha = if (glass.enabled) 0.72f else 1f
                    )
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(stringResource(R.string.profile_tab_posts)) },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.GridOn,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        modifier = Modifier.testTag("profile_tab_posts")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(stringResource(R.string.profile_tab_reels)) },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Movie,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        modifier = Modifier.testTag("profile_tab_reels")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text(stringResource(R.string.profile_tab_saved)) },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        modifier = Modifier.testTag("profile_tab_saved")
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }

        // Tab Content: Posts (0), Reels (1), Saved (2)
        if (selectedTab == 1) {
            if (userReels.isEmpty()) {
                item(span = { GridItemSpan(3) }, key = "profile_empty_reels") {
                    ProfileEmptyGridBlock(
                        icon = Icons.Filled.Movie,
                        message = stringResource(R.string.profile_empty_reels),
                        ctaLabel = stringResource(R.string.create_publish_reel),
                        onCtaClick = onCreateFirstReel
                    )
                }
            } else {
                items(
                    items = userReels,
                    key = { "profile_reel_${it.id}" }
                ) { reel ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(9f / 14f)
                            .clip(RoundedCornerShape(if (glass.enabled) 10.dp else 0.dp))
                            .clickable { onReelClicked(reel) }
                            .testTag("profile_reel_item_${reel.id}")
                    ) {
                        TunisPhotoImage(
                            imagePreset = reel.imagePreset,
                            localImagePath = if (reel.isVideo) null else reel.localMediaPath,
                            filter = reel.filter,
                            contentDescription = reel.location,
                            modifier = Modifier.fillMaxSize()
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = reel.viewsLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        } else {
            val activeGridPosts = if (selectedTab == 0) userPosts else savedPosts
            if (activeGridPosts.isEmpty()) {
                item(span = { GridItemSpan(3) }, key = "profile_empty_$selectedTab") {
                    ProfileEmptyGridBlock(
                        icon = if (selectedTab == 0) Icons.Outlined.PhotoCamera else Icons.Filled.Bookmark,
                        message = stringResource(
                            if (selectedTab == 0) R.string.profile_empty_posts else R.string.profile_empty_saved
                        ),
                        ctaLabel = if (selectedTab == 0) stringResource(R.string.create_publish_post) else null,
                        onCtaClick = onCreateFirstPost
                    )
                }
            } else {
                items(
                    items = activeGridPosts,
                    key = { "grid_${selectedTab}_${it.id}" }
                ) { post ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(if (glass.enabled) 10.dp else 0.dp))
                            .clickable { onPostClicked(post) }
                            .testTag("profile_grid_item_${post.id}")
                    ) {
                        TunisPhotoImage(
                            imagePreset = post.imagePreset,
                            localImagePath = post.localImagePath,
                            filter = post.filter,
                            contentDescription = post.location,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileEmptyGridBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String,
    ctaLabel: String?,
    onCtaClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                modifier = Modifier.size(52.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (ctaLabel != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onCtaClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(ctaLabel)
                }
            }
        }
    }
}

@Composable
private fun ProfileStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
