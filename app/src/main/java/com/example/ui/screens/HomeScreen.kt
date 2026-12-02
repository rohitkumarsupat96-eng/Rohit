package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.panchang.AppLanguage
import com.example.panchang.CalendarEvent
import com.example.panchang.CalendarSystem
import com.example.panchang.DailyPanchang
import com.example.panchang.PanchangNames
import com.example.panchang.SanatanDate
import com.example.ui.components.MandalaWatermark
import com.example.ui.components.PanchangKeyValueRow
import com.example.ui.components.SectionHeader
import com.example.util.ShareAndLocationHelper
import com.example.viewmodel.SanatanUiState

@Composable
fun HomeScreen(
    uiState: SanatanUiState,
    onOpenDateDetail: (SanatanDate) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenVrats: () -> Unit,
    onOpenMuhurats: () -> Unit,
    onOpenCitySettings: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleFavorite: (SanatanDate, String, String) -> Unit,
    onOpenEventVratDetail: (CalendarEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = uiState.preferences
    val lang = prefs.language
    val isHindi = lang == AppLanguage.HINDI
    val todayPanchang = uiState.todayPanchang

    if (uiState.isLoading || todayPanchang == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val today = uiState.today
    val gMonthEn = PanchangNames.gregorianMonths[today.month - 1].en
    val gMonthHi = PanchangNames.gregorianMonths[today.month - 1].hi
    val todayEvents = uiState.yearlyEvents.filter { it.date == today }
    val isTodayFav = uiState.favorites.any { it.isoDate == today.formatIso() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top Header & Hero Sunrise Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(256.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sacred_sunrise_banner),
                        contentDescription = "Sacred Sunrise Temple Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xB33B1306),
                                        Color(0x996B230B),
                                        Color(0xEE2B1006)
                                    )
                                )
                            )
                    )
                    MandalaWatermark(
                        color = Color(0x28FFD180),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(160.dp)
                            .padding(8.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top bar controls: City chip + Language toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onOpenCitySettings,
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0x44FFF8EB),
                                border = BorderStroke(1.dp, Color(0x88FFD580)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_city_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Select city",
                                        tint = Color(0xFFFFD580),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = todayPanchang.city.shortName(lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                onClick = onToggleLanguage,
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0x55C84B0A),
                                border = BorderStroke(1.dp, Color(0xAAFFD580)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_lang_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = "Switch language",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHindi) "English" else "हिन्दी",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Today's Date (English AND Hindi) + Hindu Month & Tithi Hero
                        Column {
                            Text(
                                text = if (isHindi) {
                                    "${today.day} $gMonthHi ${today.year}  •  ${today.day} $gMonthEn ${today.year}"
                                } else {
                                    "${today.day} $gMonthEn ${today.year}  •  ${today.day} $gMonthHi ${today.year}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFDF9E)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${todayPanchang.hinduMonth.get(lang)} • ${todayPanchang.tithi.name.get(lang)}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isHindi) {
                                    "${todayPanchang.vaar.hi} • ${todayPanchang.paksha.hi} • विक्रम संवत ${todayPanchang.vikramSamvat}"
                                } else {
                                    "${todayPanchang.vaar.en} • ${todayPanchang.paksha.en} • Vikram Samvat ${todayPanchang.vikramSamvat}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFDEBD0)
                            )
                        }
                    }
                }
            }
        }

        // 2. Quick Actions Row (Monthly Calendar, Share WhatsApp, Save Favourite)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenCalendar,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_open_calendar_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "मासिक कैलेंडर" else "Monthly Calendar",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val text = ShareAndLocationHelper.formatPanchangShareText(
                                todayPanchang, todayEvents, lang
                            )
                            ShareAndLocationHelper.shareOnWhatsAppOrChooser(context, text)
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_share_whatsapp_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Panchang on WhatsApp",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isHindi) "शेयर" else "WhatsApp")
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        IconButton(
                            onClick = {
                                onToggleFavorite(
                                    today,
                                    "${todayPanchang.hinduMonth.en} ${todayPanchang.tithi.name.en}",
                                    "${todayPanchang.hinduMonth.hi} ${todayPanchang.tithi.name.hi}"
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_fav_today_btn")
                        ) {
                            Icon(
                                imageVector = if (isTodayFav) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Save today's date",
                                tint = if (isTodayFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 3. Sunrise, Sunset & Rahu Kaal Trio Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AstroMiniCard(
                        icon = Icons.Default.WbSunny,
                        label = if (isHindi) "सूर्योदय" else "Sunrise",
                        value = todayPanchang.sunriseText,
                        subValue = if (isHindi) "सूर्यास्त ${todayPanchang.sunsetText}" else "Set ${todayPanchang.sunsetText}",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        accentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    AstroMiniCard(
                        icon = Icons.Default.NightsStay,
                        label = if (isHindi) "चंद्रोदय" else "Moonrise",
                        value = todayPanchang.moonriseText.get(lang),
                        subValue = if (isHindi) "अस्त ${todayPanchang.moonsetText.hi}" else "Set ${todayPanchang.moonsetText.en}",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Today's Rahu Kaal + Abhijit Muhurat Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isHindi) "आज का राहु काल" else "Today's Rahu Kaal",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = todayPanchang.rahuKaal,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isHindi) "अभिजीत मुहूर्त" else "Abhijit Muhurat",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = todayPanchang.abhijitMuhurat.get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                // 4. Upcoming Festival, Next Ekadashi Countdown & Upcoming Vrat
                SectionHeader(
                    title = if (isHindi) "आगामी पर्व एवं व्रत" else "Upcoming Festivals & Vrats",
                    subtitle = if (isHindi) "तिथि व परंपरा अनुसार गणना" else "Calculated for ${todayPanchang.city.nameEn} (${prefs.tradition.name})",
                    icon = Icons.Default.Star
                )

                // Next Ekadashi Countdown Card
                uiState.nextEkadashi?.let { ek ->
                    val daysLeft = today.daysUntil(ek.date).coerceAtLeast(0)
                    CountdownHighlightCard(
                        badgeText = if (daysLeft == 0) {
                            if (isHindi) "आज एकादशी" else "EKADASHI TODAY"
                        } else {
                            if (isHindi) "अगली एकादशी • $daysLeft दिन शेष" else "NEXT EKADASHI • IN $daysLeft DAYS"
                        },
                        title = ek.title.get(lang),
                        subtitle = ek.subtitle.get(lang),
                        dateLabel = formatDisplayDate(ek.date, lang),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        accentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = { onOpenEventVratDetail(ek) },
                        modifier = Modifier.testTag("home_next_ekadashi_card")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    uiState.upcomingFestival?.let { fest ->
                        val daysLeft = today.daysUntil(fest.date).coerceAtLeast(0)
                        CompactUpcomingCard(
                            label = if (isHindi) "आगामी पर्व ($daysLeft दिन)" else "Upcoming Festival (${daysLeft}d)",
                            title = fest.title.get(lang),
                            dateText = formatDisplayDate(fest.date, lang),
                            onClick = { onOpenDateDetail(fest.date) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_upcoming_festival_card")
                        )
                    }
                    uiState.upcomingVrat?.let { vrat ->
                        val daysLeft = today.daysUntil(vrat.date).coerceAtLeast(0)
                        CompactUpcomingCard(
                            label = if (isHindi) "आगामी व्रत ($daysLeft दिन)" else "Upcoming Vrat (${daysLeft}d)",
                            title = vrat.title.get(lang),
                            dateText = formatDisplayDate(vrat.date, lang),
                            onClick = { onOpenEventVratDetail(vrat) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_upcoming_vrat_card")
                        )
                    }
                }

                // 5. Today's Complete Panchang Summary Card
                SectionHeader(
                    title = if (isHindi) "आज का संपूर्ण पंचांग" else "Today's Panchang",
                    subtitle = if (prefs.calendarSystem == CalendarSystem.PURNIMANTA) {
                        if (isHindi) "पूर्णिमान्त पंचांग प्रणाली" else "North Indian Purnimanta System"
                    } else {
                        if (isHindi) "अमान्त पंचांग प्रणाली" else "Amanta Calendar System"
                    },
                    icon = Icons.Default.WbTwilight
                )

                Card(
                    onClick = { onOpenDateDetail(today) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_today_panchang_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        PanchangKeyValueRow(
                            label = if (isHindi) "तिथि" else "Tithi",
                            value = "${todayPanchang.tithi.name.get(lang)} (${todayPanchang.paksha.get(lang)})",
                            secondaryValue = if (isHindi) "${todayPanchang.tithi.endTimeText.hi} तक" else "Till ${todayPanchang.tithi.endTimeText.en}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "नक्षत्र" else "Nakshatra",
                            value = todayPanchang.nakshatra.name.get(lang),
                            secondaryValue = if (isHindi) "${todayPanchang.nakshatra.endTimeText.hi} तक" else "Till ${todayPanchang.nakshatra.endTimeText.en}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "योग" else "Yoga",
                            value = todayPanchang.yoga.name.get(lang),
                            secondaryValue = if (isHindi) "${todayPanchang.yoga.endTimeText.hi} तक" else "Till ${todayPanchang.yoga.endTimeText.en}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "करण" else "Karana",
                            value = todayPanchang.karana.name.get(lang),
                            secondaryValue = if (isHindi) "${todayPanchang.karana.endTimeText.hi} तक" else "Till ${todayPanchang.karana.endTimeText.en}"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "संवत" else "Samvat",
                            value = if (isHindi) {
                                "विक्रम ${todayPanchang.vikramSamvat} • शक ${todayPanchang.shakaSamvat}"
                            } else {
                                "Vikram ${todayPanchang.vikramSamvat} • Shaka ${todayPanchang.shakaSamvat}"
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        PanchangKeyValueRow(
                            label = if (isHindi) "ब्रह्म मुहूर्त / गुलिक / यमगंड" else "Brahma / Gulika / Yama",
                            value = todayPanchang.brahmaMuhurat,
                            secondaryValue = "Gulika: ${todayPanchang.gulikaKaal} • Yama: ${todayPanchang.yamaganda}",
                            accentColor = MaterialTheme.colorScheme.secondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "चोघड़िया एवं पूरा पंचांग देखें" else "View Choghadiya & Full Panchang",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // 6. Daily Hindu Information & Quick Navigation Cards
                SectionHeader(
                    title = if (isHindi) "दैनिक सनातन ज्ञान एवं सेवाएँ" else "Daily Hindu Information & Quick Access",
                    icon = Icons.Default.Spa
                )

                DailyHinduInfoCard(panchang = todayPanchang, language = lang)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenVrats,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_quick_vrat_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isHindi) "व्रत व कथाएँ" else "Vrat & Kathas",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenMuhurats,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_quick_muhurat_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isHindi) "शुभ मुहूर्त" else "Shubh Muhurat",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AstroMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    subValue: String,
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = subValue,
                style = MaterialTheme.typography.bodySmall,
                color = accentColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun CountdownHighlightCard(
    badgeText: String,
    title: String,
    subtitle: String,
    dateLabel: String,
    containerColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor.copy(alpha = 0.85f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactUpcomingCard(
    label: String,
    title: String,
    dateText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dateText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DailyHinduInfoCard(
    panchang: DailyPanchang,
    language: AppLanguage
) {
    val isHindi = language == AppLanguage.HINDI
    val tipText = when (panchang.date.dayOfWeek) {
        0 -> if (isHindi) "रविवार सूर्यदेव को समर्पित है। प्रातः तांबे के पात्र से सूर्य को अर्घ्य दें एवं आदित्य हृदय स्तोत्र का पाठ करें।"
             else "Sunday is dedicated to Lord Surya. Offering morning water (Arghya) from a copper vessel promotes vitality and clarity."
        1 -> if (isHindi) "सोमवार भगवान शिव व चंद्रमा का दिन है। 'ॐ नमः शिवाय' जप एवं शिवलिंग पर जल अर्पण अत्यंत शुभ है।"
             else "Monday honors Lord Shiva and Chandra Dev. Chanting 'Om Namah Shivaya' and offering pure water brings inner calm."
        2 -> if (isHindi) "मंगलवार श्री हनुमान जी का दिन है। हनुमान चालीसा का पाठ भय, बाधा व आलस्य का नाश करता है।"
             else "Tuesday is sacred to Lord Hanuman. Reciting Hanuman Chalisa builds courage, discipline, and protection."
        3 -> if (isHindi) "बुधवार श्रीगणेश व बुध देव का दिन है। आज नया विद्याध्ययन एवं दूर्वा अर्पण शुभ फलदायी है (अभिजीत मुहूर्त वर्जित)।"
             else "Wednesday honors Lord Ganesha. Offering Durva grass supports wisdom and clarity (note: Abhijit Muhurat is avoided on Wednesdays)."
        4 -> if (isHindi) "गुरुवार श्रीहरि विष्णु व गुरु बृहस्पति का दिन है। पीले पुष्प, हल्दी तिलक एवं सत्संग अत्यंत कल्याणकारी हैं।"
             else "Thursday is dedicated to Lord Vishnu and Brihaspati. Studying sacred texts and practicing generosity brings blessings."
        5 -> if (isHindi) "शुक्रवार माँ महालक्ष्मी व संतोषी माता का दिन है। सायंकाल घी का दीप जलाकर श्रीसूक्त का पाठ करें।"
             else "Friday honors Goddess Mahalakshmi. Lighting a pure ghee diya at dusk invites grace, harmony, and abundance."
        else -> if (isHindi) "शनिवार न्यायदेव शनि और हनुमान जी को समर्पित है। पीपल वृक्ष के नीचे दीपदान व गरीबों को अन्नदान श्रेष्ठ है।"
             else "Saturday honors Shani Dev and Hanuman. Charity to the needy and lighting a sesame oil lamp under a Peepal tree brings balance."
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = tipText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isHindi) {
                    "सूर्य राशि: ${panchang.sunRashi.hi} • चंद्र राशि: ${panchang.moonRashi.hi} • गणना: दृक् गणित (लाहिड़ी अयनांश)"
                } else {
                    "Sun Sign: ${panchang.sunRashi.en} • Moon Sign: ${panchang.moonRashi.en} • Method: Drik Ganita (Lahiri Ayanamsa)"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
            )
        }
    }
}

fun formatDisplayDate(date: SanatanDate, language: AppLanguage): String {
    val m = PanchangNames.gregorianMonths[date.month - 1].get(language).take(3)
    return "${date.day} $m ${date.year}"
}
