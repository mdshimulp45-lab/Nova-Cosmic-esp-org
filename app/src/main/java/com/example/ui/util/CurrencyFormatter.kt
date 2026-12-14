package com.example.ui.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
    private val wholeFormat = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    private val decimalFormat = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))

    fun formatTaka(amount: Double): String {
        val safeAmount = if (abs(amount) < 0.005) 0.0 else amount
        val hasFraction = abs(safeAmount - safeAmount.toLong()) >= 0.005
        val formatted = if (hasFraction) {
            decimalFormat.format(safeAmount)
        } else {
            wholeFormat.format(safeAmount.toLong())
        }
        return "৳$formatted"
    }

    fun formatInputNumber(amount: Double): String {
        val hasFraction = abs(amount - amount.toLong()) >= 0.005
        return if (hasFraction) {
            String.format(Locale.US, "%.2f", amount).trimEnd('0').trimEnd('.')
        } else {
            amount.toLong().toString()
        }
    }

    fun formatTimestamp(millis: Long): String {
        val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
        return formatter.format(Date(millis))
    }
}
