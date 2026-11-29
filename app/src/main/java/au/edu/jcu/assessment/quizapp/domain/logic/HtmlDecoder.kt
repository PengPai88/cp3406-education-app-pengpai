package au.edu.jcu.assessment.quizapp.domain.logic

/**
 * Decodes the HTML entities returned by the trivia API (e.g. &quot;, &#039;, &amp;)
 * into plain readable text. Implemented in pure Kotlin so it can be unit-tested on the JVM
 * without depending on Android's Html class.
 */
object HtmlDecoder {

    private val namedEntities = mapOf(
        "&quot;" to "\"",
        "&apos;" to "'",
        "&#039;" to "'",
        "&#39;" to "'",
        "&amp;" to "&",
        "&lt;" to "<",
        "&gt;" to ">",
        "&nbsp;" to " ",
        "&rsquo;" to "'",
        "&lsquo;" to "'",
        "&ldquo;" to "\"",
        "&rdquo;" to "\"",
        "&hellip;" to "…",
        "&eacute;" to "é",
        "&ouml;" to "ö",
        "&uuml;" to "ü",
        "&aacute;" to "á",
        "&iacute;" to "í",
        "&oacute;" to "ó",
        "&uacute;" to "ú",
        "&ntilde;" to "ñ"
    )

    private val numericEntity = Regex("&#(\\d+);")

    fun decode(input: String): String {
        var out = input
        namedEntities.forEach { (entity, replacement) ->
            out = out.replace(entity, replacement, ignoreCase = true)
        }
        out = numericEntity.replace(out) { match ->
            val code = match.groupValues[1].toIntOrNull()
            if (code != null) Char(code).toString() else match.value
        }
        return out
    }
}
