package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

// --- FIRESTORE DATA MODELS (1:1 PARITY WITH firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "tunis_explorer",
    val displayName: String = "Tunis Explorer",
    val bio: String = "",
    val neighborhood: String = "Sidi Bou Said",
    val avatarPreset: String = "sidi_bou_said",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorHandle: String = "",
    val authorName: String = "",
    val location: String = "",
    val neighborhoodTag: String = "Sidi Bou Said",
    val caption: String = "",
    val imagePreset: String = "sidi_bou_said",
    val localImagePath: String? = null,
    val filterName: String = "ORIGINAL",
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostInteraction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val postId: String = "",
    val liked: Boolean = false,
    val saved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val postId: String = "",
    val authorHandle: String = "",
    val authorName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserStory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorHandle: String = "",
    val location: String = "",
    val caption: String = "",
    val imagePreset: String = "sidi_bou_said",
    val localImagePath: String? = null,
    val filterName: String = "ORIGINAL",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserMembership(
    @DocumentId val id: String = "",
    val userId: String = "",
    val plan: String = "FREE",
    val status: String = "INACTIVE",
    val category: String = "Creator",
    val fullName: String = "",
    val city: String = "Tunis",
    val priceTnd: String = "0 TND",
    val verifiedBadge: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserReel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorHandle: String = "",
    val authorName: String = "",
    val location: String = "",
    val neighborhoodTag: String = "Msaken",
    val caption: String = "",
    val audioTitle: String = "Original audio • Tunis Nights",
    val imagePreset: String = "cafe",
    val localMediaPath: String? = null,
    val isVideo: Boolean = false,
    val filterName: String = "ORIGINAL",
    val durationSec: Long = 15L,
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

val TunisReelAudioTracks = listOf(
    "Original audio • Oud & Sahel Sunset",
    "Malouf Breeze • Sidi Bou Said",
    "Medina Rhythm • Tunis Acoustic",
    "Carthage Waves • Mediterranean Chill",
    "Msaken Nights • Darbuka Groove"
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val recipientHandle: String = "",
    val recipientName: String = "",
    val senderHandle: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class SubscriptionPlan(
    val code: String,
    val title: String,
    val priceTnd: String,
    val badgeNote: String
) {
    MONTHLY(
        code = "MONTHLY",
        title = "Monthly Verified",
        priceTnd = "19.90 TND/mo",
        badgeNote = "Flexible monthly billing"
    ),
    ANNUAL(
        code = "ANNUAL",
        title = "Annual Verified",
        priceTnd = "179.00 TND/yr",
        badgeNote = "Save 25% • Best value"
    );

    companion object {
        fun fromCode(raw: String): SubscriptionPlan? =
            entries.firstOrNull { it.code == raw }
    }
}

val VerificationCategories = listOf(
    "Creator",
    "Photographer",
    "Local Business",
    "Public Figure"
)

// --- VISUAL PRESETS & TUNIS FILTERS ---

enum class TunisFilter(val label: String) {
    ORIGINAL("Original"),
    COBALT("Sidi Cobalt"),
    HARISSA("Harissa Warm"),
    MEDINA_GOLD("Medina Gold"),
    NOIR("Carthage Film");

    fun toColorFilter(): ColorFilter? = when (this) {
        ORIGINAL -> null
        COBALT -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.94f, 0f, 0f, 0f, -4f,
                    0f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 1.16f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        HARISSA -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.15f, 0f, 0f, 0f, 10f,
                    0f, 1.01f, 0f, 0f, 2f,
                    0f, 0f, 0.88f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        MEDINA_GOLD -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.12f, 0.06f, 0f, 0f, 8f,
                    0.02f, 1.07f, 0f, 0f, 5f,
                    0f, 0f, 0.84f, 0f, -8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        NOIR -> ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(0f) }
        )
    }

    companion object {
        fun fromRaw(raw: String): TunisFilter =
            entries.firstOrNull { it.name == raw } ?: ORIGINAL
    }
}

enum class TunisScenePreset(
    val key: String,
    val firestoreKey: String,
    val label: String,
    val defaultLocation: String,
    val defaultNeighborhood: String,
    @DrawableRes val drawableRes: Int
) {
    MSAKEN(
        key = "msaken",
        firestoreKey = "cafe",
        label = "Msaken",
        defaultLocation = "Avenue Habib Bourguiba, Msaken",
        defaultNeighborhood = "Msaken",
        drawableRes = R.drawable.img_tunis_cafe_1797504432334
    ),
    SIDI_BOU_SAID(
        key = "sidi_bou_said",
        firestoreKey = "sidi_bou_said",
        label = "Sidi Bou Said",
        defaultLocation = "Rue Habib Thameur, Sidi Bou Said",
        defaultNeighborhood = "Sidi Bou Said",
        drawableRes = R.drawable.img_sidi_bou_said_1797504430538
    ),
    MEDINA(
        key = "medina",
        firestoreKey = "medina",
        label = "Medina Souk",
        defaultLocation = "Souk El Attarine, Medina of Tunis",
        defaultNeighborhood = "Medina",
        drawableRes = R.drawable.img_medina_tunis_1797504430121
    ),
    CARTHAGE(
        key = "carthage",
        firestoreKey = "carthage",
        label = "Carthage",
        defaultLocation = "Antonine Baths, Carthage",
        defaultNeighborhood = "Carthage",
        drawableRes = R.drawable.img_carthage_sunset_1797504430984
    ),
    CAFE(
        key = "cafe",
        firestoreKey = "cafe",
        label = "La Marsa Café",
        defaultLocation = "Corniche Terrace, La Marsa",
        defaultNeighborhood = "La Marsa",
        drawableRes = R.drawable.img_tunis_cafe_1797504432334
    );

    companion object {
        fun fromKey(key: String): TunisScenePreset =
            entries.firstOrNull { it.key == key } ?: SIDI_BOU_SAID
    }
}

val TunisNeighborhoods = listOf(
    "Msaken",
    "Sidi Bou Said",
    "Medina",
    "Carthage",
    "La Marsa",
    "Gammarth",
    "Lac 2",
    "Bab Bhar"
)

// --- UNIFIED UI MODELS ---

data class FeedPostItem(
    val id: String,
    val authorHandle: String,
    val authorName: String,
    val authorAvatarPreset: String,
    val authorVerified: Boolean = false,
    val location: String,
    val neighborhoodTag: String,
    val caption: String,
    val imagePreset: String,
    val localImagePath: String?,
    val filter: TunisFilter,
    val likesCount: Long,
    val liked: Boolean,
    val saved: Boolean,
    val commentCount: Int,
    val timeLabel: String,
    val ownedByCurrentUser: Boolean,
    val sortEpochMillis: Long
)

data class StoryItem(
    val id: String,
    val authorHandle: String,
    val displayTitle: String,
    val location: String,
    val caption: String,
    val imagePreset: String,
    val localImagePath: String?,
    val filter: TunisFilter,
    val timeLabel: String,
    val ownedByCurrentUser: Boolean
)

data class CommentItem(
    val id: String,
    val postId: String,
    val authorHandle: String,
    val authorName: String,
    val text: String,
    val timeLabel: String,
    val ownedByCurrentUser: Boolean,
    val authorVerified: Boolean = false
)

data class ReelItem(
    val id: String,
    val authorHandle: String,
    val authorName: String,
    val authorAvatarPreset: String,
    val authorVerified: Boolean = false,
    val location: String,
    val neighborhoodTag: String,
    val caption: String,
    val audioTitle: String,
    val imagePreset: String,
    val localMediaPath: String?,
    val isVideo: Boolean,
    val filter: TunisFilter,
    val durationSec: Int,
    val likesCount: Long,
    val liked: Boolean,
    val saved: Boolean,
    val commentCount: Int,
    val viewsLabel: String,
    val timeLabel: String,
    val ownedByCurrentUser: Boolean,
    val sortEpochMillis: Long
)

data class ChatContact(
    val handle: String,
    val displayName: String,
    val avatarPreset: String,
    val verified: Boolean,
    val locationLabel: String,
    val starterMessage: String,
    val starterTimeLabel: String
)

data class ChatMessageItem(
    val id: String,
    val recipientHandle: String,
    val senderHandle: String,
    val text: String,
    val timeLabel: String,
    val isFromCurrentUser: Boolean,
    val sortEpochMillis: Long
)

// --- CURATED TUNIS COMMUNITY SHOWCASE ---

object TunisCommunityCatalog {
    data class CuratedPost(
        val id: String,
        val authorHandle: String,
        val authorName: String,
        val avatarPreset: String,
        val authorVerified: Boolean = false,
        val location: String,
        val neighborhoodTag: String,
        val caption: String,
        val imagePreset: String,
        val filter: TunisFilter,
        val baseLikes: Long,
        val timeLabel: String,
        val sortOffsetMillis: Long
    )

    val curatedPosts: List<CuratedPost> = listOf(
        CuratedPost(
            id = "tunis_msaken_01",
            authorHandle = "msaken.officiel",
            authorName = "Karim Ben Amor",
            avatarPreset = "cafe",
            authorVerified = true,
            location = "Avenue Habib Bourguiba, Msaken",
            neighborhoodTag = "Msaken",
            caption = "Warm mint tea, olive harvest season, and golden Sahel evenings in the heart of Msaken. Nothing matches the hospitality of our city. #Msaken #SahelTunisia #TunisGram",
            imagePreset = "cafe",
            filter = TunisFilter.MEDINA_GOLD,
            baseLikes = 542L,
            timeLabel = "1h ago",
            sortOffsetMillis = 1 * 3600_000L
        ),
        CuratedPost(
            id = "tunis_sidi_01",
            authorHandle = "sidibousaid.walks",
            authorName = "Amira Ben Salem",
            avatarPreset = "sidi_bou_said",
            authorVerified = true,
            location = "Rue Dr Habib Thameur, Sidi Bou Said",
            neighborhoodTag = "Sidi Bou Said",
            caption = "Late afternoon bougainvillea over the iconic studded blue doors — the sea breeze from the Gulf of Tunis never gets old. #SidiBouSaid #TunisVibes",
            imagePreset = "sidi_bou_said",
            filter = TunisFilter.ORIGINAL,
            baseLikes = 428L,
            timeLabel = "2h ago",
            sortOffsetMillis = 2 * 3600_000L
        ),
        CuratedPost(
            id = "tunis_medina_02",
            authorHandle = "medina.artisans",
            authorName = "Youssef Trabelsi",
            avatarPreset = "medina",
            location = "Souk El Attarine, Medina of Tunis",
            neighborhoodTag = "Medina",
            caption = "Golden morning light cutting straight through the vaulted limestone arches. Hand-painted Nabeul ceramics and hammered brass lanterns glowing in the heart of the Medina. #MedinaDeTunis #TunisiaCrafts",
            imagePreset = "medina",
            filter = TunisFilter.MEDINA_GOLD,
            baseLikes = 319L,
            timeLabel = "5h ago",
            sortOffsetMillis = 5 * 3600_000L
        ),
        CuratedPost(
            id = "tunis_carthage_03",
            authorHandle = "carthage.horizon",
            authorName = "Mehdi Gharbi",
            avatarPreset = "carthage",
            authorVerified = true,
            location = "Antonine Baths, Carthage",
            neighborhoodTag = "Carthage",
            caption = "Two thousand years of Roman stone catching the last rose-amber reflection over the Bay of Tunis. Pure stillness after sunset. #Carthage #TunisSunset",
            imagePreset = "carthage",
            filter = TunisFilter.HARISSA,
            baseLikes = 612L,
            timeLabel = "8h ago",
            sortOffsetMillis = 8 * 3600_000L
        ),
        CuratedPost(
            id = "tunis_lamarsa_04",
            authorHandle = "lamarsa.table",
            authorName = "Ines Khelifi",
            avatarPreset = "cafe",
            location = "La Marsa Corniche Terrace",
            neighborhoodTag = "La Marsa",
            caption = "Thé aux pignons & warm honey makroudh right by the water. Sunday rituals in La Marsa hit different. #LaMarsa #TunisianTea",
            imagePreset = "cafe",
            filter = TunisFilter.ORIGINAL,
            baseLikes = 504L,
            timeLabel = "1d ago",
            sortOffsetMillis = 24 * 3600_000L
        ),
        CuratedPost(
            id = "tunis_cobalt_05",
            authorHandle = "tunis.filmclub",
            authorName = "Rami Jaziri",
            avatarPreset = "sidi_bou_said",
            location = "Belvedere Steps, Sidi Bou Said",
            neighborhoodTag = "Sidi Bou Said",
            caption = "Testing a monochrome film grade on the cobblestones heading down to the marina. Texture, shadow, and Mediterranean light. #TunisStreetPhotography #FilmTunis",
            imagePreset = "sidi_bou_said",
            filter = TunisFilter.NOIR,
            baseLikes = 247L,
            timeLabel = "2d ago",
            sortOffsetMillis = 48 * 3600_000L
        ),
        CuratedPost(
            id = "tunis_msaken_02",
            authorHandle = "oliveraie.msaken",
            authorName = "Sami Chaabane",
            avatarPreset = "medina",
            location = "Souk & Vieille Ville, Msaken",
            neighborhoodTag = "Msaken",
            caption = "Sunlit alleyways, traditional artisan workshops, and the unmistakable charm of Msaken at golden hour. #Msaken #Sousse #TunisiaHeritage",
            imagePreset = "medina",
            filter = TunisFilter.HARISSA,
            baseLikes = 365L,
            timeLabel = "6h ago",
            sortOffsetMillis = 6 * 3600_000L
        ),
        CuratedPost(
            id = "tunis_bab_bhar_06",
            authorHandle = "medina.walks",
            authorName = "Salma Bouazizi",
            avatarPreset = "medina",
            location = "Bab Bhar Gate, Tunis",
            neighborhoodTag = "Bab Bhar",
            caption = "Where the old Medina meets Avenue Habib Bourguiba — copperwork, jasmine sellers, and endless stories around every archway. #BabBhar #TunisCenter",
            imagePreset = "medina",
            filter = TunisFilter.COBALT,
            baseLikes = 381L,
            timeLabel = "3d ago",
            sortOffsetMillis = 72 * 3600_000L
        )
    )

    val curatedStories: List<StoryItem> = listOf(
        StoryItem(
            id = "story_msaken",
            authorHandle = "msaken.officiel",
            displayTitle = "Msaken",
            location = "Centre-Ville, Msaken",
            caption = "Evening lights & mint tea across Msaken",
            imagePreset = "cafe",
            localImagePath = null,
            filter = TunisFilter.MEDINA_GOLD,
            timeLabel = "15m",
            ownedByCurrentUser = false
        ),
        StoryItem(
            id = "story_sidi",
            authorHandle = "sidibousaid.walks",
            displayTitle = "Sidi Bou",
            location = "Café des Délices",
            caption = "Blue hour overlooking the marina",
            imagePreset = "sidi_bou_said",
            localImagePath = null,
            filter = TunisFilter.COBALT,
            timeLabel = "35m",
            ownedByCurrentUser = false
        ),
        StoryItem(
            id = "story_medina",
            authorHandle = "medina.artisans",
            displayTitle = "Medina",
            location = "Souk El Berka",
            caption = "Fresh batch of Nabeul plates just arrived",
            imagePreset = "medina",
            localImagePath = null,
            filter = TunisFilter.MEDINA_GOLD,
            timeLabel = "2h",
            ownedByCurrentUser = false
        ),
        StoryItem(
            id = "story_carthage",
            authorHandle = "carthage.horizon",
            displayTitle = "Carthage",
            location = "Byrsa Hill & Baths",
            caption = "Golden glow across the Gulf of Tunis",
            imagePreset = "carthage",
            localImagePath = null,
            filter = TunisFilter.HARISSA,
            timeLabel = "4h",
            ownedByCurrentUser = false
        ),
        StoryItem(
            id = "story_marsa",
            authorHandle = "lamarsa.table",
            displayTitle = "La Marsa",
            location = "Safsaf & Corniche",
            caption = "Mint tea with toasted pine nuts by the sea",
            imagePreset = "cafe",
            localImagePath = null,
            filter = TunisFilter.ORIGINAL,
            timeLabel = "6h",
            ownedByCurrentUser = false
        )
    )

    val starterComments: Map<String, List<CommentItem>> = mapOf(
        "tunis_msaken_01" to listOf(
            CommentItem(
                id = "seed_msaken_1",
                postId = "tunis_msaken_01",
                authorHandle = "sidibousaid.walks",
                authorName = "Amira Ben Salem",
                text = "Msaken always has the warmest evenings in the Sahel!",
                timeLabel = "25m",
                ownedByCurrentUser = false,
                authorVerified = true
            ),
            CommentItem(
                id = "seed_msaken_2",
                postId = "tunis_msaken_01",
                authorHandle = "oliveraie.msaken",
                authorName = "Sami Chaabane",
                text = "Proud of our city — best olive oil and tea in Tunisia!",
                timeLabel = "10m",
                ownedByCurrentUser = false
            )
        ),
        "tunis_sidi_01" to listOf(
            CommentItem(
                id = "seed_c1",
                postId = "tunis_sidi_01",
                authorHandle = "lamarsa.table",
                authorName = "Ines Khelifi",
                text = "That bougainvillea contrast against the cobalt door is pure magic!",
                timeLabel = "1h",
                ownedByCurrentUser = false
            ),
            CommentItem(
                id = "seed_c2",
                postId = "tunis_sidi_01",
                authorHandle = "carthage.horizon",
                authorName = "Mehdi Gharbi",
                text = "Best golden hour alley in all of Tunis.",
                timeLabel = "45m",
                ownedByCurrentUser = false
            )
        ),
        "tunis_medina_02" to listOf(
            CommentItem(
                id = "seed_c3",
                postId = "tunis_medina_02",
                authorHandle = "sidibousaid.walks",
                authorName = "Amira Ben Salem",
                text = "Those sunbeams through the Medina arches never fail.",
                timeLabel = "3h",
                ownedByCurrentUser = false
            )
        ),
        "tunis_carthage_03" to listOf(
            CommentItem(
                id = "seed_c4",
                postId = "tunis_carthage_03",
                authorHandle = "tunis.filmclub",
                authorName = "Rami Jaziri",
                text = "Incredible twilight tones over the Antonine columns!",
                timeLabel = "5h",
                ownedByCurrentUser = false
            )
        ),
        "tunis_lamarsa_04" to listOf(
            CommentItem(
                id = "seed_c5",
                postId = "tunis_lamarsa_04",
                authorHandle = "medina.artisans",
                authorName = "Youssef Trabelsi",
                text = "Save me a glass of pine nut mint tea!",
                timeLabel = "12h",
                ownedByCurrentUser = false
            )
        ),
        "reel_msaken_01" to listOf(
            CommentItem(
                id = "seed_reel_1",
                postId = "reel_msaken_01",
                authorHandle = "sidibousaid.walks",
                authorName = "Amira Ben Salem",
                text = "Msaken golden hour vibes are unmatched!",
                timeLabel = "20m",
                ownedByCurrentUser = false,
                authorVerified = true
            ),
            CommentItem(
                id = "seed_reel_2",
                postId = "reel_msaken_01",
                authorHandle = "oliveraie.msaken",
                authorName = "Sami Chaabane",
                text = "Love this reel from our hometown!",
                timeLabel = "8m",
                ownedByCurrentUser = false
            )
        ),
        "reel_sidi_02" to listOf(
            CommentItem(
                id = "seed_reel_3",
                postId = "reel_sidi_02",
                authorHandle = "msaken.officiel",
                authorName = "Karim Ben Amor",
                text = "Iconic blue and white steps over the Gulf!",
                timeLabel = "1h",
                ownedByCurrentUser = false,
                authorVerified = true
            )
        )
    )

    data class CuratedReel(
        val id: String,
        val authorHandle: String,
        val authorName: String,
        val avatarPreset: String,
        val authorVerified: Boolean,
        val location: String,
        val neighborhoodTag: String,
        val caption: String,
        val audioTitle: String,
        val imagePreset: String,
        val filter: TunisFilter,
        val durationSec: Int,
        val baseLikes: Long,
        val viewsLabel: String,
        val timeLabel: String,
        val sortOffsetMillis: Long
    )

    val curatedReels: List<CuratedReel> = listOf(
        CuratedReel(
            id = "reel_msaken_01",
            authorHandle = "msaken.officiel",
            authorName = "Karim Ben Amor",
            avatarPreset = "cafe",
            authorVerified = true,
            location = "Avenue Habib Bourguiba, Msaken",
            neighborhoodTag = "Msaken",
            caption = "Evening tea rituals, olive groves, and warm Sahel lights across Msaken. Drop a heart for Msaken! #Msaken #ReelsTunisia #Sahel",
            audioTitle = "Msaken Nights • Darbuka Groove",
            imagePreset = "cafe",
            filter = TunisFilter.MEDINA_GOLD,
            durationSec = 15,
            baseLikes = 1840L,
            viewsLabel = "18.4K",
            timeLabel = "1h ago",
            sortOffsetMillis = 1 * 3600_000L
        ),
        CuratedReel(
            id = "reel_sidi_02",
            authorHandle = "sidibousaid.walks",
            authorName = "Amira Ben Salem",
            avatarPreset = "sidi_bou_said",
            authorVerified = true,
            location = "Rue Habib Thameur, Sidi Bou Said",
            neighborhoodTag = "Sidi Bou Said",
            caption = "POV: Walking down the cobalt doors of Sidi Bou Said right as the Mediterranean breeze kicks in. #SidiBouSaid #TunisReels",
            audioTitle = "Malouf Breeze • Sidi Bou Said",
            imagePreset = "sidi_bou_said",
            filter = TunisFilter.COBALT,
            durationSec = 18,
            baseLikes = 2490L,
            viewsLabel = "24.9K",
            timeLabel = "3h ago",
            sortOffsetMillis = 3 * 3600_000L
        ),
        CuratedReel(
            id = "reel_carthage_03",
            authorHandle = "carthage.horizon",
            authorName = "Mehdi Gharbi",
            avatarPreset = "carthage",
            authorVerified = true,
            location = "Antonine Baths, Carthage",
            neighborhoodTag = "Carthage",
            caption = "Timeless stone arches glowing in harissa sunset light by the Bay of Tunis. Sound ON! #Carthage #TunisiaSunset #Reels",
            audioTitle = "Carthage Waves • Mediterranean Chill",
            imagePreset = "carthage",
            filter = TunisFilter.HARISSA,
            durationSec = 20,
            baseLikes = 3120L,
            viewsLabel = "31.2K",
            timeLabel = "6h ago",
            sortOffsetMillis = 6 * 3600_000L
        ),
        CuratedReel(
            id = "reel_medina_04",
            authorHandle = "medina.artisans",
            authorName = "Youssef Trabelsi",
            avatarPreset = "medina",
            authorVerified = false,
            location = "Souk El Attarine, Medina of Tunis",
            neighborhoodTag = "Medina",
            caption = "Brass lanterns, hand-painted ceramics, and century-old limestone corridors in the Medina. #MedinaDeTunis #Artisans",
            audioTitle = "Medina Rhythm • Tunis Acoustic",
            imagePreset = "medina",
            filter = TunisFilter.MEDINA_GOLD,
            durationSec = 14,
            baseLikes = 1390L,
            viewsLabel = "14.1K",
            timeLabel = "11h ago",
            sortOffsetMillis = 11 * 3600_000L
        ),
        CuratedReel(
            id = "reel_lamarsa_05",
            authorHandle = "lamarsa.table",
            authorName = "Ines Khelifi",
            avatarPreset = "cafe",
            authorVerified = false,
            location = "La Marsa Corniche, Tunis",
            neighborhoodTag = "La Marsa",
            caption = "Thé aux pignons & sea views — slow coastal mornings in La Marsa. #LaMarsa #TunisLife #Reels",
            audioTitle = "Original audio • Oud & Sahel Sunset",
            imagePreset = "cafe",
            filter = TunisFilter.ORIGINAL,
            durationSec = 12,
            baseLikes = 1620L,
            viewsLabel = "16.8K",
            timeLabel = "1d ago",
            sortOffsetMillis = 24 * 3600_000L
        )
    )

    val dmContacts: List<ChatContact> = listOf(
        ChatContact(
            handle = "etoile.sahel",
            displayName = "Étoile Sportive du Sahel",
            avatarPreset = "carthage",
            verified = true,
            locationLabel = "Sousse • Stade Olympique",
            starterMessage = "Marhba bik! Forza L'Étoile ★ Share your best Sahel matchday moments with us.",
            starterTimeLabel = "10m"
        ),
        ChatContact(
            handle = "msaken.officiel",
            displayName = "Karim Ben Amor • Msaken",
            avatarPreset = "cafe",
            verified = true,
            locationLabel = "Msaken, Tunisia",
            starterMessage = "Ahla! Drop a message anytime — always happy to feature photos & Reels from Msaken.",
            starterTimeLabel = "35m"
        ),
        ChatContact(
            handle = "sidibousaid.walks",
            displayName = "Amira Ben Salem",
            avatarPreset = "sidi_bou_said",
            verified = true,
            locationLabel = "Sidi Bou Said",
            starterMessage = "Golden hour light is amazing today by Café des Délices!",
            starterTimeLabel = "2h"
        ),
        ChatContact(
            handle = "medina.artisans",
            displayName = "Youssef Trabelsi",
            avatarPreset = "medina",
            verified = false,
            locationLabel = "Medina of Tunis",
            starterMessage = "Salam! Let me know if you want to collaborate on a Medina souk Reel.",
            starterTimeLabel = "5h"
        ),
        ChatContact(
            handle = "lamarsa.table",
            displayName = "Ines Khelifi",
            avatarPreset = "cafe",
            verified = false,
            locationLabel = "La Marsa Corniche",
            starterMessage = "Mint tea with pine nuts by the sea this weekend?",
            starterTimeLabel = "1d"
        )
    )
}
