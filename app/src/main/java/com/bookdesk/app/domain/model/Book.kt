package com.bookdesk.app.domain.model

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

enum class BookFormat(val labelNl: String) {
    PAPERBACK("Paperback"),
    HARDCOVER("Hardcover"),
    EBOOK("E-book"),
    AUDIOBOOK("Luisterboek"),
    MANUSCRIPT("Manuscript (Concept)")
}

enum class BookSourceType(val labelNl: String) {
    REVIEW_COPY("Recensie-exemplaar"),
    ARC("ARC (Vooruitexemplaar)"),
    BETA_READ("Proeflees-manuscript"),
    PURCHASE("Eigen aankoop"),
    GIFT("Cadeau"),
    LIBRARY("Bibliotheek")
}

enum class WorkflowStatus(val labelNl: String) {
    WISHLIST("Wishlist"),
    EXPECTED("Verwacht"),
    RECEIVED_TBR("Ontvangen (TBR)"),
    READING("Aan het lezen"),
    BETA_FEEDBACK("Feedback / Correctie"),
    REVIEW_QUEUE("In wachtrij voor recensie"),
    REVIEW_SCHEDULED("Recensie ingepland"),
    PUBLISHED("Gepubliceerd"),
    COMPLETED_INTERNAL("Afgerond (Intern)")
}

data class Book(
    val id: String = UUID.randomUUID().toString(),
    val isbn: String? = null,
    val title: String,
    val authors: List<String>,
    val publisher: String? = null,
    val genre: String? = null,
    val pageCount: Int = 0,
    val wordCount: Int? = null,
    val coverUrl: String? = null,
    val coverAccentHex: String = "#234A38",
    val format: BookFormat = BookFormat.PAPERBACK,
    val sourceType: BookSourceType = BookSourceType.REVIEW_COPY,
    val isConfidential: Boolean = false,
    val authorContact: String? = null,
    val workflowStatus: WorkflowStatus = WorkflowStatus.RECEIVED_TBR,
    val isPrimaryRead: Boolean = false,
    val currentPage: Int = 0,
    val rating: Float? = null,
    val dateReceived: LocalDate? = null,
    val dateStarted: LocalDate? = null,
    val dateFinished: LocalDate? = null,
    val publicationDate: LocalDate? = null,
    val reviewDeadline: LocalDate? = null,
    val feedbackSentAt: LocalDate? = null,
    val datePublished: LocalDate? = null,
    val notes: String = "",
    val msTodoTaskId: String? = null,
    val lastModifiedAt: Instant = Instant.now()
) {
    val progressFraction: Float
        get() = if (pageCount > 0) (currentPage.toFloat() / pageCount.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progressFraction * 100).toInt()

    val authorsDisplay: String
        get() = authors.joinToString(", ")

    val isBetaRead: Boolean
        get() = sourceType == BookSourceType.BETA_READ || format == BookFormat.MANUSCRIPT
}
