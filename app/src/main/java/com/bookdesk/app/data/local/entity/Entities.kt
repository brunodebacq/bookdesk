package com.bookdesk.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bookdesk.app.domain.model.BetaReadFeedback
import com.bookdesk.app.domain.model.Book
import com.bookdesk.app.domain.model.BookFormat
import com.bookdesk.app.domain.model.BookSourceType
import com.bookdesk.app.domain.model.FeedbackCategory
import com.bookdesk.app.domain.model.InstagramMetricSnapshot
import com.bookdesk.app.domain.model.Platform
import com.bookdesk.app.domain.model.PlatformCategory
import com.bookdesk.app.domain.model.ReviewPlatformStatus
import com.bookdesk.app.domain.model.WorkflowStatus
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "books",
    indices = [
        Index(value = ["isbn"]),
        Index(value = ["publisher"]),
        Index(value = ["workflowStatus"]),
        Index(value = ["msTodoTaskId"], unique = true)
    ]
)
data class BookEntity(
    @PrimaryKey val id: String,
    val isbn: String?,
    val title: String,
    val authors: List<String>,
    val publisher: String?,
    val genre: String?,
    val pageCount: Int,
    val wordCount: Int?,
    val coverUrl: String?,
    val coverAccentHex: String,
    val format: BookFormat,
    val sourceType: BookSourceType,
    val isConfidential: Boolean,
    val authorContact: String?,
    val workflowStatus: WorkflowStatus,
    val isPrimaryRead: Boolean,
    val currentPage: Int,
    val rating: Float?,
    val dateReceived: LocalDate?,
    val dateStarted: LocalDate?,
    val dateFinished: LocalDate?,
    val publicationDate: LocalDate?,
    val reviewDeadline: LocalDate?,
    val feedbackSentAt: LocalDate?,
    val datePublished: LocalDate?,
    val notes: String,
    val msTodoTaskId: String?,
    val lastModifiedAt: Instant
) {
    fun toDomain() = Book(
        id = id,
        isbn = isbn,
        title = title,
        authors = authors,
        publisher = publisher,
        genre = genre,
        pageCount = pageCount,
        wordCount = wordCount,
        coverUrl = coverUrl,
        coverAccentHex = coverAccentHex,
        format = format,
        sourceType = sourceType,
        isConfidential = isConfidential,
        authorContact = authorContact,
        workflowStatus = workflowStatus,
        isPrimaryRead = isPrimaryRead,
        currentPage = currentPage,
        rating = rating,
        dateReceived = dateReceived,
        dateStarted = dateStarted,
        dateFinished = dateFinished,
        publicationDate = publicationDate,
        reviewDeadline = reviewDeadline,
        feedbackSentAt = feedbackSentAt,
        datePublished = datePublished,
        notes = notes,
        msTodoTaskId = msTodoTaskId,
        lastModifiedAt = lastModifiedAt
    )

    companion object {
        fun fromDomain(book: Book) = BookEntity(
            id = book.id,
            isbn = book.isbn,
            title = book.title,
            authors = book.authors,
            publisher = book.publisher,
            genre = book.genre,
            pageCount = book.pageCount,
            wordCount = book.wordCount,
            coverUrl = book.coverUrl,
            coverAccentHex = book.coverAccentHex,
            format = book.format,
            sourceType = book.sourceType,
            isConfidential = book.isConfidential,
            authorContact = book.authorContact,
            workflowStatus = book.workflowStatus,
            isPrimaryRead = book.isPrimaryRead,
            currentPage = book.currentPage,
            rating = book.rating,
            dateReceived = book.dateReceived,
            dateStarted = book.dateStarted,
            dateFinished = book.dateFinished,
            publicationDate = book.publicationDate,
            reviewDeadline = book.reviewDeadline,
            feedbackSentAt = book.feedbackSentAt,
            datePublished = book.datePublished,
            notes = book.notes,
            msTodoTaskId = book.msTodoTaskId,
            lastModifiedAt = book.lastModifiedAt
        )
    }
}

@Entity(
    tableName = "platforms",
    indices = [Index(value = ["name"], unique = true)]
)
data class PlatformEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: PlatformCategory,
    val baseUrl: String?,
    val colorHex: String,
    val isActive: Boolean,
    val isDefaultSelected: Boolean,
    val sortOrder: Int
) {
    fun toDomain() = Platform(
        id = id,
        name = name,
        category = category,
        baseUrl = baseUrl,
        colorHex = colorHex,
        isActive = isActive,
        isDefaultSelected = isDefaultSelected,
        sortOrder = sortOrder
    )

    companion object {
        fun fromDomain(platform: Platform) = PlatformEntity(
            id = platform.id,
            name = platform.name,
            category = platform.category,
            baseUrl = platform.baseUrl,
            colorHex = platform.colorHex,
            isActive = platform.isActive,
            isDefaultSelected = platform.isDefaultSelected,
            sortOrder = platform.sortOrder
        )
    }
}

@Entity(
    tableName = "review_platform_statuses",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PlatformEntity::class,
            parentColumns = ["id"],
            childColumns = ["platformId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["bookId", "platformId"], unique = true),
        Index(value = ["platformId"])
    ]
)
data class ReviewPlatformStatusEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val platformId: String,
    val isPosted: Boolean,
    val postUrl: String?,
    val externalMediaId: String?,
    val externalMediaCaption: String?,
    val likesCount: Int?,
    val commentsCount: Int?,
    val savesCount: Int?,
    val sharesCount: Int?,
    val postedAt: Instant?
) {
    fun toDomain() = ReviewPlatformStatus(
        id = id,
        bookId = bookId,
        platformId = platformId,
        isPosted = isPosted,
        postUrl = postUrl,
        externalMediaId = externalMediaId,
        externalMediaCaption = externalMediaCaption,
        likesCount = likesCount,
        commentsCount = commentsCount,
        savesCount = savesCount,
        sharesCount = sharesCount,
        postedAt = postedAt
    )

    companion object {
        fun fromDomain(status: ReviewPlatformStatus) = ReviewPlatformStatusEntity(
            id = status.id,
            bookId = status.bookId,
            platformId = status.platformId,
            isPosted = status.isPosted,
            postUrl = status.postUrl,
            externalMediaId = status.externalMediaId,
            externalMediaCaption = status.externalMediaCaption,
            likesCount = status.likesCount,
            commentsCount = status.commentsCount,
            savesCount = status.savesCount,
            sharesCount = status.sharesCount,
            postedAt = status.postedAt
        )
    }
}

@Entity(
    tableName = "beta_read_feedback",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["bookId"])]
)
data class BetaReadFeedbackEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val category: FeedbackCategory,
    val chapterOrPage: String,
    val comment: String,
    val isResolved: Boolean,
    val createdAt: Instant
) {
    fun toDomain() = BetaReadFeedback(
        id = id,
        bookId = bookId,
        category = category,
        chapterOrPage = chapterOrPage,
        comment = comment,
        isResolved = isResolved,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(feedback: BetaReadFeedback) = BetaReadFeedbackEntity(
            id = feedback.id,
            bookId = feedback.bookId,
            category = feedback.category,
            chapterOrPage = feedback.chapterOrPage,
            comment = feedback.comment,
            isResolved = feedback.isResolved,
            createdAt = feedback.createdAt
        )
    }
}

@Entity(
    tableName = "instagram_metric_snapshots",
    indices = [Index(value = ["snapshotDate"], unique = true)]
)
data class InstagramMetricSnapshotEntity(
    @PrimaryKey val id: String,
    val snapshotDate: LocalDate,
    val followersCount: Int,
    val followsCount: Int?,
    val mediaCount: Int,
    val reach24h: Int?,
    val profileViews24h: Int?,
    val engagementRate: Float?
) {
    fun toDomain() = InstagramMetricSnapshot(
        id = id,
        snapshotDate = snapshotDate,
        followersCount = followersCount,
        followsCount = followsCount,
        mediaCount = mediaCount,
        reach24h = reach24h,
        profileViews24h = profileViews24h,
        engagementRate = engagementRate
    )

    companion object {
        fun fromDomain(snapshot: InstagramMetricSnapshot) = InstagramMetricSnapshotEntity(
            id = snapshot.id,
            snapshotDate = snapshot.snapshotDate,
            followersCount = snapshot.followersCount,
            followsCount = snapshot.followsCount,
            mediaCount = snapshot.mediaCount,
            reach24h = snapshot.reach24h,
            profileViews24h = snapshot.profileViews24h,
            engagementRate = snapshot.engagementRate
        )
    }
}
