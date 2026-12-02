package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.panchang.AppLanguage
import com.example.panchang.CalendarEventsEngine
import com.example.panchang.PanchangCalculator
import com.example.panchang.SanatanDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

object PanchangNotificationScheduler {
    const val CHANNEL_PANCHANG = "sanatan_daily_panchang"
    const val CHANNEL_VRAT_FESTIVAL = "sanatan_vrat_festival"
    const val EXTRA_NOTIFY_TYPE = "notify_type"
    const val TYPE_DAILY = "daily"

    private const val DAILY_REQUEST_CODE = 1001

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val daily = NotificationChannel(
                CHANNEL_PANCHANG,
                "Daily Panchang",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily sunrise, Tithi, Nakshatra, and Rahu Kaal alerts"
            }
            val alerts = NotificationChannel(
                CHANNEL_VRAT_FESTIVAL,
                "Ekadashi, Festival & Parana Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for Ekadashi fasts, Parana timings, and major Hindu festivals"
            }
            nm.createNotificationChannel(daily)
            nm.createNotificationChannel(alerts)
        }
    }

    fun scheduleDailyNotifications(context: Context, prefs: UserPreferences) {
        createChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PanchangAlarmReceiver::class.java).apply {
            putExtra(EXTRA_NOTIFY_TYPE, TYPE_DAILY)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            DAILY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val anyEnabled = prefs.dailyPanchangNotify || prefs.ekadashiReminder ||
            prefs.festivalReminder || prefs.paranaNotification

        if (!anyEnabled) {
            alarmManager.cancel(pi)
            return
        }

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            set(Calendar.HOUR_OF_DAY, 6)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    fun postInstantNotification(context: Context, prefs: UserPreferences) {
        createChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }
        val today = SanatanDate.today()
        val city = prefs.activeCity
        val lang = prefs.language
        val panchang = PanchangCalculator.calculateDailyPanchang(today, city, prefs.calendarSystem)
        val events = CalendarEventsEngine.getEventsForYear(today.year, city, prefs.tradition)
        val todayEvents = events.filter { it.date == today }
        val tomorrowEvents = events.filter { it.date == today.plusDays(1) }
        val yesterdayEkadashi = events.firstOrNull { it.date == today.minusDays(1) && it.isEkadashi }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nm = NotificationManagerCompat.from(context)

        if (prefs.dailyPanchangNotify) {
            val title = if (lang == AppLanguage.HINDI) {
                "आज का पंचांग • ${panchang.hinduMonth.hi} ${panchang.tithi.name.hi}"
            } else {
                "Today's Panchang • ${panchang.hinduMonth.en} ${panchang.tithi.name.en}"
            }
            val body = if (lang == AppLanguage.HINDI) {
                "सूर्योदय: ${panchang.sunriseText} • नक्षत्र: ${panchang.nakshatra.name.hi} • राहु काल: ${panchang.rahuKaal}"
            } else {
                "Sunrise: ${panchang.sunriseText} • Nakshatra: ${panchang.nakshatra.name.en} • Rahu Kaal: ${panchang.rahuKaal}"
            }
            val notif = NotificationCompat.Builder(context, CHANNEL_PANCHANG)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(contentPi)
                .setAutoCancel(true)
                .build()
            nm.notify(2001, notif)
        }

        if (prefs.ekadashiReminder) {
            val ek = todayEvents.firstOrNull { it.isEkadashi } ?: tomorrowEvents.firstOrNull { it.isEkadashi }
            if (ek != null) {
                val isToday = ek.date == today
                val title = if (lang == AppLanguage.HINDI) {
                    if (isToday) "आज एकादशी व्रत: ${ek.title.hi}" else "कल एकादशी व्रत: ${ek.title.hi}"
                } else {
                    if (isToday) "Ekadashi Today: ${ek.title.en}" else "Ekadashi Tomorrow: ${ek.title.en}"
                }
                val body = ek.subtitle.get(lang)
                val notif = NotificationCompat.Builder(context, CHANNEL_VRAT_FESTIVAL)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setContentIntent(contentPi)
                    .setAutoCancel(true)
                    .build()
                nm.notify(2002, notif)
            }
        }

        if (prefs.paranaNotification && yesterdayEkadashi != null) {
            val parana = yesterdayEkadashi.paranaTime?.get(lang) ?: ""
            val title = if (lang == AppLanguage.HINDI) {
                "व्रत पारण समय: ${yesterdayEkadashi.title.hi}"
            } else {
                "Ekadashi Parana Today: ${yesterdayEkadashi.title.en}"
            }
            val body = if (lang == AppLanguage.HINDI) {
                "शुभ पारण मुहूर्त: $parana"
            } else {
                "Auspicious Parana Window: $parana"
            }
            val notif = NotificationCompat.Builder(context, CHANNEL_VRAT_FESTIVAL)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setContentIntent(contentPi)
                .setAutoCancel(true)
                .build()
            nm.notify(2003, notif)
        }

        if (prefs.festivalReminder) {
            val fest = todayEvents.firstOrNull { it.isMajorFestival }
                ?: tomorrowEvents.firstOrNull { it.isMajorFestival }
            if (fest != null) {
                val isToday = fest.date == today
                val title = if (lang == AppLanguage.HINDI) {
                    if (isToday) "शुभ पर्व: ${fest.title.hi}" else "आगामी पर्व: ${fest.title.hi}"
                } else {
                    if (isToday) "Festival Today: ${fest.title.en}" else "Festival Tomorrow: ${fest.title.en}"
                }
                val notif = NotificationCompat.Builder(context, CHANNEL_VRAT_FESTIVAL)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(fest.subtitle.get(lang))
                    .setContentIntent(contentPi)
                    .setAutoCancel(true)
                    .build()
                nm.notify(2004, notif)
            }
        }
    }
}

class PanchangAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesRepository(context).preferencesFlow.first()
                if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
                    PanchangNotificationScheduler.scheduleDailyNotifications(context, prefs)
                } else {
                    PanchangNotificationScheduler.postInstantNotification(context, prefs)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
