package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TunisGramRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user write." }
        return uid
    }

    private fun usersCollection() = db.collection("users")
    private fun postsCollection(userId: String) = usersCollection().document(userId).collection("posts")
    private fun interactionsCollection(userId: String) = usersCollection().document(userId).collection("interactions")
    private fun commentsCollection(userId: String) = usersCollection().document(userId).collection("comments")
    private fun storiesCollection(userId: String) = usersCollection().document(userId).collection("stories")
    private fun reelsCollection(userId: String) = usersCollection().document(userId).collection("reels")
    private fun messagesCollection(userId: String) = usersCollection().document(userId).collection("messages")
    private fun membershipDocument(userId: String) = usersCollection().document(userId).collection("membership").document("verified")

    // --- REALTIME SNAPSHOT FLOWS ---

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId"
        emitAll(
            usersCollection().document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeUserPosts(userId: String): Flow<List<UserPost>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/posts"
        emitAll(
            postsCollection(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeInteractions(userId: String): Flow<List<PostInteraction>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/interactions"
        emitAll(
            interactionsCollection(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PostInteraction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeComments(userId: String): Flow<List<PostComment>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/comments"
        emitAll(
            commentsCollection(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeUserStories(userId: String): Flow<List<UserStory>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/stories"
        emitAll(
            storiesCollection(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserStory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeMembership(userId: String): Flow<UserMembership?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/membership/verified"
        emitAll(
            membershipDocument(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserMembership::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeUserReels(userId: String): Flow<List<UserReel>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/reels"
        emitAll(
            reelsCollection(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserReel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeMessages(userId: String): Flow<List<DirectMessage>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/messages"
        emitAll(
            messagesCollection(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUserId: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUserId) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    // --- PROFILE MUTATIONS ---

    suspend fun ensureProfile(
        userId: String,
        displayName: String,
        emailPrefix: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = usersCollection().document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeDisplayName = displayName.trim().ifBlank { "Tunis Explorer" }.take(60)
                val safeHandle = sanitizeHandle(emailPrefix.ifBlank { safeDisplayName })
                val payload = mapOf(
                    "userId" to uid,
                    "username" to safeHandle,
                    "displayName" to safeDisplayName,
                    "bio" to "Capturing blue doors, jasmine nights & Mediterranean light across Tunis.",
                    "neighborhood" to "Sidi Bou Said",
                    "avatarPreset" to "sidi_bou_said",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        username: String,
        displayName: String,
        bio: String,
        neighborhood: String,
        avatarPreset: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanHandle = sanitizeHandle(username)
            val cleanDisplayName = displayName.trim().take(60)
            require(cleanDisplayName.isNotEmpty()) { "Display name cannot be empty" }
            val cleanBio = bio.trim().take(200)
            val cleanNeighborhood = neighborhood.trim().take(50)
            val cleanAvatar = avatarPreset.trim().ifBlank { "sidi_bou_said" }.take(40)

            usersCollection().document(uid).update(
                mapOf(
                    "username" to cleanHandle,
                    "displayName" to cleanDisplayName,
                    "bio" to cleanBio,
                    "neighborhood" to cleanNeighborhood,
                    "avatarPreset" to cleanAvatar,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- POST MUTATIONS ---

    suspend fun createPost(
        userId: String,
        authorHandle: String,
        authorName: String,
        location: String,
        neighborhoodTag: String,
        caption: String,
        imagePreset: String,
        localImagePath: String?,
        filter: TunisFilter
    ): Result<String> {
        var path = "users/$userId/posts"
        return try {
            val uid = requireUserId(userId)
            val cleanLocation = location.trim().ifBlank { "$neighborhoodTag, Tunis" }.take(80)
            val cleanNeighborhood = neighborhoodTag.trim().ifBlank { "Sidi Bou Said" }.take(40)
            val cleanCaption = caption.trim().take(500)
            val cleanHandle = sanitizeHandle(authorHandle)
            val cleanAuthorName = authorName.trim().ifBlank { "Tunis Explorer" }.take(60)
            val validPreset = if (imagePreset in ALLOWED_PRESETS) imagePreset else "sidi_bou_said"

            val docRef = postsCollection(uid).document()
            path = docRef.path
            val rawMap = mapOf<String, Any?>(
                "userId" to uid,
                "authorHandle" to cleanHandle,
                "authorName" to cleanAuthorName,
                "location" to cleanLocation,
                "neighborhoodTag" to cleanNeighborhood,
                "caption" to cleanCaption,
                "imagePreset" to validPreset,
                "localImagePath" to localImagePath?.take(300)?.takeIf { it.isNotBlank() },
                "filterName" to filter.name,
                "likesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            val payload = rawMap.filterValues { it != null } as Map<String, Any>
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePost(
        userId: String,
        postId: String,
        caption: String,
        location: String,
        neighborhoodTag: String,
        filter: TunisFilter
    ): Result<Unit> {
        val path = "users/$userId/posts/$postId"
        return try {
            val uid = requireUserId(userId)
            require(postId.isNotBlank()) { "Post ID must not be blank" }
            val cleanLocation = location.trim().ifBlank { "$neighborhoodTag, Tunis" }.take(80)
            val cleanNeighborhood = neighborhoodTag.trim().ifBlank { "Sidi Bou Said" }.take(40)
            val cleanCaption = caption.trim().take(500)

            postsCollection(uid).document(postId).update(
                mapOf(
                    "caption" to cleanCaption,
                    "location" to cleanLocation,
                    "neighborhoodTag" to cleanNeighborhood,
                    "filterName" to filter.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(userId: String, postId: String): Result<Unit> {
        val path = "users/$userId/posts/$postId"
        return try {
            val uid = requireUserId(userId)
            require(postId.isNotBlank()) { "Post ID must not be blank" }
            postsCollection(uid).document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- INTERACTION MUTATIONS (LIKES & BOOKMARKS) ---

    suspend fun setInteraction(
        userId: String,
        postId: String,
        liked: Boolean,
        saved: Boolean,
        updateUserPostLikesCount: Long? = null,
        updateUserReelLikesCount: Long? = null
    ): Result<Unit> {
        val path = "users/$userId/interactions/$postId"
        return try {
            val uid = requireUserId(userId)
            require(postId.isNotBlank() && postId.length <= 128) { "Invalid post ID" }
            val docRef = interactionsCollection(uid).document(postId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "liked" to liked,
                        "saved" to saved,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "postId" to postId,
                        "liked" to liked,
                        "saved" to saved,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (updateUserPostLikesCount != null) {
                val safeCount = updateUserPostLikesCount.coerceIn(0L, 1_000_000L)
                postsCollection(uid).document(postId).update(
                    mapOf(
                        "likesCount" to safeCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (updateUserReelLikesCount != null) {
                val safeCount = updateUserReelLikesCount.coerceIn(0L, 1_000_000L)
                reelsCollection(uid).document(postId).update(
                    mapOf(
                        "likesCount" to safeCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- COMMENT MUTATIONS ---

    suspend fun addComment(
        userId: String,
        postId: String,
        authorHandle: String,
        authorName: String,
        text: String
    ): Result<Unit> {
        var path = "users/$userId/comments"
        return try {
            val uid = requireUserId(userId)
            val cleanText = text.trim().take(300)
            require(cleanText.isNotEmpty()) { "Comment cannot be empty" }
            require(postId.isNotBlank() && postId.length <= 128) { "Invalid post ID" }
            val docRef = commentsCollection(uid).document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "postId" to postId,
                    "authorHandle" to sanitizeHandle(authorHandle),
                    "authorName" to authorName.trim().ifBlank { "Tunis Explorer" }.take(60),
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(userId: String, commentId: String): Result<Unit> {
        val path = "users/$userId/comments/$commentId"
        return try {
            val uid = requireUserId(userId)
            require(commentId.isNotBlank()) { "Comment ID must not be blank" }
            commentsCollection(uid).document(commentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- STORY MUTATIONS ---

    suspend fun createStory(
        userId: String,
        authorHandle: String,
        location: String,
        caption: String,
        imagePreset: String,
        localImagePath: String?,
        filter: TunisFilter
    ): Result<String> {
        var path = "users/$userId/stories"
        return try {
            val uid = requireUserId(userId)
            val cleanLocation = location.trim().ifBlank { "Tunis, Tunisia" }.take(80)
            val cleanCaption = caption.trim().take(160)
            val validPreset = if (imagePreset in ALLOWED_PRESETS) imagePreset else "sidi_bou_said"
            val docRef = storiesCollection(uid).document()
            path = docRef.path
            val rawMap = mapOf<String, Any?>(
                "userId" to uid,
                "authorHandle" to sanitizeHandle(authorHandle),
                "location" to cleanLocation,
                "caption" to cleanCaption,
                "imagePreset" to validPreset,
                "localImagePath" to localImagePath?.take(300)?.takeIf { it.isNotBlank() },
                "filterName" to filter.name,
                "createdAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            val payload = rawMap.filterValues { it != null } as Map<String, Any>
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStory(userId: String, storyId: String): Result<Unit> {
        val path = "users/$userId/stories/$storyId"
        return try {
            val uid = requireUserId(userId)
            require(storyId.isNotBlank()) { "Story ID must not be blank" }
            storiesCollection(uid).document(storyId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- REEL MUTATIONS ---

    suspend fun createReel(
        userId: String,
        authorHandle: String,
        authorName: String,
        location: String,
        neighborhoodTag: String,
        caption: String,
        audioTitle: String,
        imagePreset: String,
        localMediaPath: String?,
        isVideo: Boolean,
        filter: TunisFilter,
        durationSec: Int = 15
    ): Result<String> {
        var path = "users/$userId/reels"
        return try {
            val uid = requireUserId(userId)
            val cleanNeighborhood = neighborhoodTag.trim().ifBlank { "Msaken" }.take(40)
            val defaultLoc = if (cleanNeighborhood.equals("Msaken", ignoreCase = true)) {
                "Msaken, Tunisia"
            } else {
                "$cleanNeighborhood, Tunis"
            }
            val cleanLocation = location.trim().ifBlank { defaultLoc }.take(80)
            val cleanCaption = caption.trim().take(300)
            val cleanAudio = audioTitle.trim().ifBlank { "Original audio • Tunis Nights" }.take(80)
            val validPreset = if (imagePreset in ALLOWED_PRESETS) imagePreset else "cafe"
            val safeDuration = durationSec.coerceIn(5, 90)

            val docRef = reelsCollection(uid).document()
            path = docRef.path
            val rawMap = mapOf<String, Any?>(
                "userId" to uid,
                "authorHandle" to sanitizeHandle(authorHandle),
                "authorName" to authorName.trim().ifBlank { "Tunis Explorer" }.take(60),
                "location" to cleanLocation,
                "neighborhoodTag" to cleanNeighborhood,
                "caption" to cleanCaption,
                "audioTitle" to cleanAudio,
                "imagePreset" to validPreset,
                "localMediaPath" to localMediaPath?.take(300)?.takeIf { it.isNotBlank() },
                "isVideo" to isVideo,
                "filterName" to filter.name,
                "durationSec" to safeDuration.toLong(),
                "likesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            val payload = rawMap.filterValues { it != null } as Map<String, Any>
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReel(userId: String, reelId: String): Result<Unit> {
        val path = "users/$userId/reels/$reelId"
        return try {
            val uid = requireUserId(userId)
            require(reelId.isNotBlank()) { "Reel ID must not be blank" }
            reelsCollection(uid).document(reelId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- DIRECT MESSAGE MUTATIONS ---

    suspend fun sendMessage(
        userId: String,
        recipientHandle: String,
        recipientName: String,
        senderHandle: String,
        text: String
    ): Result<String> {
        var path = "users/$userId/messages"
        return try {
            val uid = requireUserId(userId)
            val cleanText = text.trim().take(500)
            require(cleanText.isNotEmpty()) { "Message cannot be empty" }
            val cleanRecipientHandle = sanitizeHandle(recipientHandle)
            val cleanRecipientName = recipientName.trim().ifBlank { cleanRecipientHandle }.take(60)
            val cleanSenderHandle = sanitizeHandle(senderHandle)

            val docRef = messagesCollection(uid).document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "recipientHandle" to cleanRecipientHandle,
                    "recipientName" to cleanRecipientName,
                    "senderHandle" to cleanSenderHandle,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMessage(userId: String, messageId: String): Result<Unit> {
        val path = "users/$userId/messages/$messageId"
        return try {
            val uid = requireUserId(userId)
            require(messageId.isNotBlank()) { "Message ID must not be blank" }
            messagesCollection(uid).document(messageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- VERIFICATION & SUBSCRIPTION MUTATIONS ---

    suspend fun activateVerificationSubscription(
        userId: String,
        plan: SubscriptionPlan,
        category: String,
        fullName: String,
        city: String
    ): Result<Unit> {
        val path = "users/$userId/membership/verified"
        return try {
            val uid = requireUserId(userId)
            val cleanCategory = category.trim().ifBlank { "Creator" }.take(40)
            val cleanName = fullName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Full name is required for verification" }
            val cleanCity = city.trim().ifBlank { "Tunis" }.take(50)

            val docRef = membershipDocument(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "plan" to plan.code,
                        "status" to "ACTIVE",
                        "category" to cleanCategory,
                        "fullName" to cleanName,
                        "city" to cleanCity,
                        "priceTnd" to plan.priceTnd,
                        "verifiedBadge" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "plan" to plan.code,
                        "status" to "ACTIVE",
                        "category" to cleanCategory,
                        "fullName" to cleanName,
                        "city" to cleanCity,
                        "priceTnd" to plan.priceTnd,
                        "verifiedBadge" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelVerificationSubscription(userId: String): Result<Unit> {
        val path = "users/$userId/membership/verified"
        return try {
            val uid = requireUserId(userId)
            val docRef = membershipDocument(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "plan" to "FREE",
                        "status" to "CANCELLED",
                        "priceTnd" to "0 TND",
                        "verifiedBadge" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    companion object {
        private val ALLOWED_PRESETS = setOf("sidi_bou_said", "medina", "carthage", "cafe", "custom")

        fun sanitizeHandle(raw: String): String {
            val cleaned = raw.trim()
                .lowercase()
                .replace(Regex("[^a-z0-9._]"), "")
                .take(30)
            return if (cleaned.length >= 2) cleaned else "tunis.explorer"
        }
    }
}
