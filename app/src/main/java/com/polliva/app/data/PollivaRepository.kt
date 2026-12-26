package com.polliva.app.data

import android.content.Context
import com.polliva.app.model.DecisionProposal
import com.polliva.app.model.Poll
import com.polliva.app.model.PollNotification

class PollivaRepository(context: Context) {

    private val db = PollivaDatabaseHelper(context.applicationContext)
    private val backend = PollivaBackendClient()

    fun isFirstLaunch(): Boolean = db.isDatabaseEmpty()

    fun seedInitialData(
        polls: List<Poll>,
        proposals: List<DecisionProposal>,
        notifications: List<PollNotification>
    ) {
        polls.forEach { db.savePoll(it) }
        proposals.forEach { db.saveBoardProposal(it) }
        db.saveNotifications(notifications)
    }

    fun loadPolls(): List<Poll> = db.loadAllPolls()

    fun loadBoardProposals(): List<DecisionProposal> = db.loadBoardProposals()

    fun loadNotifications(): List<PollNotification> = db.loadNotifications()

    fun loadActiveSessionProfile(): StoredUserProfile? = db.loadActiveSessionProfile()

    suspend fun authenticateAndPersist(
        email: String,
        passwordHash: String,
        profile: StoredUserProfile
    ): AuthResponse {
        val response = backend.authenticate(email, passwordHash)
        db.saveUserAndSession(email, passwordHash, profile, response.sessionToken)
        return response
    }

    fun saveUserProfile(email: String, profile: StoredUserProfile) {
        db.saveUserAndSession(email, "session_active", profile, "local_session")
    }

    fun logout() {
        backend.setSessionToken(null)
        db.clearSession()
    }

    fun persistPoll(poll: Poll) {
        db.savePoll(poll)
    }

    fun deletePoll(pollId: String) {
        db.deletePoll(pollId)
    }

    suspend fun syncVote(poll: Poll, optionId: String, anonymous: Boolean) {
        db.savePoll(poll)
        backend.syncVote(poll.id, optionId, anonymous)
    }

    suspend fun syncNewPoll(poll: Poll) {
        db.savePoll(poll)
        backend.syncNewPoll(poll.id, poll.question, poll.displayCategory)
    }

    suspend fun syncComment(poll: Poll, commentId: String, text: String) {
        db.savePoll(poll)
        backend.syncComment(poll.id, commentId, text)
    }

    fun persistNotifications(notifications: List<PollNotification>) {
        db.saveNotifications(notifications)
    }

    fun persistProposal(proposal: DecisionProposal) {
        db.saveBoardProposal(proposal)
    }
}
