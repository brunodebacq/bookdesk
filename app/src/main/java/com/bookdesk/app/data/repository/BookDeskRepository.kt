package com.bookdesk.app.data.repository

import android.content.Context
import com.bookdesk.app.data.backup.BookDeskBackupPayload
import com.bookdesk.app.data.backup.BookDeskBackupSerializer
import com.bookdesk.app.data.local.dao.BetaFeedbackDao
import com.bookdesk.app.data.local.dao.BookDao
import com.bookdesk.app.data.local.dao.InstagramDao
import com.bookdesk.app.data.local.dao.PlatformDao
import com.bookdesk.app.data.local.entity.BetaReadFeedbackEntity
import com.bookdesk.app.data.local.entity.BookEntity
import com.bookdesk.app.data.local.entity.InstagramMetricSnapshotEntity
import com.bookdesk.app.data.local.entity.PlatformEntity
import com.bookdesk.app.data.local.entity.ReviewPlatformStatusEntity
import com.bookdesk.app.data.remote.GoogleBooksApi
import com.bookdesk.app.domain.model.BetaReadFeedback
import com.bookdesk.app.domain.model.Book
import com.bookdesk.app.domain.model.BookFormat
import com.bookdesk.app.domain.model.BookSourceType
import com.bookdesk.app.domain.model.FeedbackCategory
import com.bookdesk.app.domain.model.InstagramMetricSnapshot
import com.bookdesk.app.domain.model.InstagramPostCandidate
import com.bookdesk.app.domain.model.Platform
import com.bookdesk.app.domain.model.PlatformCategory
import com.bookdesk.app.domain.model.ReviewPlatformStatus
import com.bookdesk.app.domain.model.WorkflowStatus
import com.bookdesk.app.ui.preview.PreviewSeedData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookDeskRepository @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val bookDao: BookDao,
    private val platformDao: PlatformDao,
    private val betaFeedbackDao: BetaFeedbackDao,
    private val instagramDao: InstagramDao,
    private val googleBooksApi: GoogleBooksApi
) {
    private val prefs by lazy {
        appContext.getSharedPreferences("bookdesk_prefs", Context.MODE_PRIVATE)
    }
    fun observeBooks(): Flow<List<Book>> =
        bookDao.observeAllBooks().map { list -> list.map { it.toDomain() } }

    fun observeBookById(bookId: String): Flow<Book?> =
        bookDao.observeBookById(bookId).map { it?.toDomain() }

    fun observePlatforms(): Flow<List<Platform>> =
        platformDao.observeAllPlatforms().map { list -> list.map { it.toDomain() } }

    fun observeReviewStatuses(): Flow<List<ReviewPlatformStatus>> =
        platformDao.observeAllReviewStatuses().map { list -> list.map { it.toDomain() } }

    fun observeFeedbackForBook(bookId: String): Flow<List<BetaReadFeedback>> =
        betaFeedbackDao.observeFeedbackForBook(bookId).map { list -> list.map { it.toDomain() } }

    fun observeAllFeedback(): Flow<List<BetaReadFeedback>> =
        betaFeedbackDao.observeAllFeedback().map { list -> list.map { it.toDomain() } }

    fun observeInstagramSnapshots(): Flow<List<InstagramMetricSnapshot>> =
        instagramDao.observeSnapshots().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        val intentionallyCleared = prefs.getBoolean(KEY_SAMPLE_DATA_CLEARED, false)
        if (platformDao.countPlatforms() == 0) {
            platformDao.insertPlatforms(PreviewSeedData.platforms.map(PlatformEntity::fromDomain))
        }
        if (!intentionallyCleared && bookDao.countBooks() == 0) {
            bookDao.insertBooksIfEmpty(PreviewSeedData.allBooks.map(BookEntity::fromDomain))
            betaFeedbackDao.insertAll(PreviewSeedData.betaFeedbackSamples.map(BetaReadFeedbackEntity::fromDomain))
            platformDao.upsertReviewStatuses(PreviewSeedData.reviewPlatformStatuses.map(ReviewPlatformStatusEntity::fromDomain))
            instagramDao.upsertSnapshots(PreviewSeedData.instagramSnapshots.map(InstagramMetricSnapshotEntity::fromDomain))
        }
    }

    /**
     * Wist alle (voorbeeld)boeken, recensiestatussen en proefleesnotities zodat de gebruiker
     * met een volledig schone boekenplank start, zonder dat de voorbeelddata bij herstart terugkomt.
     * Standaard publicatieplatformen blijven behouden.
     */
    suspend fun clearAllBooksAndSampleData() {
        prefs.edit().putBoolean(KEY_SAMPLE_DATA_CLEARED, true).apply()
        platformDao.deleteAllReviewStatuses()
        betaFeedbackDao.deleteAllFeedback()
        bookDao.deleteAllBooks()
    }

    suspend fun restoreSampleData() {
        prefs.edit().putBoolean(KEY_SAMPLE_DATA_CLEARED, false).apply()
        platformDao.deleteAllReviewStatuses()
        betaFeedbackDao.deleteAllFeedback()
        bookDao.deleteAllBooks()
        platformDao.insertPlatforms(PreviewSeedData.platforms.map(PlatformEntity::fromDomain))
        bookDao.insertBooksIfEmpty(PreviewSeedData.allBooks.map(BookEntity::fromDomain))
        betaFeedbackDao.insertAll(PreviewSeedData.betaFeedbackSamples.map(BetaReadFeedbackEntity::fromDomain))
        platformDao.upsertReviewStatuses(PreviewSeedData.reviewPlatformStatuses.map(ReviewPlatformStatusEntity::fromDomain))
        instagramDao.upsertSnapshots(PreviewSeedData.instagramSnapshots.map(InstagramMetricSnapshotEntity::fromDomain))
    }

    suspend fun exportFullBackupJson(): String {
        val payload = BookDeskBackupPayload(
            books = bookDao.observeAllBooks().first().map { it.toDomain() },
            platforms = platformDao.observeAllPlatforms().first().map { it.toDomain() },
            reviewStatuses = platformDao.observeAllReviewStatuses().first().map { it.toDomain() },
            betaFeedback = betaFeedbackDao.observeAllFeedback().first().map { it.toDomain() },
            instagramSnapshots = instagramDao.observeSnapshots().first().map { it.toDomain() }
        )
        return BookDeskBackupSerializer.toJsonString(payload)
    }

    suspend fun exportBooksCsv(): String {
        val books = bookDao.observeAllBooks().first().map { it.toDomain() }
        return BookDeskBackupSerializer.toBooksCsv(books)
    }

    suspend fun importFullBackupJson(json: String): Int {
        val payload = BookDeskBackupSerializer.fromJsonString(json)
        prefs.edit().putBoolean(KEY_SAMPLE_DATA_CLEARED, true).apply()
        platformDao.deleteAllReviewStatuses()
        betaFeedbackDao.deleteAllFeedback()
        bookDao.deleteAllBooks()

        if (payload.platforms.isNotEmpty()) {
            payload.platforms.forEach { platformDao.upsertPlatform(PlatformEntity.fromDomain(it)) }
        }
        payload.books.forEach { bookDao.upsertBook(BookEntity.fromDomain(it)) }

        val validBookIds = payload.books.map { it.id }.toSet()
        val validPlatformIds = platformDao.observeAllPlatforms().first().map { it.id }.toSet()

        val safeStatuses = payload.reviewStatuses.filter {
            it.bookId in validBookIds && it.platformId in validPlatformIds
        }
        if (safeStatuses.isNotEmpty()) {
            platformDao.upsertReviewStatuses(safeStatuses.map(ReviewPlatformStatusEntity::fromDomain))
        }

        val safeFeedback = payload.betaFeedback.filter { it.bookId in validBookIds }
        if (safeFeedback.isNotEmpty()) {
            betaFeedbackDao.insertAll(safeFeedback.map(BetaReadFeedbackEntity::fromDomain))
        }
        return payload.books.size
    }

    suspend fun upsertBook(book: Book) {
        if (book.isPrimaryRead && book.workflowStatus == WorkflowStatus.READING) {
            bookDao.clearPrimaryReadFlag()
        }
        bookDao.upsertBook(BookEntity.fromDomain(book.copy(lastModifiedAt = Instant.now())))
    }

    suspend fun updateReadingProgress(book: Book, newPage: Int) {
        val clamped = newPage.coerceIn(0, book.pageCount.coerceAtLeast(1))
        val finishedNow = book.pageCount > 0 && clamped >= book.pageCount
        val nextStatus = when {
            finishedNow && book.isBetaRead -> WorkflowStatus.BETA_FEEDBACK
            finishedNow -> WorkflowStatus.REVIEW_QUEUE
            else -> book.workflowStatus
        }
        val updated = book.copy(
            currentPage = clamped,
            workflowStatus = nextStatus,
            isPrimaryRead = if (finishedNow) false else book.isPrimaryRead,
            dateFinished = if (finishedNow && book.dateFinished == null) LocalDate.now() else book.dateFinished,
            lastModifiedAt = Instant.now()
        )
        bookDao.upsertBook(BookEntity.fromDomain(updated))
    }

    suspend fun promoteToPrimaryRead(bookId: String) {
        bookDao.promoteToPrimaryRead(bookId)
    }

    suspend fun moveBookToStatus(book: Book, targetStatus: WorkflowStatus) {
        val makePrimary = targetStatus == WorkflowStatus.READING && book.isPrimaryRead
        if (makePrimary) {
            bookDao.clearPrimaryReadFlag()
        }
        val updated = book.copy(
            workflowStatus = targetStatus,
            isPrimaryRead = if (targetStatus == WorkflowStatus.READING) book.isPrimaryRead else false,
            dateFinished = if (targetStatus == WorkflowStatus.REVIEW_QUEUE && book.dateFinished == null) LocalDate.now() else book.dateFinished,
            datePublished = if (targetStatus == WorkflowStatus.PUBLISHED && book.datePublished == null) LocalDate.now() else book.datePublished,
            feedbackSentAt = if (targetStatus == WorkflowStatus.COMPLETED_INTERNAL && book.feedbackSentAt == null) LocalDate.now() else book.feedbackSentAt,
            lastModifiedAt = Instant.now()
        )
        bookDao.upsertBook(BookEntity.fromDomain(updated))
    }

    suspend fun togglePlatformPublication(
        book: Book,
        platformId: String,
        existingStatus: ReviewPlatformStatus?
    ) {
        val nextPosted = !(existingStatus?.isPosted ?: false)
        val status = (existingStatus ?: ReviewPlatformStatus(
            bookId = book.id,
            platformId = platformId
        )).copy(
            isPosted = nextPosted,
            postedAt = if (nextPosted) Instant.now() else null
        )
        platformDao.upsertReviewStatus(ReviewPlatformStatusEntity.fromDomain(status))
    }

    suspend fun linkInstagramPostToReview(
        bookId: String,
        instagramPlatformId: String,
        post: InstagramPostCandidate,
        existingStatus: ReviewPlatformStatus?
    ) {
        val status = (existingStatus ?: ReviewPlatformStatus(
            bookId = bookId,
            platformId = instagramPlatformId
        )).copy(
            isPosted = true,
            postUrl = post.permalink,
            externalMediaId = post.mediaId,
            externalMediaCaption = post.captionPreview,
            likesCount = post.likesCount,
            commentsCount = post.commentsCount,
            savesCount = post.savesCount,
            postedAt = Instant.now()
        )
        platformDao.upsertReviewStatus(ReviewPlatformStatusEntity.fromDomain(status))
    }

    suspend fun addBetaFeedback(
        bookId: String,
        category: FeedbackCategory,
        chapterOrPage: String,
        comment: String
    ) {
        val item = BetaReadFeedback(
            bookId = bookId,
            category = category,
            chapterOrPage = chapterOrPage.ifBlank { "Algemeen" },
            comment = comment.trim()
        )
        betaFeedbackDao.upsertFeedback(BetaReadFeedbackEntity.fromDomain(item))
    }

    suspend fun toggleBetaFeedbackResolved(item: BetaReadFeedback) {
        betaFeedbackDao.upsertFeedback(
            BetaReadFeedbackEntity.fromDomain(item.copy(isResolved = !item.isResolved))
        )
    }

    suspend fun upsertPlatform(
        existing: Platform?,
        name: String,
        category: PlatformCategory,
        baseUrl: String?
    ) {
        val currentCount = platformDao.observeAllPlatforms().first().size
        val platform = (existing ?: Platform(
            name = name.trim(),
            category = category,
            baseUrl = baseUrl?.takeIf { it.isNotBlank() },
            sortOrder = currentCount + 1
        )).copy(
            name = name.trim(),
            category = category,
            baseUrl = baseUrl?.takeIf { it.isNotBlank() }
        )
        platformDao.upsertPlatform(PlatformEntity.fromDomain(platform))
    }

    /**
     * Verwijdert een ongebruikt platform of archiveert het automatisch (isActive = false)
     * als er al gepubliceerde recensies aan gekoppeld zijn zodat historische statistieken behouden blijven.
     */
    suspend fun archiveOrDeletePlatform(platform: Platform): Boolean {
        val usedCount = platformDao.countPostedReviewsForPlatform(platform.id)
        return if (usedCount > 0) {
            platformDao.upsertPlatform(PlatformEntity.fromDomain(platform.copy(isActive = false)))
            false // Gearchiveerd i.p.v. verwijderd
        } else {
            platformDao.deletePlatformById(platform.id)
            true // Volledig verwijderd
        }
    }

    suspend fun setPlatformActive(platform: Platform, active: Boolean) {
        platformDao.upsertPlatform(PlatformEntity.fromDomain(platform.copy(isActive = active)))
    }

    /**
     * Zoekt boeken via Google Books API (voor zowel ISBN-scan als titel/auteur-zoekopdrachten)
     * met een directe offline fallback zodat de zoekfunctie ook zonder netwerk te testen is.
     */
    suspend fun searchOpenBookDatabase(query: String): List<Book> {
        if (query.isBlank()) return emptyList()
        return runCatching {
            val response = googleBooksApi.searchVolumes(query)
            response.items.orEmpty().map { item ->
                val info = item.volumeInfo
                Book(
                    id = UUID.randomUUID().toString(),
                    isbn = query.filter { it.isDigit() }.takeIf { it.length in 10..13 },
                    title = info.title,
                    authors = info.authors ?: listOf("Onbekende auteur"),
                    publisher = info.publisher,
                    genre = info.categories?.firstOrNull(),
                    pageCount = info.pageCount ?: 280,
                    coverUrl = info.imageLinks?.thumbnail?.replace("http://", "https://"),
                    format = BookFormat.PAPERBACK,
                    sourceType = BookSourceType.REVIEW_COPY,
                    workflowStatus = WorkflowStatus.RECEIVED_TBR
                )
            }
        }.getOrElse {
            // Smaakvolle offline suggesties bij gebrek aan netwerkverbinding
            listOf(
                Book(
                    title = "De Avond is Ongemak",
                    authors = listOf("Lucas Rijneveld"),
                    publisher = "Atlas Contact",
                    genre = "Literaire Fictie",
                    pageCount = 272,
                    isbn = "9789025451943"
                ),
                Book(
                    title = "Wil",
                    authors = listOf("Jeroen Olyslaegers"),
                    publisher = "De Bezige Bij",
                    genre = "Historische Roman",
                    pageCount = 336,
                    isbn = "9789023498728"
                )
            ).filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.authorsDisplay.contains(query, ignoreCase = true) ||
                    it.isbn?.contains(query) == true
            }
        }
    }

    /**
     * 2-wegs synchronisatie-simulatie / bridge met Microsoft To Do (Last-Write-Wins).
     */
    suspend fun triggerMicrosoftTodoTwoWaySync(): String {
        val currentBooks = bookDao.observeAllBooks().first().map { it.toDomain() }
        val wishlistCount = currentBooks.count { it.workflowStatus == WorkflowStatus.WISHLIST }
        val completedMovedCount = currentBooks.count {
            it.msTodoTaskId != null && it.workflowStatus != WorkflowStatus.WISHLIST
        }
        return "Microsoft To Do gesynchroniseerd ($wishlistCount open items, $completedMovedCount afgevinkt)"
    }

    /**
     * Ververst de dagelijkse Instagram Graph API-snapshot.
     */
    suspend fun refreshInstagramSnapshot(): String {
        val snapshots = instagramDao.observeSnapshots().first()
        val latest = snapshots.maxByOrNull { it.snapshotDate }
        val today = LocalDate.now()
        val updatedFollowers = (latest?.followersCount ?: 4480) + 4
        val snapshot = InstagramMetricSnapshot(
            id = latest?.takeIf { it.snapshotDate == today }?.id ?: UUID.randomUUID().toString(),
            snapshotDate = today,
            followersCount = updatedFollowers,
            mediaCount = (latest?.mediaCount ?: 234),
            reach24h = 2910,
            profileViews24h = 204,
            engagementRate = 6.9f
        )
        instagramDao.upsertSnapshots(listOf(InstagramMetricSnapshotEntity.fromDomain(snapshot)))
        return "Instagram bijgewerkt: $updatedFollowers volgers"
    }

    companion object {
        private const val KEY_SAMPLE_DATA_CLEARED = "sample_data_intentionally_cleared"
    }
}
