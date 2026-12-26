package com.polliva.app

import com.polliva.app.ai.AiPollAssistant
import com.polliva.app.ai.VoicePollParser
import com.polliva.app.model.Poll
import com.polliva.app.model.PollCategory
import com.polliva.app.model.PollOption
import com.polliva.app.security.VoteVerificationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PollivaCoreTests {

    @Test
    fun consensusScore_evenSplitIsZero_unanimousIsOne() {
        val evenPoll = Poll(
            id = "e1",
            question = "Even?",
            authorName = "A",
            authorHandle = "@a",
            authorInitials = "A",
            category = PollCategory.TECH,
            timeRemaining = "1h",
            options = listOf(
                PollOption("1", "Opt 1", 50),
                PollOption("2", "Opt 2", 50)
            )
        )
        assertEquals(0f, evenPoll.consensusScore, 0.01f)
        assertEquals("Split Debate", evenPoll.consensusLabel)

        val unanimousPoll = evenPoll.copy(
            options = listOf(
                PollOption("1", "Opt 1", 100),
                PollOption("2", "Opt 2", 0)
            )
        )
        assertEquals(1f, unanimousPoll.consensusScore, 0.01f)
        assertEquals("Unified", unanimousPoll.consensusLabel)
    }

    @Test
    fun voteVerification_blocksDuplicateAndRapidBursts() {
        val dupCheck = VoteVerificationEngine.evaluateVoteAttempt(
            nowMillis = 10_000L,
            recentTimestamps = emptyList(),
            alreadyLockedDuplicate = true
        )
        assertFalse(dupCheck.allowed)

        val burstCheck = VoteVerificationEngine.evaluateVoteAttempt(
            nowMillis = 10_500L,
            recentTimestamps = listOf(10_000L),
            alreadyLockedDuplicate = false
        )
        assertFalse(burstCheck.allowed)
        assertTrue(burstCheck.suspiciousBurstDetected)
    }

    @Test
    fun voicePollParser_extractsInlineOptions() {
        val parsed = VoicePollParser.parseSpokenText(
            "create a poll about Coffee vs Tea vs Matcha"
        )
        assertTrue(parsed.question.endsWith("?"))
        assertEquals(listOf("Coffee", "Tea", "Matcha"), parsed.options)
    }

    @Test
    fun aiPollAssistant_improvesVagueQuestions() {
        val review = AiPollAssistant.improveQuestion("thoughts on dark mode")
        assertTrue(review.improvedQuestion.endsWith("?"))
        assertTrue(review.clarityScore in 35..98)
    }
}
