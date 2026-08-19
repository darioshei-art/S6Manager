package com.s6.manager.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Spec requires: English digits, thousands separated with commas, unit = Toman.
 * e.g. 12500000 -> "12,500,000 تومان"
 */
object MoneyUtils {
    private val formatter = NumberFormat.getNumberInstance(Locale.US)

    fun formatToman(amount: Long): String {
        return "${formatter.format(amount)} تومان"
    }
}
