package com.example

import com.example.panchang.AppLanguage
import com.example.panchang.CalendarSystem
import com.example.panchang.IndianCities
import com.example.panchang.PanchangCalculator
import com.example.panchang.SanatanDate
import com.example.util.ShareAndLocationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleRobolectricTest {

    @Test
    fun `panchang share formatter outputs both hindi and english`() {
        val date = SanatanDate(2027, 1, 14)
        val delhi = IndianCities.findById("delhi")
        val p = PanchangCalculator.calculateDailyPanchang(date, delhi, CalendarSystem.PURNIMANTA)
        val shareEn = ShareAndLocationHelper.formatPanchangShareText(p, emptyList(), AppLanguage.ENGLISH)
        val shareHi = ShareAndLocationHelper.formatPanchangShareText(p, emptyList(), AppLanguage.HINDI)
        assertTrue(shareEn.contains("Sanatan Hindu Panchang 2027"))
        assertTrue(shareHi.contains("सनातन हिन्दू पंचांग 2027"))
    }

    @Test
    fun `panchang calculates valid sunrise and choghadiya for Delhi`() {
        val date = SanatanDate(2027, 1, 14)
        val delhi = IndianCities.findById("delhi")
        val p = PanchangCalculator.calculateDailyPanchang(date, delhi, CalendarSystem.PURNIMANTA)
        assertTrue(p.sunriseHours in 6.5..7.6)
        assertTrue(p.sunsetHours in 17.0..18.5)
        assertEquals(8, p.dayChoghadiya.size)
        assertEquals(8, p.nightChoghadiya.size)
    }
}
