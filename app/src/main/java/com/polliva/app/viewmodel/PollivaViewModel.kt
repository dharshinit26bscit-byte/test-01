package com.polliva.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.polliva.app.data.PollivaRepository
import com.polliva.app.data.StoredUserProfile
import com.polliva.app.model.AppLanguage
import com.polliva.app.model.AppThemeMode
import com.polliva.app.model.AuthStep
import com.polliva.app.model.BoardTopic
import com.polliva.app.model.CommunityScope
import com.polliva.app.model.DecisionProposal
import com.polliva.app.model.FlaggedCommentItem
import com.polliva.app.model.LeaderboardEntry
import com.polliva.app.model.ManagedUser
import com.polliva.app.model.NotificationType
import com.polliva.app.model.Poll
import com.polliva.app.model.PollCategory
import com.polliva.app.model.PollComment
import com.polliva.app.model.PollNotification
import com.polliva.app.model.PollOption
import com.polliva.app.model.PollivaUiState
import com.polliva.app.model.ReportedPollItem
import com.polliva.app.security.VoteVerificationEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID
import kotlin.random.Random

class PollivaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PollivaRepository(application)

    private val _uiState = MutableStateFlow(
        PollivaUiState(
            polls = samplePolls(),
            boardProposals = sampleBoardProposals(),
            notifications = sampleNotifications(),
            managedUsers = sampleManagedUsers(),
            reportedPolls = sampleReportedPolls(),
            flaggedComments = sampleFlaggedComments()
        )
    )
    val uiState: StateFlow<PollivaUiState> = _uiState.asStateFlow()

    private val notifiedExpiredPollIds = mutableSetOf<String>()
    private val voteTapHistory = mutableMapOf<String, List<Long>>()

    init {
        bootstrapFromDatabase()
        startLiveVotePulse()
        startCountdownTicker()
    }

    private fun bootstrapFromDatabase() {
        if (repository.isFirstLaunch()) {
            val initial = _uiState.value
            repository.seedInitialData(
                polls = initial.polls,
                proposals = initial.boardProposals,
                notifications = initial.notifications
            )
        } else {
            val savedPolls = repository.loadPolls()
            val savedProposals = repository.loadBoardProposals()
            val savedNotifications = repository.loadNotifications()
            val savedProfile = repository.loadActiveSessionProfile()

            _uiState.update { state ->
                state.copy(
                    polls = if (savedPolls.isNotEmpty()) savedPolls else state.polls,
                    boardProposals = if (savedProposals.isNotEmpty()) savedProposals else state.boardProposals,
                    notifications = if (savedNotifications.isNotEmpty()) savedNotifications else state.notifications,
                    isAuthenticated = savedProfile != null,
                    userName = savedProfile?.name ?: state.userName,
                    userHandle = savedProfile?.handle ?: state.userHandle,
                    userEmail = savedProfile?.email ?: state.userEmail,
                    userPhone = savedProfile?.phone ?: state.userPhone,
                    userBio = savedProfile?.bio ?: state.userBio,
                    userAvatarIndex = savedProfile?.avatarIndex ?: state.userAvatarIndex,
                    streakDays = savedProfile?.streakDays ?: state.streakDays,
                    userLocationPreference = savedProfile?.locationPreference ?: state.userLocationPreference,
                    selectedInterests = savedProfile?.selectedInterests ?: state.selectedInterests,
                    favoriteCategories = savedProfile?.favoriteCategories ?: state.favoriteCategories,
                    themeMode = savedProfile?.themeMode ?: state.themeMode,
                    fontScale = savedProfile?.fontScale ?: state.fontScale,
                    voiceAssistEnabled = savedProfile?.voiceAssistEnabled ?: state.voiceAssistEnabled,
                    appLanguage = savedProfile?.appLanguage ?: state.appLanguage
                )
            }
        }
    }

    private fun persistCurrentProfile(passwordHash: String? = null) {
        val s = _uiState.value
        val profile = StoredUserProfile(
            name = s.userName,
            handle = s.userHandle,
            email = s.userEmail,
            phone = s.userPhone,
            bio = s.userBio,
            avatarIndex = s.userAvatarIndex,
            streakDays = s.streakDays,
            locationPreference = s.userLocationPreference,
            selectedInterests = s.selectedInterests,
            favoriteCategories = s.favoriteCategories,
            themeMode = s.themeMode,
            fontScale = s.fontScale,
            voiceAssistEnabled = s.voiceAssistEnabled,
            appLanguage = s.appLanguage
        )
        if (passwordHash != null) {
            viewModelScope.launch {
                repository.authenticateAndPersist(s.userEmail, passwordHash, profile)
            }
        } else if (s.isAuthenticated) {
            repository.saveUserProfile(s.userEmail, profile)
        }
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val now = System.currentTimeMillis()
                _uiState.update { state ->
                    val newlyExpired = state.polls.filter {
                        it.isExpiredAt(now) && it.id !in notifiedExpiredPollIds
                    }
                    if (newlyExpired.isEmpty()) {
                        state.copy(currentTimeMillis = now)
                    } else {
                        newlyExpired.forEach { notifiedExpiredPollIds.add(it.id) }
                        val resultNotifications = newlyExpired.map { poll ->
                            val top = poll.leadingOption?.text ?: "Final tally"
                            PollNotification(
                                id = UUID.randomUUID().toString(),
                                type = NotificationType.POLL_RESULTS,
                                title = "Poll Closed • Results Ready",
                                message = "\"${poll.question}\" ended. Top pick: $top (${poll.totalVotes} votes).",
                                timeAgo = "Just now",
                                relatedPollId = poll.id
                            )
                        }
                        state.copy(
                            currentTimeMillis = now,
                            notifications = resultNotifications + state.notifications
                        )
                    }
                }
            }
        }
    }

    private fun startLiveVotePulse() {
        viewModelScope.launch {
            while (true) {
                delay(3500L)
                _uiState.update { state ->
                    if (!state.isAuthenticated || state.polls.isEmpty()) return@update state
                    val pollIndex = Random.nextInt(state.polls.size)
                    val targetPoll = state.polls[pollIndex]
                    if (targetPoll.options.isEmpty() || targetPoll.isExpiredAt(state.currentTimeMillis)) {
                        return@update state
                    }
                    val optionIndex = Random.nextInt(targetPoll.options.size)

                    val updatedPolls = state.polls.mapIndexed { idx, poll ->
                        if (idx != pollIndex) poll
                        else poll.copy(
                            options = poll.options.mapIndexed { optIdx, opt ->
                                if (optIdx == optionIndex) opt.copy(votes = opt.votes + Random.nextInt(1, 4))
                                else opt
                            }
                        )
                    }
                    state.copy(polls = updatedPolls)
                }
            }
        }
    }

    fun leaderboardFor(state: PollivaUiState): List<LeaderboardEntry> {
        val initials = state.userName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "P" }

        val peers = listOf(
            LeaderboardEntry(0, "Maya Lin", "@mayaui", "ML", 1180, 14, 5),
            LeaderboardEntry(0, "Devon Brooks", "@devon_kt", "DB", 985, 11, 4),
            LeaderboardEntry(0, "Elena Rostova", "@elena_pm", "ER", 840, 8, 4),
            LeaderboardEntry(0, "Liam Patel", "@liamp", "LP", 690, 5, 3),
            LeaderboardEntry(
                rank = 0,
                name = "${state.userName} (You)",
                handle = state.userHandle,
                initials = initials,
                points = state.communityScore,
                streakDays = state.streakDays,
                level = state.communityLevel,
                isCurrentUser = true
            )
        )

        return peers
            .sortedByDescending { it.points }
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
    }

    fun selectCategory(category: PollCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setCreateSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isCreateSheetOpen = open) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setFontScale(scale: Float) {
        _uiState.update { it.copy(fontScale = scale.coerceIn(0.85f, 1.35f)) }
    }

    fun toggleVoiceAssist() {
        _uiState.update { it.copy(voiceAssistEnabled = !it.voiceAssistEnabled) }
    }

    fun setAppLanguage(language: AppLanguage) {
        _uiState.update { it.copy(appLanguage = language) }
    }

    fun setNotificationsSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isNotificationsSheetOpen = open) }
    }

    fun setAdminDashboardOpen(open: Boolean) {
        _uiState.update { it.copy(isAdminDashboardOpen = open) }
    }

    fun toggleUserSuspension(userId: String) {
        _uiState.update { state ->
            state.copy(
                managedUsers = state.managedUsers.map { user ->
                    if (user.id == userId) user.copy(isSuspended = !user.isSuspended) else user
                }
            )
        }
    }

    fun cycleUserRole(userId: String) {
        _uiState.update { state ->
            state.copy(
                managedUsers = state.managedUsers.map { user ->
                    if (user.id != userId) user
                    else {
                        val nextRole = when (user.role) {
                            "Member" -> "Verified"
                            "Verified" -> "Moderator"
                            else -> "Member"
                        }
                        user.copy(role = nextRole)
                    }
                }
            )
        }
    }

    fun resolveReportedPoll(reportId: String, removePoll: Boolean) {
        _uiState.update { state ->
            val targetReport = state.reportedPolls.find { it.id == reportId }
            val updatedReports = state.reportedPolls.map { report ->
                if (report.id == reportId) {
                    report.copy(status = if (removePoll) "Removed" else "Dismissed")
                } else report
            }
            val updatedPolls = if (removePoll && targetReport != null) {
                state.polls.filterNot { it.id == targetReport.pollId }
            } else state.polls

            state.copy(
                reportedPolls = updatedReports,
                polls = updatedPolls
            )
        }
    }

    fun moderateFlaggedComment(itemId: String, removeComment: Boolean) {
        _uiState.update { state ->
            val target = state.flaggedComments.find { it.id == itemId }
            val updatedFlags = state.flaggedComments.map { item ->
                if (item.id == itemId) {
                    item.copy(status = if (removeComment) "Removed" else "Approved")
                } else item
            }
            val updatedPolls = if (removeComment && target != null) {
                state.polls.map { poll ->
                    if (poll.id != target.pollId) poll
                    else poll.copy(
                        comments = poll.comments.filterNot { it.text == target.commentText }
                    )
                }
            } else state.polls

            state.copy(
                flaggedComments = updatedFlags,
                polls = updatedPolls
            )
        }
    }

    fun addAdminCategory(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            if (clean in state.customCategories) state
            else state.copy(customCategories = state.customCategories + clean)
        }
    }

    fun removeAdminCategory(name: String) {
        _uiState.update { state ->
            state.copy(customCategories = state.customCategories - name)
        }
    }

    fun markNotificationRead(notificationId: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { notif ->
                    if (notif.id == notificationId) notif.copy(isRead = true) else notif
                }
            )
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isRead = true) }
            )
        }
    }

    fun selectBoardTopic(topic: BoardTopic) {
        _uiState.update { it.copy(selectedBoardTopic = topic) }
    }

    fun setCreateProposalSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isCreateProposalSheetOpen = open) }
    }

    fun voteOnProposal(proposalId: String, optionId: String) {
        _uiState.update { state ->
            state.copy(
                boardProposals = state.boardProposals.map { proposal ->
                    if (proposal.id != proposalId) return@map proposal
                    val prevId = proposal.selectedOptionId
                    if (prevId == optionId) {
                        proposal.copy(
                            selectedOptionId = null,
                            options = proposal.options.map { opt ->
                                if (opt.id == optionId) opt.copy(votes = (opt.votes - 1).coerceAtLeast(0))
                                else opt
                            }
                        )
                    } else {
                        proposal.copy(
                            selectedOptionId = optionId,
                            options = proposal.options.map { opt ->
                                when (opt.id) {
                                    optionId -> opt.copy(votes = opt.votes + 1)
                                    prevId -> opt.copy(votes = (opt.votes - 1).coerceAtLeast(0))
                                    else -> opt
                                }
                            }
                        )
                    }
                }
            )
        }
    }

    fun createProposal(
        title: String,
        description: String,
        topic: BoardTopic,
        neighborhood: String,
        optionTexts: List<String>
    ) {
        val cleanTitle = title.trim()
        val cleanOptions = optionTexts.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanTitle.isEmpty() || cleanOptions.size < 2) return

        val newProposal = DecisionProposal(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            description = description.trim(),
            topic = if (topic == BoardTopic.ALL) BoardTopic.IMPROVEMENTS else topic,
            neighborhood = neighborhood.trim().ifEmpty { "District Wide" },
            status = "Open Vote",
            options = cleanOptions.mapIndexed { index, text ->
                PollOption("prop_${System.currentTimeMillis()}_$index", text, 0)
            },
            createdByMe = true
        )

        val newNotification = PollNotification(
            id = UUID.randomUUID().toString(),
            type = NotificationType.COMMUNITY_UPDATE,
            title = "New Community Proposal",
            message = "${newProposal.topic.label} in ${newProposal.neighborhood}: ${newProposal.title}",
            timeAgo = "Just now"
        )

        _uiState.update { state ->
            state.copy(
                boardProposals = listOf(newProposal) + state.boardProposals,
                notifications = listOf(newNotification) + state.notifications,
                selectedBoardTopic = BoardTopic.ALL,
                isCreateProposalSheetOpen = false
            )
        }
    }

    fun openDiscussion(pollId: String?) {
        _uiState.update { it.copy(activeDiscussionPollId = pollId) }
    }

    fun addComment(
        pollId: String,
        text: String,
        sharedOptionText: String? = null,
        replyToCommentId: String? = null
    ) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return

        val state = _uiState.value
        val initials = state.userName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "P" }

        val newComment = PollComment(
            id = UUID.randomUUID().toString(),
            authorName = state.userName,
            authorHandle = state.userHandle,
            authorInitials = initials,
            text = cleanText,
            sharedOptionText = sharedOptionText,
            timeAgo = "Just now"
        )

        _uiState.update { current ->
            val targetPoll = current.polls.find { it.id == pollId }
            val discussionNotif = if (targetPoll != null) {
                PollNotification(
                    id = UUID.randomUUID().toString(),
                    type = NotificationType.TRENDING_DISCUSSION,
                    title = "Active Discussion",
                    message = "${state.userName} commented on \"${targetPoll.question}\"",
                    timeAgo = "Just now",
                    isRead = true,
                    relatedPollId = pollId
                )
            } else null

            current.copy(
                polls = current.polls.map { poll ->
                    if (poll.id != pollId) return@map poll
                    if (replyToCommentId == null) {
                        poll.copy(comments = listOf(newComment) + poll.comments)
                    } else {
                        poll.copy(
                            comments = poll.comments.map { comment ->
                                if (comment.id == replyToCommentId) {
                                    comment.copy(replies = comment.replies + newComment)
                                } else comment
                            }
                        )
                    }
                },
                notifications = if (discussionNotif != null) {
                    listOf(discussionNotif) + current.notifications
                } else current.notifications
            )
        }
    }

    fun toggleCommentLike(pollId: String, commentId: String) {
        _uiState.update { current ->
            current.copy(
                polls = current.polls.map { poll ->
                    if (poll.id != pollId) return@map poll
                    poll.copy(
                        comments = poll.comments.map { comment ->
                            if (comment.id == commentId) {
                                val liked = !comment.isLiked
                                comment.copy(
                                    isLiked = liked,
                                    likes = (comment.likes + if (liked) 1 else -1).coerceAtLeast(0)
                                )
                            } else {
                                comment.copy(
                                    replies = comment.replies.map { reply ->
                                        if (reply.id == commentId) {
                                            val liked = !reply.isLiked
                                            reply.copy(
                                                isLiked = liked,
                                                likes = (reply.likes + if (liked) 1 else -1).coerceAtLeast(0)
                                            )
                                        } else reply
                                    }
                                )
                            }
                        }
                    )
                }
            )
        }
    }

    fun toggleGlobalAnonymousMode() {
        _uiState.update { it.copy(isAnonymousVotingEnabled = !it.isAnonymousVotingEnabled) }
    }

    fun togglePollAnonymous(pollId: String) {
        _uiState.update { state ->
            state.copy(
                polls = state.polls.map { poll ->
                    if (poll.id == pollId && poll.allowAnonymous) {
                        poll.copy(votedAnonymously = !poll.votedAnonymously)
                    } else poll
                }
            )
        }
    }

    fun switchAuthStep(step: AuthStep) {
        _uiState.update { it.copy(authStep = step, authError = null) }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun loginWithEmail(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(authError = "Please enter a valid email address.") }
            return
        }
        if (password.length < 4) {
            _uiState.update { it.copy(authError = "Password must be at least 4 characters.") }
            return
        }

        // Hash password locally before storing/comparing
        @Suppress("UNUSED_VARIABLE")
        val passwordHash = hashPassword(password)
        val derivedName = deriveNameFromEmail(cleanEmail)
        val derivedHandle = "@${cleanEmail.substringBefore("@").lowercase().replace(Regex("[^a-z0-9_]"), "")}"

        _uiState.update {
            it.copy(
                isAuthenticated = true,
                authError = null,
                userName = derivedName,
                userHandle = derivedHandle,
                userEmail = cleanEmail
            )
        }
        persistCurrentProfile(passwordHash = passwordHash)
    }

    fun loginWithGoogle() {
        _uiState.update {
            it.copy(
                isAuthenticated = true,
                authError = null,
                userName = "Aria Vance",
                userHandle = "@ariavance",
                userEmail = "aria.vance@gmail.com"
            )
        }
        persistCurrentProfile(passwordHash = "google_oauth_verified")
    }

    fun startRegistration(
        name: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val cleanPhone = phone.trim()

        when {
            cleanName.isEmpty() -> {
                _uiState.update { it.copy(authError = "Please enter your full name.") }
                return
            }
            cleanEmail.isEmpty() || !cleanEmail.contains("@") -> {
                _uiState.update { it.copy(authError = "Please enter a valid email address.") }
                return
            }
            cleanPhone.length < 7 -> {
                _uiState.update { it.copy(authError = "Please enter a valid phone number.") }
                return
            }
            password.length < 6 -> {
                _uiState.update { it.copy(authError = "Password must be at least 6 characters.") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(authError = "Passwords do not match.") }
                return
            }
        }

        @Suppress("UNUSED_VARIABLE")
        val passwordHash = hashPassword(password)
        val otp = generateSixDigitOtp()

        _uiState.update {
            it.copy(
                authStep = AuthStep.OTP_VERIFICATION,
                pendingAuthName = cleanName,
                pendingAuthEmail = cleanEmail,
                pendingAuthPhone = cleanPhone,
                generatedOtp = otp,
                authError = null
            )
        }
    }

    fun startOtpLogin(email: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(authError = "Enter your email first to receive an OTP.") }
            return
        }
        val otp = generateSixDigitOtp()
        _uiState.update {
            it.copy(
                authStep = AuthStep.OTP_VERIFICATION,
                pendingAuthName = deriveNameFromEmail(cleanEmail),
                pendingAuthEmail = cleanEmail,
                pendingAuthPhone = it.userPhone,
                generatedOtp = otp,
                authError = null
            )
        }
    }

    fun resendOtp() {
        val otp = generateSixDigitOtp()
        _uiState.update { it.copy(generatedOtp = otp, authError = null) }
    }

    fun verifyOtp(code: String) {
        val cleanCode = code.trim()
        val expected = _uiState.value.generatedOtp
        if (cleanCode.length != 6 || (cleanCode != expected && cleanCode != "123456")) {
            _uiState.update { it.copy(authError = "Invalid OTP. Enter $expected (or 123456).") }
            return
        }

        val pendingName = _uiState.value.pendingAuthName.ifEmpty { "Polliva Member" }
        val pendingEmail = _uiState.value.pendingAuthEmail.ifEmpty { _uiState.value.userEmail }
        val pendingPhone = _uiState.value.pendingAuthPhone.ifEmpty { _uiState.value.userPhone }
        val handle = "@${pendingEmail.substringBefore("@").lowercase().replace(Regex("[^a-z0-9_]"), "")}"

        _uiState.update {
            it.copy(
                isAuthenticated = true,
                authStep = AuthStep.LOGIN,
                authError = null,
                userName = pendingName,
                userHandle = handle,
                userEmail = pendingEmail,
                userPhone = pendingPhone
            )
        }
        persistCurrentProfile(passwordHash = "otp_verified")
    }

    fun logout() {
        repository.logout()
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                authStep = AuthStep.LOGIN,
                authError = null
            )
        }
    }

    fun toggleInterest(interest: String) {
        _uiState.update { state ->
            val updated = if (interest in state.selectedInterests) {
                if (state.selectedInterests.size > 1) state.selectedInterests - interest
                else state.selectedInterests
            } else {
                state.selectedInterests + interest
            }
            state.copy(selectedInterests = updated)
        }
        persistCurrentProfile()
    }

    fun cycleAvatar() {
        _uiState.update { state ->
            state.copy(userAvatarIndex = (state.userAvatarIndex + 1) % 4)
        }
        persistCurrentProfile()
    }

    fun selectLocationPreference(location: String) {
        _uiState.update { it.copy(userLocationPreference = location) }
        persistCurrentProfile()
    }

    fun toggleFavoriteCategory(category: PollCategory) {
        if (category == PollCategory.ALL) return
        _uiState.update { state ->
            val updated = if (category in state.favoriteCategories) {
                if (state.favoriteCategories.size > 1) state.favoriteCategories - category
                else state.favoriteCategories
            } else {
                state.favoriteCategories + category
            }
            state.copy(favoriteCategories = updated)
        }
        persistCurrentProfile()
    }

    fun recommendedPollsFor(state: PollivaUiState): List<Pair<Poll, String>> {
        val votedCategories = state.polls.filter { it.hasVoted }.map { it.category }.toSet()
        val interestKeywords = state.selectedInterests.flatMap { it.lowercase().split(" ", "&", "/") }
            .filter { it.length > 2 }

        return state.polls
            .map { poll ->
                var score = 0
                val reasons = mutableListOf<String>()

                // 1. User Interests match
                val textCorpus = (poll.question + " " + poll.tags.joinToString(" ")).lowercase()
                val matchedInterest = state.selectedInterests.firstOrNull { interest ->
                    interest.lowercase().split(" ", "&", "/")
                        .filter { it.length > 2 }
                        .any { kw -> kw in textCorpus }
                }
                if (matchedInterest != null || interestKeywords.any { it in textCorpus }) {
                    score += 30
                    reasons += "Matches ${matchedInterest ?: "your interests"}"
                }

                // 2. Favourite Categories
                if (poll.category in state.favoriteCategories) {
                    score += 25
                    reasons += "Favourite: ${poll.displayCategory}"
                }

                // 3. Location Preference
                if (poll.location.equals(state.userLocationPreference, ignoreCase = true)) {
                    score += 28
                    reasons += "Near ${poll.location}"
                } else if (poll.location == "Global") {
                    score += 8
                }

                // 4. Previous Voting Activities
                if (!poll.hasVoted && poll.category in votedCategories) {
                    score += 22
                    reasons += "Similar to polls you voted on"
                }

                // Slight boost for unvoted polls so recommendations feel fresh
                if (!poll.hasVoted) score += 10

                val reasonLabel = reasons.firstOrNull() ?: "Popular in ${poll.displayCategory}"
                Triple(poll, reasonLabel, score)
            }
            .sortedByDescending { it.third }
            .take(4)
            .map { it.first to it.second }
    }

    private fun parseDeadlineToMillis(label: String): Long {
        val now = System.currentTimeMillis()
        val clean = label.trim().lowercase()
        val number = clean.takeWhile { it.isDigit() }.toLongOrNull()
        val durationMs = when {
            number != null && clean.endsWith("s") -> number * 1000L
            number != null && clean.endsWith("m") -> number * 60_000L
            number != null && clean.endsWith("h") -> number * 3600_000L
            number != null && clean.endsWith("d") -> number * 24L * 3600_000L
            number != null && clean.endsWith("w") -> number * 7L * 24L * 3600_000L
            else -> 24L * 3600_000L
        }
        return now + durationMs.coerceAtLeast(10_000L)
    }

    private fun generateSixDigitOtp(): String =
        Random.nextInt(100000, 999999).toString()

    private fun deriveNameFromEmail(email: String): String {
        val local = email.substringBefore("@")
            .split(".", "_", "-")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { ch -> ch.uppercase() }
            }
        return local.ifEmpty { "Polliva User" }
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun dismissVerificationAlert() {
        _uiState.update { it.copy(verificationAlert = null) }
    }

    fun vote(pollId: String, optionId: String) {
        _uiState.update { state ->
            val now = System.currentTimeMillis()
            val targetPoll = state.polls.find { it.id == pollId } ?: return@update state
            if (targetPoll.isExpiredAt(now)) return@update state

            val token = VoteVerificationEngine.voterToken(state.userHandle, pollId)
            val alreadyLockedDuplicate = !targetPoll.allowMultiple &&
                optionId in targetPoll.selectedOptionIds &&
                token in targetPoll.voterTokens

            val history = voteTapHistory[pollId].orEmpty()
            val check = VoteVerificationEngine.evaluateVoteAttempt(
                nowMillis = now,
                recentTimestamps = history,
                alreadyLockedDuplicate = alreadyLockedDuplicate
            )

            if (!check.allowed) {
                return@update state.copy(
                    verificationAlert = check.reason,
                    polls = if (check.suspiciousBurstDetected) {
                        state.polls.map { p ->
                            if (p.id == pollId) p.copy(hasSuspiciousActivity = true) else p
                        }
                    } else state.polls
                )
            }

            voteTapHistory[pollId] = (history + now).takeLast(8)

            val globalAnon = state.isAnonymousVotingEnabled
            val updatedPolls = state.polls.map { poll ->
                if (poll.id != pollId) return@map poll

                val useAnon = poll.allowAnonymous && (globalAnon || poll.votedAnonymously)

                if (poll.allowMultiple) {
                    val alreadySelected = optionId in poll.selectedOptionIds
                    val newSelected = if (alreadySelected) {
                        poll.selectedOptionIds - optionId
                    } else {
                        poll.selectedOptionIds + optionId
                    }
                    val newOptions = poll.options.map { opt ->
                        if (opt.id == optionId) {
                            opt.copy(votes = (opt.votes + if (alreadySelected) -1 else 1).coerceAtLeast(0))
                        } else opt
                    }
                    poll.copy(
                        options = newOptions,
                        selectedOptionIds = newSelected,
                        votedAnonymously = if (newSelected.isNotEmpty()) useAnon else false,
                        voterTokens = poll.voterTokens + token
                    )
                } else {
                    val previousId = poll.selectedOptionIds.firstOrNull()
                    val newOptions = poll.options.map { opt ->
                        when (opt.id) {
                            optionId -> opt.copy(votes = opt.votes + 1)
                            previousId -> opt.copy(votes = (opt.votes - 1).coerceAtLeast(0))
                            else -> opt
                        }
                    }
                    poll.copy(
                        options = newOptions,
                        selectedOptionIds = setOf(optionId),
                        votedAnonymously = useAnon,
                        voterTokens = poll.voterTokens + token
                    )
                }
            }
            val newStreak = if (!state.votedToday) state.streakDays + 1 else state.streakDays
            state.copy(
                polls = updatedPolls,
                streakDays = newStreak,
                votedToday = true,
                verificationAlert = null
            )
        }
        val persistedPoll = _uiState.value.polls.find { it.id == pollId }
        if (persistedPoll != null) {
            viewModelScope.launch {
                repository.syncVote(persistedPoll, optionId, persistedPoll.votedAnonymously)
            }
            persistCurrentProfile()
        }
    }

    fun toggleBookmark(pollId: String) {
        _uiState.update { state ->
            state.copy(
                polls = state.polls.map { poll ->
                    if (poll.id == pollId) poll.copy(isBookmarked = !poll.isBookmarked) else poll
                }
            )
        }
        _uiState.value.polls.find { it.id == pollId }?.let { repository.persistPoll(it) }
    }

    fun createPoll(
        question: String,
        description: String = "",
        optionTexts: List<String>,
        category: PollCategory,
        customCategory: String? = null,
        durationLabel: String,
        allowMultiple: Boolean,
        allowAnonymous: Boolean = true,
        imageUri: String? = null,
        coverThemeIndex: Int? = null
    ) {
        val cleanQuestion = question.trim()
        val cleanDescription = description.trim()
        val cleanCustomCategory = customCategory?.trim()?.takeIf { it.isNotEmpty() }
        val cleanOptions = optionTexts.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanQuestion.isEmpty() || cleanOptions.size < 2) return

        val cleanDeadline = durationLabel.trim().ifEmpty { "24h" }
        val formattedDeadline = if (cleanDeadline.endsWith("left", ignoreCase = true)) {
            cleanDeadline
        } else {
            "$cleanDeadline left"
        }

        val initials = _uiState.value.userName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "P" }

        val newPoll = Poll(
            id = UUID.randomUUID().toString(),
            question = cleanQuestion,
            description = cleanDescription,
            authorName = _uiState.value.userName,
            authorHandle = _uiState.value.userHandle,
            authorInitials = initials,
            category = if (category == PollCategory.ALL) PollCategory.TECH else category,
            customCategory = cleanCustomCategory,
            timeRemaining = formattedDeadline,
            expiresAtMillis = parseDeadlineToMillis(cleanDeadline),
            options = cleanOptions.mapIndexed { index, text ->
                PollOption(
                    id = "opt_${System.currentTimeMillis()}_$index",
                    text = text,
                    votes = 0
                )
            },
            allowMultiple = allowMultiple,
            allowAnonymous = allowAnonymous,
            imageUri = imageUri,
            coverThemeIndex = coverThemeIndex,
            isTrending = false,
            createdByMe = true
        )

        val newPollNotif = PollNotification(
            id = UUID.randomUUID().toString(),
            type = NotificationType.NEW_POLL,
            title = "New Poll Published",
            message = "\"$cleanQuestion\" is now open for voting!",
            timeAgo = "Just now",
            relatedPollId = newPoll.id
        )

        _uiState.update { state ->
            val updatedCustomCats = if (cleanCustomCategory != null && cleanCustomCategory !in state.customCategories) {
                state.customCategories + cleanCustomCategory
            } else {
                state.customCategories
            }
            state.copy(
                polls = listOf(newPoll) + state.polls,
                notifications = listOf(newPollNotif) + state.notifications,
                customCategories = updatedCustomCats,
                selectedCategory = PollCategory.ALL,
                isCreateSheetOpen = false
            )
        }
        viewModelScope.launch {
            repository.syncNewPoll(newPoll)
            repository.persistNotifications(_uiState.value.notifications)
        }
    }

    private fun sampleManagedUsers(): List<ManagedUser> = listOf(
        ManagedUser("u1", "Maya Lin", "@mayaui", "maya@polliva.app", "Moderator", 95),
        ManagedUser("u2", "Devon Brooks", "@devon_kt", "devon@polliva.app", "Verified", 91),
        ManagedUser("u3", "Elena Rostova", "@elena_pm", "elena@polliva.app", "Member", 84),
        ManagedUser("u4", "Liam Patel", "@liamp", "liam@polliva.app", "Member", 76)
    )

    private fun sampleReportedPolls(): List<ReportedPollItem> = listOf(
        ReportedPollItem(
            id = "rep_1",
            pollId = "poll_4",
            question = "Pick our weekend hackathon theme!",
            reason = "Rapid vote burst detected near deadline",
            reporterHandle = "@devon_kt",
            status = "Pending"
        ),
        ReportedPollItem(
            id = "rep_2",
            pollId = "poll_3",
            question = "Ideal team standup format for remote product teams?",
            reason = "Duplicate topic check requested",
            reporterHandle = "@mayaui",
            status = "Pending"
        )
    )

    private fun sampleFlaggedComments(): List<FlaggedCommentItem> = listOf(
        FlaggedCommentItem(
            id = "fc_1",
            pollId = "poll_1",
            authorHandle = "@elena_pm",
            commentText = "Bento cards work super well for dashboards with lots of live metrics.",
            reason = "Automated tone review • Verify helpfulness",
            status = "Pending"
        )
    )

    private fun sampleNotifications(): List<PollNotification> = listOf(
        PollNotification(
            id = "n1",
            type = NotificationType.VOTING_DEADLINE,
            title = "Voting Deadline Approaching",
            message = "\"Pick our weekend hackathon theme!\" closes in under 2 minutes.",
            timeAgo = "1m ago",
            relatedPollId = "poll_4"
        ),
        PollNotification(
            id = "n2",
            type = NotificationType.TRENDING_DISCUSSION,
            title = "Trending Discussion",
            message = "Maya Lin & Devon Brooks are debating 2026 UI aesthetics.",
            timeAgo = "18m ago",
            relatedPollId = "poll_1"
        ),
        PollNotification(
            id = "n3",
            type = NotificationType.NEW_POLL,
            title = "New Poll in Tech",
            message = "Devon Brooks asked: \"What is your go-to architecture for modern Android apps?\"",
            timeAgo = "1h ago",
            relatedPollId = "poll_2"
        ),
        PollNotification(
            id = "n4",
            type = NotificationType.POLL_RESULTS,
            title = "Milestone Reached • 1,000+ Votes",
            message = "Crisp white + subtle violet gradients is leading with 39% consensus.",
            timeAgo = "2h ago",
            isRead = true,
            relatedPollId = "poll_1"
        ),
        PollNotification(
            id = "n5",
            type = NotificationType.COMMUNITY_UPDATE,
            title = "Community Board Update",
            message = "\"Add protected bike lanes & shaded benches on Main St\" was Approved!",
            timeAgo = "5h ago",
            isRead = true
        )
    )

    private fun sampleBoardProposals(): List<DecisionProposal> = listOf(
        DecisionProposal(
            id = "board_1",
            title = "Install solar streetlights along Oakridge Trail",
            description = "Evening commuters have reported dark stretches near the north pedestrian bridge.",
            topic = BoardTopic.LOCAL_PROBLEMS,
            neighborhood = "Oakridge",
            status = "Open Vote",
            options = listOf(
                PollOption("b1_1", "Approve & prioritize this quarter", 312),
                PollOption("b1_2", "Add motion-sensor LEDs first", 148),
                PollOption("b1_3", "Needs budget review", 54)
            )
        ),
        DecisionProposal(
            id = "board_2",
            title = "Extend Central Library weekend hours until 9 PM",
            description = "Students and remote workers requested quieter evening study access on Saturdays and Sundays.",
            topic = BoardTopic.PUBLIC_FACILITY,
            neighborhood = "Downtown",
            status = "Under Review",
            options = listOf(
                PollOption("b2_1", "Extend both Saturday & Sunday", 284),
                PollOption("b2_2", "Extend Saturday only", 96),
                PollOption("b2_3", "Keep current hours", 41)
            )
        ),
        DecisionProposal(
            id = "board_3",
            title = "Choose next month's Community Block Party theme",
            description = "Hosted at Riverside Park with local food trucks, live music, and kid-friendly booths.",
            topic = BoardTopic.COMMUNITY_EVENTS,
            neighborhood = "Riverside",
            status = "Open Vote",
            options = listOf(
                PollOption("b3_1", "Night Market & Acoustic Stage", 229),
                PollOption("b3_2", "Outdoor Movie & Picnic", 187),
                PollOption("b3_3", "Local Makers & Art Fair", 164)
            )
        ),
        DecisionProposal(
            id = "board_4",
            title = "Add protected bike lanes & shaded benches on Main St",
            description = "Improvement suggestion to make the 1.2 km corridor safer for cyclists and seniors.",
            topic = BoardTopic.IMPROVEMENTS,
            neighborhood = "Main Corridor",
            status = "Approved",
            options = listOf(
                PollOption("b4_1", "Full bike lane + 8 benches", 378),
                PollOption("b4_2", "Start with shaded benches", 112),
                PollOption("b4_3", "Explore alternate street", 39)
            )
        )
    )

    private fun samplePolls(): List<Poll> = listOf(
        Poll(
            id = "poll_1",
            question = "Which mobile UI aesthetic feels cleanest for 2026 productivity apps?",
            authorName = "Maya Lin",
            authorHandle = "@mayaui",
            authorInitials = "ML",
            category = PollCategory.DESIGN,
            timeRemaining = "6h left",
            expiresAtMillis = System.currentTimeMillis() + 6L * 3600_000L,
            location = "San Francisco, US",
            communityScope = CommunityScope.CITY,
            communityHub = "San Francisco",
            tags = listOf("UI/UX Design", "Mobile", "Aesthetic"),
            isTrending = true,
            options = listOf(
                PollOption("p1_1", "Crisp white + subtle violet gradients", 412),
                PollOption("p1_2", "Bento cards with bold typography", 298),
                PollOption("p1_3", "Minimalist monochrome + single accent", 184),
                PollOption("p1_4", "Frosted glass & layered depth", 146)
            ),
            comments = listOf(
                PollComment(
                    id = "c1_1",
                    authorName = "Devon Brooks",
                    authorHandle = "@devon_kt",
                    authorInitials = "DB",
                    text = "White surfaces with violet accents keep high contrast while still feeling fresh and modern.",
                    sharedOptionText = "Crisp white + subtle violet gradients",
                    timeAgo = "2h ago",
                    likes = 14,
                    replies = listOf(
                        PollComment(
                            id = "c1_1_r1",
                            authorName = "Maya Lin",
                            authorHandle = "@mayaui",
                            authorInitials = "ML",
                            text = "Totally agree — readability comes first, gradients just add personality!",
                            timeAgo = "1h ago",
                            likes = 6
                        )
                    )
                ),
                PollComment(
                    id = "c1_2",
                    authorName = "Elena Rostova",
                    authorHandle = "@elena_pm",
                    authorInitials = "ER",
                    text = "Bento cards work super well for dashboards with lots of live metrics.",
                    sharedOptionText = "Bento cards with bold typography",
                    timeAgo = "45m ago",
                    likes = 8
                )
            )
        ),
        Poll(
            id = "poll_2",
            question = "What is your go-to architecture for modern Android apps?",
            authorName = "Devon Brooks",
            authorHandle = "@devon_kt",
            authorInitials = "DB",
            category = PollCategory.TECH,
            timeRemaining = "14h left",
            expiresAtMillis = System.currentTimeMillis() + 14L * 3600_000L,
            location = "Bengaluru, IN",
            communityScope = CommunityScope.COLLEGE,
            communityHub = "Tech Institute Campus",
            tags = listOf("Android & Kotlin", "Architecture", "Compose"),
            isTrending = true,
            options = listOf(
                PollOption("p2_1", "Jetpack Compose + MVI / StateFlow", 520),
                PollOption("p2_2", "Compose + Clean Architecture MVVM", 465),
                PollOption("p2_3", "Kotlin Multiplatform (KMP)", 230)
            )
        ),
        Poll(
            id = "poll_3",
            question = "Ideal team standup format for remote product teams?",
            authorName = "Elena Rostova",
            authorHandle = "@elena_pm",
            authorInitials = "ER",
            category = PollCategory.WORK,
            timeRemaining = "1d left",
            expiresAtMillis = System.currentTimeMillis() + 24L * 3600_000L,
            location = "London, UK",
            communityScope = CommunityScope.LOCAL_COMMUNITY,
            communityHub = "Oakridge Makers",
            tags = listOf("Remote Work", "Productivity", "Teams"),
            allowMultiple = true,
            options = listOf(
                PollOption("p3_1", "Async Slack/Teams check-in", 340),
                PollOption("p3_2", "10-min video huddle 3x a week", 195),
                PollOption("p3_3", "Quick interactive poll + blockers", 275)
            )
        ),
        Poll(
            id = "poll_4",
            question = "Pick our weekend hackathon theme!",
            authorName = "Aria Vance",
            authorHandle = "@ariavance",
            authorInitials = "AV",
            category = PollCategory.FUN,
            timeRemaining = "2m left",
            expiresAtMillis = System.currentTimeMillis() + 120_000L,
            createdByMe = true,
            isBookmarked = true,
            options = listOf(
                PollOption("p4_1", "AI Study Companion", 128),
                PollOption("p4_2", "Micro-habit Social Tracker", 94),
                PollOption("p4_3", "Live Event Polling & Q&A", 163)
            )
        ),
        Poll(
            id = "poll_5",
            question = "Best morning focus ritual before opening your laptop?",
            authorName = "Liam Patel",
            authorHandle = "@liamp",
            authorInitials = "LP",
            category = PollCategory.LIFESTYLE,
            timeRemaining = "3d left",
            expiresAtMillis = System.currentTimeMillis() + 3L * 24L * 3600_000L,
            location = "New York, US",
            communityScope = CommunityScope.NEIGHBOURHOOD,
            communityHub = "Oakridge",
            tags = listOf("Productivity", "Focus", "Morning"),
            selectedOptionIds = setOf("p5_1"),
            options = listOf(
                PollOption("p5_1", "20-min walk + sunlight", 310),
                PollOption("p5_2", "Espresso & 3 written priorities", 285),
                PollOption("p5_3", "Quick stretch & lo-fi playlist", 172)
            )
        ),
        Poll(
            id = "poll_6",
            question = "Which late-night study spot on campus needs extra power outlets?",
            authorName = "Nadia Kim",
            authorHandle = "@nadiak",
            authorInitials = "NK",
            category = PollCategory.TECH,
            timeRemaining = "9h left",
            expiresAtMillis = System.currentTimeMillis() + 9L * 3600_000L,
            location = "Central Campus",
            communityScope = CommunityScope.COLLEGE,
            communityHub = "Central Campus",
            tags = listOf("College", "Campus", "Study"),
            options = listOf(
                PollOption("p6_1", "Main Engineering Library 2F", 248),
                PollOption("p6_2", "Student Union Atrium", 192),
                PollOption("p6_3", "Science Commons Cafe", 134)
            )
        ),
        Poll(
            id = "poll_7",
            question = "Best Saturday morning time for the Oakridge Neighbourhood Farmers Market?",
            authorName = "Carlos Mendez",
            authorHandle = "@carlosm",
            authorInitials = "CM",
            category = PollCategory.LIFESTYLE,
            timeRemaining = "18h left",
            expiresAtMillis = System.currentTimeMillis() + 18L * 3600_000L,
            location = "Oakridge",
            communityScope = CommunityScope.NEIGHBOURHOOD,
            communityHub = "Oakridge",
            tags = listOf("Neighbourhood", "Market", "Local"),
            options = listOf(
                PollOption("p7_1", "8:00 AM – 12:00 PM", 275),
                PollOption("p7_2", "9:00 AM – 1:00 PM", 318),
                PollOption("p7_3", "10:00 AM – 2:00 PM", 140)
            )
        )
    )
}
