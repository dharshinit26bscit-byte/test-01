package com.polliva.app.model

enum class PollCategory(val label: String) {
    ALL("All"),
    TECH("Tech"),
    DESIGN("Design"),
    LIFESTYLE("Lifestyle"),
    WORK("Work"),
    FUN("Fun")
}

enum class CommunityScope(val label: String) {
    ALL("All"),
    NEIGHBOURHOOD("Neighbourhood"),
    CITY("City"),
    COLLEGE("College"),
    LOCAL_COMMUNITY("Local Community")
}

data class PollOption(
    val id: String,
    val text: String,
    val votes: Int
)

data class PollComment(
    val id: String,
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val text: String,
    val sharedOptionText: String? = null,
    val timeAgo: String = "Just now",
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val replies: List<PollComment> = emptyList()
)

data class Poll(
    val id: String,
    val question: String,
    val description: String = "",
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val category: PollCategory,
    val customCategory: String? = null,
    val timeRemaining: String,
    val expiresAtMillis: Long = System.currentTimeMillis() + 24L * 3600L * 1000L,
    val options: List<PollOption>,
    val selectedOptionIds: Set<String> = emptySet(),
    val allowMultiple: Boolean = false,
    val allowAnonymous: Boolean = true,
    val votedAnonymously: Boolean = false,
    val location: String = "Global",
    val communityScope: CommunityScope = CommunityScope.LOCAL_COMMUNITY,
    val communityHub: String = "Downtown",
    val tags: List<String> = emptyList(),
    val hasSuspiciousActivity: Boolean = false,
    val voterTokens: Set<String> = emptySet(),
    val imageUri: String? = null,
    val coverThemeIndex: Int? = null,
    val isBookmarked: Boolean = false,
    val isTrending: Boolean = false,
    val createdByMe: Boolean = false,
    val comments: List<PollComment> = emptyList()
) {
    val totalCommentsCount: Int
        get() = comments.size + comments.sumOf { it.replies.size }
    val displayCategory: String
        get() = customCategory?.takeIf { it.isNotBlank() } ?: category.label

    val totalVotes: Int
        get() = options.sumOf { it.votes }

    val hasVoted: Boolean
        get() = selectedOptionIds.isNotEmpty()

    fun isExpiredAt(nowMillis: Long): Boolean = nowMillis >= expiresAtMillis

    val leadingOption: PollOption?
        get() = options.maxByOrNull { it.votes }

    /**
     * Measures how strongly the community agrees (0f = evenly split, 1f = unanimous).
     */
    val consensusScore: Float
        get() {
            if (totalVotes == 0 || options.size < 2) return 0f
            val maxShare = (leadingOption?.votes ?: 0).toFloat() / totalVotes.toFloat()
            val baseline = 1f / options.size.toFloat()
            return ((maxShare - baseline) / (1f - baseline)).coerceIn(0f, 1f)
        }

    val consensusLabel: String
        get() = when {
            totalVotes == 0 -> "No Votes Yet"
            consensusScore >= 0.75f -> "Unified"
            consensusScore >= 0.45f -> "Aligned"
            consensusScore >= 0.20f -> "Leaning"
            else -> "Split Debate"
        }

    fun percentageFor(option: PollOption): Float {
        if (totalVotes == 0) return 0f
        return option.votes.toFloat() / totalVotes.toFloat()
    }
}

enum class AuthStep {
    LOGIN,
    REGISTER,
    OTP_VERIFICATION
}

enum class AppThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark")
}

enum class AppLanguage(val label: String, val code: String) {
    ENGLISH("English", "en"),
    SPANISH("Español", "es"),
    FRENCH("Français", "fr"),
    HINDI("हिन्दी", "hi")
}

enum class NotificationType(val label: String) {
    NEW_POLL("New Poll"),
    VOTING_DEADLINE("Deadline"),
    TRENDING_DISCUSSION("Trending"),
    POLL_RESULTS("Results"),
    COMMUNITY_UPDATE("Community")
}

data class PollNotification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val message: String,
    val timeAgo: String = "Just now",
    val isRead: Boolean = false,
    val relatedPollId: String? = null
)

enum class BoardTopic(val label: String) {
    ALL("All"),
    LOCAL_PROBLEMS("Local Problems"),
    PUBLIC_FACILITY("Public Facility"),
    COMMUNITY_EVENTS("Community Events"),
    IMPROVEMENTS("Improvements")
}

data class DecisionProposal(
    val id: String,
    val title: String,
    val description: String,
    val topic: BoardTopic,
    val neighborhood: String,
    val status: String = "Open Vote",
    val options: List<PollOption>,
    val selectedOptionId: String? = null,
    val createdByMe: Boolean = false
) {
    val totalVotes: Int
        get() = options.sumOf { it.votes }

    val hasVoted: Boolean
        get() = selectedOptionId != null

    fun percentageFor(option: PollOption): Float {
        if (totalVotes == 0) return 0f
        return option.votes.toFloat() / totalVotes.toFloat()
    }
}

data class Achievement(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlocked: Boolean
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val handle: String,
    val initials: String,
    val points: Int,
    val streakDays: Int,
    val level: Int,
    val isCurrentUser: Boolean = false
)

data class ManagedUser(
    val id: String,
    val name: String,
    val handle: String,
    val email: String,
    val role: String = "Member",
    val trustScore: Int = 85,
    val isSuspended: Boolean = false
)

data class ReportedPollItem(
    val id: String,
    val pollId: String,
    val question: String,
    val reason: String,
    val reporterHandle: String,
    val status: String = "Pending"
)

data class FlaggedCommentItem(
    val id: String,
    val pollId: String,
    val authorHandle: String,
    val commentText: String,
    val reason: String,
    val status: String = "Pending"
)

data class PollivaUiState(
    val polls: List<Poll> = emptyList(),
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val selectedCategory: PollCategory = PollCategory.ALL,
    val searchQuery: String = "",
    val isCreateSheetOpen: Boolean = false,
    val isCreateProposalSheetOpen: Boolean = false,
    val selectedBoardTopic: BoardTopic = BoardTopic.ALL,
    val boardProposals: List<DecisionProposal> = emptyList(),
    val notifications: List<PollNotification> = emptyList(),
    val isNotificationsSheetOpen: Boolean = false,
    val isAdminDashboardOpen: Boolean = false,
    val managedUsers: List<ManagedUser> = emptyList(),
    val reportedPolls: List<ReportedPollItem> = emptyList(),
    val flaggedComments: List<FlaggedCommentItem> = emptyList(),
    val activeDiscussionPollId: String? = null,
    val isAnonymousVotingEnabled: Boolean = false,
    val verificationAlert: String? = null,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val fontScale: Float = 1.0f,
    val voiceAssistEnabled: Boolean = true,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val isAuthenticated: Boolean = false,
    val authStep: AuthStep = AuthStep.LOGIN,
    val pendingAuthName: String = "",
    val pendingAuthEmail: String = "",
    val pendingAuthPhone: String = "",
    val generatedOtp: String = "",
    val authError: String? = null,
    val userName: String = "Aria Vance",
    val userHandle: String = "@ariavance",
    val userEmail: String = "aria@polliva.app",
    val userPhone: String = "+1 555 019 2834",
    val userBio: String = "Product Designer & Poll Creator",
    val userAvatarIndex: Int = 0,
    val streakDays: Int = 6,
    val votedToday: Boolean = false,
    val userLocationPreference: String = "Global",
    val availableLocations: List<String> = listOf(
        "Global",
        "San Francisco, US",
        "New York, US",
        "London, UK",
        "Bengaluru, IN"
    ),
    val favoriteCategories: Set<PollCategory> = setOf(
        PollCategory.DESIGN,
        PollCategory.TECH
    ),
    val availableInterests: List<String> = listOf(
        "UI/UX Design",
        "Android & Kotlin",
        "AI & Tech",
        "Remote Work",
        "Productivity",
        "Startups",
        "Photography",
        "Gaming"
    ),
    val customCategories: List<String> = emptyList(),
    val selectedInterests: Set<String> = setOf(
        "UI/UX Design",
        "Android & Kotlin",
        "AI & Tech",
        "Productivity"
    )
) {
    val votesCastCount: Int
        get() = polls.count { it.hasVoted }

    val pollsCreatedCount: Int
        get() = polls.count { it.createdByMe }

    val communityScore: Int
        get() = 420 + (votesCastCount * 45) + (pollsCreatedCount * 120) + (streakDays * 25) + (selectedInterests.size * 15)

    val communityLevel: Int
        get() = (communityScore / 200).coerceAtLeast(1)

    val levelProgress: Float
        get() = (communityScore % 200) / 200f

    val userCommentsCount: Int
        get() = polls.sumOf { poll ->
            poll.comments.count { it.authorHandle == userHandle } +
                poll.comments.sumOf { c -> c.replies.count { it.authorHandle == userHandle } }
        }

    val boardVotesCount: Int
        get() = boardProposals.count { it.hasVoted } + boardProposals.count { it.createdByMe }

    val genuineParticipationScore: Int
        get() = (68 + (votesCastCount * 6) + (boardVotesCount * 5) + (streakDays * 2)).coerceIn(0, 100)

    val respectfulDiscussionScore: Int
        get() = (78 + (userCommentsCount * 7)).coerceIn(0, 100)

    val helpfulContributionScore: Int
        get() = (72 + (pollsCreatedCount * 10) + (boardProposals.count { it.createdByMe } * 12) + (polls.count { it.isBookmarked } * 3)).coerceIn(0, 100)

    val communityTrustScore: Int
        get() = ((genuineParticipationScore + respectfulDiscussionScore + helpfulContributionScore) / 3f)
            .toInt()
            .coerceIn(0, 100)

    val trustTier: String
        get() = when {
            communityTrustScore >= 85 -> "Trusted Steward"
            communityTrustScore >= 70 -> "Verified Contributor"
            communityTrustScore >= 50 -> "Rising Member"
            else -> "New Member"
        }

    val achievements: List<Achievement>
        get() = listOf(
            Achievement(
                id = "first_vote",
                title = "First Spark",
                subtitle = "Cast your first vote",
                unlocked = votesCastCount >= 1
            ),
            Achievement(
                id = "poll_creator",
                title = "Poll Architect",
                subtitle = "Launch a community poll",
                unlocked = pollsCreatedCount >= 1
            ),
            Achievement(
                id = "active_voter",
                title = "Voice of Pulse",
                subtitle = "Vote on 3+ polls",
                unlocked = votesCastCount >= 3
            ),
            Achievement(
                id = "curator",
                title = "Curator",
                subtitle = "Bookmark 2+ polls",
                unlocked = polls.count { it.isBookmarked } >= 2
            ),
            Achievement(
                id = "streak_5",
                title = "5-Day Streak",
                subtitle = "Active 5 days in a row",
                unlocked = streakDays >= 5
            )
        )
}
