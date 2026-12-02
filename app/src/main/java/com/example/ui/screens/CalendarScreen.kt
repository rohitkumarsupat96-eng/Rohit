package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.panchang.AppLanguage
import com.example.panchang.CalendarEvent
import com.example.panchang.PanchangNames
import com.example.panchang.SanatanDate
import com.example.ui.components.EventListCard
import com.example.ui.components.SectionHeader
import com.example.viewmodel.SanatanUiState

@Composable
fun CalendarScreen(
    uiState: SanatanUiState,
    onNavigateMonth: (Int) -> Unit,
    onNavigateYear: (Int) -> Unit,
    onSelectMonthInYear: (Int, Int) -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDateDetail: (SanatanDate) -> Unit,
    onToggleFavorite: (SanatanDate, String, String) -> Unit,
    onOpenEventVratDetail: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.preferences.language
    val isHindi = lang == AppLanguage.HINDI
    var isYearlyMode by remember { mutableStateOf(false) }

    val year = uiState.calendarYear
    val month = uiState.calendarMonth
    val gregorianMonthName = PanchangNames.gregorianMonths[month - 1].get(lang)
    val monthEvents = remember(uiState.yearlyEvents, month) {
        uiState.yearlyEvents.filter { it.date.month == month }
    }

    // Determine Hindu month span for this Gregorian month
    val firstDayPanchang = uiState.monthPanchangMap[SanatanDate(year, month, 1).formatIso()]
    val lastDayPanchang = uiState.monthPanchangMap[
        SanatanDate(year, month, SanatanDate.daysInMonth(year, month)).formatIso()
    ]
    val hinduSpanText = remember(firstDayPanchang, lastDayPanchang, lang) {
        val m1 = firstDayPanchang?.hinduMonth?.get(lang)
        val m2 = lastDayPanchang?.hinduMonth?.get(lang)
        when {
            m1 == null -> ""
            m2 == null || m1 == m2 -> "$m1 • ${if (isHindi) "विक्रम संवत" else "VS"} ${firstDayPanchang.vikramSamvat}"
            else -> "$m1 – $m2 • ${if (isHindi) "विक्रम संवत" else "VS"} ${lastDayPanchang.vikramSamvat}"
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Mode switcher (Monthly / Yearly)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isYearlyMode,
                            onClick = { isYearlyMode = false },
                            label = { Text(if (isHindi) "मासिक" else "Monthly") },
                            modifier = Modifier.testTag("calendar_monthly_tab")
                        )
                        FilterChip(
                            selected = isYearlyMode,
                            onClick = { isYearlyMode = true },
                            label = { Text(if (isHindi) "वार्षिक" else "Yearly") },
                            modifier = Modifier.testTag("calendar_yearly_tab")
                        )
                    }

                    TextButton(
                        onClick = onJumpToToday,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("calendar_today_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isHindi) "आज" else "Today")
                    }
                }

                // Year & Month Navigator Bar
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (isYearlyMode) onNavigateYear(-1) else onNavigateMonth(-1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("calendar_prev_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isYearlyMode) "$year" else "$gregorianMonthName $year",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            if (!isYearlyMode && hinduSpanText.isNotBlank()) {
                                Text(
                                    text = hinduSpanText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }

                        IconButton(
                            onClick = { if (isYearlyMode) onNavigateYear(1) else onNavigateMonth(1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("calendar_next_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        if (!isYearlyMode) {
            // Monthly Grid Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        // Weekday Headers (Sun..Sat)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (dow in 0..6) {
                                Text(
                                    text = PanchangNames.vaarsShort[dow].get(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (dow == 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 6.dp)
                                )
                            }
                        }

                        val firstDate = SanatanDate(year, month, 1)
                        val leadingEmpty = firstDate.dayOfWeek
                        val daysInM = SanatanDate.daysInMonth(year, month)
                        val totalCells = leadingEmpty + daysInM
                        val rows = (totalCells + 6) / 7

                        val eventsByIso = remember(monthEvents) {
                            monthEvents.groupBy { it.date.formatIso() }
                        }

                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (c in 0..6) {
                                    val idx = r * 7 + c
                                    val dayNum = idx - leadingEmpty + 1
                                    if (dayNum in 1..daysInM) {
                                        val d = SanatanDate(year, month, dayNum)
                                        val iso = d.formatIso()
                                        val dayPanchang = uiState.monthPanchangMap[iso]
                                        val dayEvents = eventsByIso[iso].orEmpty()
                                        val isToday = d == uiState.today
                                        val isSelected = d == uiState.selectedDate
                                        val hasFestival = dayEvents.any { it.isMajorFestival }
                                        val hasEkadashi = dayEvents.any { it.isEkadashi }
                                        val hasVrat = dayEvents.any { it.isVrat }

                                        val bgColor = when {
                                            isToday -> MaterialTheme.colorScheme.primary
                                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                                            hasFestival -> MaterialTheme.colorScheme.secondaryContainer
                                            hasEkadashi -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                        val textColor = when {
                                            isToday -> MaterialTheme.colorScheme.onPrimary
                                            c == 0 -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }

                                        Surface(
                                            onClick = { onSelectDateDetail(d) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(vertical = 2.dp)
                                                .aspectRatio(0.84f)
                                                .testTag("calendar_cell_$dayNum"),
                                            shape = RoundedCornerShape(10.dp),
                                            color = bgColor,
                                            border = if (isSelected && !isToday) {
                                                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                            } else {
                                                BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
                                            }
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 2.dp, vertical = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = textColor
                                                )

                                                val tithiLabel = dayPanchang?.let {
                                                    val pakshaPrefix = if (it.isShuklaPaksha) {
                                                        if (isHindi) "शु." else "S"
                                                    } else {
                                                        if (isHindi) "कृ." else "K"
                                                    }
                                                    val shortTithi = it.tithi.name.get(lang).take(4)
                                                    "$pakshaPrefix $shortTithi"
                                                } ?: ""

                                                Text(
                                                    text = tithiLabel,
                                                    fontSize = 8.5.sp,
                                                    lineHeight = 10.sp,
                                                    color = if (isToday) ColorTextOnPrimary() else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Clip
                                                )

                                                // Event dot row
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.height(6.dp)
                                                ) {
                                                    if (hasFestival) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (isToday) MaterialTheme.colorScheme.onPrimary
                                                                    else MaterialTheme.colorScheme.primary
                                                                )
                                                        )
                                                    }
                                                    if (hasEkadashi || hasVrat) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (isToday) MaterialTheme.colorScheme.onPrimary
                                                                    else MaterialTheme.colorScheme.tertiary
                                                                )
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        // Legend
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            LegendDot(
                                color = MaterialTheme.colorScheme.primary,
                                label = if (isHindi) "प्रमुख पर्व" else "Festival"
                            )
                            LegendDot(
                                color = MaterialTheme.colorScheme.tertiary,
                                label = if (isHindi) "एकादशी / व्रत" else "Ekadashi / Vrat"
                            )
                            Text(
                                text = if (isHindi) "तिथि पर टैप करें" else "Tap any date for Panchang",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Month Festivals & Vrats List
            item {
                SectionHeader(
                    title = if (isHindi) "$gregorianMonthName $year के पर्व और व्रत" else "$gregorianMonthName $year Festivals & Vrats",
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                )
            }

            items(monthEvents, key = { it.id }) { event ->
                val isFav = uiState.favorites.any { it.isoDate == event.date.formatIso() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                ) {
                    EventListCard(
                        event = event,
                        language = lang,
                        isFavorite = isFav,
                        onToggleFavorite = {
                            onToggleFavorite(event.date, event.title.en, event.title.hi)
                        },
                        onClick = {
                            if (event.vratDetail != null) onOpenEventVratDetail(event)
                            else onSelectDateDetail(event.date)
                        }
                    )
                }
            }
        } else {
            // Yearly Calendar View (12 Months Grid + Hindu Months Reference)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (rowIdx in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (colIdx in 0 until 3) {
                                val m = rowIdx * 3 + colIdx + 1
                                val mEvents = uiState.yearlyEvents.filter { it.date.month == m }
                                val mName = PanchangNames.gregorianMonths[m - 1].get(lang)
                                val majorCount = mEvents.count { it.isMajorFestival }
                                val ekCount = mEvents.count { it.isEkadashi }
                                val isCurrent = (m == month)

                                Card(
                                    onClick = {
                                        onSelectMonthInYear(year, m)
                                        isYearlyMode = false
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("yearly_month_card_$m"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCurrent) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCurrent) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = mName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (isHindi) "$majorCount पर्व • $ekCount एकादशी" else "$majorCount Fest • $ekCount Ekadashi",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        val firstFest = mEvents.firstOrNull { it.isMajorFestival } ?: mEvents.firstOrNull()
                                        if (firstFest != null) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = firstFest.title.get(lang),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    SectionHeader(
                        title = if (isHindi) "१२ हिन्दू पंचांग मास (चैत्र से फाल्गुन)" else "12 Hindu Panchang Months (Chaitra to Phalguna)"
                    )
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            PanchangNames.hinduMonths.forEachIndexed { idx, hm ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${hm.get(lang)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isHindi) hm.en else hm.hi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun ColorTextOnPrimary() = MaterialTheme.colorScheme.onPrimary

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
