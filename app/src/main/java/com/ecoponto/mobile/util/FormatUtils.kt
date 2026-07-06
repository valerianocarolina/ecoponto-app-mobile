package com.ecoponto.mobile.util

fun onlyDigits(value: String): String {
    return value.filter { it.isDigit() }
}

fun formatCnpj(value: String): String {
    val digits = onlyDigits(value).take(14)
    return buildString {
        digits.forEachIndexed { index, char ->
            when (index) {
                2, 5 -> append('.')
                8 -> append('/')
                12 -> append('-')
            }
            append(char)
        }
    }
}

fun formatPhone(value: String): String {
    val digits = onlyDigits(value).take(11)
    return when {
        digits.length <= 2 -> digits
        digits.length <= 6 -> "(${digits.take(2)}) ${digits.drop(2)}"
        digits.length <= 10 -> "(${digits.take(2)}) ${digits.substring(2, 6)}-${digits.drop(6)}"
        else -> "(${digits.take(2)}) ${digits.substring(2, 7)}-${digits.drop(7)}"
    }
}

fun formatCep(value: String): String {
    val digits = onlyDigits(value).take(8)
    return if (digits.length > 5) {
        "${digits.take(5)}-${digits.drop(5)}"
    } else {
        digits
    }
}

fun formatUf(value: String): String {
    return value.filter { it.isLetter() }.take(2).uppercase()
}
