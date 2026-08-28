package com.example.bankingapp.domain.model

import java.text.NumberFormat
import java.util.Locale

private val inr: NumberFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
    maximumFractionDigits = 2
    minimumFractionDigits = 2
}

fun Long.paiseToInr(): String = inr.format(this / 100.0)

fun Long.paiseToInrCompact(): String {
    val rupees = this / 100.0
    return when {
        rupees >= 10_000_000 -> "₹${"%.2f".format(rupees / 10_000_000)} Cr"
        rupees >= 100_000 -> "₹${"%.2f".format(rupees / 100_000)} L"
        else -> paiseToInr()
    }
}

fun String.rupeesToPaiseOrNull(): Long? {
    val cleaned = trim().replace(",", "")
    val value = cleaned.toDoubleOrNull() ?: return null
    if (value <= 0) return null
    return Math.round(value * 100)
}
