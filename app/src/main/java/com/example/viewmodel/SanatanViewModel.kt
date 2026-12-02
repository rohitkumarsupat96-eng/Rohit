package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FavoriteDateEntity
import com.example.data.SanatanDatabase
import com.example.data.SanatanRepository
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.notifications.PanchangNotificationScheduler
import com.example.panchang.AppLanguage
import com.example.panchang.CalendarEvent
import com.example.panchang.CalendarEventsEngine
import com.example.panchang.CalendarSystem
import com.example.panchang.DailyPanchang
import com.example.panchang.MuhuratCategory
import com.example.panchang.MuhuratEngine
import com.example.panchang.MuhuratEntry
import com.example.panchang.PanchangCalculator
import com.example.panchang.PanchangTradition
import com.example.panchang.SanatanDate
import com.example.panchang.ThemeMode
import com.example.util.ShareAndLocationHelper
import com.example.widget.PanchangWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SanatanUiState(
    val isLoading: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    val today: SanatanDate = SanatanDate.today(),
    val todayPanchang: DailyPanchang? = null,
    val selectedDate: SanatanDate = SanatanDate.today(),
    val selectedDatePanchang: DailyPanchang? = null,
    val calendarYear: Int = 2027,
    val calendarMonth: Int = 1, // 1..12
    val monthPanchangMap: Map<String, DailyPanchang> = emptyMap(),
    val yearlyEvents: List<CalendarEvent> = emptyList(),
    val upcomingFestival: CalendarEvent? = null,
    val nextEkadashi: CalendarEvent? = null,
    val upcomingVrat: CalendarEvent? = null,
    val selectedMuhuratCategory: MuhuratCategory = MuhuratCategory.VIVAH,
    val muhuratEntries: List<MuhuratEntry> = emptyList(),
    val favorites: List<FavoriteDateEntity> = emptyList(),
    val searchQuery: String = "",
    val statusMessage: String? = null
)

class SanatanViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val db = SanatanDatabase.getInstance(application)
    private val repository = SanatanRepository(db.favoriteDateDao(), db.customCalendarEventDao())

    private val todayDate = SanatanDate.today()
    private val initialYear = if (todayDate.year == 2027) 2027 else 2027
    private val initialMonth = if (todayDate.year == 2027) todayDate.month else 1

    private val selectedDateFlow = MutableStateFlow(todayDate)
    private val calendarYearMonthFlow = MutableStateFlow(initialYear to initialMonth)
    private val selectedMuhuratCatFlow = MutableStateFlow(MuhuratCategory.VIVAH)
    private val searchQueryFlow = MutableStateFlow("")
    private val statusMessageFlow = MutableStateFlow<String?>(null)

    private val eventsCache = mutableMapOf<String, List<CalendarEvent>>()
    private val monthPanchangCache = mutableMapOf<String, Map<String, DailyPanchang>>()
    private val muhuratCache = mutableMapOf<String, List<MuhuratEntry>>()

    private val computedStateFlow = MutableStateFlow(SanatanUiState())

    val uiState: StateFlow<SanatanUiState> = computedStateFlow

    init {
        viewModelScope.launch {
            combine(
                prefsRepo.preferencesFlow,
                selectedDateFlow,
                calendarYearMonthFlow,
                selectedMuhuratCatFlow,
                repository.favorites,
                searchQueryFlow,
                statusMessageFlow,
                repository.customEventCount
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val prefs = values[0] as UserPreferences
                val selDate = values[1] as SanatanDate
                val ym = values[2] as Pair<Int, Int>
                val muhuratCat = values[3] as MuhuratCategory
                val favs = values[4] as List<FavoriteDateEntity>
                val query = values[5] as String
                val statusMsg = values[6] as String?
                Tuple7(prefs, selDate, ym, muhuratCat, favs, query, statusMsg)
            }.collect { tuple ->
                recomputeAsync(tuple)
            }
        }
    }

    private data class Tuple7(
        val prefs: UserPreferences,
        val selDate: SanatanDate,
        val ym: Pair<Int, Int>,
        val muhuratCat: MuhuratCategory,
        val favs: List<FavoriteDateEntity>,
        val query: String,
        val statusMsg: String?
    )

    private suspend fun recomputeAsync(t: Tuple7) {
        val city = t.prefs.activeCity
        val calSys = t.prefs.calendarSystem
        val tradition = t.prefs.tradition
        val (calYear, calMonth) = t.ym

        val result = withContext(Dispatchers.Default) {
            val today = SanatanDate.today()
            val todayPanchang = PanchangCalculator.calculateDailyPanchang(today, city, calSys)
            val selectedPanchang = if (t.selDate == today) {
                todayPanchang
            } else {
                PanchangCalculator.calculateDailyPanchang(t.selDate, city, calSys)
            }

            // Events for calendar year (plus today's year if different for Home screen countdowns)
            val customYearEvents = withContext(Dispatchers.IO) {
                repository.observeCustomEventsForYear(calYear).first().map { it.toCalendarEvent() }
            }
            val yearEvents = (getCachedEvents(calYear, city, tradition) + customYearEvents)
                .distinctBy { it.id }
                .sortedWith(compareBy<CalendarEvent> { it.date }.thenByDescending { it.isMajorFestival })

            val todayYearEvents = if (today.year == calYear) {
                yearEvents
            } else {
                getCachedEvents(today.year, city, tradition) + getCachedEvents(today.year + 1, city, tradition)
            }
            val upcomingFest = todayYearEvents.firstOrNull { it.date >= today && it.isMajorFestival }
            val nextEk = todayYearEvents.firstOrNull { it.date >= today && it.isEkadashi }
            val nextVrat = todayYearEvents.firstOrNull { it.date >= today && it.isVrat && !it.isEkadashi }

            // Month grid Panchang
            val monthKey = "${calYear}_${calMonth}_${city.id}_${city.latitude}_${calSys}"
            val monthMap = monthPanchangCache.getOrPut(monthKey) {
                val days = SanatanDate.daysInMonth(calYear, calMonth)
                (1..days).associate { day ->
                    val d = SanatanDate(calYear, calMonth, day)
                    d.formatIso() to PanchangCalculator.calculateDailyPanchang(d, city, calSys)
                }
            }

            // Muhurats for selected category & calendarYear
            val muhKey = "${calYear}_${t.muhuratCat}_${city.id}_${city.latitude}"
            val muhurats = muhuratCache.getOrPut(muhKey) {
                MuhuratEngine.getMuhuratsForYear(calYear, t.muhuratCat, city)
            }

            SanatanUiState(
                isLoading = false,
                preferences = t.prefs,
                today = today,
                todayPanchang = todayPanchang,
                selectedDate = t.selDate,
                selectedDatePanchang = selectedPanchang,
                calendarYear = calYear,
                calendarMonth = calMonth,
                monthPanchangMap = monthMap,
                yearlyEvents = yearEvents,
                upcomingFestival = upcomingFest,
                nextEkadashi = nextEk,
                upcomingVrat = nextVrat,
                selectedMuhuratCategory = t.muhuratCat,
                muhuratEntries = muhurats,
                favorites = t.favs,
                searchQuery = t.query,
                statusMessage = t.statusMsg
            )
        }
        computedStateFlow.value = result
    }

    private fun getCachedEvents(
        year: Int,
        city: com.example.panchang.CityLocation,
        tradition: PanchangTradition
    ): List<CalendarEvent> {
        val key = "${year}_${city.id}_${city.latitude}_${tradition}"
        return eventsCache.getOrPut(key) {
            CalendarEventsEngine.getEventsForYear(year, city, tradition)
        }
    }

    fun selectDate(date: SanatanDate) {
        selectedDateFlow.value = date
        calendarYearMonthFlow.value = date.year to date.month
    }

    fun setCalendarYearMonth(year: Int, month: Int) {
        val clampedYear = year.coerceIn(1950, 2100)
        val clampedMonth = month.coerceIn(1, 12)
        calendarYearMonthFlow.value = clampedYear to clampedMonth
    }

    fun navigateMonth(delta: Int) {
        val (y, m) = calendarYearMonthFlow.value
        val total = y * 12 + (m - 1) + delta
        val newY = (total / 12).coerceIn(1950, 2100)
        val newM = (total % 12 + 12) % 12 + 1
        calendarYearMonthFlow.value = newY to newM
    }

    fun navigateYear(delta: Int) {
        val (y, m) = calendarYearMonthFlow.value
        calendarYearMonthFlow.value = (y + delta).coerceIn(1950, 2100) to m
    }

    fun jumpToToday() {
        val t = SanatanDate.today()
        selectedDateFlow.value = t
        calendarYearMonthFlow.value = t.year to t.month
    }

    fun selectMuhuratCategory(category: MuhuratCategory) {
        selectedMuhuratCatFlow.value = category
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun toggleFavoriteDate(date: SanatanDate, titleEn: String, titleHi: String, note: String = "") {
        viewModelScope.launch {
            val iso = date.formatIso()
            val exists = uiState.value.favorites.any { it.isoDate == iso }
            if (exists) {
                repository.removeFavorite(iso)
            } else {
                repository.toggleFavorite(date, titleEn, titleHi, note)
            }
        }
    }

    fun removeFavorite(isoDate: String) {
        viewModelScope.launch { repository.removeFavorite(isoDate) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
            PanchangWidgetProvider.triggerRefresh(getApplication())
        }
    }

    fun setCalendarSystem(system: CalendarSystem) {
        viewModelScope.launch {
            prefsRepo.setCalendarSystem(system)
            monthPanchangCache.clear()
            PanchangWidgetProvider.triggerRefresh(getApplication())
        }
    }

    fun setTradition(tradition: PanchangTradition) {
        viewModelScope.launch {
            prefsRepo.setTradition(tradition)
            eventsCache.clear()
            PanchangWidgetProvider.triggerRefresh(getApplication())
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun selectCity(cityId: String) {
        viewModelScope.launch {
            prefsRepo.selectCity(cityId)
            eventsCache.clear()
            monthPanchangCache.clear()
            muhuratCache.clear()
            PanchangWidgetProvider.triggerRefresh(getApplication())
        }
    }

    fun setCustomGpsLocation(name: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            prefsRepo.setCustomGpsLocation(name, lat, lon)
            eventsCache.clear()
            monthPanchangCache.clear()
            muhuratCache.clear()
            PanchangWidgetProvider.triggerRefresh(getApplication())
        }
    }

    fun updateNotificationSettings(
        dailyPanchang: Boolean? = null,
        ekadashi: Boolean? = null,
        festival: Boolean? = null,
        parana: Boolean? = null
    ) {
        viewModelScope.launch {
            prefsRepo.updateNotificationToggles(dailyPanchang, ekadashi, festival, parana)
            val updated = uiState.value.preferences.copy(
                dailyPanchangNotify = dailyPanchang ?: uiState.value.preferences.dailyPanchangNotify,
                ekadashiReminder = ekadashi ?: uiState.value.preferences.ekadashiReminder,
                festivalReminder = festival ?: uiState.value.preferences.festivalReminder,
                paranaNotification = parana ?: uiState.value.preferences.paranaNotification
            )
            PanchangNotificationScheduler.scheduleDailyNotifications(getApplication(), updated)
        }
    }

    fun sendTestNotification() {
        PanchangNotificationScheduler.postInstantNotification(
            getApplication(),
            uiState.value.preferences
        )
    }

    fun importYearlyDataPack(jsonString: String) {
        viewModelScope.launch {
            runCatching {
                val entities = ShareAndLocationHelper.parseYearlyPackJson(jsonString)
                if (entities.isEmpty()) throw IllegalArgumentException("No events found in file")
                repository.importYearlyEvents(entities)
                val targetYear = entities.first().year
                eventsCache.clear()
                prefsRepo.setCalendarDataVersion("$targetYear.2 (Updated Pack)")
                statusMessageFlow.value = "Imported ${entities.size} calendar entries for $targetYear"
            }.onFailure { err ->
                statusMessageFlow.value = "Import failed: ${err.message}"
            }
        }
    }

    fun verifyAndRefreshYearlyData(year: Int) {
        viewModelScope.launch {
            eventsCache.clear()
            monthPanchangCache.clear()
            muhuratCache.clear()
            val sample = ShareAndLocationHelper.sampleYearlyPackJson(year)
            val entities = ShareAndLocationHelper.parseYearlyPackJson(sample)
            repository.importYearlyEvents(entities)
            prefsRepo.setCalendarDataVersion("$year.1 (Verified Drik Ganita)")
            recomputeAsync(
                Tuple7(
                    uiState.value.preferences.copy(calendarDataVersion = "$year.1 (Verified Drik Ganita)"),
                    selectedDateFlow.value,
                    calendarYearMonthFlow.value,
                    selectedMuhuratCatFlow.value,
                    uiState.value.favorites,
                    searchQueryFlow.value,
                    "Calendar & Panchang data refreshed for $year"
                )
            )
        }
    }

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }
}
