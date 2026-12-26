package com.polliva.app.security

import java.security.MessageDigest

enum class ReliabilityTier(val label: String) {
    HIGH("High Reliability"),
    VERIFIED("Verified"),
    FLAGGED("Burst Guard Active")
}

data class VerificationCheckResult(
    val allowed: Boolean,
    val reason: String? = null,
    val suspiciousBurstDetected: Boolean = false
)

object VoteVerificationEngine {

    private const val MIN_VOTE_INTERVAL_MS = 1200L
    private const val BURST_WINDOW_MS = 6000L
    private const val BURST_THRESHOLD = 4

    fun voterToken(userHandle: String, pollId: String): String {
        val raw = "${userHandle.lowercase()}::$pollId::polliva_v1"
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }.take(16)
    }

    fun evaluateVoteAttempt(
        nowMillis: Long,
        recentTimestamps: List<Long>,
        alreadyLockedDuplicate: Boolean
    ): VerificationCheckResult {
        if (alreadyLockedDuplicate) {
            return VerificationCheckResult(
                allowed = false,
                reason = "Duplicate vote blocked: your verified vote for this poll is already recorded.",
                suspiciousBurstDetected = false
            )
        }

        val lastTap = recentTimestamps.lastOrNull()
        if (lastTap != null && (nowMillis - lastTap) < MIN_VOTE_INTERVAL_MS) {
            return VerificationCheckResult(
                allowed = false,
                reason = "Suspicious rapid voting detected. Please wait a moment before changing your vote.",
                suspiciousBurstDetected = true
            )
        }

        val recentInWindow = recentTimestamps.count { (nowMillis - it) <= BURST_WINDOW_MS }
        if (recentInWindow >= BURST_THRESHOLD) {
            return VerificationCheckResult(
                allowed = false,
                reason = "Unusual voting burst detected on this poll. Cooldown protection active.",
                suspiciousBurstDetected = true
            )
        }

        return VerificationCheckResult(allowed = true)
    }

    fun calculateReliabilityScore(
        totalVotes: Int,
        hasSuspiciousActivity: Boolean
    ): Int {
        val base = if (totalVotes >= 200) 94 else if (totalVotes >= 20) 88 else 82
        val penalty = if (hasSuspiciousActivity) 18 else 0
        return (base - penalty).coerceIn(45, 99)
    }

    fun reliabilityTier(score: Int, hasSuspiciousActivity: Boolean): ReliabilityTier = when {
        hasSuspiciousActivity -> ReliabilityTier.FLAGGED
        score >= 90 -> ReliabilityTier.HIGH
        else -> ReliabilityTier.VERIFIED
    }
}
