package com.bookdesk.app.domain.model

import java.time.LocalDate
import java.util.UUID

/**
 * Dagelijkse snapshot van Instagram-statistieken via de Instagram Graph API
 * om volgersevolutie en engagement door de tijd heen te visualiseren.
 */
data class InstagramMetricSnapshot(
    val id: String = UUID.randomUUID().toString(),
    val snapshotDate: LocalDate,
    val followersCount: Int,
    val followsCount: Int? = null,
    val mediaCount: Int,
    val reach24h: Int? = null,
    val profileViews24h: Int? = null,
    val engagementRate: Float? = null
)

/**
 * Lichtgewicht model voor een recente Instagram-post/Reel die gekoppeld kan worden aan een boekrecensie.
 */
data class InstagramPostCandidate(
    val mediaId: String,
    val permalink: String,
    val captionPreview: String,
    val publishedDate: LocalDate,
    val likesCount: Int,
    val commentsCount: Int,
    val savesCount: Int
)
