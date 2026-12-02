package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.panchang.BilingualText
import com.example.panchang.CalendarEvent
import com.example.panchang.EventCategory
import com.example.panchang.SanatanDate
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorite_dates")
data class FavoriteDateEntity(
    @PrimaryKey val isoDate: String, // yyyy-MM-dd
    val epochDay: Long,
    val titleEn: String,
    val titleHi: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_calendar_events")
data class CustomCalendarEventEntity(
    @PrimaryKey val id: String,
    val year: Int,
    val isoDate: String,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val isVrat: Boolean,
    val isMajorFestival: Boolean
) {
    fun toCalendarEvent(): CalendarEvent {
        val parts = isoDate.split("-")
        val d = if (parts.size == 3) {
            SanatanDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
        } else {
            SanatanDate.today()
        }
        return CalendarEvent(
            id = id,
            date = d,
            title = BilingualText(titleEn, titleHi),
            subtitle = BilingualText(subtitleEn, subtitleHi),
            category = if (isVrat) EventCategory.SPECIAL_VRAT else EventCategory.FESTIVAL,
            isVrat = isVrat,
            isMajorFestival = isMajorFestival
        )
    }
}

@Dao
interface FavoriteDateDao {
    @Query("SELECT * FROM favorite_dates ORDER BY epochDay ASC")
    fun observeAllFavorites(): Flow<List<FavoriteDateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(favorite: FavoriteDateEntity)

    @Query("DELETE FROM favorite_dates WHERE isoDate = :isoDate")
    suspend fun deleteByIsoDate(isoDate: String)
}

@Dao
interface CustomCalendarEventDao {
    @Query("SELECT * FROM custom_calendar_events WHERE year = :year ORDER BY isoDate ASC")
    fun observeEventsForYear(year: Int): Flow<List<CustomCalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(events: List<CustomCalendarEventEntity>)

    @Query("DELETE FROM custom_calendar_events WHERE year = :year")
    suspend fun deleteYearEvents(year: Int)

    @Query("SELECT COUNT(*) FROM custom_calendar_events")
    fun observeCustomEventCount(): Flow<Int>
}

@Database(
    entities = [FavoriteDateEntity::class, CustomCalendarEventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SanatanDatabase : RoomDatabase() {
    abstract fun favoriteDateDao(): FavoriteDateDao
    abstract fun customCalendarEventDao(): CustomCalendarEventDao

    companion object {
        @Volatile
        private var INSTANCE: SanatanDatabase? = null

        fun getInstance(context: Context): SanatanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SanatanDatabase::class.java,
                    "sanatan_calendar.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class SanatanRepository(
    private val favoriteDao: FavoriteDateDao,
    private val customEventDao: CustomCalendarEventDao
) {
    val favorites: Flow<List<FavoriteDateEntity>> = favoriteDao.observeAllFavorites()
    val customEventCount: Flow<Int> = customEventDao.observeCustomEventCount()

    fun observeCustomEventsForYear(year: Int): Flow<List<CustomCalendarEventEntity>> =
        customEventDao.observeEventsForYear(year)

    suspend fun toggleFavorite(date: SanatanDate, titleEn: String, titleHi: String, note: String = "") {
        favoriteDao.upsertFavorite(
            FavoriteDateEntity(
                isoDate = date.formatIso(),
                epochDay = date.toEpochDay(),
                titleEn = titleEn,
                titleHi = titleHi,
                note = note
            )
        )
    }

    suspend fun removeFavorite(isoDate: String) {
        favoriteDao.deleteByIsoDate(isoDate)
    }

    suspend fun importYearlyEvents(events: List<CustomCalendarEventEntity>) {
        customEventDao.upsertAll(events)
    }

    suspend fun clearCustomYear(year: Int) {
        customEventDao.deleteYearEvents(year)
    }
}
