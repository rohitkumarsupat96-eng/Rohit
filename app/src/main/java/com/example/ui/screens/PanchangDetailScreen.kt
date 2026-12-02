package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.panchang.AppLanguage
import com.example.panchang.CalendarEvent
import com.example.panchang.CalendarEventsEngine
import com.example.panchang.ChoghadiyaSlot
import com.example.panchang.PanchangCalculator
import com.example.panchang.PanchangNames
import com.example.panchang.SanatanDate
import com.example.ui.components.EventListCard
import com.example.ui.components.PanchangKeyValueRow
import com.example.ui.components.SectionHeader
import com.example.util.ShareAndLocationHelper
import com.example.viewmodel.SanatanUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanchangDetailScreen(
    date: SanatanDate,
    uiState: SanatanUiState,
    onBack: () -> Unit,
    onToggleFavorite: (SanatanDate, String, String) -> Unit,
    onOpenEventVratDetail: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = uiState.preferences
    val lang = prefs.language
    val isHindi = lang == AppLanguage.HINDI
    val city = prefs.activeCity

    val panchang = remember(date, city, prefs.calendarSystem) {
        PanchangCalculator.calculateDailyPanchang(date, city, prefs.calendarSystem)
    }
    val eventsToday = remember(date, city, prefs.tradition, uiState.yearlyEvents) {
        if (date.year == uiState.calendarYear) {
            uiState.yearlyEvents.filter { it.date == date }
        } else {
            CalendarEventsEngine.getEventsForYear(date.year, city, prefs.tradition).filter { it.date == date }
        }
    }
    val isFav = uiState.favorites.any { it.isoDate == date.formatIso() }
    val gMonth = PanchangNames.gregorianMonths[date.month - 1].get(lang)

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${date.day} $gMonth ${date.year}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${panchang.vaar.get(lang)} • ${city.shortName(lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("panchang_detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            onToggleFavorite(
                                date,
                                "${panchang.hinduMonth.en} ${panchang.tithi.name.en}",
                                "${panchang.hinduMonth.hi} ${panchang.tithi.name.hi}"
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("panchang_detail_fav_btn")
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Favorite date",
                            tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            val text = ShareAndLocationHelper.formatPanchangShareText(panchang, eventsToday, lang)
                            ShareAndLocationHelper.shareOnWhatsAppOrChooser(context, text)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("panchang_detail_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Panchang on WhatsApp"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Events on this date
            if (eventsToday.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionHeader(
                            title = if (isHindi) "इस दिन के पर्व व व्रत" else "Festivals & Vrats on this Day"
                        )
                        eventsToday.forEach { ev ->
                            EventListCard(
                                event = ev,
                                language = lang,
                                isFavorite = isFav,
                                onToggleFavorite = {
                                    onToggleFavorite(date, ev.title.en, ev.title.hi)
                                },
                                onClick = {
                                    if (ev.vratDetail != null) onOpenEventVratDetail(ev)
                                }
                            )
                        }
                    }
                }
            }

            // Core Panchang Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isHindi) "सम्पूर्ण पंचांग विवरण" else "Complete Panchang Details",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        PanchangKeyValueRow(
                            label = if (isHindi) "हिन्दू मास व पक्ष" else "Hindu Month & Paksha",
                            value = "${panchang.hinduMonth.get(lang)} • ${panchang.paksha.get(lang)}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "तिथि" else "Tithi",
                            value = panchang.tithi.name.get(lang),
                            secondaryValue = if (isHindi) "${panchang.tithi.endTimeText.hi} तक" else "Till ${panchang.tithi.endTimeText.en}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "वार" else "Vaar (Day)",
                            value = panchang.vaar.get(lang)
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "नक्षत्र" else "Nakshatra",
                            value = panchang.nakshatra.name.get(lang),
                            secondaryValue = if (isHindi) "${panchang.nakshatra.endTimeText.hi} तक" else "Till ${panchang.nakshatra.endTimeText.en}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "योग" else "Yoga",
                            value = panchang.yoga.name.get(lang),
                            secondaryValue = if (isHindi) "${panchang.yoga.endTimeText.hi} तक" else "Till ${panchang.yoga.endTimeText.en}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "करण" else "Karana",
                            value = panchang.karana.name.get(lang),
                            secondaryValue = if (isHindi) "${panchang.karana.endTimeText.hi} तक" else "Till ${panchang.karana.endTimeText.en}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "विक्रम व शक संवत" else "Vikram & Shaka Samvat",
                            value = "${panchang.vikramSamvat} / ${panchang.shakaSamvat}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "सूर्य / चंद्र राशि" else "Sun / Moon Rashi",
                            value = "${panchang.sunRashi.get(lang)} / ${panchang.moonRashi.get(lang)}"
                        )
                    }
                }
            }

            // Sun, Moon & Muhurat Timings
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionHeader(
                            title = if (isHindi) "सूर्य, चंद्र एवं शुभ-अशुभ काल" else "Sun, Moon & Daily Timings",
                            icon = Icons.Default.WbSunny
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        PanchangKeyValueRow(
                            label = if (isHindi) "सूर्योदय / सूर्यास्त" else "Sunrise / Sunset",
                            value = "${panchang.sunriseText} / ${panchang.sunsetText}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "चंद्रोदय / चंद्रास्त" else "Moonrise / Moonset",
                            value = "${panchang.moonriseText.get(lang)} / ${panchang.moonsetText.get(lang)}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "ब्रह्म मुहूर्त" else "Brahma Muhurat",
                            value = panchang.brahmaMuhurat,
                            accentColor = MaterialTheme.colorScheme.tertiary
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "अभिजीत मुहूर्त" else "Abhijit Muhurat",
                            value = panchang.abhijitMuhurat.get(lang),
                            accentColor = MaterialTheme.colorScheme.tertiary
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "राहु काल" else "Rahu Kaal",
                            value = panchang.rahuKaal,
                            accentColor = MaterialTheme.colorScheme.error
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "गुलिक काल" else "Gulika Kaal",
                            value = panchang.gulikaKaal,
                            accentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "यमगंड काल" else "Yamaganda",
                            value = panchang.yamaganda,
                            accentColor = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Day & Night Choghadiya
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChoghadiyaCard(
                        title = if (isHindi) "दिन का चौघड़िया (Day Choghadiya)" else "Day Choghadiya",
                        slots = panchang.dayChoghadiya,
                        language = lang
                    )
                    ChoghadiyaCard(
                        title = if (isHindi) "रात्रि का चौघड़िया (Night Choghadiya)" else "Night Choghadiya",
                        slots = panchang.nightChoghadiya,
                        language = lang
                    )
                }
            }

            // Source & Calculation Attribution
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (isHindi) {
                            "गणना विधि: दृक् गणित (मेउस खगोलीय सूत्र व लाहिड़ी चित्रपक्ष अयनांश) • स्थान: ${city.nameHi} (${"%.2f".format(city.latitude)}°N, ${"%.2f".format(city.longitude)}°E) IST"
                        } else {
                            "Calculation Method: Drik Ganita (Meeus Ephemeris & Lahiri Chitrapaksha Ayanamsa) • Location: ${city.nameEn} (${"%.2f".format(city.latitude)}°N, ${"%.2f".format(city.longitude)}°E) IST"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChoghadiyaCard(
    title: String,
    slots: List<ChoghadiyaSlot>,
    language: AppLanguage
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            slots.forEachIndexed { idx, slot ->
                val bg = if (slot.quality.isAuspicious) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                }
                val fg = if (slot.quality.isAuspicious) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = slot.quality.label.get(language),
                            style = MaterialTheme.typography.labelLarge,
                            color = fg,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${slot.startText} – ${slot.endText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = fg
                        )
                    }
                }
            }
        }
    }
}
