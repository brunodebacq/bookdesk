package com.bookdesk.app.data.backup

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
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class BookDeskBackupPayload(
    val books: List<Book>,
    val platforms: List<Platform>,
    val reviewStatuses: List<ReviewPlatformStatus>,
    val betaFeedback: List<BetaReadFeedback>,
    val instagramSnapshots: List<InstagramMetricSnapshot>
)

/**
 * Universele JSON- en CSV-serializer voor BookDesk back-ups (volledig uitwisselbaar tussen
 * de native Android-app en de BookDesk Web/PWA zonder externe afhankelijkheden).
 */
object BookDeskBackupSerializer {

    fun toJsonString(payload: BookDeskBackupPayload): String {
        val root = JSONObject()
        root.put("app", "BookDesk")
        root.put("schemaVersion", 1)
        root.put("exportedAt", Instant.now().toString())

        val booksArr = JSONArray()
        payload.books.forEach { b ->
            val obj = JSONObject()
            obj.put("id", b.id)
            obj.put("isbn", b.isbn ?: JSONObject.NULL)
            obj.put("title", b.title)
            obj.put("authors", JSONArray(b.authors))
            obj.put("publisher", b.publisher ?: JSONObject.NULL)
            obj.put("genre", b.genre ?: JSONObject.NULL)
            obj.put("pageCount", b.pageCount)
            obj.put("wordCount", b.wordCount ?: JSONObject.NULL)
            obj.put("coverUrl", b.coverUrl ?: JSONObject.NULL)
            obj.put("coverAccentHex", b.coverAccentHex)
            obj.put("formatEnum", b.format.name)
            obj.put("format", b.format.labelNl)
            obj.put("sourceTypeEnum", b.sourceType.name)
            obj.put("sourceType", b.sourceType.labelNl)
            obj.put("isBetaRead", b.isBetaRead)
            obj.put("isConfidential", b.isConfidential)
            obj.put("authorContact", b.authorContact ?: JSONObject.NULL)
            obj.put("workflowStatus", b.workflowStatus.name)
            obj.put("isPrimaryRead", b.isPrimaryRead)
            obj.put("currentPage", b.currentPage)
            obj.put("rating", b.rating?.toDouble() ?: JSONObject.NULL)
            obj.put("dateReceived", b.dateReceived?.toString() ?: JSONObject.NULL)
            obj.put("dateStarted", b.dateStarted?.toString() ?: JSONObject.NULL)
            obj.put("dateFinished", b.dateFinished?.toString() ?: JSONObject.NULL)
            obj.put("publicationDate", b.publicationDate?.toString() ?: JSONObject.NULL)
            obj.put("reviewDeadline", b.reviewDeadline?.toString() ?: JSONObject.NULL)
            obj.put("feedbackSentAt", b.feedbackSentAt?.toString() ?: JSONObject.NULL)
            obj.put("datePublished", b.datePublished?.toString() ?: JSONObject.NULL)
            obj.put("notes", b.notes)
            obj.put("msTodoTaskId", b.msTodoTaskId ?: JSONObject.NULL)
            booksArr.put(obj)
        }
        root.put("books", booksArr)

        val platformsArr = JSONArray()
        payload.platforms.forEach { p ->
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("name", p.name)
            obj.put("category", p.category.name)
            obj.put("baseUrl", p.baseUrl ?: JSONObject.NULL)
            obj.put("colorHex", p.colorHex)
            obj.put("isActive", p.isActive)
            obj.put("isDefaultSelected", p.isDefaultSelected)
            obj.put("sortOrder", p.sortOrder)
            platformsArr.put(obj)
        }
        root.put("platforms", platformsArr)

        val statusesArr = JSONArray()
        payload.reviewStatuses.forEach { s ->
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("bookId", s.bookId)
            obj.put("platformId", s.platformId)
            obj.put("isPosted", s.isPosted)
            obj.put("postUrl", s.postUrl ?: JSONObject.NULL)
            obj.put("externalMediaId", s.externalMediaId ?: JSONObject.NULL)
            obj.put("caption", s.externalMediaCaption ?: JSONObject.NULL)
            obj.put("likes", s.likesCount ?: JSONObject.NULL)
            obj.put("comments", s.commentsCount ?: JSONObject.NULL)
            obj.put("saves", s.savesCount ?: JSONObject.NULL)
            obj.put("shares", s.sharesCount ?: JSONObject.NULL)
            statusesArr.put(obj)
        }
        root.put("reviewStatuses", statusesArr)

        val feedbackArr = JSONArray()
        payload.betaFeedback.forEach { fb ->
            val obj = JSONObject()
            obj.put("id", fb.id)
            obj.put("bookId", fb.bookId)
            obj.put("category", fb.category.name)
            obj.put("location", fb.chapterOrPage)
            obj.put("comment", fb.comment)
            obj.put("isResolved", fb.isResolved)
            feedbackArr.put(obj)
        }
        root.put("betaFeedback", feedbackArr)

        val igArr = JSONArray()
        payload.instagramSnapshots.forEach { snap ->
            val obj = JSONObject()
            obj.put("id", snap.id)
            obj.put("snapshotDate", snap.snapshotDate.toString())
            obj.put("followers", snap.followersCount)
            obj.put("mediaCount", snap.mediaCount)
            obj.put("reach24h", snap.reach24h ?: JSONObject.NULL)
            obj.put("profileViews24h", snap.profileViews24h ?: JSONObject.NULL)
            obj.put("engagement", snap.engagementRate?.toDouble() ?: JSONObject.NULL)
            igArr.put(obj)
        }
        root.put("instagramSnapshots", igArr)

        return root.toString(2)
    }

    fun fromJsonString(json: String): BookDeskBackupPayload {
        val root = JSONObject(json)
        val booksArr = root.optJSONArray("books") ?: JSONArray()
        val books = buildList {
            for (i in 0 until booksArr.length()) {
                val o = booksArr.getJSONObject(i)
                val authorsJson = o.optJSONArray("authors")
                val authors = buildList {
                    if (authorsJson != null) {
                        for (j in 0 until authorsJson.length()) {
                            add(authorsJson.optString(j))
                        }
                    }
                }.ifEmpty { listOf("Onbekende auteur") }

                val isBetaFlag = o.optBoolean("isBetaRead", false)
                val format = parseEnumOrNull<BookFormat>(o.optString("formatEnum"))
                    ?: if (isBetaFlag || o.optString("format").contains("Manuscript", true)) BookFormat.MANUSCRIPT else BookFormat.PAPERBACK
                val sourceType = parseEnumOrNull<BookSourceType>(o.optString("sourceTypeEnum"))
                    ?: parseEnumOrNull<BookSourceType>(o.optString("sourceType"))
                    ?: if (isBetaFlag) BookSourceType.BETA_READ else BookSourceType.REVIEW_COPY
                val status = parseEnumOrNull<WorkflowStatus>(o.optString("workflowStatus"))
                    ?: WorkflowStatus.RECEIVED_TBR

                add(
                    Book(
                        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                        isbn = o.optNullableString("isbn"),
                        title = o.optString("title", "Zonder titel"),
                        authors = authors,
                        publisher = o.optNullableString("publisher"),
                        genre = o.optNullableString("genre"),
                        pageCount = o.optInt("pageCount", 0),
                        wordCount = o.optNullableInt("wordCount"),
                        coverUrl = o.optNullableString("coverUrl"),
                        coverAccentHex = o.optString("coverAccentHex", "#234A38"),
                        format = format,
                        sourceType = sourceType,
                        isConfidential = o.optBoolean("isConfidential", false),
                        authorContact = o.optNullableString("authorContact"),
                        workflowStatus = status,
                        isPrimaryRead = o.optBoolean("isPrimaryRead", false),
                        currentPage = o.optInt("currentPage", 0),
                        rating = if (o.isNull("rating")) null else o.optDouble("rating").toFloat(),
                        dateReceived = o.optLocalDate("dateReceived"),
                        dateStarted = o.optLocalDate("dateStarted"),
                        dateFinished = o.optLocalDate("dateFinished"),
                        publicationDate = o.optLocalDate("publicationDate"),
                        reviewDeadline = o.optLocalDate("reviewDeadline"),
                        feedbackSentAt = o.optLocalDate("feedbackSentAt"),
                        datePublished = o.optLocalDate("datePublished"),
                        notes = o.optString("notes", ""),
                        msTodoTaskId = o.optNullableString("msTodoTaskId")
                    )
                )
            }
        }

        val platformsArr = root.optJSONArray("platforms") ?: JSONArray()
        val platforms = buildList {
            for (i in 0 until platformsArr.length()) {
                val o = platformsArr.getJSONObject(i)
                add(
                    Platform(
                        id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                        name = o.optString("name", "Platform"),
                        category = parseEnumOrNull<PlatformCategory>(o.optString("category")) ?: PlatformCategory.OTHER,
                        baseUrl = o.optNullableString("baseUrl"),
                        colorHex = o.optString("colorHex", "#234A38"),
                        isActive = o.optBoolean("isActive", true),
                        isDefaultSelected = o.optBoolean("isDefaultSelected", true),
                        sortOrder = o.optInt("sortOrder", i + 1)
                    )
                )
            }
        }

        val statusesArr = root.optJSONArray("reviewStatuses") ?: JSONArray()
        val statuses = buildList {
            for (i in 0 until statusesArr.length()) {
                val o = statusesArr.getJSONObject(i)
                val bookId = o.optString("bookId")
                val platformId = o.optString("platformId")
                if (bookId.isNotBlank() && platformId.isNotBlank()) {
                    add(
                        ReviewPlatformStatus(
                            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                            bookId = bookId,
                            platformId = platformId,
                            isPosted = o.optBoolean("isPosted", false),
                            postUrl = o.optNullableString("postUrl"),
                            externalMediaId = o.optNullableString("externalMediaId"),
                            externalMediaCaption = o.optNullableString("caption"),
                            likesCount = o.optNullableInt("likes"),
                            commentsCount = o.optNullableInt("comments"),
                            savesCount = o.optNullableInt("saves"),
                            sharesCount = o.optNullableInt("shares")
                        )
                    )
                }
            }
        }

        val feedbackArr = root.optJSONArray("betaFeedback") ?: JSONArray()
        val feedback = buildList {
            for (i in 0 until feedbackArr.length()) {
                val o = feedbackArr.getJSONObject(i)
                val bookId = o.optString("bookId")
                if (bookId.isNotBlank()) {
                    add(
                        BetaReadFeedback(
                            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                            bookId = bookId,
                            category = parseEnumOrNull<FeedbackCategory>(o.optString("category")) ?: FeedbackCategory.GENERAL,
                            chapterOrPage = o.optString("location", "Algemeen"),
                            comment = o.optString("comment", ""),
                            isResolved = o.optBoolean("isResolved", false)
                        )
                    )
                }
            }
        }

        return BookDeskBackupPayload(
            books = books,
            platforms = platforms,
            reviewStatuses = statuses,
            betaFeedback = feedback,
            instagramSnapshots = emptyList()
        )
    }

    fun toBooksCsv(books: List<Book>): String {
        fun cell(v: Any?): String = "\"${(v?.toString() ?: "").replace("\"", "\"\"")}\""
        val headers = listOf(
            "Titel", "Auteurs", "Uitgeverij", "Genre", "ISBN",
            "Formaat", "Status", "Primair", "HuidigePagina",
            "TotaalPaginas", "Beoordeling", "Vertrouwelijk", "Notities"
        )
        return buildString {
            append('\uFEFF')
            appendLine(headers.joinToString(",") { cell(it) })
            books.forEach { b ->
                val row = listOf(
                    b.title,
                    b.authorsDisplay,
                    b.publisher.orEmpty(),
                    b.genre.orEmpty(),
                    b.isbn.orEmpty(),
                    b.format.labelNl,
                    b.workflowStatus.labelNl,
                    if (b.isPrimaryRead) "Ja" else "Nee",
                    b.currentPage,
                    b.pageCount,
                    b.rating ?: "",
                    if (b.isConfidential) "Ja" else "Nee",
                    b.notes
                )
                appendLine(row.joinToString(",") { cell(it) })
            }
        }
    }

    private inline fun <reified T : Enum<T>> parseEnumOrNull(raw: String?): T? {
        if (raw.isNullOrBlank()) return null
        return runCatching { enumValueOf<T>(raw) }.getOrNull()
    }

    private fun JSONObject.optNullableString(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() }

    private fun JSONObject.optNullableInt(key: String): Int? =
        if (isNull(key) || !has(key)) null else optInt(key)

    private fun JSONObject.optLocalDate(key: String): LocalDate? =
        optNullableString(key)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
}
