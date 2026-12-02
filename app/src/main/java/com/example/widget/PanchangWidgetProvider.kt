package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.UserPreferencesRepository
import com.example.panchang.AppLanguage
import com.example.panchang.CalendarEventsEngine
import com.example.panchang.PanchangCalculator
import com.example.panchang.PanchangNames
import com.example.panchang.SanatanDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PanchangWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgetsNow(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun triggerRefresh(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, PanchangWidgetProvider::class.java))
                if (ids.isNotEmpty()) {
                    updateWidgetsNow(context, mgr, ids)
                }
            }
        }

        private suspend fun updateWidgetsNow(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val prefs = UserPreferencesRepository(context).preferencesFlow.first()
            val lang = prefs.language
            val today = SanatanDate.today()
            val city = prefs.activeCity
            val panchang = PanchangCalculator.calculateDailyPanchang(today, city, prefs.calendarSystem)
            val upcoming = CalendarEventsEngine.getEventsForYear(today.year, city, prefs.tradition)
                .firstOrNull { it.date >= today && (it.isMajorFestival || it.isEkadashi) }

            val monthName = PanchangNames.gregorianMonths[today.month - 1].get(lang)
            val dateLine = "${today.day} $monthName ${today.year} • ${panchang.vaar.get(lang)}"
            val tithiLine = if (lang == AppLanguage.HINDI) {
                "${panchang.hinduMonth.hi} ${panchang.paksha.hi} • ${panchang.tithi.name.hi}"
            } else {
                "${panchang.hinduMonth.en} ${panchang.paksha.en} • ${panchang.tithi.name.en}"
            }
            val sunLine = if (lang == AppLanguage.HINDI) {
                "सूर्योदय ${panchang.sunriseText}  |  राहु ${panchang.rahuKaal}"
            } else {
                "Sun ${panchang.sunriseText}  |  Rahu ${panchang.rahuKaal}"
            }
            val nextLine = upcoming?.let {
                val days = today.daysUntil(it.date)
                val suffix = if (days == 0) {
                    if (lang == AppLanguage.HINDI) "आज" else "Today"
                } else {
                    if (lang == AppLanguage.HINDI) "$days दिन में" else "In $days d"
                }
                "${it.title.get(lang)} ($suffix)"
            } ?: city.shortName(lang)

            val launchIntent = Intent(context, MainActivity::class.java)
            val pi = PendingIntent.getActivity(
                context, 0, launchIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_panchang).apply {
                    setTextViewText(R.id.widget_date, dateLine)
                    setTextViewText(R.id.widget_tithi, tithiLine)
                    setTextViewText(R.id.widget_sun_rahu, sunLine)
                    setTextViewText(R.id.widget_upcoming, nextLine)
                    setOnClickPendingIntent(R.id.widget_root, pi)
                }
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
