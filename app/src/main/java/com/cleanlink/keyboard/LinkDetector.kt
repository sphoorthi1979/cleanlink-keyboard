package com.cleanlink.keyboard

data class LinkSuggestion(
    val original: String,
    val cleaned: String,
    val start: Int,
    val end: Int
)

object LinkDetector {

    private val urlPattern = Regex(
        """https?://[^\s<>"\u201c\u201d]+""",
        RegexOption.IGNORE_CASE
    )

    fun find(
        text: String,
        cursor: Int
    ): LinkSuggestion? {

        if (cursor !in 0..text.length) {
            return null
        }

        for (match in urlPattern.findAll(text)) {

            val start = match.range.first

            if (
                start > 0 &&
                (text[start - 1].isLetterOrDigit() ||
                        text[start - 1] in "_@")
            ) {
                continue
            }

            val original = match.value

            if (
                original.last() in ".,;:!?)]}'”’"
            ) {
                continue
            }

            val end = start + original.length

            if (cursor !in start..end) {
                continue
            }

            val cleaned = LinkCleaner.clean(original)

            if (cleaned != original) {
                return LinkSuggestion(
                    original,
                    cleaned,
                    start,
                    end
                )
            }
        }

        return null
    }
}