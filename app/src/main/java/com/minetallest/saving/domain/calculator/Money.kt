package com.minetallest.saving.domain.calculator

import com.minetallest.saving.domain.model.MAX_AMOUNT_MAJOR
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

enum class AmountError {
    EMPTY,
    INVALID,
    NOT_POSITIVE,
    TOO_MANY_DECIMALS,
    TOO_LARGE,
}

data class ParsedAmount(val minor: Long? = null, val error: AmountError? = null)

/** Money helpers. All amounts are stored as Long minor units, never floating point. */
object Money {

    fun fractionDigits(currencyCode: String): Int =
        try {
            Currency.getInstance(currencyCode).defaultFractionDigits.coerceAtLeast(0)
        } catch (_: Exception) {
            2
        }

    fun maxMinor(currencyCode: String): Long {
        var value = 1L
        repeat(fractionDigits(currencyCode)) { value *= 10L }
        return MAX_AMOUNT_MAJOR * value
    }

    fun format(
        minor: Long,
        currencyCode: String,
        locale: Locale = Locale.getDefault(),
        withSign: Boolean = false,
    ): String {
        val digits = fractionDigits(currencyCode)
        val amount = BigDecimal(minor).movePointLeft(digits)
        val formatter = NumberFormat.getCurrencyInstance(locale)
        try {
            formatter.currency = Currency.getInstance(currencyCode)
        } catch (_: Exception) {
            // Keep the locale currency symbol if the code is unknown.
        }
        formatter.minimumFractionDigits = digits
        formatter.maximumFractionDigits = digits
        val text = formatter.format(amount)
        return if (withSign && minor > 0L) "+$text" else text
    }

    fun currencySymbol(currencyCode: String, locale: Locale = Locale.getDefault()): String =
        try {
            Currency.getInstance(currencyCode).getSymbol(locale)
        } catch (_: Exception) {
            currencyCode
        }

    fun displayName(currencyCode: String, locale: Locale = Locale.getDefault()): String =
        try {
            Currency.getInstance(currencyCode).getDisplayName(locale)
        } catch (_: Exception) {
            currencyCode
        }

    /** Plain input text for a positive minor amount, for example 50.00. */
    fun toInput(minor: Long, currencyCode: String): String {
        val digits = fractionDigits(currencyCode)
        return BigDecimal(minor).movePointLeft(digits).setScale(digits, RoundingMode.UNNECESSARY).toPlainString()
    }

    /**
     * Parse user input into minor units. Accepts a plain number with one decimal separator.
     * Grouping separators are removed when both a comma and a dot appear.
     */
    fun parse(input: String, currencyCode: String, allowZero: Boolean = false): ParsedAmount {
        val digits = fractionDigits(currencyCode)
        val raw = input.trim()
            .replace("\u00A0", "")
            .replace(" ", "")
            .replace("'", "")
        if (raw.isEmpty()) return ParsedAmount(error = AmountError.EMPTY)

        val lastDot = raw.lastIndexOf('.')
        val lastComma = raw.lastIndexOf(',')
        val decimalIsComma = when {
            lastDot >= 0 && lastComma >= 0 -> lastComma > lastDot
            lastComma >= 0 -> true
            else -> false
        }
        val normalized = if (decimalIsComma) {
            raw.replace(".", "").replace(',', '.')
        } else {
            raw.replace(",", "")
        }
        if (!normalized.matches(Regex("^-?\\d+(\\.\\d+)?$"))) {
            return ParsedAmount(error = AmountError.INVALID)
        }
        val decimal = try {
            BigDecimal(normalized)
        } catch (_: Exception) {
            return ParsedAmount(error = AmountError.INVALID)
        }
        if (decimal.stripTrailingZeros().scale() > digits) {
            return ParsedAmount(error = AmountError.TOO_MANY_DECIMALS)
        }
        val minor = try {
            decimal.setScale(digits, RoundingMode.UNNECESSARY).movePointRight(digits).longValueExact()
        } catch (_: ArithmeticException) {
            return ParsedAmount(error = AmountError.TOO_LARGE)
        }
        if (minor == 0L && allowZero) return ParsedAmount(minor = 0L)
        if (minor <= 0L) return ParsedAmount(error = AmountError.NOT_POSITIVE)
        if (minor > maxMinor(currencyCode)) return ParsedAmount(error = AmountError.TOO_LARGE)
        return ParsedAmount(minor = minor)
    }
}
