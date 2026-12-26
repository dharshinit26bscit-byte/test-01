package com.polliva.app.ai

data class ParsedVoicePoll(
    val question: String,
    val options: List<String>
)

object VoicePollParser {

    private val commandPrefixes = listOf(
        "create a poll about ",
        "create a poll ",
        "make a poll about ",
        "make a poll ",
        "start a poll about ",
        "ask the community ",
        "ask "
    )

    fun parseSpokenText(rawTranscript: String): ParsedVoicePoll {
        var text = rawTranscript.trim()
        val lower = text.lowercase()
        for (prefix in commandPrefixes) {
            if (lower.startsWith(prefix)) {
                text = text.drop(prefix.length).trim()
                break
            }
        }

        val cleanedQuestion = text
            .replaceFirstChar { it.uppercase() }
            .let { if (it.endsWith("?")) it else "$it?" }

        // Extract inline "X or Y" / "X vs Y" choices if spoken directly
        val extractedOptions = extractSpokenChoices(text)
        val finalOptions = if (extractedOptions.size >= 2) {
            extractedOptions
        } else {
            AiPollAssistant.suggestOptionsFor(cleanedQuestion).firstOrNull()
                ?: listOf("Yes", "No", "Not sure")
        }

        return ParsedVoicePoll(
            question = cleanedQuestion,
            options = finalOptions
        )
    }

    private fun extractSpokenChoices(text: String): List<String> {
        val normalized = text.trimEnd('?', '.', '!')
        val splitters = listOf(" vs ", " versus ", " or ")
        for (sep in splitters) {
            if (normalized.contains(sep, ignoreCase = true)) {
                val parts = normalized.split(Regex(Regex.escape(sep), RegexOption.IGNORE_CASE))
                    .map { part ->
                        part.trim()
                            .removePrefix("between ")
                            .removePrefix("Between ")
                            .replaceFirstChar { it.uppercase() }
                    }
                    .filter { it.isNotBlank() && it.length <= 40 }
                if (parts.size in 2..5) {
                    return parts
                }
            }
        }
        return emptyList()
    }
}
