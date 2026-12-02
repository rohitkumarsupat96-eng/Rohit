package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.panchang.AppLanguage
import com.example.panchang.BilingualText
import com.example.panchang.CalendarEvent
import com.example.panchang.EventCategory
import com.example.panchang.SanatanDate
import com.example.panchang.VratDetail
import com.example.panchang.VratKathaCatalog
import com.example.ui.components.EventListCard
import com.example.ui.components.SectionHeader
import com.example.viewmodel.SanatanUiState

private enum class VratFilterTab(val label: BilingualText) {
    ALL(BilingualText("All", "सभी")),
    FESTIVALS(BilingualText("Festivals", "पर्व व त्योहार")),
    EKADASHI(BilingualText("Ekadashi", "एकादशी")),
    PRADOSH(BilingualText("Pradosh", "प्रदोष")),
    CHATURTHI(BilingualText("Chaturthi", "चतुर्थी")),
    PURNIMA_AMAVASYA(BilingualText("Purnima/Amavasya", "पूर्णिमा/अमावस्या")),
    WEEKLY_SPECIAL(BilingualText("Weekly & Special", "साप्ताहिक व विशेष")),
    FAVORITES(BilingualText("Saved", "सहेजे गए"))
}

@Composable
fun VratFestivalsScreen(
    uiState: SanatanUiState,
    onSearchChange: (String) -> Unit,
    onSelectDateDetail: (SanatanDate) -> Unit,
    onToggleFavorite: (SanatanDate, String, String) -> Unit,
    onOpenEventVratDetail: (CalendarEvent) -> Unit,
    onOpenWeeklyVratDetail: (VratDetail) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.preferences.language
    val isHindi = lang == AppLanguage.HINDI
    var selectedTab by remember { mutableStateOf(VratFilterTab.ALL) }

    val query = uiState.searchQuery.trim()
    val favoriteIsoSet = remember(uiState.favorites) {
        uiState.favorites.map { it.isoDate }.toSet()
    }

    val filteredEvents = remember(uiState.yearlyEvents, selectedTab, query, favoriteIsoSet) {
        uiState.yearlyEvents.filter { ev ->
            val tabMatches = when (selectedTab) {
                VratFilterTab.ALL -> true
                VratFilterTab.FESTIVALS -> ev.category == EventCategory.FESTIVAL || ev.isMajorFestival
                VratFilterTab.EKADASHI -> ev.category == EventCategory.EKADASHI
                VratFilterTab.PRADOSH -> ev.category == EventCategory.PRADOSH
                VratFilterTab.CHATURTHI -> ev.category == EventCategory.CHATURTHI
                VratFilterTab.PURNIMA_AMAVASYA -> ev.category == EventCategory.PURNIMA_AMAVASYA
                VratFilterTab.WEEKLY_SPECIAL -> ev.category == EventCategory.SPECIAL_VRAT
                VratFilterTab.FAVORITES -> ev.date.formatIso() in favoriteIsoSet
            }
            val queryMatches = query.isEmpty() ||
                ev.title.en.contains(query, ignoreCase = true) ||
                ev.title.hi.contains(query, ignoreCase = true) ||
                ev.subtitle.en.contains(query, ignoreCase = true) ||
                ev.subtitle.hi.contains(query, ignoreCase = true)
            tabMatches && queryMatches
        }
    }

    val filteredWeekly = remember(query) {
        VratKathaCatalog.weeklyVrats.filter { w ->
            query.isEmpty() || w.title.en.contains(query, ignoreCase = true) || w.title.hi.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .height(144.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_diya_mandala),
                    contentDescription = "Diya and Marigold Illustration",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xD93B1306), Color(0x667A1C12), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = if (isHindi) "पर्व, एकादशी एवं व्रत कथाएँ ${uiState.calendarYear}" else "Festivals, Ekadashis & Vrat Kathas ${uiState.calendarYear}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isHindi) {
                            "परंपरा: ${uiState.preferences.tradition.name} • व्रत नियम, पूजा विधि व पारण समय"
                        } else {
                            "Tradition: ${uiState.preferences.tradition.name} • Fasting Rules, Puja Vidhi & Parana"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFE5B4)
                    )
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp)
                    .testTag("vrat_search_input"),
                placeholder = {
                    Text(
                        if (isHindi) "पर्व, एकादशी या व्रत खोजें (जैसे: दिवाली, निर्जला)..."
                        else "Search festival or vrat (e.g., Diwali, Nirjala, Teej)..."
                    )
                },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Filter Chips
        item {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(VratFilterTab.entries) { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.label.get(lang)) },
                        modifier = Modifier.testTag("vrat_filter_${tab.name.lowercase()}")
                    )
                }
            }
        }

        // Weekly Vrat Section (shown in ALL or WEEKLY_SPECIAL)
        if (selectedTab == VratFilterTab.ALL || selectedTab == VratFilterTab.WEEKLY_SPECIAL) {
            if (filteredWeekly.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = if (isHindi) "साप्ताहिक व्रत व कथाएँ" else "Weekly Vrats (Somvar, Mangalvar, Shukravar, Shanivar)",
                        icon = Icons.Default.Spa,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                            .padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                }
                item {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredWeekly, key = { it.id }) { weekly ->
                            Card(
                                onClick = { onOpenWeeklyVratDetail(weekly) },
                                modifier = Modifier
                                    .width(205.dp)
                                    .testTag("weekly_vrat_${weekly.id}"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = weekly.title.get(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 2
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (isHindi) "नियम, पूजा विधि व कथा पढ़ें →" else "Read Rules, Puja Vidhi & Katha →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved Favorites empty state
        if (selectedTab == VratFilterTab.FAVORITES && filteredEvents.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isHindi) "अभी कोई तिथि सहेजी नहीं गई है" else "No saved favourite dates yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isHindi) "किसी भी पर्व या तिथि पर बुकमार्क आइकन दबाकर सहेजें।" else "Tap the bookmark icon on any festival, vrat, or date to save it here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Main Events List
        items(filteredEvents, key = { it.id }) { ev ->
            val isFav = ev.date.formatIso() in favoriteIsoSet
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp)
            ) {
                EventListCard(
                    event = ev,
                    language = lang,
                    isFavorite = isFav,
                    onToggleFavorite = {
                        onToggleFavorite(ev.date, ev.title.en, ev.title.hi)
                    },
                    onClick = {
                        if (ev.vratDetail != null) onOpenEventVratDetail(ev)
                        else onSelectDateDetail(ev.date)
                    }
                )
            }
        }
    }
}
