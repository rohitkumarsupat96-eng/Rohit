package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.panchang.AppLanguage
import com.example.panchang.BilingualText
import com.example.panchang.CalendarEvent
import com.example.panchang.CityLocation
import com.example.panchang.IndianCities
import com.example.panchang.SanatanDate
import com.example.panchang.VratDetail
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MuhuratScreen
import com.example.ui.screens.PanchangDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VratFestivalsScreen
import com.example.ui.screens.formatDisplayDate
import com.example.ui.theme.SanatanCalendarTheme
import com.example.util.ShareAndLocationHelper
import com.example.viewmodel.SanatanViewModel

object SanatanRoutes {
    const val HOME = "home"
    const val CALENDAR = "calendar"
    const val VRAT = "vrat"
    const val MUHURAT = "muhurat"
    const val SETTINGS = "settings"
    const val PANCHANG_DETAIL = "panchang_detail/{epochDay}"

    fun detailRoute(date: SanatanDate): String = "panchang_detail/${date.toEpochDay()}"
}

private data class NavTabItem(
    val route: String,
    val label: BilingualText,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navTabs = listOf(
    NavTabItem(
        route = SanatanRoutes.HOME,
        label = BilingualText("Home", "होम"),
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    NavTabItem(
        route = SanatanRoutes.CALENDAR,
        label = BilingualText("Calendar", "कैलेंडर"),
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_calendar"
    ),
    NavTabItem(
        route = SanatanRoutes.VRAT,
        label = BilingualText("Vrat & Fest", "व्रत व पर्व"),
        selectedIcon = Icons.Filled.Spa,
        unselectedIcon = Icons.Outlined.Spa,
        testTag = "nav_vrat"
    ),
    NavTabItem(
        route = SanatanRoutes.MUHURAT,
        label = BilingualText("Muhurat", "मुहूर्त"),
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_muhurat"
    ),
    NavTabItem(
        route = SanatanRoutes.SETTINGS,
        label = BilingualText("Settings", "सेटिंग्स"),
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SanatanApp(
    viewModel: SanatanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = uiState.preferences
    val lang = prefs.language
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var activeVratSheetEvent by remember { mutableStateOf<Pair<VratDetail, CalendarEvent?>?>(null) }
    var showCityDialog by remember { mutableStateOf(false) }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    SanatanCalendarTheme(
        themeMode = prefs.themeMode,
        language = lang
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp
            val isDetailScreen = currentRoute?.startsWith("panchang_detail") == true

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail && !isDetailScreen) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            navTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label.get(lang)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label.get(lang),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && !isDetailScreen) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            navTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label.get(lang)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label.get(lang),
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = SanatanRoutes.HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(SanatanRoutes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onOpenDateDetail = { d ->
                                    viewModel.selectDate(d)
                                    navController.navigate(SanatanRoutes.detailRoute(d))
                                },
                                onOpenCalendar = { navigateToTab(SanatanRoutes.CALENDAR) },
                                onOpenVrats = { navigateToTab(SanatanRoutes.VRAT) },
                                onOpenMuhurats = { navigateToTab(SanatanRoutes.MUHURAT) },
                                onOpenCitySettings = { showCityDialog = true },
                                onToggleLanguage = {
                                    viewModel.setLanguage(
                                        if (lang == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
                                    )
                                },
                                onToggleFavorite = { d, en, hi ->
                                    viewModel.toggleFavoriteDate(d, en, hi)
                                },
                                onOpenEventVratDetail = { ev ->
                                    val detail = ev.vratDetail
                                    if (detail != null) {
                                        activeVratSheetEvent = detail to ev
                                    } else {
                                        viewModel.selectDate(ev.date)
                                        navController.navigate(SanatanRoutes.detailRoute(ev.date))
                                    }
                                }
                            )
                        }

                        composable(SanatanRoutes.CALENDAR) {
                            CalendarScreen(
                                uiState = uiState,
                                onNavigateMonth = viewModel::navigateMonth,
                                onNavigateYear = viewModel::navigateYear,
                                onSelectMonthInYear = viewModel::setCalendarYearMonth,
                                onJumpToToday = viewModel::jumpToToday,
                                onSelectDateDetail = { d ->
                                    viewModel.selectDate(d)
                                    navController.navigate(SanatanRoutes.detailRoute(d))
                                },
                                onToggleFavorite = { d, en, hi ->
                                    viewModel.toggleFavoriteDate(d, en, hi)
                                },
                                onOpenEventVratDetail = { ev ->
                                    val detail = ev.vratDetail
                                    if (detail != null) {
                                        activeVratSheetEvent = detail to ev
                                    } else {
                                        viewModel.selectDate(ev.date)
                                        navController.navigate(SanatanRoutes.detailRoute(ev.date))
                                    }
                                }
                            )
                        }

                        composable(SanatanRoutes.VRAT) {
                            VratFestivalsScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onSelectDateDetail = { d ->
                                    viewModel.selectDate(d)
                                    navController.navigate(SanatanRoutes.detailRoute(d))
                                },
                                onToggleFavorite = { d, en, hi ->
                                    viewModel.toggleFavoriteDate(d, en, hi)
                                },
                                onOpenEventVratDetail = { ev ->
                                    val detail = ev.vratDetail
                                    if (detail != null) {
                                        activeVratSheetEvent = detail to ev
                                    } else {
                                        viewModel.selectDate(ev.date)
                                        navController.navigate(SanatanRoutes.detailRoute(ev.date))
                                    }
                                },
                                onOpenWeeklyVratDetail = { weekly ->
                                    activeVratSheetEvent = weekly to null
                                }
                            )
                        }

                        composable(SanatanRoutes.MUHURAT) {
                            MuhuratScreen(
                                uiState = uiState,
                                onSelectCategory = viewModel::selectMuhuratCategory,
                                onSelectDateDetail = { d ->
                                    viewModel.selectDate(d)
                                    navController.navigate(SanatanRoutes.detailRoute(d))
                                },
                                onToggleFavorite = { d, en, hi ->
                                    viewModel.toggleFavoriteDate(d, en, hi)
                                }
                            )
                        }

                        composable(SanatanRoutes.SETTINGS) {
                            SettingsScreen(
                                uiState = uiState,
                                onSetLanguage = viewModel::setLanguage,
                                onSetCalendarSystem = viewModel::setCalendarSystem,
                                onSetTradition = viewModel::setTradition,
                                onSetThemeMode = viewModel::setThemeMode,
                                onOpenCityPicker = { showCityDialog = true },
                                onUseGpsLocation = viewModel::setCustomGpsLocation,
                                onUpdateNotifications = viewModel::updateNotificationSettings,
                                onSendTestNotification = viewModel::sendTestNotification,
                                onRefreshYearlyData = viewModel::verifyAndRefreshYearlyData,
                                onImportYearlyJson = viewModel::importYearlyDataPack,
                                onOpenFavoriteDate = { d ->
                                    viewModel.selectDate(d)
                                    navController.navigate(SanatanRoutes.detailRoute(d))
                                },
                                onRemoveFavorite = viewModel::removeFavorite
                            )
                        }

                        composable(
                            route = SanatanRoutes.PANCHANG_DETAIL,
                            arguments = listOf(navArgument("epochDay") { type = NavType.LongType })
                        ) { entry ->
                            val epochDay = entry.arguments?.getLong("epochDay") ?: uiState.today.toEpochDay()
                            val date = SanatanDate.fromEpochDay(epochDay)
                            PanchangDetailScreen(
                                date = date,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { d, en, hi ->
                                    viewModel.toggleFavoriteDate(d, en, hi)
                                },
                                onOpenEventVratDetail = { ev ->
                                    ev.vratDetail?.let { activeVratSheetEvent = it to ev }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Vrat Katha, Puja Vidhi, Fasting Rules & Parana Modal Sheet
        activeVratSheetEvent?.let { (vratDetail, calEvent) ->
            val context = LocalContext.current
            ModalBottomSheet(
                onDismissRequest = { activeVratSheetEvent = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = vratDetail.title.get(lang),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (calEvent != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${if (isHindi(lang)) "व्रत तिथि" else "Fasting Date"}: ${formatDisplayDate(calEvent.date, lang)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                calEvent.paranaTime?.let { parana ->
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${if (isHindi(lang)) "पारण समय (अगले दिन)" else "Parana Time (Next Day)"}: ${parana.get(lang)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                calEvent.muhuratTime?.let { muh ->
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${if (isHindi(lang)) "पूजा / अर्घ्य मुहूर्त" else "Puja / Arghya Muhurat"}: ${muh.get(lang)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }

                    VratSectionBlock(
                        heading = if (isHindi(lang)) "व्रत नियम" else "Fasting Rules",
                        body = vratDetail.fastingRules.get(lang)
                    )
                    VratSectionBlock(
                        heading = if (isHindi(lang)) "पूजा विधि" else "Puja Vidhi",
                        body = vratDetail.pujaVidhi.get(lang)
                    )
                    VratSectionBlock(
                        heading = if (isHindi(lang)) "व्रत कथा" else "Vrat Katha",
                        body = vratDetail.vratKatha.get(lang)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (calEvent != null) {
                            OutlinedButton(
                                onClick = {
                                    val evDate = calEvent.date
                                    activeVratSheetEvent = null
                                    viewModel.selectDate(evDate)
                                    navController.navigate(SanatanRoutes.detailRoute(evDate))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(if (isHindi(lang)) "दिन का पंचांग" else "Day Panchang")
                            }
                        }
                        Button(
                            onClick = {
                                val text = buildString {
                                    append("🕉️ *${vratDetail.title.get(lang)}*\n")
                                    if (calEvent != null) {
                                        append("${formatDisplayDate(calEvent.date, lang)}\n")
                                        calEvent.paranaTime?.let {
                                            append("Parana: ${it.get(lang)}\n")
                                        }
                                    }
                                    append("\n${vratDetail.fastingRules.get(lang)}")
                                }
                                ShareAndLocationHelper.shareOnWhatsAppOrChooser(context, text)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi(lang)) "व्हाट्सएप शेयर" else "Share")
                        }
                    }
                }
            }
        }

        // City Selection Dialog
        if (showCityDialog) {
            CitySelectionDialog(
                cities = IndianCities.all,
                selectedCityId = prefs.cityId,
                language = lang,
                onSelectCity = { city ->
                    viewModel.selectCity(city.id)
                    showCityDialog = false
                },
                onDismiss = { showCityDialog = false }
            )
        }
    }
}

@Composable
private fun VratSectionBlock(heading: String, body: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = heading,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CitySelectionDialog(
    cities: List<CityLocation>,
    selectedCityId: String,
    language: AppLanguage,
    onSelectCity: (CityLocation) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(cities, query) {
        val q = query.trim()
        if (q.isEmpty()) cities
        else cities.filter {
            it.nameEn.contains(q, ignoreCase = true) ||
                it.nameHi.contains(q, ignoreCase = true) ||
                it.stateEn.contains(q, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isHindi(language)) "शहर चुनें (Location)" else "Select City for Panchang")
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(if (isHindi(language)) "शहर खोजें..." else "Search city...")
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(filtered, key = { it.id }) { city ->
                        val isSelected = city.id == selectedCityId
                        Surface(
                            onClick = { onSelectCity(city) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .testTag("city_item_${city.id}")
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
                                        text = city.displayName(language),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${"%.2f".format(city.latitude)}°N, ${"%.2f".format(city.longitude)}°E",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi(language)) "बंद करें" else "Close")
            }
        }
    )
}

private fun isHindi(language: AppLanguage): Boolean = language == AppLanguage.HINDI
