package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.ReelItem
import com.example.ui.components.TunisAvatarRing
import com.example.ui.components.TunisPhotoImage
import com.example.ui.components.VerifiedBlue
import com.example.ui.theme.BougainvilleaRose
import com.example.ui.theme.CarthageGold
import com.example.ui.theme.LocalLiquidGlassSettings
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun ReelsScreen(
    reels: List<ReelItem>,
    initialReelId: String? = null,
    onToggleLike: (ReelItem) -> Unit,
    onToggleSave: (ReelItem) -> Unit,
    onOpenComments: (ReelItem) -> Unit,
    onCreateReel: () -> Unit,
    onDeleteReel: (ReelItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (reels.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF0A0E16)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.reels_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
        }
        return
    }

    val initialPage = remember(initialReelId, reels) {
        if (initialReelId == null) 0 else reels.indexOfFirst { it.id == initialReelId }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { reels.size }
    )
    var isMuted by remember { mutableStateOf(false) }
    val followedAuthors = remember { mutableStateMapOf<String, Boolean>() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E16))
            .testTag("reels_pager_container")
    ) {
        VerticalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val reel = reels[page]
            val isActivePage = pagerState.currentPage == page
            val isFollowing = followedAuthors[reel.authorHandle] == true

            ReelPageCard(
                reel = reel,
                isActive = isActivePage,
                isMuted = isMuted,
                isFollowing = isFollowing,
                onToggleMute = { isMuted = !isMuted },
                onToggleFollow = {
                    followedAuthors[reel.authorHandle] = !isFollowing
                },
                onToggleLike = { onToggleLike(reel) },
                onToggleSave = { onToggleSave(reel) },
                onOpenComments = { onOpenComments(reel) },
                onCreateReel = onCreateReel,
                onDeleteReel = if (reel.ownedByCurrentUser) {
                    { onDeleteReel(reel) }
                } else null
            )
        }
    }
}

@Composable
private fun ReelPageCard(
    reel: ReelItem,
    isActive: Boolean,
    isMuted: Boolean,
    isFollowing: Boolean,
    onToggleMute: () -> Unit,
    onToggleFollow: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenComments: () -> Unit,
    onCreateReel: () -> Unit,
    onDeleteReel: (() -> Unit)?
) {
    val context = LocalContext.current
    val glass = LocalLiquidGlassSettings.current

    var isPaused by remember(reel.id) { mutableStateOf(false) }
    var showPauseIndicator by remember { mutableStateOf(false) }
    var showDoubleTapHeart by remember { mutableStateOf(false) }
    var progress by remember(reel.id) { mutableFloatStateOf(0f) }

    val localVideoFile = remember(reel.localMediaPath, reel.isVideo) {
        if (reel.isVideo && !reel.localMediaPath.isNullOrBlank()) {
            File(reel.localMediaPath).takeIf { it.exists() }
        } else {
            null
        }
    }

    LaunchedEffect(showDoubleTapHeart) {
        if (showDoubleTapHeart) {
            delay(760)
            showDoubleTapHeart = false
        }
    }

    LaunchedEffect(showPauseIndicator) {
        if (showPauseIndicator) {
            delay(650)
            showPauseIndicator = false
        }
    }

    // Smooth looping timeline for Reels
    LaunchedEffect(reel.id, isActive, isPaused) {
        if (!isActive) {
            progress = 0f
            return@LaunchedEffect
        }
        val durationMs = (reel.durationSec.coerceIn(5, 90) * 1000L)
        val tickMs = 50L
        while (true) {
            if (!isPaused) {
                progress += tickMs.toFloat() / durationMs.toFloat()
                if (progress >= 1f) progress = 0f
            }
            delay(tickMs)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "reel_motion")
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.13f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_scale"
    )
    val kenBurnsShiftX by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_shift"
    )
    val vinylRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinyl_spin"
    )

    val likeScale by animateFloatAsState(
        targetValue = if (reel.liked) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "reel_like_scale"
    )

    val bottomSafeOffset = if (glass.enabled) 94.dp else 14.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E16))
            .pointerInput(reel.id, reel.liked) {
                detectTapGestures(
                    onTap = {
                        isPaused = !isPaused
                        showPauseIndicator = true
                    },
                    onDoubleTap = {
                        showDoubleTapHeart = true
                        if (!reel.liked) onToggleLike()
                    }
                )
            }
            .testTag("reel_card_${reel.id}")
    ) {
        // Background Full-Screen Video or Cinematic Ken-Burns Photo Reel
        if (localVideoFile != null) {
            ReelVideoSurface(
                videoFile = localVideoFile,
                isPlaying = isActive && !isPaused,
                isMuted = isMuted,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val activeScale = if (isActive && !isPaused) kenBurnsScale else 1.04f
            val activeShift = if (isActive && !isPaused) kenBurnsShiftX else 0f
            TunisPhotoImage(
                imagePreset = reel.imagePreset,
                localImagePath = reel.localMediaPath,
                filter = reel.filter,
                contentDescription = "${reel.location} reel by ${reel.authorHandle}",
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = activeScale
                        scaleY = activeScale
                        translationX = activeShift
                    }
            )
        }

        // Top & Bottom Cinematic Legibility Scrims
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.56f),
                        0.22f to Color.Transparent,
                        0.58f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.86f)
                    )
                )
        )

        // Top Instagram Reels Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.nav_reels),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    color = Color.White.copy(alpha = if (glass.enabled) 0.22f else 0.16f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(50)
                    )
                ) {
                    Text(
                        text = reel.neighborhoodTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("reel_mute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) {
                            Icons.AutoMirrored.Filled.VolumeOff
                        } else {
                            Icons.AutoMirrored.Filled.VolumeUp
                        },
                        contentDescription = if (isMuted) "Unmute reel" else "Mute reel",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onCreateReel,
                    modifier = Modifier.testTag("reel_create_shortcut")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = stringResource(R.string.create_publish_reel),
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        // Center Double-Tap Heart Burst
        androidx.compose.animation.AnimatedVisibility(
            visible = showDoubleTapHeart,
            enter = scaleIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.96f),
                modifier = Modifier.size(104.dp)
            )
        }

        // Center Tap Play/Pause Glass Badge
        androidx.compose.animation.AnimatedVisibility(
            visible = showPauseIndicator || isPaused,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.52f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (isPaused) "Paused" else "Playing",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // Right Vertical Instagram Reels Action Rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = bottomSafeOffset + 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReelActionStatButton(
                icon = if (reel.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                tint = if (reel.liked) BougainvilleaRose else Color.White,
                label = formatCompactCount(reel.likesCount),
                contentDescription = stringResource(
                    if (reel.liked) R.string.action_unlike else R.string.action_like
                ),
                iconModifier = Modifier.scale(likeScale),
                onClick = onToggleLike,
                testTag = "reel_like_${reel.id}"
            )

            ReelActionStatButton(
                icon = Icons.Outlined.ChatBubbleOutline,
                tint = Color.White,
                label = reel.commentCount.toString(),
                contentDescription = stringResource(R.string.action_comment),
                onClick = onOpenComments,
                testTag = "reel_comment_${reel.id}"
            )

            ReelActionStatButton(
                icon = Icons.Outlined.Send,
                tint = Color.White,
                label = "Share",
                contentDescription = stringResource(R.string.action_share),
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Watch @${reel.authorHandle}'s Reel from ${reel.location} on TunisGram:\n${reel.caption}"
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share TunisGram Reel"))
                },
                testTag = "reel_share_${reel.id}"
            )

            ReelActionStatButton(
                icon = if (reel.saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                tint = if (reel.saved) CarthageGold else Color.White,
                label = if (reel.saved) "Saved" else "Save",
                contentDescription = stringResource(
                    if (reel.saved) R.string.action_unsave else R.string.action_save
                ),
                onClick = onToggleSave,
                testTag = "reel_save_${reel.id}"
            )

            if (onDeleteReel != null) {
                IconButton(
                    onClick = onDeleteReel,
                    modifier = Modifier.testTag("reel_delete_${reel.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Spinning Audio Album Disc
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .rotate(if (isActive && !isPaused) vinylRotation else 0f)
                    .clip(CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            ) {
                TunisPhotoImage(
                    imagePreset = reel.authorAvatarPreset,
                    localImagePath = null,
                    filter = reel.filter,
                    contentDescription = reel.audioTitle,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Bottom-Left Author, Follow, Location, Caption & Audio Pill
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.78f)
                .padding(start = 16.dp, bottom = bottomSafeOffset + 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TunisAvatarRing(
                    avatarPreset = reel.authorAvatarPreset,
                    contentDescription = reel.authorHandle,
                    size = 40.dp,
                    hasActiveStory = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = reel.authorHandle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (reel.authorVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = "Verified creator",
                        tint = VerifiedBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (!reel.ownedByCurrentUser) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        color = if (isFollowing) {
                            Color.White.copy(alpha = 0.22f)
                        } else {
                            Color.Transparent
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleFollow)
                            .testTag("reel_follow_${reel.id}")
                    ) {
                        Text(
                            text = if (isFollowing) "Following" else "Follow",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = CarthageGold,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${reel.location} • ${reel.viewsLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (reel.caption.isNotBlank()) {
                val annotatedCaption = remember(reel.caption) {
                    buildAnnotatedString {
                        reel.caption.split(" ").forEachIndexed { idx, word ->
                            if (idx > 0) append(" ")
                            if (word.startsWith("#")) {
                                withStyle(
                                    SpanStyle(
                                        color = Color(0xFFFFD88A),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append(word)
                                }
                            } else {
                                append(word)
                            }
                        }
                    }
                }
                Text(
                    text = annotatedCaption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Audio Track Glass Pill
            Surface(
                color = Color.Black.copy(alpha = 0.42f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(
                    width = 0.8.dp,
                    color = Color.White.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(50)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = reel.audioTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Bottom Playback Progress Bar
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.25f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = bottomSafeOffset)
                .height(2.5.dp)
        )
    }
}

@Composable
private fun ReelActionStatButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    iconModifier: Modifier = Modifier
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = iconModifier.size(30.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
private fun ReelVideoSurface(
    videoFile: File,
    isPlaying: Boolean,
    isMuted: Boolean,
    modifier: Modifier = Modifier
) {
    var mediaPlayerRef by remember(videoFile.absolutePath) { mutableStateOf<android.media.MediaPlayer?>(null) }

    LaunchedEffect(isMuted, mediaPlayerRef) {
        val vol = if (isMuted) 0f else 1f
        runCatching { mediaPlayerRef?.setVolume(vol, vol) }
    }

    DisposableEffect(videoFile.absolutePath) {
        onDispose {
            mediaPlayerRef = null
        }
    }

    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                setVideoURI(Uri.fromFile(videoFile))
                setOnPreparedListener { mp ->
                    mediaPlayerRef = mp
                    mp.isLooping = true
                    val vol = if (isMuted) 0f else 1f
                    mp.setVolume(vol, vol)
                    if (isPlaying) start()
                }
            }
        },
        update = { view ->
            if (isPlaying && !view.isPlaying) {
                runCatching { view.start() }
            } else if (!isPlaying && view.isPlaying) {
                runCatching { view.pause() }
            }
        },
        modifier = modifier
    )
}

private fun formatCompactCount(count: Long): String = when {
    count >= 1_000_000L -> String.format("%.1fM", count / 1_000_000f)
    count >= 1_000L -> String.format("%.1fK", count / 1_000f)
    else -> count.toString()
}
