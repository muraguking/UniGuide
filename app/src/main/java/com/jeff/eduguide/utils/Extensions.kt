package com.jeff.eduguide.utils

import java.text.SimpleDateFormat
import java.util.*

fun Long.toDateString(format: String = "dd MMM yyyy"): String {
    val date = Date(this)
    val formatter = SimpleDateFormat(format, Locale.getDefault())
    return formatter.format(date)
}
