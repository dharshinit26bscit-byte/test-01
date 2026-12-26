package com.polliva.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.polliva.app.model.AppLanguage
import com.polliva.app.model.AppThemeMode
import com.polliva.app.model.BoardTopic
import com.polliva.app.model.CommunityScope
import com.polliva.app.model.DecisionProposal
import com.polliva.app.model.NotificationType
import com.polliva.app.model.Poll
import com.polliva.app.model.PollCategory
import com.polliva.app.model.PollComment
import com.polliva.app.model.PollNotification
import com.polliva.app.model.PollOption
import org.json.JSONArray
import org.json.JSONObject

data class StoredUserProfile(
    val name: String,
    val handle: String,
    val email: String,
    val phone: String,
    val bio: String,
    val avatarIndex: Int,
    val streakDays: Int,
    val locationPreference: String,
    val selectedInterests: Set<String>,
    val favoriteCategories: Set<PollCategory>,
    val themeMode: AppThemeMode,
    val fontScale: Float,
    val voiceAssistEnabled: Boolean,
    val appLanguage: AppLanguage
)

class PollivaDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "polliva_secure.db"
        private const val DATABASE_VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE users (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                handle TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                phone TEXT NOT NULL,
                password_hash TEXT NOT NULL,
                bio TEXT NOT NULL,
                avatar_index INTEGER NOT NULL DEFAULT 0,
                streak_days INTEGER NOT NULL DEFAULT 6,
                location_pref TEXT NOT NULL DEFAULT 'Global',
                interests_json TEXT NOT NULL DEFAULT '[]',
                fav_categories_json TEXT NOT NULL DEFAULT '[]',
                theme_mode TEXT NOT NULL DEFAULT 'LIGHT',
                font_scale REAL NOT NULL DEFAULT 1.0,
                voice_assist INTEGER NOT NULL DEFAULT 1,
                language TEXT NOT NULL DEFAULT 'ENGLISH'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE auth_sessions (
                token TEXT PRIMARY KEY,
                user_email TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE polls (
                id TEXT PRIMARY KEY,
                question TEXT NOT NULL,
                description TEXT NOT NULL DEFAULT '',
                author_name TEXT NOT NULL,
                author_handle TEXT NOT NULL,
                author_initials TEXT NOT NULL,
                category TEXT NOT NULL,
                custom_category TEXT,
                community_scope TEXT NOT NULL,
                community_hub TEXT NOT NULL,
                location TEXT NOT NULL,
                time_remaining TEXT NOT NULL,
                expires_at_millis INTEGER NOT NULL,
                allow_multiple INTEGER NOT NULL DEFAULT 0,
                allow_anonymous INTEGER NOT NULL DEFAULT 1,
                voted_anonymously INTEGER NOT NULL DEFAULT 0,
                is_bookmarked INTEGER NOT NULL DEFAULT 0,
                is_trending INTEGER NOT NULL DEFAULT 0,
                created_by_me INTEGER NOT NULL DEFAULT 0,
                has_suspicious_activity INTEGER NOT NULL DEFAULT 0,
                image_uri TEXT,
                cover_theme_index INTEGER,
                selected_options_json TEXT NOT NULL DEFAULT '[]',
                voter_tokens_json TEXT NOT NULL DEFAULT '[]',
                tags_json TEXT NOT NULL DEFAULT '[]'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE poll_options (
                id TEXT PRIMARY KEY,
                poll_id TEXT NOT NULL,
                option_text TEXT NOT NULL,
                votes INTEGER NOT NULL DEFAULT 0,
                sort_order INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE comments (
                id TEXT PRIMARY KEY,
                poll_id TEXT NOT NULL,
                parent_comment_id TEXT,
                author_name TEXT NOT NULL,
                author_handle TEXT NOT NULL,
                author_initials TEXT NOT NULL,
                text TEXT NOT NULL,
                shared_option_text TEXT,
                time_ago TEXT NOT NULL,
                likes INTEGER NOT NULL DEFAULT 0,
                is_liked INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE notifications (
                id TEXT PRIMARY KEY,
                type TEXT NOT NULL,
                title TEXT NOT NULL,
                message TEXT NOT NULL,
                time_ago TEXT NOT NULL,
                is_read INTEGER NOT NULL DEFAULT 0,
                related_poll_id TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE board_proposals (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                topic TEXT NOT NULL,
                neighborhood TEXT NOT NULL,
                status TEXT NOT NULL,
                selected_option_id TEXT,
                created_by_me INTEGER NOT NULL DEFAULT 0,
                options_json TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS auth_sessions")
        db.execSQL("DROP TABLE IF EXISTS polls")
        db.execSQL("DROP TABLE IF EXISTS poll_options")
        db.execSQL("DROP TABLE IF EXISTS comments")
        db.execSQL("DROP TABLE IF EXISTS notifications")
        db.execSQL("DROP TABLE IF EXISTS board_proposals")
        onCreate(db)
    }

    fun isDatabaseEmpty(): Boolean {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM polls", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) == 0 else true
        }
    }

    fun saveUserAndSession(
        email: String,
        passwordHash: String,
        profile: StoredUserProfile,
        sessionToken: String
    ) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val userValues = ContentValues().apply {
                put("id", email.lowercase())
                put("name", profile.name)
                put("handle", profile.handle)
                put("email", email.lowercase())
                put("phone", profile.phone)
                put("password_hash", passwordHash)
                put("bio", profile.bio)
                put("avatar_index", profile.avatarIndex)
                put("streak_days", profile.streakDays)
                put("location_pref", profile.locationPreference)
                put("interests_json", JSONArray(profile.selectedInterests.toList()).toString())
                put("fav_categories_json", JSONArray(profile.favoriteCategories.map { it.name }).toString())
                put("theme_mode", profile.themeMode.name)
                put("font_scale", profile.fontScale)
                put("voice_assist", if (profile.voiceAssistEnabled) 1 else 0)
                put("language", profile.appLanguage.name)
            }
            db.insertWithOnConflict("users", null, userValues, SQLiteDatabase.CONFLICT_REPLACE)

            db.delete("auth_sessions", null, null)
            val sessionValues = ContentValues().apply {
                put("token", sessionToken)
                put("user_email", email.lowercase())
                put("created_at", System.currentTimeMillis())
            }
            db.insert("auth_sessions", null, sessionValues)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun clearSession() {
        writableDatabase.delete("auth_sessions", null, null)
    }

    fun loadActiveSessionProfile(): StoredUserProfile? {
        val email = readableDatabase.rawQuery(
            "SELECT user_email FROM auth_sessions ORDER BY created_at DESC LIMIT 1",
            null
        ).use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } ?: return null

        return readableDatabase.rawQuery(
            "SELECT * FROM users WHERE email = ? LIMIT 1",
            arrayOf(email)
        ).use { c ->
            if (!c.moveToFirst()) return@use null
            val interestsJson = JSONArray(c.getString(c.getColumnIndexOrThrow("interests_json")))
            val interests = buildSet {
                for (i in 0 until interestsJson.length()) add(interestsJson.getString(i))
            }
            val favJson = JSONArray(c.getString(c.getColumnIndexOrThrow("fav_categories_json")))
            val favs = buildSet {
                for (i in 0 until favJson.length()) {
                    runCatching { add(PollCategory.valueOf(favJson.getString(i))) }
                }
            }
            StoredUserProfile(
                name = c.getString(c.getColumnIndexOrThrow("name")),
                handle = c.getString(c.getColumnIndexOrThrow("handle")),
                email = c.getString(c.getColumnIndexOrThrow("email")),
                phone = c.getString(c.getColumnIndexOrThrow("phone")),
                bio = c.getString(c.getColumnIndexOrThrow("bio")),
                avatarIndex = c.getInt(c.getColumnIndexOrThrow("avatar_index")),
                streakDays = c.getInt(c.getColumnIndexOrThrow("streak_days")),
                locationPreference = c.getString(c.getColumnIndexOrThrow("location_pref")),
                selectedInterests = interests,
                favoriteCategories = favs,
                themeMode = runCatching {
                    AppThemeMode.valueOf(c.getString(c.getColumnIndexOrThrow("theme_mode")))
                }.getOrDefault(AppThemeMode.LIGHT),
                fontScale = c.getFloat(c.getColumnIndexOrThrow("font_scale")),
                voiceAssistEnabled = c.getInt(c.getColumnIndexOrThrow("voice_assist")) == 1,
                appLanguage = runCatching {
                    AppLanguage.valueOf(c.getString(c.getColumnIndexOrThrow("language")))
                }.getOrDefault(AppLanguage.ENGLISH)
            )
        }
    }

    fun savePoll(poll: Poll) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val cv = ContentValues().apply {
                put("id", poll.id)
                put("question", poll.question)
                put("description", poll.description)
                put("author_name", poll.authorName)
                put("author_handle", poll.authorHandle)
                put("author_initials", poll.authorInitials)
                put("category", poll.category.name)
                put("custom_category", poll.customCategory)
                put("community_scope", poll.communityScope.name)
                put("community_hub", poll.communityHub)
                put("location", poll.location)
                put("time_remaining", poll.timeRemaining)
                put("expires_at_millis", poll.expiresAtMillis)
                put("allow_multiple", if (poll.allowMultiple) 1 else 0)
                put("allow_anonymous", if (poll.allowAnonymous) 1 else 0)
                put("voted_anonymously", if (poll.votedAnonymously) 1 else 0)
                put("is_bookmarked", if (poll.isBookmarked) 1 else 0)
                put("is_trending", if (poll.isTrending) 1 else 0)
                put("created_by_me", if (poll.createdByMe) 1 else 0)
                put("has_suspicious_activity", if (poll.hasSuspiciousActivity) 1 else 0)
                put("image_uri", poll.imageUri)
                if (poll.coverThemeIndex != null) put("cover_theme_index", poll.coverThemeIndex)
                else putNull("cover_theme_index")
                put("selected_options_json", JSONArray(poll.selectedOptionIds.toList()).toString())
                put("voter_tokens_json", JSONArray(poll.voterTokens.toList()).toString())
                put("tags_json", JSONArray(poll.tags).toString())
            }
            db.insertWithOnConflict("polls", null, cv, SQLiteDatabase.CONFLICT_REPLACE)

            db.delete("poll_options", "poll_id = ?", arrayOf(poll.id))
            poll.options.forEachIndexed { idx, opt ->
                val optCv = ContentValues().apply {
                    put("id", opt.id)
                    put("poll_id", poll.id)
                    put("option_text", opt.text)
                    put("votes", opt.votes)
                    put("sort_order", idx)
                }
                db.insertWithOnConflict("poll_options", null, optCv, SQLiteDatabase.CONFLICT_REPLACE)
            }

            db.delete("comments", "poll_id = ?", arrayOf(poll.id))
            poll.comments.forEach { comment ->
                insertCommentRow(db, poll.id, null, comment)
                comment.replies.forEach { reply ->
                    insertCommentRow(db, poll.id, comment.id, reply)
                }
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertCommentRow(
        db: SQLiteDatabase,
        pollId: String,
        parentId: String?,
        comment: PollComment
    ) {
        val cv = ContentValues().apply {
            put("id", comment.id)
            put("poll_id", pollId)
            put("parent_comment_id", parentId)
            put("author_name", comment.authorName)
            put("author_handle", comment.authorHandle)
            put("author_initials", comment.authorInitials)
            put("text", comment.text)
            put("shared_option_text", comment.sharedOptionText)
            put("time_ago", comment.timeAgo)
            put("likes", comment.likes)
            put("is_liked", if (comment.isLiked) 1 else 0)
        }
        db.insertWithOnConflict("comments", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deletePoll(pollId: String) {
        val db = writableDatabase
        db.delete("polls", "id = ?", arrayOf(pollId))
        db.delete("poll_options", "poll_id = ?", arrayOf(pollId))
        db.delete("comments", "poll_id = ?", arrayOf(pollId))
    }

    fun loadAllPolls(): List<Poll> {
        val db = readableDatabase
        val polls = mutableListOf<Poll>()
        db.rawQuery("SELECT * FROM polls", null).use { c ->
            while (c.moveToNext()) {
                val pollId = c.getString(c.getColumnIndexOrThrow("id"))
                val options = loadOptionsForPoll(db, pollId)
                val comments = loadCommentsForPoll(db, pollId)
                val selectedIds = jsonArrayToSet(c.getString(c.getColumnIndexOrThrow("selected_options_json")))
                val tokens = jsonArrayToSet(c.getString(c.getColumnIndexOrThrow("voter_tokens_json")))
                val tags = jsonArrayToList(c.getString(c.getColumnIndexOrThrow("tags_json")))
                val coverIdxCol = c.getColumnIndexOrThrow("cover_theme_index")

                polls += Poll(
                    id = pollId,
                    question = c.getString(c.getColumnIndexOrThrow("question")),
                    description = c.getString(c.getColumnIndexOrThrow("description")),
                    authorName = c.getString(c.getColumnIndexOrThrow("author_name")),
                    authorHandle = c.getString(c.getColumnIndexOrThrow("author_handle")),
                    authorInitials = c.getString(c.getColumnIndexOrThrow("author_initials")),
                    category = runCatching {
                        PollCategory.valueOf(c.getString(c.getColumnIndexOrThrow("category")))
                    }.getOrDefault(PollCategory.TECH),
                    customCategory = getStringOrNull(c, "custom_category"),
                    communityScope = runCatching {
                        CommunityScope.valueOf(c.getString(c.getColumnIndexOrThrow("community_scope")))
                    }.getOrDefault(CommunityScope.LOCAL_COMMUNITY),
                    communityHub = c.getString(c.getColumnIndexOrThrow("community_hub")),
                    location = c.getString(c.getColumnIndexOrThrow("location")),
                    timeRemaining = c.getString(c.getColumnIndexOrThrow("time_remaining")),
                    expiresAtMillis = c.getLong(c.getColumnIndexOrThrow("expires_at_millis")),
                    options = options,
                    selectedOptionIds = selectedIds,
                    allowMultiple = c.getInt(c.getColumnIndexOrThrow("allow_multiple")) == 1,
                    allowAnonymous = c.getInt(c.getColumnIndexOrThrow("allow_anonymous")) == 1,
                    votedAnonymously = c.getInt(c.getColumnIndexOrThrow("voted_anonymously")) == 1,
                    isBookmarked = c.getInt(c.getColumnIndexOrThrow("is_bookmarked")) == 1,
                    isTrending = c.getInt(c.getColumnIndexOrThrow("is_trending")) == 1,
                    createdByMe = c.getInt(c.getColumnIndexOrThrow("created_by_me")) == 1,
                    hasSuspiciousActivity = c.getInt(c.getColumnIndexOrThrow("has_suspicious_activity")) == 1,
                    voterTokens = tokens,
                    tags = tags,
                    imageUri = getStringOrNull(c, "image_uri"),
                    coverThemeIndex = if (c.isNull(coverIdxCol)) null else c.getInt(coverIdxCol),
                    comments = comments
                )
            }
        }
        return polls
    }

    private fun loadOptionsForPoll(db: SQLiteDatabase, pollId: String): List<PollOption> {
        val list = mutableListOf<PollOption>()
        db.rawQuery(
            "SELECT * FROM poll_options WHERE poll_id = ? ORDER BY sort_order ASC",
            arrayOf(pollId)
        ).use { c ->
            while (c.moveToNext()) {
                list += PollOption(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    text = c.getString(c.getColumnIndexOrThrow("option_text")),
                    votes = c.getInt(c.getColumnIndexOrThrow("votes"))
                )
            }
        }
        return list
    }

    private fun loadCommentsForPoll(db: SQLiteDatabase, pollId: String): List<PollComment> {
        val topLevel = mutableListOf<PollComment>()
        val repliesByParent = mutableMapOf<String, MutableList<PollComment>>()

        db.rawQuery(
            "SELECT * FROM comments WHERE poll_id = ?",
            arrayOf(pollId)
        ).use { c ->
            while (c.moveToNext()) {
                val parentId = c.getString(c.getColumnIndexOrThrow("parent_comment_id"))
                val item = PollComment(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    authorName = c.getString(c.getColumnIndexOrThrow("author_name")),
                    authorHandle = c.getString(c.getColumnIndexOrThrow("author_handle")),
                    authorInitials = c.getString(c.getColumnIndexOrThrow("author_initials")),
                    text = c.getString(c.getColumnIndexOrThrow("text")),
                    sharedOptionText = c.getString(c.getColumnIndexOrThrow("shared_option_text")),
                    timeAgo = c.getString(c.getColumnIndexOrThrow("time_ago")),
                    likes = c.getInt(c.getColumnIndexOrThrow("likes")),
                    isLiked = c.getInt(c.getColumnIndexOrThrow("is_liked")) == 1
                )
                if (parentId == null) {
                    topLevel += item
                } else {
                    repliesByParent.getOrPut(parentId) { mutableListOf() }.add(item)
                }
            }
        }

        return topLevel.map { comment ->
            comment.copy(replies = repliesByParent[comment.id].orEmpty())
        }
    }

    fun saveNotifications(notifications: List<PollNotification>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("notifications", null, null)
            notifications.forEach { n ->
                val cv = ContentValues().apply {
                    put("id", n.id)
                    put("type", n.type.name)
                    put("title", n.title)
                    put("message", n.message)
                    put("time_ago", n.timeAgo)
                    put("is_read", if (n.isRead) 1 else 0)
                    put("related_poll_id", n.relatedPollId)
                }
                db.insert("notifications", null, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun loadNotifications(): List<PollNotification> {
        val list = mutableListOf<PollNotification>()
        readableDatabase.rawQuery("SELECT * FROM notifications", null).use { c ->
            while (c.moveToNext()) {
                list += PollNotification(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    type = runCatching {
                        NotificationType.valueOf(c.getString(c.getColumnIndexOrThrow("type")))
                    }.getOrDefault(NotificationType.COMMUNITY_UPDATE),
                    title = c.getString(c.getColumnIndexOrThrow("title")),
                    message = c.getString(c.getColumnIndexOrThrow("message")),
                    timeAgo = c.getString(c.getColumnIndexOrThrow("time_ago")),
                    isRead = c.getInt(c.getColumnIndexOrThrow("is_read")) == 1,
                    relatedPollId = c.getString(c.getColumnIndexOrThrow("related_poll_id"))
                )
            }
        }
        return list
    }

    fun saveBoardProposal(proposal: DecisionProposal) {
        val optionsJson = JSONArray().apply {
            proposal.options.forEach { opt ->
                put(JSONObject().apply {
                    put("id", opt.id)
                    put("text", opt.text)
                    put("votes", opt.votes)
                })
            }
        }.toString()

        val cv = ContentValues().apply {
            put("id", proposal.id)
            put("title", proposal.title)
            put("description", proposal.description)
            put("topic", proposal.topic.name)
            put("neighborhood", proposal.neighborhood)
            put("status", proposal.status)
            put("selected_option_id", proposal.selectedOptionId)
            put("created_by_me", if (proposal.createdByMe) 1 else 0)
            put("options_json", optionsJson)
        }
        writableDatabase.insertWithOnConflict("board_proposals", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun loadBoardProposals(): List<DecisionProposal> {
        val list = mutableListOf<DecisionProposal>()
        readableDatabase.rawQuery("SELECT * FROM board_proposals", null).use { c ->
            while (c.moveToNext()) {
                val arr = JSONArray(c.getString(c.getColumnIndexOrThrow("options_json")))
                val opts = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(PollOption(obj.getString("id"), obj.getString("text"), obj.getInt("votes")))
                    }
                }
                list += DecisionProposal(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    title = c.getString(c.getColumnIndexOrThrow("title")),
                    description = c.getString(c.getColumnIndexOrThrow("description")),
                    topic = runCatching {
                        BoardTopic.valueOf(c.getString(c.getColumnIndexOrThrow("topic")))
                    }.getOrDefault(BoardTopic.IMPROVEMENTS),
                    neighborhood = c.getString(c.getColumnIndexOrThrow("neighborhood")),
                    status = c.getString(c.getColumnIndexOrThrow("status")),
                    selectedOptionId = getStringOrNull(c, "selected_option_id"),
                    createdByMe = c.getInt(c.getColumnIndexOrThrow("created_by_me")) == 1,
                    options = opts
                )
            }
        }
        return list
    }

    private fun getStringOrNull(c: android.database.Cursor, column: String): String? {
        val idx = c.getColumnIndexOrThrow(column)
        return if (c.isNull(idx)) null else c.getString(idx)
    }

    private fun jsonArrayToSet(raw: String): Set<String> {
        val arr = JSONArray(raw)
        return buildSet {
            for (i in 0 until arr.length()) add(arr.getString(i))
        }
    }

    private fun jsonArrayToList(raw: String): List<String> {
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) add(arr.getString(i))
        }
    }
}
