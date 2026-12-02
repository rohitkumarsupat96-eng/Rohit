package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.panchang.AppLanguage
import com.example.panchang.BilingualText
import com.example.panchang.CalendarEvent
import com.example.panchang.EventCategory
import com.example.panchang.PanchangNames
import com.example.ui.theme.TempleGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Canvas Mandala Watermark for traditional Indian card headers.
 */
@Composable
fun MandalaWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = minOf(size.width, size.height) * 0.46f

        drawCircle(
            color = color,
            radius = maxR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f)
        )
        drawCircle(
            color = color,
            radius = maxR * 0.65f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2f)
        )
        drawCircle(
            color = color,
            radius = maxR * 0.25f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f)
        )

        val petals = 12
        for (i in 0 until petals) {
            val angle = (2.0 * PI * i) / petals
            val nextAngle = (2.0 * PI * (i + 0.5)) / petals
            val tipX = cx + (maxR * 0.96f * cos(angle)).toFloat()
            val tipY = cy + (maxR * 0.96f * sin(angle)).toFloat()
            val baseX1 = cx + (maxR * 0.42f * cos(angle - 0.18)).toFloat()
            val baseY1 = cy + (maxR * 0.42f * sin(angle - 0.18)).toFloat()
            val baseX2 = cx + (maxR * 0.42f * cos(angle + 0.18)).toFloat()
            val baseY2 = cy + (maxR * 0.42f * sin(angle + 0.18)).toFloat()

            val path = Path().apply {
                moveTo(baseX1, baseY1)
                quadraticTo(tipX, tipY, baseX2, baseY2)
            }
            drawPath(path, color = color, style = Stroke(width = 1.4f))

            val rayX = cx + (maxR * 0.65f * cos(nextAngle)).toFloat()
            val rayY = cy + (maxR * 0.65f * sin(nextAngle)).toFloat()
            drawLine(
                color = color,
                start = Offset(cx, cy),
                end = Offset(rayX, rayY),
                strokeWidth = 0.8f
            )
        }
    }
}

/**
 * Custom Canvas Kalash emblem for Muhurat & Shubh sections.
 */
@Composable
fun SacredKalashBadge(
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val gold = TempleGold
    val leaf = MaterialTheme.colorScheme.tertiary
    Canvas(modifier = modifier.size(44.dp)) {
        val w = size.width
        val h = size.height
        // Glow circle
        drawCircle(
            brush = Brush.radialGradient(listOf(gold.copy(alpha = 0.28f), Color.Transparent)),
            radius = w * 0.5f
        )
        // Mango leaves
        val leafPath = Path().apply {
            moveTo(w * 0.5f, h * 0.34f)
            lineTo(w * 0.25f, h * 0.18f)
            lineTo(w * 0.42f, h * 0.34f)
            lineTo(w * 0.75f, h * 0.18f)
            close()
        }
        drawPath(leafPath, color = leaf)
        // Coconut
        drawCircle(color = primary, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.28f))
        // Kalash body
        drawCircle(color = gold, radius = w * 0.24f, center = Offset(w * 0.5f, h * 0.64f))
        // Kalash neck
        drawRect(
            color = primary,
            topLeft = Offset(w * 0.35f, h * 0.38f),
            size = androidx.compose.ui.geometry.Size(w * 0.30f, h * 0.10f)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PanchangKeyValueRow(
    label: String,
    value: String,
    secondaryValue: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Column(
            modifier = Modifier.weight(0.58f),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accentColor
            )
            if (!secondaryValue.isNullOrBlank()) {
                Text(
                    text = secondaryValue,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EventListCard(
    event: CalendarEvent,
    language: AppLanguage,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeColor = when (event.category) {
        EventCategory.FESTIVAL -> MaterialTheme.colorScheme.primaryContainer
        EventCategory.EKADASHI -> MaterialTheme.colorScheme.secondaryContainer
        EventCategory.PRADOSH -> MaterialTheme.colorScheme.tertiaryContainer
        EventCategory.CHATURTHI -> MaterialTheme.colorScheme.surfaceVariant
        EventCategory.PURNIMA_AMAVASYA -> MaterialTheme.colorScheme.secondaryContainer
        EventCategory.SPECIAL_VRAT -> MaterialTheme.colorScheme.primaryContainer
    }
    val badgeTextColor = when (event.category) {
        EventCategory.FESTIVAL -> MaterialTheme.colorScheme.onPrimaryContainer
        EventCategory.EKADASHI -> MaterialTheme.colorScheme.onSecondaryContainer
        EventCategory.PRADOSH -> MaterialTheme.colorScheme.onTertiaryContainer
        EventCategory.CHATURTHI -> MaterialTheme.colorScheme.onSurfaceVariant
        EventCategory.PURNIMA_AMAVASYA -> MaterialTheme.colorScheme.onSecondaryContainer
        EventCategory.SPECIAL_VRAT -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    val gMonth = PanchangNames.gregorianMonths[event.date.month - 1].get(language)
    val shortVaar = PanchangNames.vaarsShort[event.date.dayOfWeek].get(language)

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("event_card_${event.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (event.isMajorFestival || event.isEkadashi) {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Date badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeColor,
                modifier = Modifier.width(62.dp)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = event.date.day.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor
                    )
                    Text(
                        text = gMonth.take(3),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeTextColor
                    )
                    Text(
                        text = shortVaar,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeTextColor.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = event.category.label.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = event.title.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = event.subtitle.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("fav_btn_${event.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isFavorite) "Remove favorite" else "Save favorite",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun formatSanatanDateTitle(day: Int, month: Int, year: Int, language: AppLanguage): String {
    val m = PanchangNames.gregorianMonths[(month - 1).coerceIn(0, 11)].get(language)
    return "$day $m $year"
}

fun BilingualText.dualLine(language: AppLanguage): String = get(language)
