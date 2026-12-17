package com.example.dailyzen.core.database.converter

import com.example.dailyzen.domain.model.ReflectionPromptAnswer

/**
 * Lossless pure-Kotlin length-prefixed codec for [List] of [ReflectionPromptAnswer].
 * Safe for arbitrary text (newlines, quotes, colons, Unicode) and plain JVM tests.
 */
object ReflectionAnswerCodec {
    private const val PREFIX = "DZ1:"

    fun encode(answers: List<ReflectionPromptAnswer>): String {
        if (answers.isEmpty()) return ""
        return buildString {
            append(PREFIX)
            append(answers.size)
            append(';')
            answers.forEach { item ->
                append(item.prompt.length)
                append(':')
                append(item.prompt)
                append(item.answer.length)
                append(':')
                append(item.answer)
            }
        }
    }

    fun decode(raw: String): List<ReflectionPromptAnswer> {
        if (raw.isBlank()) return emptyList()
        require(raw.startsWith(PREFIX)) { "Unsupported reflection answers payload" }
        var index = PREFIX.length
        val semi = raw.indexOf(';', startIndex = index)
        require(semi > index) { "Malformed reflection answers header" }
        val count = raw.substring(index, semi).toInt()
        index = semi + 1

        val result = ArrayList<ReflectionPromptAnswer>(count)
        repeat(count) {
            val (prompt, nextAfterPrompt) = readLengthPrefixed(raw, index)
            val (answer, nextAfterAnswer) = readLengthPrefixed(raw, nextAfterPrompt)
            result.add(ReflectionPromptAnswer(prompt = prompt, answer = answer))
            index = nextAfterAnswer
        }
        return result
    }

    private fun readLengthPrefixed(raw: String, start: Int): Pair<String, Int> {
        val colon = raw.indexOf(':', startIndex = start)
        require(colon > start) { "Malformed length prefix at $start" }
        val len = raw.substring(start, colon).toInt()
        val valueStart = colon + 1
        val valueEnd = valueStart + len
        require(valueEnd <= raw.length) { "Truncated payload at $valueStart" }
        return raw.substring(valueStart, valueEnd) to valueEnd
    }
}
