package com.lokasir.pos.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val idLocale = Locale("id", "ID")

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(idLocale)
    val prefix = if (amount < 0) "-Rp " else "Rp "
    return prefix + formatter.format(kotlin.math.abs(amount))
}

fun formatDateTime(millis: Long): String {
    return SimpleDateFormat("dd MMM yyyy, HH:mm", idLocale).format(Date(millis))
}

fun formatTimeOnly(millis: Long): String {
    return SimpleDateFormat("HH:mm", idLocale).format(Date(millis))
}

fun formatDateShort(millis: Long): String {
    return SimpleDateFormat("dd/MM/yyyy", idLocale).format(Date(millis))
}
