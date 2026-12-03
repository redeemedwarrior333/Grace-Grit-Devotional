package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class SubscriptionTier(val label: String, val priceLabel: String, val subtitle: String) {
    FREE("Free Sanctuary", "$0", "Daily reflections, prayer journal & community board"),
    PREMIUM_MONTHLY("Monthly Sanctuary", "$4.99 / month", "Unlock all devotional series, deep-dive studies & ad-free calm"),
    PREMIUM_ANNUAL("Annual Sanctuary", "$39.99 / year", "Save 33% • Full offline library & deep-dive women's studies");

    companion object {
        fun fromRaw(raw: String?): SubscriptionTier =
            entries.firstOrNull { it.name == raw } ?: FREE
    }
}

enum class PrayerCategory(val displayName: String) {
    PETITION("Petition"),
    GRATITUDE("Gratitude"),
    INTERCESSION("Intercession"),
    PRAISE("Praise");

    companion object {
        fun fromRaw(raw: String?): PrayerCategory =
            entries.firstOrNull { it.name == raw } ?: PETITION
    }
}

enum class CommunityCategory(val displayName: String) {
    STRENGTH("Strength"),
    FAMILY("Family"),
    HEALING("Healing"),
    GUIDANCE("Guidance"),
    PRAISE("Praise");

    companion object {
        fun fromRaw(raw: String?): CommunityCategory =
            entries.firstOrNull { it.name == raw } ?: STRENGTH
    }
}

enum class Testament(val label: String) {
    OLD("Old Testament"),
    NEW("New Testament")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val subscriptionTier: String = SubscriptionTier.FREE.name,
    val subscriptionActive: Boolean = false,
    val reminderEnabled: Boolean = true,
    val reminderHour: Long = 7L,
    val reminderMinute: Long = 0L,
    val savedWomenIds: List<String> = emptyList(),
    val bookmarkedDevotionalIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val tierEnum: SubscriptionTier
        get() = SubscriptionTier.fromRaw(subscriptionTier)

    val hasPremiumAccess: Boolean
        get() = subscriptionActive && tierEnum != SubscriptionTier.FREE
}

@Keep
@IgnoreExtraProperties
data class PrayerEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = PrayerCategory.PETITION.name,
    val scriptureRef: String? = null,
    val answered: Boolean = false,
    val answeredNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: PrayerCategory
        get() = PrayerCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class CommunityPrayer(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val anonymousPost: Boolean = false,
    val category: String = CommunityCategory.STRENGTH.name,
    val requestText: String = "",
    val visibility: String = "PUBLIC",
    val prayerCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: CommunityCategory
        get() = CommunityCategory.fromRaw(category)
}

data class DevotionalSeries(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val badge: String,
    val premiumOnly: Boolean
)

data class DevotionalReflection(
    val id: String,
    val seriesId: String,
    val dayNumber: Int,
    val title: String,
    val scriptureRef: String,
    val verseText: String,
    val reflectionBody: String,
    val practicalStep: String,
    val closingPrayer: String,
    val premiumOnly: Boolean
)

data class BibleWoman(
    val id: String,
    val name: String,
    val title: String,
    val testament: Testament,
    val scriptureRef: String,
    val era: String,
    val themes: List<String>,
    val keyVerse: String,
    val storySummary: String,
    val wisdomForToday: String,
    val reflectionQuestions: List<String>,
    val deepDiveStudy: String,
    val premiumDeepDive: Boolean
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
