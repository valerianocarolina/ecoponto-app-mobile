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
fun isValidCnpj(value: String): Boolean {
    val digits = onlyDigits(value)
    if (digits.length != 14) return false
    if (digits.all { it == digits.first() }) return false

    val multiplier1 = listOf(5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)
    val multiplier2 = listOf(6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)

    val sum1 = digits.take(12).mapIndexed { index, c -> c.digitToInt() * multiplier1[index] }.sum()
    val remainder1 = sum1 % 11
    val check1 = if (remainder1 < 2) 0 else 11 - remainder1
    if (digits[12].digitToInt() != check1) return false

    val sum2 = digits.take(13).mapIndexed { index, c -> c.digitToInt() * multiplier2[index] }.sum()
    val remainder2 = sum2 % 11
    val check2 = if (remainder2 < 2) 0 else 11 - remainder2
    return digits[13].digitToInt() == check2
}

fun validateEmail(value: String): Boolean {
    return Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(value)
}

fun validatePhone(value: String): Boolean {
    return Regex("^\\(\\d{2}\\)\\s?\\d{4,5}-\\d{4}$").matches(value)
}
