package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FeedPostItem
import com.example.data.StoryItem
import com.example.data.UserProfile
import com.example.ui.components.TunisAvatarRing
import com.example.ui.components.TunisPostCard
import com.example.ui.theme.AppStyleIconBadge
import com.example.ui.theme.LocalAppIconStyle
import com.example.ui.theme.LocalLiquidGlassSettings
import com.example.ui.theme.liquidGlassSurface

@Composable
fun FeedScreen(
    profile: UserProfile,
    stories: List<StoryItem>,
    posts: List<FeedPostItem>,
    onStoryClicked: (Int) -> Unit,
    onAddStoryClicked: () -> Unit,
    onOpenGlassSettings: () -> Unit,
    onOpenMessages: () -> Unit,
    onToggleLike: (FeedPostItem) -> Unit,
    onToggleSave: (FeedPostItem) -> Unit,
    onOpenComments: (FeedPostItem) -> Unit,
    onEditPost: (FeedPostItem) -> Unit,
    onDeletePost: (FeedPostItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlassSettings.current
    val appIconStyle = LocalAppIconStyle.current

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Instagram-style Top Header (Liquid Glass floating/frosted bar when ON)
        Box(
            modifier = if (glass.enabled) {
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .liquidGlassSurface(shape = RoundedCornerShape(22.dp), elevated = true)
            } else {
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenGlassSettings)
                        .padding(end = 6.dp)
                ) {
                    AppStyleIconBadge(style = appIconStyle, size = 30.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (glass.enabled) 0.72f else 0.9f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = appIconStyle.badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Quick Liquid Glass Settings button with active level pill
                    IconButton(
                        onClick = onOpenGlassSettings,
                        modifier = Modifier.testTag("feed_liquid_glass_button")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = stringResource(R.string.liquid_glass_open_settings),
                                tint = if (glass.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(23.dp)
                            )
                            if (glass.enabled) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondary)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onAddStoryClicked,
                        modifier = Modifier.testTag("feed_quick_story_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddBox,
                            contentDescription = stringResource(R.string.create_publish_story),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(25.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenMessages,
                        modifier = Modifier.testTag("feed_messages_button")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Send,
                                contentDescription = stringResource(R.string.dm_open),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(23.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
            }
        }

        if (!glass.enabled) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = if (glass.enabled) 6.dp else 0.dp,
                bottom = if (glass.enabled) 104.dp else 24.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (glass.enabled) 14.dp else 0.dp)
        ) {
            // Classic Instagram Stories Row
            item(key = "stories_tray") {
                Box(
                    modifier = if (glass.enabled) {
                        Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                            .liquidGlassSurface(shape = RoundedCornerShape(22.dp))
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                    }
                ) {
                    Column {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item(key = "add_your_story") {
                                AddStoryTile(
                                    avatarPreset = profile.avatarPreset,
                                    onClick = onAddStoryClicked
                                )
                            }

                            itemsIndexed(
                                items = stories,
                                key = { _, story -> story.id }
                            ) { index, story ->
                                StoryTile(
                                    story = story,
                                    onClick = { onStoryClicked(index) }
                                )
                            }
                        }
                        if (!glass.enabled) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            // Feed Cards
            items(
                count = posts.size,
                key = { posts[it].id }
            ) { index ->
                val post = posts[index]
                TunisPostCard(
                    post = post,
                    onToggleLike = { onToggleLike(post) },
                    onToggleSave = { onToggleSave(post) },
                    onOpenComments = { onOpenComments(post) },
                    onEditPost = if (post.ownedByCurrentUser) {
                        { onEditPost(post) }
                    } else null,
                    onDeletePost = if (post.ownedByCurrentUser) {
                        { onDeletePost(post) }
                    } else null,
                    modifier = Modifier.widthIn(max = 600.dp)
                )
            }
        }
    }
}

@Composable
private fun AddStoryTile(
    avatarPreset: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("add_story_tile"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(68.dp)) {
            TunisAvatarRing(
                avatarPreset = avatarPreset,
                contentDescription = stringResource(R.string.stories_your_story),
                size = 66.dp,
                hasActiveStory = false
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.stories_your_story),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StoryTile(
    story: StoryItem,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("story_tile_${story.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TunisAvatarRing(
            avatarPreset = story.imagePreset,
            localImagePath = story.localImagePath,
            contentDescription = "${story.displayTitle} story",
            size = 68.dp,
            hasActiveStory = true
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = story.displayTitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
