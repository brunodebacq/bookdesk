package com.bookdesk.app.domain.model

import java.time.Instant
import java.util.UUID

enum class PlatformCategory(val labelNl: String) {
    SOCIAL_MEDIA("Social Media"),
    BOOK_COMMUNITY("Boekengemeenschap"),
    BOOKSTORE("Boekhandel / Webshop"),
    BLOG("Eigen Blog / Nieuwsbrief"),
    OTHER("Overig")
}

data class Platform(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: PlatformCategory,
    val baseUrl: String? = null,
    val colorHex: String = "#234A38",
    val isActive: Boolean = true,
    val isDefaultSelected: Boolean = true,
    val sortOrder: Int = 0
)

/**
 * Koppelt een specifiek boek aan een publicatieplatform in de recensiewachtrij,
 * inclusief optionele Instagram-post koppeling voor engagement-tracking.
 */
data class ReviewPlatformStatus(
    val id: String = UUID.randomUUID().toString(),
    val bookId: String,
    val platformId: String,
    val isPosted: Boolean = false,
    val postUrl: String? = null,
    val externalMediaId: String? = null, // Bijv. Instagram Media ID
    val externalMediaCaption: String? = null,
    val likesCount: Int? = null,
    val commentsCount: Int? = null,
    val savesCount: Int? = null,
    val sharesCount: Int? = null,
    val postedAt: Instant? = null
)
