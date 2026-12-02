package com.example

import com.example.panchang.CalendarEventsEngine
import com.example.panchang.CalendarSystem
import com.example.panchang.IndianCities
import com.example.panchang.MuhuratCategory
import com.example.panchang.MuhuratEngine
import com.example.panchang.PanchangCalculator
import com.example.panchang.PanchangTradition
import com.example.panchang.SanatanDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PanchangEngineTest {

    @Test
    fun `sunrise differs between eastern Kolkata and western Mumbai`() {
        val date = SanatanDate(2027, 3, 21)
        val kolkata = IndianCities.findById("kolkata")
        val mumbai = IndianCities.findById("mumbai")
        val pKol = PanchangCalculator.calculateDailyPanchang(date, kolkata)
        val pMum = PanchangCalculator.calculateDailyPanchang(date, mumbai)
        assertTrue(pKol.sunriseHours < pMum.sunriseHours - 0.8)
    }

    @Test
    fun `purnimanta and amanta differ during krishna paksha`() {
        val date = SanatanDate(2026, 12, 2)
        val delhi = IndianCities.defaultCity
        val purnimanta = PanchangCalculator.calculateDailyPanchang(date, delhi, CalendarSystem.PURNIMANTA)
        val amanta = PanchangCalculator.calculateDailyPanchang(date, delhi, CalendarSystem.AMANTA)
        assertTrue(!purnimanta.isShuklaPaksha)
        assertNotEquals(purnimanta.hinduMonthIndex, amanta.hinduMonthIndex)
    }

    @Test
    fun `2027 generates 24+ ekadashis and accurate major hindu festivals`() {
        val events2027 = CalendarEventsEngine.getEventsForYear(
            2027, IndianCities.defaultCity, PanchangTradition.SMARTA
        )
        val ekadashis = events2027.filter { it.isEkadashi }
        assertTrue("Expected >= 24 Ekadashis in 2027, got ${ekadashis.size}", ekadashis.size >= 24)

        val titles = events2027.map { it.title.en }
        assertTrue(titles.any { it.contains("Makar Sankranti") })
        assertTrue(titles.any { it.contains("Maha Shivratri") })
        assertTrue(titles.any { it.contains("Holi") })
        assertTrue(titles.any { it.contains("Ram Navami") })
        assertTrue(titles.any { it.contains("Janmashtami") })
        assertTrue(titles.any { it.contains("Ganesh Chaturthi") })
        assertTrue(titles.any { it.contains("Dussehra") })
        assertTrue(titles.any { it.contains("Diwali") })
        assertTrue(titles.any { it.contains("Chhath Puja") })

        val diwali = events2027.first { it.title.en.contains("Diwali (Lakshmi Puja)") }
        assertEquals(2027, diwali.date.year)
        assertEquals(10, diwali.date.month)
        assertTrue("Diwali 2027 day was ${diwali.date.day}", diwali.date.day in 28..30)

        val makar = events2027.first { it.title.en.contains("Makar Sankranti") }
        assertEquals(1, makar.date.month)
        assertTrue(makar.date.day in 14..15)
    }

    @Test
    fun `2026 detects Adhik Jyeshtha Maas Ekadashis`() {
        val events2026 = CalendarEventsEngine.getEventsForYear(
            2026, IndianCities.defaultCity, PanchangTradition.SMARTA
        )
        val ekadashis = events2026.filter { it.isEkadashi }
        assertTrue("Expected 24 Ekadashis in 2026, got ${ekadashis.size}", ekadashis.size >= 24)
        assertTrue(
            "Expected Padmini/Parama Adhik Ekadashi in 2026, got: ${ekadashis.map { it.title.en }}",
            ekadashis.any { it.title.en.contains("Padmini") || it.title.en.contains("Parama") }
        )
    }

    @Test
    fun `vaishnava tradition adjusts dashami-viddha ekadashi when applicable`() {
        val smarta = CalendarEventsEngine.getEventsForYear(2027, IndianCities.defaultCity, PanchangTradition.SMARTA)
            .filter { it.isEkadashi }.map { it.date }
        val vaishnava = CalendarEventsEngine.getEventsForYear(2027, IndianCities.defaultCity, PanchangTradition.VAISHNAVA)
            .filter { it.isEkadashi }.map { it.date }
        assertTrue(smarta.size >= 24 && vaishnava.size >= 24)
        assertNotEquals(smarta, vaishnava)
    }

    @Test
    fun `muhurat engine generates valid dates across all 8 categories for 2027`() {
        MuhuratCategory.entries.forEach { cat ->
            val list = MuhuratEngine.getMuhuratsForYear(2027, cat, IndianCities.defaultCity)
            assertTrue("Expected auspicious Muhurat dates for $cat in 2027", list.isNotEmpty())
        }
    }
}
