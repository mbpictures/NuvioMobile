package com.nuvio.app.core.format

import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.util.Locale

private const val firstCjkCodePoint = 0x2E80
private val patternTokenRegex = Regex("""'(?:[^']|'')*'|([A-Za-z])\1*|[^A-Za-z']+""")

internal fun localizedDatePattern(skeleton: String, locale: Locale): String {
    val requested = requestedFields(skeleton)
    val fullPattern = DateTimeFormatterBuilder.getLocalizedDateTimePattern(
        FormatStyle.FULL,
        null,
        IsoChronology.INSTANCE,
        locale,
    )
    val pattern = StringBuilder()
    var literal = ""
    var followsSkippedField = false
    patternTokenRegex.findAll(fullPattern).map { it.value }.forEach { token ->
        val field = token.first().takeIf { it in 'A'..'Z' || it in 'a'..'z' }?.let(::canonicalField)
        if (field == null) {
            literal += token
            return@forEach
        }
        val width = requested[field]
        if (width == null) {
            if (!followsSkippedField) pattern.append(literal.unitSuffix())
        } else {
            if (pattern.isNotEmpty()) {
                pattern.append(if (followsSkippedField) pattern.separatorAfterSkippedField() else literal)
            }
            pattern.append(if (field == 'M' && token.length < 3) token else width)
        }
        followsSkippedField = width == null
        literal = ""
    }
    if (!followsSkippedField) pattern.append(literal.unitSuffix())
    return pattern.toString().trim()
}

private fun requestedFields(skeleton: String): Map<Char, String> {
    val fields = skeleton.groupBy(::canonicalField).mapValues { (_, letters) -> letters.joinToString("") }
    val month = fields['M'] ?: return fields
    return if ('d' in fields) fields else fields + ('M' to month.replace('M', 'L'))
}

private fun canonicalField(letter: Char): Char = when (letter) {
    'L' -> 'M'
    'c', 'e' -> 'E'
    'u' -> 'y'
    else -> letter
}

private fun StringBuilder.separatorAfterSkippedField(): String =
    if (last().code >= firstCjkCodePoint) "" else " "

private fun String.unitSuffix(): String = takeWhile { it.code >= firstCjkCodePoint }
