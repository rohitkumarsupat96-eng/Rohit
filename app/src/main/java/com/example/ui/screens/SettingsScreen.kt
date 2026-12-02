package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.panchang.AppLanguage
import com.example.panchang.CalendarSystem
import com.example.panchang.PanchangTradition
import com.example.panchang.SanatanDate
import com.example.panchang.ThemeMode
import com.example.ui.components.SectionHeader
import com.example.util.ShareAndLocationHelper
import com.example.viewmodel.SanatanUiState

@Composable
fun SettingsScreen(
    uiState: SanatanUiState,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetCalendarSystem: (CalendarSystem) -> Unit,
    onSetTradition: (PanchangTradition) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onOpenCityPicker: () -> Unit,
    onUseGpsLocation: (String, Double, Double) -> Unit,
    onUpdateNotifications: (Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onSendTestNotification: () -> Unit,
    onRefreshYearlyData: (Int) -> Unit,
    onImportYearlyJson: (String) -> Unit,
    onOpenFavoriteDate: (SanatanDate) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = uiState.preferences
    val lang = prefs.language
    val isHindi = lang == AppLanguage.HINDI

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val coords = ShareAndLocationHelper.resolveLastKnownCoarseLocation(context)
            if (coords != null) {
                val nearest = ShareAndLocationHelper.findNearestCityName(coords.first, coords.second)
                val label = nearest?.nameEn ?: "Current Location"
                onUseGpsLocation(label, coords.first, coords.second)
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSendTestNotification()
        }
    }

    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            runCatching {
                context.contentResolver.openInputStream(it)?.bufferedReader()?.use { r -> r.readText() }
            }.getOrNull()?.let { jsonStr ->
                onImportYearlyJson(jsonStr)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!uiState.statusMessage.isNullOrBlank()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = uiState.statusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Language & Appearance
        item {
            SettingsCard(modifier = Modifier.widthIn(max = 720.dp)) {
                SectionHeader(
                    title = if (isHindi) "भाषा एवं थीम (Language & Theme)" else "Language & Appearance",
                    icon = Icons.Default.Translate
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isHindi) "ऐप की भाषा" else "App Language",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = prefs.language == AppLanguage.ENGLISH,
                        onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                        label = { Text("English") },
                        modifier = Modifier.testTag("settings_lang_en")
                    )
                    FilterChip(
                        selected = prefs.language == AppLanguage.HINDI,
                        onClick = { onSetLanguage(AppLanguage.HINDI) },
                        label = { Text("हिन्दी (Devanagari)") },
                        modifier = Modifier.testTag("settings_lang_hi")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "थीम मोड" else "Theme Mode",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = prefs.themeMode == ThemeMode.LIGHT,
                        onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                        label = { Text(if (isHindi) "लाइट (क्रीम)" else "Light") },
                        modifier = Modifier.testTag("settings_theme_light")
                    )
                    FilterChip(
                        selected = prefs.themeMode == ThemeMode.DARK,
                        onClick = { onSetThemeMode(ThemeMode.DARK) },
                        label = { Text(if (isHindi) "डार्क" else "Dark") },
                        modifier = Modifier.testTag("settings_theme_dark")
                    )
                    FilterChip(
                        selected = prefs.themeMode == ThemeMode.SYSTEM,
                        onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                        label = { Text(if (isHindi) "सिस्टम" else "System") }
                    )
                }
            }
        }

        // Panchang System & Tradition
        item {
            SettingsCard(modifier = Modifier.widthIn(max = 720.dp)) {
                SectionHeader(
                    title = if (isHindi) "पंचांग प्रणाली एवं परंपरा" else "Panchang System & Tradition",
                    icon = Icons.Default.Public
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isHindi) "हिन्दू मास प्रणाली" else "Hindu Lunar Month System",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = prefs.calendarSystem == CalendarSystem.PURNIMANTA,
                        onClick = { onSetCalendarSystem(CalendarSystem.PURNIMANTA) },
                        label = { Text(if (isHindi) "पूर्णिमान्त (उत्तर भारत)" else "Purnimanta (North)") },
                        modifier = Modifier.testTag("settings_sys_purnimanta")
                    )
                    FilterChip(
                        selected = prefs.calendarSystem == CalendarSystem.AMANTA,
                        onClick = { onSetCalendarSystem(CalendarSystem.AMANTA) },
                        label = { Text(if (isHindi) "अमान्त (दक्षिण/पश्चिम)" else "Amanta (South/West)") },
                        modifier = Modifier.testTag("settings_sys_amanta")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isHindi) "एकादशी व्रत परंपरा" else "Ekadashi Tradition",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = prefs.tradition == PanchangTradition.SMARTA,
                        onClick = { onSetTradition(PanchangTradition.SMARTA) },
                        label = { Text(if (isHindi) "स्मार्त" else "Smarta") },
                        modifier = Modifier.testTag("settings_trad_smarta")
                    )
                    FilterChip(
                        selected = prefs.tradition == PanchangTradition.VAISHNAVA,
                        onClick = { onSetTradition(PanchangTradition.VAISHNAVA) },
                        label = { Text(if (isHindi) "वैष्णव" else "Vaishnava") },
                        modifier = Modifier.testTag("settings_trad_vaishnava")
                    )
                }
            }
        }

        // City & Location
        item {
            val activeCity = prefs.activeCity
            SettingsCard(modifier = Modifier.widthIn(max = 720.dp)) {
                SectionHeader(
                    title = if (isHindi) "स्थान आधारित पंचांग (City & GPS)" else "Location for Panchang & Timings",
                    icon = Icons.Default.LocationOn
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${activeCity.displayName(lang)} • ${"%.2f".format(activeCity.latitude)}°N, ${"%.2f".format(activeCity.longitude)}°E",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenCityPicker,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_select_city_btn")
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "शहर चुनें" else "Select City")
                    }
                    OutlinedButton(
                        onClick = {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_gps_btn")
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "GPS स्थान" else "Use GPS")
                    }
                }
            }
        }

        // Notifications & Reminders
        item {
            SettingsCard(modifier = Modifier.widthIn(max = 720.dp)) {
                SectionHeader(
                    title = if (isHindi) "दैनिक सूचनाएँ एवं रिमाइंडर" else "Notifications & Reminders",
                    icon = Icons.Default.NotificationsActive
                )
                Spacer(modifier = Modifier.height(8.dp))
                NotificationToggleRow(
                    title = if (isHindi) "दैनिक पंचांग सूचना (प्रातः 6 बजे)" else "Daily Panchang Alert (6:00 AM)",
                    checked = prefs.dailyPanchangNotify,
                    onCheckedChange = { onUpdateNotifications(it, null, null, null) }
                )
                NotificationToggleRow(
                    title = if (isHindi) "एकादशी व्रत रिमाइंडर" else "Ekadashi Vrat Reminder",
                    checked = prefs.ekadashiReminder,
                    onCheckedChange = { onUpdateNotifications(null, it, null, null) }
                )
                NotificationToggleRow(
                    title = if (isHindi) "प्रमुख पर्व व त्योहार अलर्ट" else "Major Festival Reminders",
                    checked = prefs.festivalReminder,
                    onCheckedChange = { onUpdateNotifications(null, null, it, null) }
                )
                NotificationToggleRow(
                    title = if (isHindi) "व्रत पारण समय सूचना" else "Vrat Parana Time Alert",
                    checked = prefs.paranaNotification,
                    onCheckedChange = { onUpdateNotifications(null, null, null, it) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSendTestNotification()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_test_notif_btn")
                ) {
                    Text(if (isHindi) "अभी पंचांग सूचना जांचें" else "Send Instant Panchang Notification")
                }
            }
        }

        // Saved Favorite Dates
        item {
            SettingsCard(modifier = Modifier.widthIn(max = 720.dp)) {
                SectionHeader(
                    title = if (isHindi) "सहेजी गई तिथियाँ (${uiState.favorites.size})" else "Saved Favourite Dates (${uiState.favorites.size})"
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (uiState.favorites.isEmpty()) {
                    Text(
                        text = if (isHindi) "कोई तिथि सहेजी नहीं गई है।" else "No saved dates yet. Bookmark any date from Calendar or Home.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    uiState.favorites.forEach { fav ->
                        val parts = fav.isoDate.split("-")
                        val date = if (parts.size == 3) {
                            SanatanDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
                        } else SanatanDate.today()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                onClick = { onOpenFavoriteDate(date) },
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (isHindi) fav.titleHi else fav.titleEn,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = fav.isoDate,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onRemoveFavorite(fav.isoDate) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Remove saved date",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        // Yearly Calendar Data Update & Source Attribution
        item {
            SettingsCard(modifier = Modifier.widthIn(max = 720.dp)) {
                SectionHeader(
                    title = if (isHindi) "वार्षिक कैलेंडर डेटा व गणना स्रोत" else "Yearly Calendar Update & Source",
                    icon = Icons.Default.CloudDownload
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isHindi) {
                        "डेटा संस्करण: ${prefs.calendarDataVersion}\nस्रोत एवं गणना विधि: यह ऐप पूर्णतः ऑफ़लाइन दृक् गणित (Jean Meeus सौर-चंद्र खगोलीय समीकरण एवं लाहिड़ी चित्रपक्ष अयनांश) द्वारा चयनित शहर के अक्षांश/देशांतर के अनुसार सूर्योदय, तिथि, नक्षत्र, योग, करण, राहु काल और पर्वों की गणना करता है।"
                    } else {
                        "Data Version: ${prefs.calendarDataVersion}\nSource & Methodology: Fully offline Drik Ganita astronomical engine (Jean Meeus solar/lunar ephemeris & Lahiri Chitrapaksha Ayanamsa) computing sunrise, Tithi, Nakshatra, Yoga, Karana, Rahu Kaal, Ekadashi (Smarta/Vaishnava), and regional festivals for your chosen coordinates."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onRefreshYearlyData(uiState.calendarYear) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_refresh_data_btn")
                    ) {
                        Text(if (isHindi) "${uiState.calendarYear} डेटा अपडेट" else "Verify ${uiState.calendarYear} Data")
                    }
                    OutlinedButton(
                        onClick = {
                            jsonPickerLauncher.launch(arrayOf("application/json", "text/*"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(if (isHindi) "JSON पैक जोड़ें" else "Import JSON")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
}
