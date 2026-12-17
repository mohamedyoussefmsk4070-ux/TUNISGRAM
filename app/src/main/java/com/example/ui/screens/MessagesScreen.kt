package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChatContact
import com.example.data.ChatMessageItem
import com.example.data.UserProfile
import com.example.ui.components.TunisAvatarRing
import com.example.ui.components.VerifiedBlue
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LocalLiquidGlassSettings
import com.example.ui.theme.liquidGlassSurface

@Composable
fun DirectMessagesScreen(
    profile: UserProfile,
    contacts: List<ChatContact>,
    messagesByHandle: Map<String, List<ChatMessageItem>>,
    initialRecipientHandle: String? = null,
    onSendMessage: (recipientHandle: String, recipientName: String, text: String) -> Unit,
    onDeleteMessage: (messageId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeHandle by remember(initialRecipientHandle) { mutableStateOf(initialRecipientHandle) }
    var searchQuery by remember { mutableStateOf("") }
    var showNewMessageDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (activeHandle != null) {
            activeHandle = null
        } else {
            onBack()
        }
    }

    LiquidGlassBackdrop(modifier = modifier.fillMaxSize()) {
        val selectedHandle = activeHandle
        if (selectedHandle == null) {
            MessagesInboxView(
                profile = profile,
                contacts = contacts,
                messagesByHandle = messagesByHandle,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                onSelectContact = { activeHandle = it.handle },
                onNewMessage = { showNewMessageDialog = true },
                onBack = onBack
            )
        } else {
            val contact = contacts.firstOrNull { it.handle == selectedHandle } ?: ChatContact(
                handle = selectedHandle,
                displayName = "@$selectedHandle",
                avatarPreset = "sidi_bou_said",
                verified = false,
                locationLabel = "TunisGram Direct",
                starterMessage = "",
                starterTimeLabel = "Now"
            )
            MessageThreadView(
                contact = contact,
                messages = messagesByHandle[contact.handle].orEmpty(),
                onSend = { text ->
                    onSendMessage(contact.handle, contact.displayName, text)
                },
                onDeleteMessage = onDeleteMessage,
                onBack = { activeHandle = null }
            )
        }
    }

    if (showNewMessageDialog) {
        NewDirectMessageDialog(
            onStartChat = { handle, displayName, firstMessage ->
                showNewMessageDialog = false
                val cleanHandle = handle.trim().removePrefix("@").lowercase()
                    .replace(Regex("[^a-z0-9._]"), "")
                    .take(30)
                    .ifBlank { "tunis.friend" }
                val cleanName = displayName.trim().ifBlank { cleanHandle }.take(60)
                if (firstMessage.isNotBlank()) {
                    onSendMessage(cleanHandle, cleanName, firstMessage)
                }
                activeHandle = cleanHandle
            },
            onDismiss = { showNewMessageDialog = false }
        )
    }
}

@Composable
private fun MessagesInboxView(
    profile: UserProfile,
    contacts: List<ChatContact>,
    messagesByHandle: Map<String, List<ChatMessageItem>>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSelectContact: (ChatContact) -> Unit,
    onNewMessage: () -> Unit,
    onBack: () -> Unit
) {
    val glass = LocalLiquidGlassSettings.current
    val filteredContacts = remember(contacts, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            contacts
        } else {
            contacts.filter {
                it.handle.lowercase().contains(q) ||
                    it.displayName.lowercase().contains(q) ||
                    it.locationLabel.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("dm_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "@${profile.username}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.dm_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(
                onClick = onNewMessage,
                modifier = Modifier.testTag("dm_new_message_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.AddComment,
                    contentDescription = stringResource(R.string.dm_new_message),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(stringResource(R.string.dm_search_hint)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("dm_search_input")
        )

        // Quick Active Contacts Strip (Instagram Notes style)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(contacts, key = { "note_${it.handle}" }) { contact ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectContact(contact) }
                ) {
                    TunisAvatarRing(
                        avatarPreset = contact.avatarPreset,
                        contentDescription = contact.displayName,
                        size = 58.dp,
                        hasActiveStory = true
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = contact.handle.substringBefore("."),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        // Conversation List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredContacts, key = { "thread_${it.handle}" }) { contact ->
                val thread = messagesByHandle[contact.handle].orEmpty()
                val latest = thread.lastOrNull()
                val previewText = latest?.let {
                    if (it.isFromCurrentUser) "You: ${it.text}" else it.text
                } ?: contact.starterMessage
                val timeLabel = latest?.timeLabel ?: contact.starterTimeLabel

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (glass.enabled) {
                                Modifier.liquidGlassSurface(shape = RoundedCornerShape(18.dp))
                            } else {
                                Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                            }
                        )
                        .clickable { onSelectContact(contact) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("dm_contact_${contact.handle}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TunisAvatarRing(
                            avatarPreset = contact.avatarPreset,
                            contentDescription = contact.displayName,
                            size = 50.dp,
                            hasActiveStory = true
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = contact.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (contact.verified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "Verified",
                                        tint = VerifiedBlue,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = previewText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageThreadView(
    contact: ChatContact,
    messages: List<ChatMessageItem>,
    onSend: (String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val glass = LocalLiquidGlassSettings.current
    var draftText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val quickReplies = listOf(
        "Forza L'Étoile ★",
        "Marhba from Msaken!",
        "Super photo!"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Conversation Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (glass.enabled) {
                        Modifier
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .liquidGlassSurface(shape = RoundedCornerShape(20.dp), elevated = true)
                    } else {
                        Modifier.background(MaterialTheme.colorScheme.surface)
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("dm_thread_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to messages",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                TunisAvatarRing(
                    avatarPreset = contact.avatarPreset,
                    contentDescription = contact.displayName,
                    size = 38.dp,
                    hasActiveStory = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = contact.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (contact.verified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified",
                                tint = VerifiedBlue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = "@${contact.handle} • ${contact.locationLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Chat Messages Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromCurrentUser) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (msg.isFromCurrentUser) {
                        IconButton(
                            onClick = { onDeleteMessage(msg.id) },
                            modifier = Modifier.testTag("dm_delete_${msg.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = if (msg.isFromCurrentUser) Alignment.End else Alignment.Start,
                        modifier = Modifier.widthIn(max = 285.dp)
                    ) {
                        Surface(
                            color = if (msg.isFromCurrentUser) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            shape = RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomStart = if (msg.isFromCurrentUser) 20.dp else 4.dp,
                                bottomEnd = if (msg.isFromCurrentUser) 4.dp else 20.dp
                            )
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isFromCurrentUser) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = msg.timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick Replies Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickReplies, key = { it }) { quick ->
                SuggestionChip(
                    onClick = { onSend(quick) },
                    label = { Text(quick) }
                )
            }
        }

        // Instagram-style Message Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draftText,
                onValueChange = { if (it.length <= 500) draftText = it },
                placeholder = { Text(stringResource(R.string.dm_message_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("dm_message_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (draftText.isNotBlank()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                    .clickable(enabled = draftText.isNotBlank()) {
                        val trimmed = draftText.trim()
                        if (trimmed.isNotEmpty()) {
                            onSend(trimmed)
                            draftText = ""
                        }
                    }
                    .testTag("dm_send_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.dm_send),
                    tint = if (draftText.isNotBlank()) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun NewDirectMessageDialog(
    onStartChat: (handle: String, displayName: String, firstMessage: String) -> Unit,
    onDismiss: () -> Unit
) {
    var handleText by remember { mutableStateOf("") }
    var nameText by remember { mutableStateOf("") }
    var messageText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dm_new_message)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = handleText,
                    onValueChange = { if (it.length <= 30) handleText = it },
                    label = { Text("Recipient Handle") },
                    prefix = { Text("@") },
                    placeholder = { Text("etoile.sahel") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { if (it.length <= 60) nameText = it },
                    label = { Text("Display Name (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { if (it.length <= 500) messageText = it },
                    label = { Text("Message") },
                    placeholder = { Text("Write a direct message…") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (handleText.isNotBlank()) {
                        onStartChat(handleText, nameText, messageText)
                    }
                },
                enabled = handleText.isNotBlank()
            ) {
                Text(stringResource(R.string.dm_send))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
