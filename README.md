# Polliva

## Application Details
- **Application Name:** Polliva
- **Application ID:** `com.polliva.app`
- **Version:** `1.0.0` (`versionCode = 1`)
- **Minimum SDK:** Android 8.0 (API 26)
- **Target / Compile SDK:** Android 15 (API 35)

---

## Description
**Polliva** is a modern Android community polling and civic decision-making mobile application designed with a clean **Purple, Blue, Violet, and White** interface. It enables users to create and vote on polls in real time, inspect live animated charts, measure community agreement with a **Consensus Meter**, view estimated **Trend Predictions**, discuss results in threaded comments, and collaborate on local **Community Decision Board** proposals.

### Key Capabilities
- **Animated Splash & Authentication:** Custom gradient splash screen, any-email login, registration with `SHA-256` local password hashing, Google Sign-In flow, and 6-digit OTP verification.
- **Rich Poll Creation & AI / Voice Assistance:** Create polls with questions, descriptions, 2–6 options, multi-choice mode, anonymous voting, images/covers, custom deadlines, and custom categories—assisted by the **AI Poll Assistant** and **Voice Poll** speech-to-text parser.
- **Live Results, Consensus & Predictions:** 1-second live countdown timers with auto-close, real-time vote updates, Donut & Column charts, a semi-circular **Consensus Meter**, and clearly labeled **Trend Predictions** (`ESTIMATE • NOT ACTUAL`).
- **Discovery, Comparison & Discussions:** Personalized **Recommended For You** feed, **Trending Polls**, **Neighbourhood / City / College / Local Community** discovery, side-by-side **Compare Polls**, and threaded **Discussions** with option-backing tags.
- **Gamification, Trust & Integrity:** Daily voting streaks, achievement badges, XP levels, leaderboards, **Community Trust Score**, and `VoteVerificationEngine` duplicate/burst protection.
- **Accessibility & Admin Console:** Light/Dark mode, adjustable font sizes, Android `TextToSpeech` voice read-aloud, multilingual UI (`English`, `Español`, `Français`, `हिन्दी`), local + system notifications, and an **Admin Dashboard** for user, report, discussion, and category management.

---

## Tech Stack Used
- **Language:** Kotlin `2.0.21`
- **UI Framework:** Jetpack Compose (`composeBom = 2024.11.00`), Material 3, Material Icons Extended, Navigation Compose `2.8.4`
- **Architecture & State:** MVVM with `AndroidViewModel` and Kotlin `StateFlow` / Coroutines
- **Local Persistence:** Android SQLite (`SQLiteOpenHelper` in `PollivaDatabaseHelper`)
- **Backend Sync:** HTTPS REST client (`HttpURLConnection` + `org.json` in `PollivaBackendClient`) with Bearer token auth and offline-first fallback
- **Security & Verification:** `SHA-256` password hashing and voter token fingerprinting (`VoteVerificationEngine`)
- **Device Capabilities:** Android `RecognizerIntent` (Voice-to-Poll), `TextToSpeech` (Read Aloud), `NotificationCompat` / `NotificationChannel`, and `ActivityResultContracts.GetContent` (Image Picker)
- **Build & Testing:** Gradle `8.9`, Android Gradle Plugin `8.7.3`, JUnit `4.13.2`

---

## End Users
1. **Community Members & Voters:** Discover trending and nearby polls, vote anonymously or publicly, earn streaks/badges, and discuss results.
2. **Neighbourhood, City & College Groups:** Vote on local problems, public facilities, campus topics, and community events on the **Decision Board**.
3. **Creators, Teams & Organizers:** Launch polls quickly with AI/voice assistance, attach visuals, set deadlines, and compare multiple polls.
4. **Moderators & Administrators:** Monitor live participation, review reported polls, moderate flagged comments, and manage users and categories via the **Admin Dashboard**.

---

## Technical Flow

```text
[SplashScreen]
      │
      ▼
[AuthScreen] ──(Email / Google / Register + 6-digit OTP)──► [PollivaRepository] ──► [SQLite + HTTPS Sync]
      │
      ▼ (Authenticated)
[PollivaApp Scaffold]
  ├── FeedScreen       ──► Trending, Recommended For You, Category Filters, PollCards, NotificationsSheet
  ├── ExploreScreen    ──► Search, Nearby/Community Scopes, Sort Modes, ComparePollsSheet, LeaderboardSheet
  ├── BoardScreen      ──► Local Problems, Facilities, Events, Improvements + CreateProposalSheet
  ├── CreatePollSheet  ──► AI Poll Assistant, VoicePollParser, Image Picker, Custom Categories/Deadlines
  └── ProfileScreen    ──► Avatar, Trust Score, Streaks, Badges, Voting History, Theme/Font/Voice/Language, AdminDashboardSheet
```

1. **Startup & Hydration:** `MainActivity` initializes `PollivaViewModel` (`AndroidViewModel`), which bootstraps persisted polls, proposals, notifications, and active user sessions from `PollivaDatabaseHelper` via `PollivaRepository`.
2. **Live Timers & Real-Time Updates:** Background coroutines in `PollivaViewModel` tick every second to update poll countdowns, auto-close expired polls (emitting `POLL_RESULTS` notifications), and stream live vote updates.
3. **Vote Integrity & Persistence:** Every vote passes through `VoteVerificationEngine` (checking expiration, duplicate voter tokens, and rapid-burst velocity), updates `StateFlow`, persists to SQLite, and syncs through `PollivaBackendClient`.
4. **UI Reactivity:** `PollivaTheme` observes `themeMode`, `fontScale`, and `appLanguage` from `StateFlow`, updating Light/Dark colors, scaled typography, and localized strings across all screens.
