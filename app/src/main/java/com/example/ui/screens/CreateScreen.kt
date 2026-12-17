package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ImageStorageHelper
import com.example.data.TunisFilter
import com.example.data.TunisNeighborhoods
import com.example.data.TunisReelAudioTracks
import com.example.data.TunisScenePreset
import com.example.ui.components.TunisPhotoImage
import com.example.ui.theme.LocalLiquidGlassSettings
import com.example.ui.theme.liquidGlassSurface
import kotlinx.coroutines.launch

enum class CreateMode {
    POST,
    STORY,
    REEL
}

@Composable
fun CreateScreen(
    initialMode: CreateMode,
    isBusy: Boolean,
    onPublishPost: (
        location: String,
        neighborhoodTag: String,
        caption: String,
        imagePreset: String,
        localImagePath: String?,
        filter: TunisFilter
    ) -> Unit,
    onPublishStory: (
        location: String,
        caption: String,
        imagePreset: String,
        localImagePath: String?,
        filter: TunisFilter
    ) -> Unit,
    onPublishReel: (
        location: String,
        neighborhoodTag: String,
        caption: String,
        audioTitle: String,
        imagePreset: String,
        localMediaPath: String?,
        isVideo: Boolean,
        filter: TunisFilter
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val glass = LocalLiquidGlassSettings.current

    var createMode by remember(initialMode) { mutableStateOf(initialMode) }
    var selectedPreset by remember { mutableStateOf(TunisScenePreset.MSAKEN) }
    var pickedImagePath by remember { mutableStateOf<String?>(null) }
    var pickedVideoPath by remember { mutableStateOf<String?>(null) }
    var selectedFilter by remember { mutableStateOf(TunisFilter.ORIGINAL) }
    var selectedNeighborhood by remember { mutableStateOf(TunisScenePreset.MSAKEN.defaultNeighborhood) }
    var locationText by remember { mutableStateOf(TunisScenePreset.MSAKEN.defaultLocation) }
    var selectedAudioTrack by remember { mutableStateOf(TunisReelAudioTracks.first()) }
    var captionText by remember { mutableStateOf("") }
    var copyingMedia by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            copyingMedia = true
            scope.launch {
                val savedPath = ImageStorageHelper.copyPickerPhotoToAppStorage(context, uri)
                if (savedPath != null) {
                    pickedImagePath = savedPath
                    pickedVideoPath = null
                }
                copyingMedia = false
            }
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            copyingMedia = true
            scope.launch {
                val savedPath = ImageStorageHelper.copyPickerVideoToAppStorage(context, uri)
                if (savedPath != null) {
                    pickedVideoPath = savedPath
                    pickedImagePath = null
                }
                copyingMedia = false
            }
        }
    }

    val maxCaptionChars = when (createMode) {
        CreateMode.POST -> 500
        CreateMode.STORY -> 160
        CreateMode.REEL -> 300
    }
    val hasCustomVideo = createMode == CreateMode.REEL && pickedVideoPath != null
    val activeLocalPath = if (hasCustomVideo) pickedVideoPath else pickedImagePath
    val activeImagePresetKey = if (activeLocalPath != null) "custom" else selectedPreset.firestoreKey

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 14.dp,
                end = 14.dp,
                top = 12.dp,
                bottom = if (glass.enabled) 112.dp else 28.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + 3-Way Post / Story / Reel Segmented Switch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(22.dp), elevated = true)
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.create_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = createMode == CreateMode.POST,
                            onClick = { createMode = CreateMode.POST },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                            modifier = Modifier.testTag("create_mode_post")
                        ) {
                            Text(stringResource(R.string.create_mode_post))
                        }
                        SegmentedButton(
                            selected = createMode == CreateMode.STORY,
                            onClick = {
                                createMode = CreateMode.STORY
                                if (captionText.length > 160) captionText = captionText.take(160)
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                            modifier = Modifier.testTag("create_mode_story")
                        ) {
                            Text(stringResource(R.string.create_mode_story))
                        }
                        SegmentedButton(
                            selected = createMode == CreateMode.REEL,
                            onClick = {
                                createMode = CreateMode.REEL
                                if (captionText.length > 300) captionText = captionText.take(300)
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                            modifier = Modifier.testTag("create_mode_reel")
                        ) {
                            Text(stringResource(R.string.create_mode_reel))
                        }
                    }
                }
            }

            // Live Filtered Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(
                        when (createMode) {
                            CreateMode.POST -> 1f
                            CreateMode.STORY -> 3f / 4f
                            CreateMode.REEL -> 9f / 14f
                        }
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                TunisPhotoImage(
                    imagePreset = selectedPreset.key,
                    localImagePath = pickedImagePath,
                    filter = selectedFilter,
                    contentDescription = "Selected media preview",
                    modifier = Modifier.fillMaxSize()
                )

                if (hasCustomVideo) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Movie,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Gallery Video Ready for Reel",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }

                if (copyingMedia) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }

                if (createMode != CreateMode.POST) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = locationText.ifBlank { selectedNeighborhood },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                if (createMode == CreateMode.REEL) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = selectedAudioTrack,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.52f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = selectedFilter.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Pick Photo / Video + Tunisian Postcard Scenes Studio
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(22.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (createMode == CreateMode.REEL) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    videoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pick_video_button")
                            ) {
                                Icon(Icons.Filled.VideoLibrary, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.create_pick_video),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("pick_photo_button")
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Photo")
                            }
                        }
                    } else {
                        FilledTonalButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pick_photo_button")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.create_pick_photo))
                        }
                    }

                    Text(
                        text = stringResource(R.string.create_or_choose_scene),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(TunisScenePreset.entries, key = { it.key }) { preset ->
                            val isSelected = pickedImagePath == null && pickedVideoPath == null && selectedPreset == preset
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(84.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        pickedImagePath = null
                                        pickedVideoPath = null
                                        selectedPreset = preset
                                        selectedNeighborhood = preset.defaultNeighborhood
                                        locationText = preset.defaultLocation
                                    }
                                    .testTag("scene_preset_${preset.key}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(78.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                ) {
                                    TunisPhotoImage(
                                        imagePreset = preset.key,
                                        localImagePath = null,
                                        filter = TunisFilter.ORIGINAL,
                                        contentDescription = preset.label,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(20.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Audio Track Picker when in Reel mode
                    if (createMode == CreateMode.REEL) {
                        Text(
                            text = stringResource(R.string.create_audio_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TunisReelAudioTracks, key = { it }) { track ->
                                FilterChip(
                                    selected = selectedAudioTrack == track,
                                    onClick = { selectedAudioTrack = track },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.MusicNote,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(track, maxLines = 1) }
                                )
                            }
                        }
                    }

                    // Color Mood Filter Strip
                    Text(
                        text = stringResource(R.string.create_filter_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TunisFilter.entries, key = { it.name }) { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("filter_chip_${filter.name}")
                            )
                        }
                    }
                }
            }

            // Location, Neighborhood & Caption Details Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(22.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (createMode != CreateMode.STORY) {
                        Text(
                            text = stringResource(R.string.create_neighborhood_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TunisNeighborhoods, key = { it }) { area ->
                                FilterChip(
                                    selected = selectedNeighborhood == area,
                                    onClick = {
                                        selectedNeighborhood = area
                                        if (locationText.isBlank()) {
                                            locationText = if (area.equals("Msaken", ignoreCase = true)) {
                                                "Msaken, Tunisia"
                                            } else {
                                                "$area, Tunis"
                                            }
                                        }
                                    },
                                    label = { Text(area) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                                    )
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = locationText,
                        onValueChange = { if (it.length <= 80) locationText = it },
                        label = { Text(stringResource(R.string.create_location_label)) },
                        placeholder = { Text(stringResource(R.string.create_location_placeholder)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_location_input")
                    )

                    OutlinedTextField(
                        value = captionText,
                        onValueChange = { if (it.length <= maxCaptionChars) captionText = it },
                        label = { Text(stringResource(R.string.create_caption_label)) },
                        placeholder = { Text(stringResource(R.string.create_caption_placeholder)) },
                        supportingText = {
                            Text("${captionText.length} / $maxCaptionChars")
                        },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_caption_input")
                    )

                    Button(
                        onClick = {
                            val fallbackLocation = if (selectedNeighborhood.equals("Msaken", ignoreCase = true)) {
                                "Msaken, Tunisia"
                            } else {
                                "$selectedNeighborhood, Tunis"
                            }
                            val resolvedLocation = locationText.ifBlank { fallbackLocation }
                            when (createMode) {
                                CreateMode.POST -> onPublishPost(
                                    resolvedLocation,
                                    selectedNeighborhood,
                                    captionText,
                                    activeImagePresetKey,
                                    pickedImagePath,
                                    selectedFilter
                                )
                                CreateMode.STORY -> onPublishStory(
                                    resolvedLocation,
                                    captionText,
                                    activeImagePresetKey,
                                    pickedImagePath,
                                    selectedFilter
                                )
                                CreateMode.REEL -> onPublishReel(
                                    resolvedLocation,
                                    selectedNeighborhood,
                                    captionText,
                                    selectedAudioTrack,
                                    activeImagePresetKey,
                                    activeLocalPath,
                                    hasCustomVideo,
                                    selectedFilter
                                )
                            }
                        },
                        enabled = !isBusy && !copyingMedia,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("publish_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.Publish, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    when (createMode) {
                                        CreateMode.POST -> R.string.create_publish_post
                                        CreateMode.STORY -> R.string.create_publish_story
                                        CreateMode.REEL -> R.string.create_publish_reel
                                    }
                                ),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
