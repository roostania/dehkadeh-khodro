package ir.hamrahkhodro.carservice.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JalaliCalendarTest {

    @Test
    fun gregorianToJalali_nowruz2024_is1403Farvardin1() {
        val jalali = JalaliCalendar.gregorianToJalali(2024, 3, 20)
        assertEquals(JalaliDate(1403, 1, 1), jalali)
    }

    @Test
    fun roundTrip_jalaliToGregorianAndBack() {
        val original = JalaliDate(1405, 9, 20)
        val (gy, gm, gd) = JalaliCalendar.jalaliToGregorian(original.year, original.month, original.day)
        val back = JalaliCalendar.gregorianToJalali(gy, gm, gd)
        assertEquals(original, back)
    }

    @Test
    fun leapYear_1403IsLeap_1404IsNotLeap() {
        assertTrue(JalaliCalendar.isLeapJalaliYear(1403))
        assertEquals(30, JalaliCalendar.maxDaysInJalaliMonth(1403, 12))
        assertEquals(29, JalaliCalendar.maxDaysInJalaliMonth(1404, 12))
    }
}
