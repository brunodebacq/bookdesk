package com.bookdesk.app.ui.stats

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bookdesk.app.domain.model.Book
import com.bookdesk.app.domain.model.InstagramMetricSnapshot
import com.bookdesk.app.domain.model.ReviewPlatformStatus
import com.bookdesk.app.domain.model.WorkflowStatus
import com.bookdesk.app.ui.preview.PreviewSeedData
import com.bookdesk.app.ui.theme.BookDeskTheme
import com.bookdesk.app.ui.theme.InstagramMagenta
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatisticsScreen(
    books: List<Book>,
    reviewStatuses: List<ReviewPlatformStatus>,
    instagramSnapshots: List<InstagramMetricSnapshot>,
    onRefreshInstagram: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedYear by remember { mutableStateOf("2026") }
    var selectedGenre by remember { mutableStateOf<String?>(null) }
    var selectedPublisher by remember { mutableStateOf<String?>(null) }
    var selectedAuthor by remember { mutableStateOf<String?>(null) }

    val availableGenres = remember(books) { books.mapNotNull { it.genre }.distinct().sorted() }
    val availablePublishers = remember(books) { books.mapNotNull { it.publisher }.distinct().sorted() }
    val availableAuthors = remember(books) { books.flatMap { it.authors }.distinct().sorted() }

    val filteredBooks = remember(books, selectedYear, selectedGenre, selectedPublisher, selectedAuthor) {
        books.filter { book ->
            val bookYear = (book.dateFinished ?: book.dateReceived ?: book.publicationDate)?.year?.toString()
            val matchesYear = selectedYear == "Alle" || bookYear == null || bookYear == selectedYear
            val matchesGenre = selectedGenre == null || book.genre == selectedGenre
            val matchesPublisher = selectedPublisher == null || book.publisher == selectedPublisher
            val matchesAuthor = selectedAuthor == null || book.authors.contains(selectedAuthor)
            matchesYear && matchesGenre && matchesPublisher && matchesAuthor
        }
    }

    val receivedCount = filteredBooks.count {
        it.workflowStatus != WorkflowStatus.WISHLIST && it.workflowStatus != WorkflowStatus.EXPECTED
    }
    val readCount = filteredBooks.count {
        it.workflowStatus in setOf(
            WorkflowStatus.REVIEW_QUEUE,
            WorkflowStatus.BETA_FEEDBACK,
            WorkflowStatus.REVIEW_SCHEDULED,
            WorkflowStatus.PUBLISHED,
            WorkflowStatus.COMPLETED_INTERNAL
        )
    }
    val reviewedCount = filteredBooks.count { it.workflowStatus == WorkflowStatus.PUBLISHED }
    val betaReadsCount = filteredBooks.count { it.isBetaRead }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Analytics & Bereik",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Statistieken & Instagram-inzichten",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        // Interactieve Filters op Jaar, Genre, Uitgeverij en Auteur
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Filters (Jaar • Genre • Uitgeverij • Auteur)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("2026", "2027", "Alle")) { yr ->
                        FilterChip(
                            selected = selectedYear == yr,
                            onClick = { selectedYear = yr },
                            label = { Text("Jaar: $yr") }
                        )
                    }
                    items(availableGenres) { genre ->
                        FilterChip(
                            selected = selectedGenre == genre,
                            onClick = { selectedGenre = if (selectedGenre == genre) null else genre },
                            label = { Text(genre) }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availablePublishers) { pub ->
                        FilterChip(
                            selected = selectedPublisher == pub,
                            onClick = { selectedPublisher = if (selectedPublisher == pub) null else pub },
                            label = { Text(pub) }
                        )
                    }
                    items(availableAuthors.take(6)) { auth ->
                        FilterChip(
                            selected = selectedAuthor == auth,
                            onClick = { selectedAuthor = if (selectedAuthor == auth) null else auth },
                            label = { Text(auth) }
                        )
                    }
                }
            }
        }

        // 4 Boek-KPI Tegels (Ontvangen, Gelezen, Gerecenseerd, Proefgelezen)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiStatTile("Ontvangen", "$receivedCount", "Boeken op plank", Modifier.weight(1f))
                    KpiStatTile("Gelezen", "$readCount", "Voltooid", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiStatTile("Gerecenseerd", "$reviewedCount", "Gepubliceerd", Modifier.weight(1f))
                    KpiStatTile("Geproeflezen", "$betaReadsCount", "Manuscripten", Modifier.weight(1f))
                }
            }
        }

        // Instagram Volgersevolutie Lijngrafiek (Compose Canvas)
        item {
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Instagram Volgersevolutie",
                                style = MaterialTheme.typography.titleLarge
                            )
                            val latest = instagramSnapshots.lastOrNull()
                            val first = instagramSnapshots.firstOrNull()
                            val diff = (latest?.followersCount ?: 0) - (first?.followersCount ?: 0)
                            Text(
                                text = "${latest?.followersCount ?: 0} volgers (+$diff over 6 maanden • ${latest?.engagementRate ?: 6.8f}% engagement)",
                                style = MaterialTheme.typography.bodySmall,
                                color = InstagramMagenta,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedButton(onClick = onRefreshInstagram) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null)
                        }
                    }

                    InstagramFollowersLineChart(
                        snapshots = instagramSnapshots,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    )
                }
            }
        }

        // Verdeling per Uitgeverij (Staafdiagram)
        item {
            val byPublisher = remember(filteredBooks) {
                filteredBooks.groupBy { it.publisher ?: "In eigen beheer" }
                    .mapValues { it.value.size }
                    .entries
                    .sortedByDescending { it.value }
                    .take(5)
            }
            val maxCount = (byPublisher.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)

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
                    Text(
                        text = "Samenwerkingen per Uitgeverij",
                        style = MaterialTheme.typography.titleLarge
                    )
                    byPublisher.forEach { (publisher, count) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = publisher, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "$count boeken",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { count.toFloat() / maxCount.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Best presterende Instagram-boekrecensies (Likes, Saves, Engagement)
        item {
            val topIgReviews = remember(reviewStatuses, books) {
                val bookMap = books.associateBy { it.id }
                reviewStatuses
                    .filter { it.externalMediaId != null }
                    .sortedByDescending { (it.savesCount ?: 0) * 2 + (it.likesCount ?: 0) }
                    .mapNotNull { st -> bookMap[st.bookId]?.let { it to st } }
            }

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
                    Text(
                        text = "Best Presterende Boekrecensies op Instagram",
                        style = MaterialTheme.typography.titleLarge
                    )
                    if (topIgReviews.isEmpty()) {
                        Text(
                            text = "Koppel een Instagram-post in je Recensiewachtrij om hier prestaties te zien.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        topIgReviews.forEach { (book, st) ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = book.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${book.authorsDisplay} • ${book.genre ?: ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "🔖 ${st.savesCount ?: 0} saves",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "♥ ${st.likesCount ?: 0} • 💬 ${st.commentsCount ?: 0}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InstagramMagenta
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiStatTile(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InstagramFollowersLineChart(
    snapshots: List<InstagramMetricSnapshot>,
    modifier: Modifier = Modifier
) {
    if (snapshots.size < 2) return
    val lineColor = InstagramMagenta
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val minFollowers = snapshots.minOf { it.followersCount }.toFloat()
    val maxFollowers = snapshots.maxOf { it.followersCount }.toFloat()
    val range = (maxFollowers - minFollowers).coerceAtLeast(1f)
    val formatter = remember { DateTimeFormatter.ofPattern("MMM", Locale("nl")) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(modifier = modifier) {
            val width = size.width
            val height = size.height
            val stepX = width / (snapshots.size - 1).toFloat()

            // Horizontale hulplijnen
            listOf(0.15f, 0.5f, 0.85f).forEach { ratio ->
                val y = height * ratio
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val points = snapshots.mapIndexed { index, snap ->
                val normY = (snap.followersCount - minFollowers) / range
                val x = index * stepX
                val y = height - (normY * (height * 0.78f) + height * 0.11f)
                Offset(x, y)
            }

            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(strokePath)
                lineTo(points.last().x, height)
                lineTo(points.first().x, height)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.0f))
                )
            )
            drawPath(
                path = strokePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            points.forEach { pt ->
                drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = pt)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            snapshots.forEach { snap ->
                Text(
                    text = snap.snapshotDate.format(formatter),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Statistieken & Instagram - Licht", showBackground = true, widthDp = 412, heightDp = 915)
@Preview(
    name = "Statistieken & Instagram - Donker",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 412,
    heightDp = 915
)
@Composable
private fun StatisticsScreenPreview() {
    BookDeskTheme {
        StatisticsScreen(
            books = PreviewSeedData.allBooks,
            reviewStatuses = PreviewSeedData.reviewPlatformStatuses,
            instagramSnapshots = PreviewSeedData.instagramSnapshots,
            onRefreshInstagram = {}
        )
    }
}
