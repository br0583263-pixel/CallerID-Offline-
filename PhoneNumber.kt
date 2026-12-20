
package com.callerid.offline

object PhoneNumber {

    fun normalize(value: String): String {
        val trimmed = value.trim()
        val hasPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }

        return if (hasPlus) "+$digits" else digits
    }
}
