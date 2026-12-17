package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FeedPostItem
import com.example.data.TunisNeighborhoods
import com.example.ui.components.TunisPhotoImage
import com.example.ui.theme.BougainvilleaRose
import com.example.ui.theme.LocalLiquidGlassSettings
import com.example.ui.theme.liquidGlassSurface

@Composable
fun ExploreScreen(
    posts: List<FeedPostItem>,
    onPostClicked: (FeedPostItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlassSettings.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedNeighborhood by remember { mutableStateOf<String?>(null) }

    val filteredPosts = remember(posts, searchQuery, selectedNeighborhood) {
        val q = searchQuery.trim().lowercase()
        posts.filter { post ->
            val matchesArea = selectedNeighborhood == null ||
                post.neighborhoodTag.equals(selectedNeighborhood, ignoreCase = true)
            val matchesSearch = q.isEmpty() ||
                post.caption.lowercase().contains(q) ||
                post.location.lowercase().contains(q) ||
                post.neighborhoodTag.lowercase().contains(q) ||
                post.authorHandle.lowercase().contains(q)
            matchesArea && matchesSearch
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = if (glass.enabled) {
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .liquidGlassSurface(shape = RoundedCornerShape(24.dp), elevated = true)
            } else {
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.explore_search_hint),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(
                            alpha = if (glass.enabled) 0.65f else 1f
                        ),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(
                            alpha = if (glass.enabled) 0.55f else 1f
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .testTag("explore_search_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "all_tunis") {
                        FilterChip(
                            selected = selectedNeighborhood == null,
                            onClick = { selectedNeighborhood = null },
                            label = { Text(stringResource(R.string.explore_all_neighborhoods)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("explore_chip_all")
                        )
                    }
                    items(TunisNeighborhoods, key = { it }) { neighborhood ->
                        FilterChip(
                            selected = selectedNeighborhood == neighborhood,
                            onClick = {
                                selectedNeighborhood = if (selectedNeighborhood == neighborhood) null else neighborhood
                            },
                            label = { Text(neighborhood) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("explore_chip_$neighborhood")
                        )
                    }
                }
            }
        }

        if (filteredPosts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Tunis spots match your search",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try exploring Msaken, Sidi Bou Said, Medina, or Carthage.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 840.dp -> 4
                    maxWidth >= 600.dp -> 3
                    else -> 3
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(
                        start = if (glass.enabled) 10.dp else 2.dp,
                        end = if (glass.enabled) 10.dp else 2.dp,
                        top = 8.dp,
                        bottom = if (glass.enabled) 104.dp else 20.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(if (glass.enabled) 8.dp else 2.dp),
                    verticalArrangement = Arrangement.spacedBy(if (glass.enabled) 8.dp else 2.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = filteredPosts,
                        key = { it.id }
                    ) { post ->
                        ExplorePhotoTile(
                            post = post,
                            rounded = glass.enabled,
                            onClick = { onPostClicked(post) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplorePhotoTile(
    post: FeedPostItem,
    rounded: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(if (rounded) 16.dp else 0.dp))
            .clickable(onClick = onClick)
            .testTag("explore_tile_${post.id}")
    ) {
        TunisPhotoImage(
            imagePreset = post.imagePreset,
            localImagePath = post.localImagePath,
            filter = post.filter,
            contentDescription = "${post.location} by ${post.authorHandle}",
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.65f)
                        )
                    )
                )
        )

        Surface(
            color = Color.Black.copy(alpha = 0.45f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = if (post.liked) BougainvilleaRose else Color.White,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = post.likesCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = post.neighborhoodTag,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
