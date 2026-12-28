package vip.blackchapel.evenly.domain.money

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.Currency
import java.util.Locale

class MoneyTest {
    private val inr = Currency.getInstance("INR")
    private val usd = Currency.getInstance("USD")
    private val jpy = Currency.getInstance("JPY")

    @Test
    fun addsAndSubtractsInOneCurrency() {
        assertEquals(Money(150, inr), Money(100, inr) + Money(50, inr))
        assertEquals(Money(50, inr), Money(100, inr) - Money(50, inr))
    }

    @Test
    fun refusesToMixCurrencies() {
        assertThrows(IllegalArgumentException::class.java) { Money(1, inr) + Money(1, usd) }
    }

    @Test
    fun failsInsteadOfOverflowing() {
        assertThrows(ArithmeticException::class.java) { Money(Long.MAX_VALUE, inr) + Money(1, inr) }
    }

    @Test
    fun formatsUsingTheCurrencysOwnMinorDigits() {
        assertEquals("$12.34", Money(1234, usd).format(Locale.US))
        assertEquals("¥1,234", Money(1234, jpy).format(Locale.US))
    }
}
