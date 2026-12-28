package vip.blackchapel.evenly.domain.money

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** An amount as whole minor units (paise, cents) of one currency. Never floating point. */
data class Money(val minor: Long, val currency: Currency) {

    operator fun plus(other: Money) = copy(minor = Math.addExact(minor, sameCurrency(other).minor))

    operator fun minus(other: Money) = copy(minor = Math.subtractExact(minor, sameCurrency(other).minor))

    fun format(locale: Locale): String {
        val digits = currency.defaultFractionDigits.coerceAtLeast(0)
        val formatter = NumberFormat.getCurrencyInstance(locale).also {
            it.currency = currency
            it.minimumFractionDigits = digits
            it.maximumFractionDigits = digits
        }
        return formatter.format(BigDecimal.valueOf(minor, digits))
    }

    private fun sameCurrency(other: Money): Money {
        require(other.currency == currency) { "Cannot combine $currency with ${other.currency}" }
        return other
    }
}
