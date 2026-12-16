package com.nuvio.app.features.usenet

import java.security.MessageDigest
import java.text.Normalizer
import java.util.TimeZone

internal actual object UsenetText {
    actual fun decomposed(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)

    actual fun composed(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFC)

    actual fun isLatinLetter(char: Char): Boolean =
        char.isLetter() && Character.UnicodeScript.of(char.code) == Character.UnicodeScript.LATIN

    actual fun sha256Hex(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray())
            .joinToString("") { byte -> (byte.toInt() and 0xff).toString(16).padStart(2, '0') }

    actual fun localOffsetMs(epochMs: Long): Long = TimeZone.getDefault().getOffset(epochMs).toLong()
}

private val unsupportedPatternSyntax = Regex("""\(\?<?[=!]|\(\?>|\\[1-9]|\\k<|[*+?}]\+""")

internal actual class UserPattern actual constructor(value: String) {
    private val regex: Regex

    init {
        require(!unsupportedPatternSyntax.containsMatchIn(value)) { "Lookaround and backreferences are not supported" }
        regex = Regex(value, RegexOption.IGNORE_CASE)
    }

    actual fun containsMatchIn(input: CharSequence): Boolean = regex.containsMatchIn(input)
}

internal actual fun isValidRankingPattern(value: String): Boolean = runCatching { UserPattern(value) }.isSuccess
