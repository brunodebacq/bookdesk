package com.bookdesk.app.ui.queue

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bookdesk.app.domain.model.Book
import com.bookdesk.app.domain.model.InstagramPostCandidate
import com.bookdesk.app.domain.model.Platform
import com.bookdesk.app.domain.model.ReviewPlatformStatus
import com.bookdesk.app.domain.model.WorkflowStatus
import com.bookdesk.app.ui.components.AnimatedPlatformToggleChip
import com.bookdesk.app.ui.components.BookCoverArtwork
import com.bookdesk.app.ui.components.ConfidentialBadge
import com.bookdesk.app.ui.components.DeadlinePill
import com.bookdesk.app.ui.components.StarRatingRow
import com.bookdesk.app.ui.preview.PreviewSeedData
import com.bookdesk.app.ui.theme.BookDeskTheme
import com.bookdesk.app.ui.theme.InstagramMagenta

data class QueueUiState(
    val reviewQueueBooks: List<Book>,
    val betaFeedbackBooks: List<Book>,
    val activePlatforms: List<Platform>,
    val statusesByBookId: Map<String, List<ReviewPlatformStatus>>,
    val recentInstagramPosts: List<InstagramPostCandidate>
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReviewQueueScreen(
    state: QueueUiState,
    onOpenBookDetail: (String) -> Unit,
    onTogglePlatform: (Book, Platform, ReviewPlatformStatus?) -> Unit,
    onLinkInstagramPost: (Book, InstagramPostCandidate) -> Unit,
    onMarkBookPublished: (Book) -> Unit,
    onMarkBetaFeedbackSent: (Book) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by remember { mutableIntStateOf(0) } // 0 = Recensies, 1 = Proeflees-feedback
    var instagramLinkingBook by remember { mutableStateOf<Book?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Workflow & Publicatie",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Recensie- & Feedbackwachtrij",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Vink gepubliceerde platformen af en koppel je Instagram-recensie om saves & bereik te volgen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Visuele status-pipeline indicator
        item {
            WorkflowPipelineHeader()
        }

        // Segment-toggles tussen Openbare Recensies en Proeflees-manuscripten
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = selectedSegment == 0,
                    onClick = { selectedSegment = 0 },
                    label = { Text("Openbare Recensies (${state.reviewQueueBooks.size})") }
                )
                FilterChip(
                    selected = selectedSegment == 1,
                    onClick = { selectedSegment = 1 },
                    label = { Text("Proeflees-feedback (${state.betaFeedbackBooks.size})") }
                )
            }
        }

        if (selectedSegment == 0) {
            if (state.reviewQueueBooks.isEmpty()) {
                item {
                    EmptyQueueCard(
                        title = "Je recensiewachtrij is helemaal leeg!",
                        body = "Zodra je een boek uitleest verschijnt het hier met je publicatie-checklist."
                    )
                }
            } else {
                items(state.reviewQueueBooks, key = { it.id }) { book ->
                    val bookStatuses = state.statusesByBookId[book.id].orEmpty()
                    ReviewQueueBookCard(
                        book = book,
                        platforms = state.activePlatforms,
                        statuses = bookStatuses,
                        onOpenDetail = { onOpenBookDetail(book.id) },
                        onTogglePlatform = { platform, existing ->
                            onTogglePlatform(book, platform, existing)
                        },
                        onOpenInstagramLinker = { instagramLinkingBook = book },
                        onMarkAllPublished = { onMarkBookPublished(book) }
                    )
                }
            }
        } else {
            if (state.betaFeedbackBooks.isEmpty()) {
                item {
                    EmptyQueueCard(
                        title = "Geen openstaande proeflees-rapporten",
                        body = "Uitgelezen manuscripten wachten hier tot het correctierapport naar de auteur is verstuurd."
                    )
                }
            } else {
                items(state.betaFeedbackBooks, key = { it.id }) { betaBook ->
                    BetaFeedbackQueueCard(
                        book = betaBook,
                        onOpenDetailAndExport = { onOpenBookDetail(betaBook.id) },
                        onMarkFeedbackSent = { onMarkBetaFeedbackSent(betaBook) }
                    )
                }
            }
        }
    }

    // Bottom Sheet voor het koppelen van een specifieke Instagram-post/Reel aan de boekrecensie
    instagramLinkingBook?.let { targetBook ->
        ModalBottomSheet(
            onDismissRequest = { instagramLinkingBook = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Koppel Instagram-post aan \"${targetBook.title}\"",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Selecteer de bijbehorende post of Reel uit je Instagram Graph API-feed zodat BookDesk likes, reacties en saves per boek bijhoudt:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                state.recentInstagramPosts.forEach { post ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onLinkInstagramPost(targetBook, post)
                                instagramLinkingBook = null
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = post.captionPreview,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "♥ ${post.likesCount} likes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InstagramMagenta,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "🔖 ${post.savesCount} saves",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "💬 ${post.commentsCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun WorkflowPipelineHeader() {
    val steps = listOf("Verwacht", "Ontvangen", "Lezen", "Wachtrij", "Gepubliceerd")
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, step ->
                val isCurrent = index == 3
                Text(
                    text = step,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                )
                if (index < steps.lastIndex) {
                    Text(
                        text = "→",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReviewQueueBookCard(
    book: Book,
    platforms: List<Platform>,
    statuses: List<ReviewPlatformStatus>,
    onOpenDetail: () -> Unit,
    onTogglePlatform: (Platform, ReviewPlatformStatus?) -> Unit,
    onOpenInstagramLinker: () -> Unit,
    onMarkAllPublished: () -> Unit
) {
    val statusByPlatformId = remember(statuses) { statuses.associateBy { it.platformId } }
    val postedCount = platforms.count { statusByPlatformId[it.id]?.isPosted == true }
    val totalActive = platforms.size.coerceAtLeast(1)
    val instagramPlatform = platforms.firstOrNull { it.name.equals("Instagram", ignoreCase = true) }
    val instagramStatus = instagramPlatform?.let { statusByPlatformId[it.id] }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDetail),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                BookCoverArtwork(
                    book = book,
                    width = 76.dp,
                    height = 114.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = book.publisher ?: book.sourceType.labelNl,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        book.reviewDeadline?.let { deadline ->
                            DeadlinePill(deadline = deadline)
                        }
                    }

                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = book.authorsDisplay,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StarRatingRow(rating = book.rating)
                }
            }

            // Voortgang publicatie-checklist
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Publicatie-checklist",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "$postedCount van ${platforms.size} platformen",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                LinearProgressIndicator(
                    progress = { postedCount.toFloat() / totalActive.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                platforms.forEach { platform ->
                    val existing = statusByPlatformId[platform.id]
                    AnimatedPlatformToggleChip(
                        name = platform.name,
                        isPosted = existing?.isPosted == true,
                        onClick = { onTogglePlatform(platform, existing) }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            // Instagram-post koppeling & engagement weergave
            if (instagramStatus?.externalMediaId != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gekoppelde Instagram-post",
                                style = MaterialTheme.typography.labelSmall,
                                color = InstagramMagenta,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = instagramStatus.externalMediaCaption ?: "Post #${instagramStatus.externalMediaId}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(14.dp), tint = InstagramMagenta)
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("${instagramStatus.likesCount ?: 0}", style = MaterialTheme.typography.labelMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("${instagramStatus.savesCount ?: 0}", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenInstagramLinker,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Link,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (instagramStatus?.externalMediaId != null) "Wijzig IG-post" else "Koppel IG-post",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Button(
                    onClick = onMarkAllPublished,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Afronden", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun BetaFeedbackQueueCard(
    book: Book,
    onOpenDetailAndExport: () -> Unit,
    onMarkFeedbackSent: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (book.isConfidential) {
                ConfidentialBadge()
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BookCoverArtwork(book = book, width = 70.dp, height = 104.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = book.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${book.authorsDisplay} • ${book.authorContact ?: "Auteur-opdracht"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    book.reviewDeadline?.let { DeadlinePill(deadline = it) }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDetailAndExport,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Notities & Export")
                }
                Button(
                    onClick = onMarkFeedbackSent,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Verstuurd naar auteur")
                }
            }
        }
    }
}

@Composable
private fun EmptyQueueCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Recensiewachtrij - Licht", showBackground = true, widthDp = 412, heightDp = 915)
@Preview(
    name = "Recensiewachtrij - Donker",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 412,
    heightDp = 915
)
@Composable
private fun ReviewQueueScreenPreview() {
    BookDeskTheme {
        ReviewQueueScreen(
            state = QueueUiState(
                reviewQueueBooks = listOf(PreviewSeedData.queueBook1, PreviewSeedData.queueBook2),
                betaFeedbackBooks = listOf(PreviewSeedData.queueBetaFinished),
                activePlatforms = PreviewSeedData.platforms,
                statusesByBookId = PreviewSeedData.reviewPlatformStatuses.groupBy { it.bookId },
                recentInstagramPosts = PreviewSeedData.recentInstagramPosts
            ),
            onOpenBookDetail = {},
            onTogglePlatform = { _, _, _ -> },
            onLinkInstagramPost = { _, _ -> },
            onMarkBookPublished = {},
            onMarkBetaFeedbackSent = {}
        )
    }
}
