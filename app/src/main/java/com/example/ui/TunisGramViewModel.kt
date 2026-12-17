package com.example.ui

import android.text.format.DateUtils
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatContact
import com.example.data.ChatMessageItem
import com.example.data.CommentItem
import com.example.data.DirectMessage
import com.example.data.FeedPostItem
import com.example.data.PostComment
import com.example.data.PostInteraction
import com.example.data.ReelItem
import com.example.data.StoryItem
import com.example.data.SubscriptionPlan
import com.example.data.TunisCommunityCatalog
import com.example.data.TunisFilter
import com.example.data.TunisGramRepository
import com.example.data.UserMembership
import com.example.data.UserPost
import com.example.data.UserProfile
import com.example.data.UserReel
import com.example.data.UserStory
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class TunisGramData(
    val profile: UserProfile,
    val membership: UserMembership?,
    val verifiedBadge: Boolean,
    val feedPosts: List<FeedPostItem>,
    val userPosts: List<FeedPostItem>,
    val savedPosts: List<FeedPostItem>,
    val stories: List<StoryItem>,
    val reels: List<ReelItem>,
    val userReels: List<ReelItem>,
    val commentsByPostId: Map<String, List<CommentItem>>,
    val dmContacts: List<ChatContact>,
    val messagesByHandle: Map<String, List<ChatMessageItem>>,
    val totalLikesReceived: Long
)

private data class CoreStreamsSnapshot(
    val profile: UserProfile?,
    val userPosts: List<UserPost>,
    val interactions: List<PostInteraction>,
    val userComments: List<PostComment>,
    val userStories: List<UserStory>
)

class TunisGramViewModel(
    private val repository: TunisGramRepository,
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmailPrefix: String
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val coreStreams = combine(
        repository.observeProfile(currentUserId),
        repository.observeUserPosts(currentUserId),
        repository.observeInteractions(currentUserId),
        repository.observeComments(currentUserId),
        repository.observeUserStories(currentUserId)
    ) { profile, userPosts, interactions, userComments, userStories ->
        CoreStreamsSnapshot(
            profile = profile,
            userPosts = userPosts,
            interactions = interactions,
            userComments = userComments,
            userStories = userStories
        )
    }

    val uiState: StateFlow<UiState<TunisGramData>> = combine(
        coreStreams,
        repository.observeMembership(currentUserId),
        repository.observeUserReels(currentUserId),
        repository.observeMessages(currentUserId)
    ) { core, membership, userReels, userMessages ->
        val resolvedProfile = core.profile ?: UserProfile(
            id = currentUserId,
            userId = currentUserId,
            username = TunisGramRepository.sanitizeHandle(initialEmailPrefix.ifBlank { initialDisplayName }),
            displayName = initialDisplayName.ifBlank { "Tunis Explorer" },
            bio = "Capturing blue doors, jasmine nights & Mediterranean light across Tunis.",
            neighborhood = "Sidi Bou Said",
            avatarPreset = "sidi_bou_said"
        )
        UiState.Success(
            buildTunisGramData(
                profile = resolvedProfile,
                membership = membership,
                userPosts = core.userPosts,
                interactions = core.interactions,
                userComments = core.userComments,
                userStories = core.userStories,
                userReels = userReels,
                userMessages = userMessages
            )
        ) as UiState<TunisGramData>
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing TunisGram data", rootError)
        emit(UiState.Error(rootError.message ?: "Unable to sync your TunisGram feed"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
    )

    init {
        viewModelScope.launch {
            repository.ensureProfile(
                userId = currentUserId,
                displayName = initialDisplayName,
                emailPrefix = initialEmailPrefix
            )
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun toggleLike(post: FeedPostItem) {
        viewModelScope.launch {
            val nextLiked = !post.liked
            val nextLikesCount = if (post.ownedByCurrentUser) {
                (post.likesCount + if (nextLiked) 1L else -1L).coerceAtLeast(0L)
            } else {
                null
            }
            val result = repository.setInteraction(
                userId = currentUserId,
                postId = post.id,
                liked = nextLiked,
                saved = post.saved,
                updateUserPostLikesCount = nextLikesCount
            )
            result.onFailure {
                _statusMessage.value = "Couldn't update like. Please check your connection."
            }
        }
    }

    fun toggleSave(post: FeedPostItem) {
        viewModelScope.launch {
            val nextSaved = !post.saved
            val result = repository.setInteraction(
                userId = currentUserId,
                postId = post.id,
                liked = post.liked,
                saved = nextSaved,
                updateUserPostLikesCount = null
            )
            result.onSuccess {
                _statusMessage.value = if (nextSaved) "Saved to your Tunis collection" else "Removed from saved"
            }.onFailure {
                _statusMessage.value = "Couldn't update bookmark."
            }
        }
    }

    fun addComment(postId: String, text: String, onComplete: () -> Unit = {}) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val currentProfile = (uiState.value as? UiState.Success)?.data?.profile
        val handle = currentProfile?.username ?: TunisGramRepository.sanitizeHandle(initialEmailPrefix)
        val displayName = currentProfile?.displayName ?: initialDisplayName.ifBlank { "Tunis Explorer" }
        viewModelScope.launch {
            val result = repository.addComment(
                userId = currentUserId,
                postId = postId,
                authorHandle = handle,
                authorName = displayName,
                text = trimmed
            )
            result.onSuccess {
                onComplete()
            }.onFailure {
                _statusMessage.value = "Failed to post comment."
            }
        }
    }

    fun deleteComment(commentId: String) {
        viewModelScope.launch {
            val result = repository.deleteComment(currentUserId, commentId)
            result.onFailure {
                _statusMessage.value = "Couldn't delete comment."
            }
        }
    }

    fun publishPost(
        location: String,
        neighborhoodTag: String,
        caption: String,
        imagePreset: String,
        localImagePath: String?,
        filter: TunisFilter,
        onPublished: () -> Unit
    ) {
        val currentProfile = (uiState.value as? UiState.Success)?.data?.profile
        val handle = currentProfile?.username ?: TunisGramRepository.sanitizeHandle(initialEmailPrefix)
        val displayName = currentProfile?.displayName ?: initialDisplayName.ifBlank { "Tunis Explorer" }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createPost(
                userId = currentUserId,
                authorHandle = handle,
                authorName = displayName,
                location = location,
                neighborhoodTag = neighborhoodTag,
                caption = caption,
                imagePreset = imagePreset,
                localImagePath = localImagePath,
                filter = filter
            )
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.value = "Shared to your TunisGram feed!"
                onPublished()
            }.onFailure {
                _statusMessage.value = "Couldn't publish post. Please try again."
            }
        }
    }

    fun publishStory(
        location: String,
        caption: String,
        imagePreset: String,
        localImagePath: String?,
        filter: TunisFilter,
        onPublished: () -> Unit
    ) {
        val currentProfile = (uiState.value as? UiState.Success)?.data?.profile
        val handle = currentProfile?.username ?: TunisGramRepository.sanitizeHandle(initialEmailPrefix)
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createStory(
                userId = currentUserId,
                authorHandle = handle,
                location = location,
                caption = caption,
                imagePreset = imagePreset,
                localImagePath = localImagePath,
                filter = filter
            )
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.value = "Added to Your Story!"
                onPublished()
            }.onFailure {
                _statusMessage.value = "Couldn't share story. Please try again."
            }
        }
    }

    fun updatePost(
        postId: String,
        caption: String,
        location: String,
        neighborhoodTag: String,
        filter: TunisFilter,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updatePost(
                userId = currentUserId,
                postId = postId,
                caption = caption,
                location = location,
                neighborhoodTag = neighborhoodTag,
                filter = filter
            )
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.value = "Post updated"
                onDone()
            }.onFailure {
                _statusMessage.value = "Couldn't update post."
            }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val result = repository.deletePost(currentUserId, postId)
            result.onSuccess {
                _statusMessage.value = "Post deleted"
            }.onFailure {
                _statusMessage.value = "Couldn't delete post."
            }
        }
    }

    fun deleteStory(storyId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.deleteStory(currentUserId, storyId)
            result.onSuccess {
                _statusMessage.value = "Story removed"
                onDone()
            }.onFailure {
                _statusMessage.value = "Couldn't remove story."
            }
        }
    }

    fun toggleReelLike(reel: ReelItem) {
        viewModelScope.launch {
            val nextLiked = !reel.liked
            val nextLikesCount = if (reel.ownedByCurrentUser) {
                (reel.likesCount + if (nextLiked) 1L else -1L).coerceAtLeast(0L)
            } else {
                null
            }
            val result = repository.setInteraction(
                userId = currentUserId,
                postId = reel.id,
                liked = nextLiked,
                saved = reel.saved,
                updateUserReelLikesCount = nextLikesCount
            )
            result.onFailure {
                _statusMessage.value = "Couldn't update Reel like."
            }
        }
    }

    fun toggleReelSave(reel: ReelItem) {
        viewModelScope.launch {
            val nextSaved = !reel.saved
            val result = repository.setInteraction(
                userId = currentUserId,
                postId = reel.id,
                liked = reel.liked,
                saved = nextSaved
            )
            result.onSuccess {
                _statusMessage.value = if (nextSaved) "Reel saved" else "Removed Reel from saved"
            }.onFailure {
                _statusMessage.value = "Couldn't save Reel."
            }
        }
    }

    fun publishReel(
        location: String,
        neighborhoodTag: String,
        caption: String,
        audioTitle: String,
        imagePreset: String,
        localMediaPath: String?,
        isVideo: Boolean,
        filter: TunisFilter,
        onPublished: () -> Unit
    ) {
        val currentProfile = (uiState.value as? UiState.Success)?.data?.profile
        val handle = currentProfile?.username ?: TunisGramRepository.sanitizeHandle(initialEmailPrefix)
        val displayName = currentProfile?.displayName ?: initialDisplayName.ifBlank { "Tunis Explorer" }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createReel(
                userId = currentUserId,
                authorHandle = handle,
                authorName = displayName,
                location = location,
                neighborhoodTag = neighborhoodTag,
                caption = caption,
                audioTitle = audioTitle,
                imagePreset = imagePreset,
                localMediaPath = localMediaPath,
                isVideo = isVideo,
                filter = filter
            )
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.value = "Reel shared to TunisGram!"
                onPublished()
            }.onFailure {
                _statusMessage.value = "Couldn't publish Reel. Please try again."
            }
        }
    }

    fun deleteReel(reelId: String) {
        viewModelScope.launch {
            val result = repository.deleteReel(currentUserId, reelId)
            result.onSuccess {
                _statusMessage.value = "Reel deleted"
            }.onFailure {
                _statusMessage.value = "Couldn't delete Reel."
            }
        }
    }

    fun sendDirectMessage(
        recipientHandle: String,
        recipientName: String,
        text: String,
        onSent: () -> Unit = {}
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val currentProfile = (uiState.value as? UiState.Success)?.data?.profile
        val senderHandle = currentProfile?.username ?: TunisGramRepository.sanitizeHandle(initialEmailPrefix)
        viewModelScope.launch {
            val result = repository.sendMessage(
                userId = currentUserId,
                recipientHandle = recipientHandle,
                recipientName = recipientName,
                senderHandle = senderHandle,
                text = trimmed
            )
            result.onSuccess {
                onSent()
            }.onFailure {
                _statusMessage.value = "Couldn't send message. Please try again."
            }
        }
    }

    fun deleteDirectMessage(messageId: String) {
        viewModelScope.launch {
            val result = repository.deleteMessage(currentUserId, messageId)
            result.onFailure {
                _statusMessage.value = "Couldn't delete message."
            }
        }
    }

    fun updateProfile(
        username: String,
        displayName: String,
        bio: String,
        neighborhood: String,
        avatarPreset: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateProfile(
                userId = currentUserId,
                username = username,
                displayName = displayName,
                bio = bio,
                neighborhood = neighborhood,
                avatarPreset = avatarPreset
            )
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.value = "Profile saved"
                onDone()
            }.onFailure {
                _statusMessage.value = "Couldn't save profile."
            }
        }
    }

    fun activateVerificationSubscription(
        plan: SubscriptionPlan,
        category: String,
        fullName: String,
        city: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.activateVerificationSubscription(
                userId = currentUserId,
                plan = plan,
                category = category,
                fullName = fullName,
                city = city
            )
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.value = "TunisGram Verified (${plan.title}) activated!"
                onDone()
            }.onFailure {
                _statusMessage.value = "Couldn't activate verification subscription."
            }
        }
    }

    fun cancelVerificationSubscription(onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.cancelVerificationSubscription(currentUserId)
            _isBusy.value = false
            result.onSuccess {
                _statusMessage.value = "Verification subscription cancelled"
                onDone()
            }.onFailure {
                _statusMessage.value = "Couldn't cancel subscription."
            }
        }
    }

    private fun buildTunisGramData(
        profile: UserProfile,
        membership: UserMembership?,
        userPosts: List<UserPost>,
        interactions: List<PostInteraction>,
        userComments: List<PostComment>,
        userStories: List<UserStory>,
        userReels: List<UserReel>,
        userMessages: List<DirectMessage>
    ): TunisGramData {
        val nowMillis = System.currentTimeMillis()
        val isVerified = membership?.verifiedBadge == true && membership.status == "ACTIVE"
        val interactionByPost = interactions.associateBy { it.postId.ifBlank { it.id } }

        val commentsMap = mutableMapOf<String, MutableList<CommentItem>>()
        TunisCommunityCatalog.starterComments.forEach { (postId, seedList) ->
            commentsMap.getOrPut(postId) { mutableListOf() }.addAll(seedList)
        }
        userComments
            .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            .forEach { comment ->
                val list = commentsMap.getOrPut(comment.postId) { mutableListOf() }
                list.add(
                    CommentItem(
                        id = comment.id,
                        postId = comment.postId,
                        authorHandle = profile.username,
                        authorName = profile.displayName,
                        text = comment.text,
                        timeLabel = formatRelativeTime(comment.createdAt),
                        ownedByCurrentUser = true,
                        authorVerified = isVerified
                    )
                )
            }

        val mappedUserPosts = userPosts
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            .map { post ->
                val interaction = interactionByPost[post.id]
                val liked = interaction?.liked == true
                val saved = interaction?.saved == true
                val postEpoch = (post.createdAt ?: Timestamp.now()).toDate().time
                FeedPostItem(
                    id = post.id,
                    authorHandle = profile.username,
                    authorName = profile.displayName,
                    authorAvatarPreset = profile.avatarPreset,
                    authorVerified = isVerified,
                    location = post.location,
                    neighborhoodTag = post.neighborhoodTag,
                    caption = post.caption,
                    imagePreset = post.imagePreset,
                    localImagePath = post.localImagePath,
                    filter = TunisFilter.fromRaw(post.filterName),
                    likesCount = post.likesCount.coerceAtLeast(if (liked) 1L else 0L),
                    liked = liked,
                    saved = saved,
                    commentCount = commentsMap[post.id]?.size ?: 0,
                    timeLabel = formatRelativeTime(post.createdAt),
                    ownedByCurrentUser = true,
                    sortEpochMillis = postEpoch
                )
            }

        val mappedCuratedPosts = TunisCommunityCatalog.curatedPosts.map { curated ->
            val interaction = interactionByPost[curated.id]
            val liked = interaction?.liked == true
            val saved = interaction?.saved == true
            FeedPostItem(
                id = curated.id,
                authorHandle = curated.authorHandle,
                authorName = curated.authorName,
                authorAvatarPreset = curated.avatarPreset,
                authorVerified = curated.authorVerified,
                location = curated.location,
                neighborhoodTag = curated.neighborhoodTag,
                caption = curated.caption,
                imagePreset = curated.imagePreset,
                localImagePath = null,
                filter = curated.filter,
                likesCount = curated.baseLikes + if (liked) 1L else 0L,
                liked = liked,
                saved = saved,
                commentCount = commentsMap[curated.id]?.size ?: 0,
                timeLabel = curated.timeLabel,
                ownedByCurrentUser = false,
                sortEpochMillis = nowMillis - curated.sortOffsetMillis
            )
        }

        val combinedFeed = (mappedUserPosts + mappedCuratedPosts)
            .sortedWith(compareByDescending<FeedPostItem> { it.ownedByCurrentUser }.thenByDescending { it.sortEpochMillis })

        val savedPosts = combinedFeed.filter { it.saved }

        val mappedUserStories = userStories
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            .map { story ->
                StoryItem(
                    id = story.id,
                    authorHandle = profile.username,
                    displayTitle = "Your Story",
                    location = story.location,
                    caption = story.caption,
                    imagePreset = story.imagePreset,
                    localImagePath = story.localImagePath,
                    filter = TunisFilter.fromRaw(story.filterName),
                    timeLabel = formatRelativeTime(story.createdAt),
                    ownedByCurrentUser = true
                )
            }

        val combinedStories = mappedUserStories + TunisCommunityCatalog.curatedStories

        val mappedUserReels = userReels
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            .map { reel ->
                val interaction = interactionByPost[reel.id]
                val liked = interaction?.liked == true
                val saved = interaction?.saved == true
                val reelEpoch = (reel.createdAt ?: Timestamp.now()).toDate().time
                ReelItem(
                    id = reel.id,
                    authorHandle = profile.username,
                    authorName = profile.displayName,
                    authorAvatarPreset = profile.avatarPreset,
                    authorVerified = isVerified,
                    location = reel.location,
                    neighborhoodTag = reel.neighborhoodTag,
                    caption = reel.caption,
                    audioTitle = reel.audioTitle,
                    imagePreset = reel.imagePreset,
                    localMediaPath = reel.localMediaPath,
                    isVideo = reel.isVideo,
                    filter = TunisFilter.fromRaw(reel.filterName),
                    durationSec = reel.durationSec.toInt().coerceIn(5, 90),
                    likesCount = reel.likesCount.coerceAtLeast(if (liked) 1L else 0L),
                    liked = liked,
                    saved = saved,
                    commentCount = commentsMap[reel.id]?.size ?: 0,
                    viewsLabel = "${(12 + reel.likesCount * 7)} views",
                    timeLabel = formatRelativeTime(reel.createdAt),
                    ownedByCurrentUser = true,
                    sortEpochMillis = reelEpoch
                )
            }

        val mappedCuratedReels = TunisCommunityCatalog.curatedReels.map { curated ->
            val interaction = interactionByPost[curated.id]
            val liked = interaction?.liked == true
            val saved = interaction?.saved == true
            ReelItem(
                id = curated.id,
                authorHandle = curated.authorHandle,
                authorName = curated.authorName,
                authorAvatarPreset = curated.avatarPreset,
                authorVerified = curated.authorVerified,
                location = curated.location,
                neighborhoodTag = curated.neighborhoodTag,
                caption = curated.caption,
                audioTitle = curated.audioTitle,
                imagePreset = curated.imagePreset,
                localMediaPath = null,
                isVideo = false,
                filter = curated.filter,
                durationSec = curated.durationSec,
                likesCount = curated.baseLikes + if (liked) 1L else 0L,
                liked = liked,
                saved = saved,
                commentCount = commentsMap[curated.id]?.size ?: 0,
                viewsLabel = curated.viewsLabel,
                timeLabel = curated.timeLabel,
                ownedByCurrentUser = false,
                sortEpochMillis = nowMillis - curated.sortOffsetMillis
            )
        }

        val combinedReels = (mappedUserReels + mappedCuratedReels)
            .sortedWith(compareByDescending<ReelItem> { it.ownedByCurrentUser }.thenByDescending { it.sortEpochMillis })

        val likesReceived = mappedUserPosts.sumOf { it.likesCount } + mappedUserReels.sumOf { it.likesCount }

        val messagesMap = mutableMapOf<String, MutableList<ChatMessageItem>>()
        val knownContacts = TunisCommunityCatalog.dmContacts.toMutableList()
        val knownHandles = knownContacts.map { it.handle }.toMutableSet()

        TunisCommunityCatalog.dmContacts.forEachIndexed { idx, contact ->
            messagesMap.getOrPut(contact.handle) { mutableListOf() }.add(
                ChatMessageItem(
                    id = "starter_dm_${contact.handle}",
                    recipientHandle = contact.handle,
                    senderHandle = contact.handle,
                    text = contact.starterMessage,
                    timeLabel = contact.starterTimeLabel,
                    isFromCurrentUser = false,
                    sortEpochMillis = nowMillis - (idx + 2) * 3600_000L
                )
            )
        }

        userMessages
            .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            .forEach { msg ->
                val handle = msg.recipientHandle
                if (handle.isNotBlank() && knownHandles.add(handle)) {
                    knownContacts.add(
                        0,
                        ChatContact(
                            handle = handle,
                            displayName = msg.recipientName.ifBlank { handle },
                            avatarPreset = "sidi_bou_said",
                            verified = false,
                            locationLabel = "TunisGram Direct",
                            starterMessage = msg.text,
                            starterTimeLabel = formatRelativeTime(msg.createdAt)
                        )
                    )
                }
                val epoch = (msg.createdAt ?: Timestamp.now()).toDate().time
                messagesMap.getOrPut(handle) { mutableListOf() }.add(
                    ChatMessageItem(
                        id = msg.id,
                        recipientHandle = handle,
                        senderHandle = profile.username,
                        text = msg.text,
                        timeLabel = formatRelativeTime(msg.createdAt),
                        isFromCurrentUser = true,
                        sortEpochMillis = epoch
                    )
                )
            }

        val sortedMessagesMap = messagesMap.mapValues { (_, list) ->
            list.sortedBy { it.sortEpochMillis }
        }

        return TunisGramData(
            profile = profile,
            membership = membership,
            verifiedBadge = isVerified,
            feedPosts = combinedFeed,
            userPosts = mappedUserPosts,
            savedPosts = savedPosts,
            stories = combinedStories,
            reels = combinedReels,
            userReels = mappedUserReels,
            commentsByPostId = commentsMap,
            dmContacts = knownContacts,
            messagesByHandle = sortedMessagesMap,
            totalLikesReceived = likesReceived
        )
    }

    private fun formatRelativeTime(timestamp: Timestamp?): String {
        val millis = (timestamp ?: Timestamp.now()).toDate().time
        val now = System.currentTimeMillis()
        if (now - millis < 60_000L) return "Just now"
        return DateUtils.getRelativeTimeSpanString(
            millis,
            now,
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE
        ).toString()
    }

    private companion object {
        const val TAG = "TunisGramVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
