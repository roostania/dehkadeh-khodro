package ir.hamrahkhodro.carservice.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class NumberFormatterTest {

    @Test
    fun formatKm_persianDigits() {
        assertEquals("۱۲۵,۰۰۰ کیلومتر", NumberFormatter.formatKm(125_000, usePersianDigits = true))
    }

    @Test
    fun formatKm_englishDigits() {
        assertEquals("125,000 کیلومتر", NumberFormatter.formatKm(125_000, usePersianDigits = false))
    }

    @Test
    fun parseLongOrNull_handlesPersianAndCommas() {
        assertEquals(125000L, NumberFormatter.parseLongOrNull("۱۲۵,۰۰۰"))
        assertEquals(60000L, NumberFormatter.parseLongOrNull("60,000"))
    }
}
