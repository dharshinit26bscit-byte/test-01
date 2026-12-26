package com.polliva.app.ai

import com.polliva.app.model.PollCategory

data class AiPollSuggestion(
    val question: String,
    val description: String,
    val options: List<String>,
    val category: PollCategory
)

data class AiQuestionReview(
    val clarityScore: Int,
    val feedback: String,
    val improvedQuestion: String
)

object AiPollAssistant {

    fun generateQuestions(
        topic: String,
        category: PollCategory
    ): List<AiPollSuggestion> {
        val cleanTopic = topic.trim()
        if (cleanTopic.isNotEmpty()) {
            val formatted = cleanTopic.replaceFirstChar { it.uppercase() }
            return listOf(
                AiPollSuggestion(
                    question = "What matters most to you when choosing $formatted?",
                    description = "Comparing top priorities across the community.",
                    options = listOf(
                        "Speed & simplicity",
                        "Design & polish",
                        "Reliability & trust",
                        "Price / value"
                    ),
                    category = category
                ),
                AiPollSuggestion(
                    question = "How often do you engage with $formatted each week?",
                    description = "Quick pulse check on weekly habits.",
                    options = listOf(
                        "Every day",
                        "3–4 times a week",
                        "Once a week",
                        "Rarely / just exploring"
                    ),
                    category = category
                ),
                AiPollSuggestion(
                    question = "What is the biggest challenge with $formatted right now?",
                    description = "Help highlight where the biggest opportunity is.",
                    options = listOf(
                        "Too complex to get started",
                        "Lack of clear guidance",
                        "Too time-consuming",
                        "Nothing — works great!"
                    ),
                    category = category
                )
            )
        }

        return when (category) {
            PollCategory.DESIGN -> listOf(
                AiPollSuggestion(
                    question = "Which UI detail elevates a mobile app from good to unforgettable?",
                    description = "Pick the craft element you notice first.",
                    options = listOf(
                        "Fluid micro-animations",
                        "Crisp typography & spacing",
                        "Cohesive color palette",
                        "Zero-friction navigation"
                    ),
                    category = PollCategory.DESIGN
                ),
                AiPollSuggestion(
                    question = "Light mode vs. dark mode — what is your default for daily apps?",
                    description = "Curious where the design community stands in 2026.",
                    options = listOf(
                        "Always crisp light mode",
                        "Always dark mode",
                        "Auto-switch by time of day"
                    ),
                    category = PollCategory.DESIGN
                )
            )

            PollCategory.TECH -> listOf(
                AiPollSuggestion(
                    question = "Which AI capability actually saves you the most time every week?",
                    description = "Real-world impact over hype.",
                    options = listOf(
                        "Code generation & debugging",
                        "Summarizing long docs & threads",
                        "Brainstorming & writing drafts",
                        "Automating repetitive workflows"
                    ),
                    category = PollCategory.TECH
                ),
                AiPollSuggestion(
                    question = "What is your #1 priority when adopting a new developer tool?",
                    description = "Share what makes a tool stick.",
                    options = listOf(
                        "Fast setup in under 5 minutes",
                        "Great documentation & examples",
                        "Strong community & ecosystem",
                        "Open-source / transparent pricing"
                    ),
                    category = PollCategory.TECH
                )
            )

            PollCategory.WORK -> listOf(
                AiPollSuggestion(
                    question = "Which meeting change would boost your team's focus the most?",
                    description = "Vote on the single highest-leverage improvement.",
                    options = listOf(
                        "No-meeting focus blocks every morning",
                        "Default 25-min meetings instead of 60",
                        "Async written updates over status calls",
                        "Clear agenda required before joining"
                    ),
                    category = PollCategory.WORK
                )
            )

            PollCategory.LIFESTYLE -> listOf(
                AiPollSuggestion(
                    question = "What recharges your energy fastest after a busy week?",
                    description = "Weekend reset habits.",
                    options = listOf(
                        "Outdoors walk or hike",
                        "Deep uninterrupted sleep",
                        "Coffee & creative hobby",
                        "Quality time with friends/family"
                    ),
                    category = PollCategory.LIFESTYLE
                )
            )

            else -> listOf(
                AiPollSuggestion(
                    question = "If you could master one skill overnight, which would you pick?",
                    description = "Just for fun — pick your instant superpower.",
                    options = listOf(
                        "Speak any language fluently",
                        "Play an instrument like a pro",
                        "Cook gourmet meals effortlessly",
                        "Build any app idea in a day"
                    ),
                    category = PollCategory.FUN
                )
            )
        }
    }

    fun suggestOptionsFor(question: String): List<List<String>> {
        val q = question.lowercase()
        return when {
            "how often" in q || "frequency" in q || "every" in q -> listOf(
                listOf("Daily", "A few times a week", "Weekly", "Rarely"),
                listOf("Multiple times a day", "Once a day", "Once a month", "Never")
            )

            "agree" in q || "should" in q || "opinion" in q -> listOf(
                listOf("Strongly agree", "Agree", "Neutral", "Disagree"),
                listOf("Yes, definitely", "Yes, with changes", "Not sure", "No")
            )

            "when" in q || "time" in q || "schedule" in q -> listOf(
                listOf("Morning (8–11 AM)", "Midday (12–2 PM)", "Afternoon (3–5 PM)", "Evening"),
                listOf("This week", "Next week", "Later this month", "No rush")
            )

            "rate" in q || "good" in q || "experience" in q || "feel" in q -> listOf(
                listOf("Love it", "Pretty good", "It's okay", "Needs work"),
                listOf("5 / 5 Excellent", "4 / 5 Good", "3 / 5 Average", "1–2 / 5 Poor")
            )

            else -> listOf(
                listOf("Option A — High impact", "Option B — Quick win", "Option C — Balanced", "Need more info"),
                listOf("Strongly prefer", "Somewhat prefer", "Neutral / Either works", "Prefer alternative")
            )
        }
    }

    fun improveQuestion(draft: String): AiQuestionReview {
        val raw = draft.trim()
        if (raw.isEmpty()) {
            return AiQuestionReview(
                clarityScore = 0,
                feedback = "Enter a draft question first so the AI assistant can analyze and polish it.",
                improvedQuestion = "Which upcoming feature would improve your daily workflow the most?"
            )
        }

        val words = raw.split(Regex("\\s+")).filter { it.isNotBlank() }
        val hasQuestionMark = raw.endsWith("?")
        val isTooShort = words.size < 5
        val isDoubleBarreled = " and " in raw.lowercase() && " or " in raw.lowercase()
        val startsWithVague = raw.lowercase().startsWith("what about") || raw.lowercase().startsWith("thoughts on")

        var score = 88
        val notes = mutableListOf<String>()

        if (isTooShort) {
            score -= 28
            notes += "Add context so voters know the exact scope."
        }
        if (!hasQuestionMark) {
            score -= 10
            notes += "Frame it as a direct question ending with '?'."
        }
        if (isDoubleBarreled) {
            score -= 18
            notes += "Split combined ideas so voters only evaluate one thing."
        }
        if (startsWithVague) {
            score -= 15
            notes += "Replace open-ended phrasing with a specific choice prompt."
        }

        val cleanedBase = raw
            .removePrefix("thoughts on ")
            .removePrefix("Thoughts on ")
            .removePrefix("what about ")
            .removePrefix("What about ")
            .trim()
            .trimEnd('.', '!', '?')
            .replaceFirstChar { it.uppercase() }

        val improved = when {
            isTooShort -> "What is your top preference regarding ${cleanedBase.lowercase()}?"
            startsWithVague -> "How do you feel about ${cleanedBase.lowercase()} right now?"
            !hasQuestionMark && !cleanedBase.startsWith("Which") && !cleanedBase.startsWith("What") && !cleanedBase.startsWith("How") ->
                "Which option best reflects your view on ${cleanedBase.lowercase()}?"
            else -> "$cleanedBase?"
        }

        val feedbackText = if (notes.isEmpty()) {
            "Strong, clear question! Added crisp formatting for maximum voter engagement."
        } else {
            notes.joinToString(" ")
        }

        return AiQuestionReview(
            clarityScore = score.coerceIn(35, 98),
            feedback = feedbackText,
            improvedQuestion = improved
        )
    }
}
