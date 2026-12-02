package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.panchang.AppLanguage
import com.example.panchang.CalendarSystem
import com.example.panchang.CityLocation
import com.example.panchang.IndianCities
import com.example.panchang.PanchangTradition
import com.example.panchang.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sanatan_prefs")

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val calendarSystem: CalendarSystem = CalendarSystem.PURNIMANTA,
    val tradition: PanchangTradition = PanchangTradition.SMARTA,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val cityId: String = IndianCities.defaultCity.id,
    val useCustomGps: Boolean = false,
    val customLat: Double = IndianCities.defaultCity.latitude,
    val customLon: Double = IndianCities.defaultCity.longitude,
    val customCityName: String = "Current Location",
    val dailyPanchangNotify: Boolean = true,
    val ekadashiReminder: Boolean = true,
    val festivalReminder: Boolean = true,
    val paranaNotification: Boolean = true,
    val calendarDataVersion: String = "2027.1 (Drik Ganita)"
) {
    val activeCity: CityLocation
        get() = if (useCustomGps) {
            CityLocation(
                id = "custom_gps",
                nameEn = customCityName,
                nameHi = customCityName,
                stateEn = "GPS Coordinates",
                stateHi = "जीपीएस स्थान",
                latitude = customLat,
                longitude = customLon
            )
        } else {
            IndianCities.findById(cityId)
        }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val CALENDAR_SYSTEM = stringPreferencesKey("calendar_system")
        val TRADITION = stringPreferencesKey("tradition")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CITY_ID = stringPreferencesKey("city_id")
        val USE_CUSTOM_GPS = booleanPreferencesKey("use_custom_gps")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LON = doublePreferencesKey("custom_lon")
        val CUSTOM_CITY_NAME = stringPreferencesKey("custom_city_name")
        val DAILY_PANCHANG_NOTIFY = booleanPreferencesKey("daily_panchang_notify")
        val EKADASHI_REMINDER = booleanPreferencesKey("ekadashi_reminder")
        val FESTIVAL_REMINDER = booleanPreferencesKey("festival_reminder")
        val PARANA_NOTIFICATION = booleanPreferencesKey("parana_notification")
        val DATA_VERSION = stringPreferencesKey("calendar_data_version")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.ENGLISH,
            calendarSystem = prefs[Keys.CALENDAR_SYSTEM]?.let { runCatching { CalendarSystem.valueOf(it) }.getOrNull() }
                ?: CalendarSystem.PURNIMANTA,
            tradition = prefs[Keys.TRADITION]?.let { runCatching { PanchangTradition.valueOf(it) }.getOrNull() }
                ?: PanchangTradition.SMARTA,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.LIGHT,
            cityId = prefs[Keys.CITY_ID] ?: IndianCities.defaultCity.id,
            useCustomGps = prefs[Keys.USE_CUSTOM_GPS] ?: false,
            customLat = prefs[Keys.CUSTOM_LAT] ?: IndianCities.defaultCity.latitude,
            customLon = prefs[Keys.CUSTOM_LON] ?: IndianCities.defaultCity.longitude,
            customCityName = prefs[Keys.CUSTOM_CITY_NAME] ?: "Current Location",
            dailyPanchangNotify = prefs[Keys.DAILY_PANCHANG_NOTIFY] ?: true,
            ekadashiReminder = prefs[Keys.EKADASHI_REMINDER] ?: true,
            festivalReminder = prefs[Keys.FESTIVAL_REMINDER] ?: true,
            paranaNotification = prefs[Keys.PARANA_NOTIFICATION] ?: true,
            calendarDataVersion = prefs[Keys.DATA_VERSION] ?: "2027.1 (Drik Ganita)"
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setCalendarSystem(system: CalendarSystem) {
        context.dataStore.edit { it[Keys.CALENDAR_SYSTEM] = system.name }
    }

    suspend fun setTradition(tradition: PanchangTradition) {
        context.dataStore.edit { it[Keys.TRADITION] = tradition.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun selectCity(cityId: String) {
        context.dataStore.edit {
            it[Keys.CITY_ID] = cityId
            it[Keys.USE_CUSTOM_GPS] = false
        }
    }

    suspend fun setCustomGpsLocation(name: String, lat: Double, lon: Double) {
        context.dataStore.edit {
            it[Keys.USE_CUSTOM_GPS] = true
            it[Keys.CUSTOM_CITY_NAME] = name
            it[Keys.CUSTOM_LAT] = lat
            it[Keys.CUSTOM_LON] = lon
        }
    }

    suspend fun updateNotificationToggles(
        dailyPanchang: Boolean? = null,
        ekadashi: Boolean? = null,
        festival: Boolean? = null,
        parana: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            dailyPanchang?.let { prefs[Keys.DAILY_PANCHANG_NOTIFY] = it }
            ekadashi?.let { prefs[Keys.EKADASHI_REMINDER] = it }
            festival?.let { prefs[Keys.FESTIVAL_REMINDER] = it }
            parana?.let { prefs[Keys.PARANA_NOTIFICATION] = it }
        }
    }

    suspend fun setCalendarDataVersion(version: String) {
        context.dataStore.edit { it[Keys.DATA_VERSION] = version }
    }
}
