package ir.hamrahkhodro.carservice.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object NumberFormatter {

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    private val commaFormatter: DecimalFormat
        get() = DecimalFormat("#,###", DecimalFormatSymbols(Locale.US))

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDigits(input: String, usePersianDigits: Boolean): String {
        return if (usePersianDigits) toPersianDigits(input) else toEnglishDigits(input)
    }

    fun formatNumber(value: Long, usePersianDigits: Boolean = true): String {
        val formatted = commaFormatter.format(value)
        return formatDigits(formatted, usePersianDigits)
    }

    fun formatNumber(value: Int, usePersianDigits: Boolean = true): String {
        return formatNumber(value.toLong(), usePersianDigits)
    }

    fun formatKm(km: Long, usePersianDigits: Boolean = true): String {
        return "${formatNumber(km, usePersianDigits)} کیلومتر"
    }

    fun formatKm(km: Int, usePersianDigits: Boolean = true): String {
        return formatKm(km.toLong(), usePersianDigits)
    }

    fun formatToman(amount: Long, usePersianDigits: Boolean = true): String {
        return "${formatNumber(amount, usePersianDigits)} تومان"
    }

    fun parseLongOrNull(input: String): Long? {
        val cleaned = toEnglishDigits(input)
            .replace(",", "")
            .replace("٬", "")
            .replace(" ", "")
            .trim()
        if (cleaned.isEmpty()) return null
        return cleaned.toLongOrNull()
    }

    fun parseIntOrNull(input: String): Int? = parseLongOrNull(input)?.toInt()
}
