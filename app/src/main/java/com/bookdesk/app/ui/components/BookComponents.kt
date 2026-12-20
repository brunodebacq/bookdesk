package com.bookdesk.app.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bookdesk.app.domain.model.Book
import com.bookdesk.app.domain.model.WorkflowStatus
import com.bookdesk.app.ui.theme.ConfidentialBurgundy
import com.bookdesk.app.ui.theme.ConfidentialBurgundyContainer
import java.time.LocalDate
import java.time.temporal.ChronoUnit

fun parseHexColor(hex: String, fallback: Color = Color(0xFF234A38)): Color =
    runCatching { Color(AndroidColor.parseColor(hex)) }.getOrDefault(fallback)

/**
 * Visueel ankerpunt voor boekomslagen: toont een echte netwerkcover via Coil
 * of een realistische redactionele hardcover-omslag met boekrug-schaduw en serif-typografie
 * zodat alle @Previews én manuscripten zonder ISBN er direct hoogwaardig uitzien.
 */
@Composable
fun BookCoverArtwork(
    book: Book,
    width: Dp = 104.dp,
    height: Dp = 154.dp,
    modifier: Modifier = Modifier
) {
    val baseColor = parseHexColor(book.coverAccentHex)
    val deeperColor = Color(
        red = (baseColor.red * 0.68f).coerceIn(0f, 1f),
        green = (baseColor.green * 0.68f).coerceIn(0f, 1f),
        blue = (baseColor.blue * 0.68f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 12.dp, bottomEnd = 12.dp)

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(elevation = 8.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(baseColor, deeperColor)
                )
            )
    ) {
        if (!book.coverUrl.isNullOrBlank()) {
            AsyncImage(
                model = book.coverUrl,
                contentDescription = "Omslag van ${book.title}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Subtiele boekrug-plooi links
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .width(8.dp)
                        .fillMaxHeight()
                        .background(Color.Black.copy(alpha = 0.22f))
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(Color.White.copy(alpha = 0.16f))
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    if (book.isBetaRead) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "MANUSCRIPT",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    } else {
                        Text(
                            text = (book.publisher ?: "BOOKDESK").uppercase(),
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Text(
                        text = book.title,
                        color = Color.White,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (width >= 110.dp) 14.sp else 11.sp,
                        lineHeight = if (width >= 110.dp) 17.sp else 14.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = book.authorsDisplay,
                        color = Color.White.copy(alpha = 0.86f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (book.isConfidential) {
            Surface(
                color = ConfidentialBurgundy,
                contentColor = Color.White,
                shape = RoundedCornerShape(bottomStart = 8.dp),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Vertrouwelijk manuscript",
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = "NDA",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ConfidentialBadge(modifier: Modifier = Modifier) {
    Surface(
        color = ConfidentialBurgundyContainer,
        contentColor = ConfidentialBurgundy,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "Vertrouwelijk Proeflees-manuscript",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun WorkflowStatusPill(
    status: WorkflowStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        WorkflowStatus.READING -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        WorkflowStatus.REVIEW_QUEUE, WorkflowStatus.BETA_FEEDBACK ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        WorkflowStatus.PUBLISHED, WorkflowStatus.COMPLETED_INTERNAL ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = status.labelNl,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DeadlinePill(
    deadline: LocalDate,
    referenceDate: LocalDate = LocalDate.now(),
    modifier: Modifier = Modifier
) {
    val daysLeft = ChronoUnit.DAYS.between(referenceDate, deadline)
    val isUrgent = daysLeft <= 5
    val bg = if (isUrgent) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (isUrgent) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    val label = when {
        daysLeft < 0 -> "Verlopen (${-daysLeft}d)"
        daysLeft == 0L -> "Deadline vandaag"
        else -> "Nog $daysLeft dagen"
    }

    Surface(
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Geanimeerde platform-toggle chip met vloeiende schaal- en kleurovergang bij het afvinken.
 */
@Composable
fun AnimatedPlatformToggleChip(
    name: String,
    isPosted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (isPosted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        label = "platformChipBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isPosted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        label = "platformChipFg"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPosted) 1.03f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "platformChipScale"
    )

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(12.dp),
        border = if (isPosted) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isPosted) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = "Geplaatst op $name",
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isPosted) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun StarRatingRow(
    rating: Float?,
    onRatingChanged: ((Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val current = rating ?: 0f
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        (1..5).forEach { star ->
            val filled = current >= star - 0.25f
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "$star sterren",
                tint = if (filled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .size(if (onRatingChanged != null) 26.dp else 16.dp)
                    .then(
                        if (onRatingChanged != null) {
                            Modifier.clickable { onRatingChanged(star.toFloat()) }
                        } else {
                            Modifier
                        }
                    )
            )
        }
        if (rating != null) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = String.format("%.1f", rating),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
