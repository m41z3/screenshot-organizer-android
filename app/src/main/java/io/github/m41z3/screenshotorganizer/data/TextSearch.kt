// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.data

import java.text.Normalizer

/**
 * Bringt Text in eine Form, in der die Suche Groß- und Kleinschreibung, Akzente, Leerzeichen und
 * unsichtbare Steuerzeichen ignoriert. Leerzeichen fallen weg, weil die Texterkennung sie bei
 * chinesischer Schrift oft zwischen einzelne Zeichen setzt.
 */
fun normalizeForSearch(text: String): String {
    val decomposed = Normalizer.normalize(text, Normalizer.Form.NFKD)
    val result = StringBuilder(decomposed.length)
    for (char in decomposed) {
        when (Character.getType(char).toByte()) {
            Character.NON_SPACING_MARK -> {
                // Akzente und arabische Vokalzeichen weglassen, indische Vokalzeichen aber behalten.
                if (!isIndicMark(char)) continue
                result.append(char)
            }
            Character.FORMAT, Character.CONTROL, Character.SPACE_SEPARATOR,
            Character.LINE_SEPARATOR, Character.PARAGRAPH_SEPARATOR -> continue
            else -> when {
                char.isWhitespace() -> continue
                // „ß“ zerlegt Unicode nicht, gesucht wird aber oft mit „ss“.
                char == 'ß' || char == 'ẞ' -> result.append("ss")
                else -> result.append(char.lowercaseChar())
            }
        }
    }
    return result.toString()
}

/** Devanagari (Hindi) und Bengalisch schreiben Vokale als Zeichen, die Wörter unterscheiden. */
private fun isIndicMark(char: Char): Boolean = char in '\u0900'..'\u09FF'

/** Wie gut ein Text zu einer Suche passt. Höher ist besser, null heißt: passt nicht. */
fun searchScore(normalizedText: String, terms: List<String>): Int? {
    var score = 0
    for (term in terms) {
        score += when {
            normalizedText.contains(term) -> EXACT
            fuzzyContains(normalizedText, term, allowedErrors(term)) -> FUZZY
            else -> return null
        }
    }
    return score
}

/** Zerlegt eine Suche in Wörter, die alle im Text vorkommen müssen. */
fun searchTerms(query: String): List<String> =
    query.split(Regex("\\s+")).map(::normalizeForSearch).filter { it.isNotEmpty() }.distinct()

/** Die Texterkennung liest manchmal einzelne Zeichen falsch. Bei längeren Wörtern zählt das nicht. */
internal fun allowedErrors(term: String): Int = when {
    term.length >= 9 -> 2
    term.length >= 5 -> 1
    else -> 0
}

private const val EXACT = 2
private const val FUZZY = 1

/**
 * Sucht [pattern] mit höchstens [maxErrors] vertauschten, fehlenden oder zusätzlichen Zeichen
 * irgendwo in [text] (Sellers-Algorithmus, Speicherbedarf linear in der Länge des Musters).
 */
internal fun fuzzyContains(text: String, pattern: String, maxErrors: Int): Boolean {
    if (pattern.isEmpty()) return true
    if (maxErrors == 0) return text.contains(pattern)
    val m = pattern.length
    var previous = IntArray(m + 1) { it }
    var current = IntArray(m + 1)
    for (char in text) {
        current[0] = 0
        for (i in 1..m) {
            val cost = if (pattern[i - 1] == char) 0 else 1
            current[i] = minOf(previous[i - 1] + cost, previous[i] + 1, current[i - 1] + 1)
        }
        if (current[m] <= maxErrors) return true
        val swap = previous
        previous = current
        current = swap
    }
    return false
}
