package com.bookdesk.app.domain.model

import java.time.Instant
import java.util.UUID

enum class FeedbackCategory(val labelNl: String, val badgeShort: String) {
    TYPO_GRAMMAR("Spelling & Taalfout", "Taal"),
    PLOT_CONTINUITY("Plot & Continuïteit", "Plot"),
    CHARACTER("Personages", "Personage"),
    PACING_STYLE("Tempo & Schrijfstijl", "Stijl"),
    GENERAL("Algemene Opmerking", "Algemeen")
}

/**
 * Gestructureerde correctienotitie voor proeflees-exemplaren / manuscripten in aanmaak.
 */
data class BetaReadFeedback(
    val id: String = UUID.randomUUID().toString(),
    val bookId: String,
    val category: FeedbackCategory,
    val chapterOrPage: String, // Bijv. "Hfdst. 4, p. 62"
    val comment: String,
    val isResolved: Boolean = false,
    val createdAt: Instant = Instant.now()
)

fun List<BetaReadFeedback>.toAuthorMarkdownReport(book: Book): String = buildString {
    appendLine("# Proefleesrapport: ${book.title}")
    appendLine("**Auteur(s):** ${book.authorsDisplay}")
    if (book.isConfidential) {
        appendLine("**Status:** Vertrouwelijk Manuscript (Onder Embargo)")
    }
    appendLine("**Aantal opmerkingen:** ${this@toAuthorMarkdownReport.size}")
    appendLine()
    appendLine("---")
    appendLine()

    FeedbackCategory.entries.forEach { category ->
        val items = this@toAuthorMarkdownReport.filter { it.category == category }
        if (items.isNotEmpty()) {
            appendLine("## ${category.labelNl} (${items.size})")
            items.forEach { item ->
                val check = if (item.isResolved) "[x]" else "[ ]"
                appendLine("- $check **${item.chapterOrPage}** — ${item.comment}")
            }
            appendLine()
        }
    }
}
