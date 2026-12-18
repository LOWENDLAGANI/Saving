package com.minetallest.saving.domain.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class MoneyTest {

    @Test
    fun formatsUsdWithTwoDecimals() {
        assertEquals("$1,200.00", Money.format(120_000L, "USD", Locale.US))
        assertEquals("-$20.00", Money.format(-2_000L, "USD", Locale.US))
        assertEquals("+$50.00", Money.format(5_000L, "USD", Locale.US, withSign = true))
    }

    @Test
    fun parsesUsdIntoMinorUnits() {
        assertEquals(5_000L, Money.parse("50", "USD").minor)
        assertEquals(5_050L, Money.parse("50.50", "USD").minor)
        assertEquals(123_456L, Money.parse("1,234.56", "USD").minor)
        assertEquals(1_000L, Money.parse("10.00", "USD", allowZero = true).minor)
    }

    @Test
    fun rejectsInvalidAndTooPreciseAmounts() {
        assertEquals(AmountError.EMPTY, Money.parse("  ", "USD").error)
        assertEquals(AmountError.INVALID, Money.parse("abc", "USD").error)
        assertEquals(AmountError.NOT_POSITIVE, Money.parse("0", "USD").error)
        assertEquals(AmountError.NOT_POSITIVE, Money.parse("-5", "USD").error)
        assertEquals(AmountError.TOO_MANY_DECIMALS, Money.parse("1.234", "USD").error)
    }

    @Test
    fun handlesZeroDecimalCurrency() {
        assertEquals(1_200L, Money.parse("1200", "JPY").minor)
        assertEquals("¥1,200", Money.format(1_200L, "JPY", Locale.US))
        assertEquals(AmountError.TOO_MANY_DECIMALS, Money.parse("12.5", "JPY").error)
        assertEquals(3, Money.fractionDigits("KWD"))
    }

    @Test
    fun rejectsAmountsOverTheLimit() {
        assertEquals(AmountError.TOO_LARGE, Money.parse("1000000001", "USD").error)
        assertNull(Money.parse("1000000000", "USD").error)
        assertEquals(100_000_000_000L, Money.maxMinor("USD"))
    }

    @Test
    fun writesPlainInputText() {
        assertEquals("50.00", Money.toInput(5_000L, "USD"))
        assertEquals("1200", Money.toInput(1_200L, "JPY"))
    }
}
