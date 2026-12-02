package com.example.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.example.data.CustomCalendarEventEntity
import com.example.panchang.AppLanguage
import com.example.panchang.CalendarEvent
import com.example.panchang.CityLocation
import com.example.panchang.DailyPanchang
import com.example.panchang.IndianCities
import com.example.panchang.PanchangNames
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object ShareAndLocationHelper {

    fun formatPanchangShareText(
        panchang: DailyPanchang,
        eventsToday: List<CalendarEvent>,
        language: AppLanguage
    ): String {
        val gMonth = PanchangNames.gregorianMonths[panchang.date.month - 1].get(language)
        val eventsLine = if (eventsToday.isNotEmpty()) {
            val joined = eventsToday.joinToString(", ") { it.title.get(language) }
            if (language == AppLanguage.HINDI) "\nपर्व / व्रत: $joined" else "\nFestival / Vrat: $joined"
        } else ""

        return if (language == AppLanguage.HINDI) {
            """
            🕉️ *सनातन हिन्दू पंचांग 2027*
            📅 ${panchang.date.day} $gMonth ${panchang.date.year} • ${panchang.vaar.hi}
            📍 स्थान: ${panchang.city.nameHi}
            
            🌙 *मास*: ${panchang.hinduMonth.hi} (${panchang.paksha.hi})
            📆 *विक्रम संवत*: ${panchang.vikramSamvat} | *शक संवत*: ${panchang.shakaSamvat}
            ✨ *तिथि*: ${panchang.tithi.name.hi} (${panchang.tithi.endTimeText.hi} तक)
            ⭐ *नक्षत्र*: ${panchang.nakshatra.name.hi} (${panchang.nakshatra.endTimeText.hi} तक)
            🧘 *योग*: ${panchang.yoga.name.hi} | *करण*: ${panchang.karana.name.hi}
            
            ☀️ सूर्योदय: ${panchang.sunriseText} | सूर्यास्त: ${panchang.sunsetText}
            ⚠️ राहु काल: ${panchang.rahuKaal}
            🌿 अभिजीत मुहूर्त: ${panchang.abhijitMuhurat.hi}$eventsLine
            
            — सनातन हिन्दू कैलेंडर 2027 (दृक् गणित)
            """.trimIndent()
        } else {
            """
            🕉️ *Sanatan Hindu Panchang 2027*
            📅 ${panchang.date.day} $gMonth ${panchang.date.year} • ${panchang.vaar.en}
            📍 City: ${panchang.city.nameEn}
            
            🌙 *Month*: ${panchang.hinduMonth.en} (${panchang.paksha.en})
            📆 *Vikram Samvat*: ${panchang.vikramSamvat} | *Shaka Samvat*: ${panchang.shakaSamvat}
            ✨ *Tithi*: ${panchang.tithi.name.en} (till ${panchang.tithi.endTimeText.en})
            ⭐ *Nakshatra*: ${panchang.nakshatra.name.en} (till ${panchang.nakshatra.endTimeText.en})
            🧘 *Yoga*: ${panchang.yoga.name.en} | *Karana*: ${panchang.karana.name.en}
            
            ☀️ Sunrise: ${panchang.sunriseText} | Sunset: ${panchang.sunsetText}
            ⚠️ Rahu Kaal: ${panchang.rahuKaal}
            🌿 Abhijit Muhurat: ${panchang.abhijitMuhurat.en}$eventsLine
            
            — Sanatan Hindu Calendar 2027 (Drik Ganita)
            """.trimIndent()
        }
    }

    fun shareOnWhatsAppOrChooser(context: Context, text: String, preferWhatsApp: Boolean = true) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            if (preferWhatsApp) {
                `package` = "com.whatsapp"
            }
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(fallback, "Share Panchang"))
        }
    }

    fun resolveLastKnownCoarseLocation(context: Context): Pair<Double, Double>? {
        val hasPerm = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER, LocationManager.GPS_PROVIDER)
        var best: Location? = null
        for (p in providers) {
            val loc = runCatching {
                if (lm.isProviderEnabled(p)) lm.getLastKnownLocation(p) else null
            }.getOrNull()
            if (loc != null && (best == null || loc.time > best.time)) {
                best = loc
            }
        }
        return best?.let { it.latitude to it.longitude }
    }

    fun findNearestCityName(lat: Double, lon: Double): CityLocation? {
        return IndianCities.all.minByOrNull { city ->
            haversineKm(lat, lon, city.latitude, city.longitude)
        }
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
        return r * 2.0 * atan2(sqrt(a), sqrt(1 - a))
    }

    fun parseYearlyPackJson(jsonStr: String): List<CustomCalendarEventEntity> {
        val root = JSONObject(jsonStr)
        val arr: JSONArray = root.optJSONArray("events") ?: return emptyList()
        val list = mutableListOf<CustomCalendarEventEntity>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val date = obj.getString("date")
            val year = obj.optInt("year", date.substring(0, 4).toIntOrNull() ?: 2027)
            list.add(
                CustomCalendarEventEntity(
                    id = obj.optString("id", "custom_${date}_$i"),
                    year = year,
                    isoDate = date,
                    titleEn = obj.getString("titleEn"),
                    titleHi = obj.optString("titleHi", obj.getString("titleEn")),
                    subtitleEn = obj.optString("subtitleEn", "Community / Regional Observance"),
                    subtitleHi = obj.optString("subtitleHi", "क्षेत्रीय / सामुदायिक पर्व"),
                    isVrat = obj.optBoolean("isVrat", false),
                    isMajorFestival = obj.optBoolean("isMajorFestival", false)
                )
            )
        }
        return list
    }

    fun sampleYearlyPackJson(year: Int): String = """
        {
          "version": "$year.2",
          "events": [
            {
              "id": "custom_pongal_mattupongal_$year",
              "year": $year,
              "date": "$year-01-16",
              "titleEn": "Mattu Pongal / Kanuma",
              "titleHi": "मट्टू पोंगल / कनुमा",
              "subtitleEn": "Regional harvest & cattle gratitude observance",
              "subtitleHi": "दक्षिण भारतीय पोंगल पर्व दिवस",
              "isVrat": false,
              "isMajorFestival": false
            }
          ]
        }
    """.trimIndent()
}
