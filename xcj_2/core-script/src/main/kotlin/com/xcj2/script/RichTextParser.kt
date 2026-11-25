package com.xcj2.script

/**
 * Strict XML-lite RichText parser eliminating Part 1 Bug #25 (bare '#' swallowing 6 chars).
 * Supported tags:
 *   <em c="gold">...</em>
 *   <thought>...</thought>
 *   <term id="GL_ID">...</term>
 *   <shake>...</shake>
 * Bare '#' characters (e.g. "#疯狂星期四#") are preserved verbatim as plain text!
 */
sealed interface RichTextSpan {
    data class Plain(val text: String) : RichTextSpan
    data class Emphasized(val text: String, val colorKey: String) : RichTextSpan
    data class Thought(val text: String) : RichTextSpan
    data class GlossaryTermRef(val termId: String, val text: String) : RichTextSpan
    data class Shake(val text: String) : RichTextSpan
}

object RichTextParser {
    private val tagRegex = Regex(
        """<(em\s+c="([^"]+)"|thought|term\s+id="([^"]+)"|shake)>(.*?)</(em|thought|term|shake)>""",
        setOf(RegexOption.DOT_MATCHES_ALL)
    )

    fun parse(input: String): List<RichTextSpan> {
        val spans = mutableListOf<RichTextSpan>()
        var cursor = 0
        for (match in tagRegex.findAll(input)) {
            if (match.range.first > cursor) {
                spans += RichTextSpan.Plain(input.substring(cursor, match.range.first))
            }
            val openHead = match.groupValues[1]
            val emColor = match.groupValues[2]
            val termId = match.groupValues[3]
            val body = match.groupValues[4]
            val closeTag = match.groupValues[5]

            val expectedClose = openHead.substringBefore(' ')
            require(expectedClose == closeTag) {
                "Mismatched rich text tags: <$expectedClose> closed by </$closeTag> in '$input'"
            }
            spans += when (expectedClose) {
                "em" -> RichTextSpan.Emphasized(body, emColor)
                "thought" -> RichTextSpan.Thought(body)
                "term" -> RichTextSpan.GlossaryTermRef(termId, body)
                "shake" -> RichTextSpan.Shake(body)
                else -> RichTextSpan.Plain(body)
            }
            cursor = match.range.last + 1
        }
        if (cursor < input.length) {
            spans += RichTextSpan.Plain(input.substring(cursor))
        }
        return spans
    }

    fun validate(input: String): Result<List<String>> = runCatching {
        val spans = parse(input)
        // Check no dangling unclosed known tags remain in Plain spans
        for (s in spans) {
            if (s is RichTextSpan.Plain) {
                require(!Regex("""</?(em|thought|term|shake)\b""").containsMatchIn(s.text)) {
                    "Unclosed or malformed rich text tag in: '$input'"
                }
            }
        }
        spans.filterIsInstance<RichTextSpan.GlossaryTermRef>().map { it.termId }
    }

    fun stripToPlainText(input: String): String =
        parse(input).joinToString("") {
            when (it) {
                is RichTextSpan.Plain -> it.text
                is RichTextSpan.Emphasized -> it.text
                is RichTextSpan.Thought -> it.text
                is RichTextSpan.GlossaryTermRef -> it.text
                is RichTextSpan.Shake -> it.text
            }
        }
}
