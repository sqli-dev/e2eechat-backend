package sqli.common

fun String.toHex(): String =
    this.toByteArray(Charsets.UTF_8).joinToString("") { "%02x".format(it) }

fun String.fromHex(): String =
    this.chunked(2)
        .map { it.toInt(16).toByte() }
        .toByteArray()
        .toString(Charsets.UTF_8)

fun String.isHex() = all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }

fun String.isSHA512() = length == 128 && isHex()

fun String.isAlphanumeric() = all { it.isLetterOrDigit() }

fun String.isNumber(): Boolean = all { it.isDigit() }