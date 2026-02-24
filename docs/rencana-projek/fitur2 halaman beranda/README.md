# 🏠 Fitur-Fitur Halaman Beranda UJE Reading

> **Dokumen Lengkap: Riset, Design, Frontend & Backend Plan**
> 
> بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ
> 
> **Versi:** 1.0 | **Tanggal:** 7 Februari 2026

---

## 📋 Daftar Isi

1. [Overview](#1-overview)
2. [Design Mockups](#2-design-mockups)
3. [Spesifikasi Fitur](#3-spesifikasi-fitur)
4. [Frontend Implementation Plan](#4-frontend-implementation-plan)
5. [Backend Implementation Plan](#5-backend-implementation-plan)
6. [Database Schema](#6-database-schema)
7. [API Endpoints](#7-api-endpoints)
8. [Implementation Timeline](#8-implementation-timeline)

---

# 1. Overview

## 🎯 Tujuan

Meningkatkan **engagement**, **retention**, dan **monetization** melalui redesign halaman beranda dengan fitur-fitur modern:

- **Gamifikasi** - Streak, rewards, challenges
- **Personalisasi** - AI recommendations
- **Social Features** - Activity feed, reading clubs
- **UX Enhancement** - Quick actions, better navigation

## 📊 Metrik Target

| Metrik | Saat Ini | Target |
|--------|----------|--------|
| Daily Active Users (DAU) | Baseline | +30% |
| Avg. Session Duration | Baseline | +40% |
| 7-Day Retention | Baseline | +25% |
| Daily Login Rate | Baseline | +50% |

## 🎨 Design System

### Color Palette

```
Primary Coffee    : #5D4037  (Brown - Main brand)
Gold Accent       : #FFD54F → #FFC107 (Gradient)
Warm Background   : #FFF8E1 → #FFF3E0 (Cream gradient)
Glass Surface     : #FFFBF5 (85% opacity)

Progress Green    : #66BB6A → #43A047
Streak Fire       : #FF7043
Streak Frozen     : #4FC3F7
```

### Typography

```
Headlines  : Poppins ExtraBold, 36sp
Titles     : Poppins Bold, 22sp
Body       : Poppins Regular, 16sp
Labels     : Poppins SemiBold, 12sp
```

---

# 2. Design Mockups

## 📱 Full Home Screen

![Full Home Screen Mockup](home_full_mockup_1770447670081.png)

*Tampilan lengkap halaman beranda dengan semua komponen terintegrasi*

---

## 🔝 Header Bar

![Header Design](home_header_design_1770447548998.png)

**Komponen:**
- Logo UJE Reading (kiri)
- Coin Balance Pill (☕ 250)
- Notification Bell dengan badge
- Profile Avatar dengan gold ring

---

## ⚡ Quick Actions Bar

![Quick Actions](home_quick_actions_1770447569263.png)

**5 Aksi Cepat:**
| Icon | Label | Navigasi |
|------|-------|----------|
| 📖 | Lanjut Baca | `reader/{lastBookId}` |
| 🔍 | Cari | `explore?focus=search` |
| ⭐ | Quest | `quests` |
| 🔖 | Tersimpan | `library?tab=bookmarks` |
| ☁️ | Offline | `library?tab=offline` |

---

## 🎁 Daily Login Rewards

![Daily Rewards](home_daily_rewards_1770447588055.png)

**Fitur:**
- 7-day reward calendar
- Current day highlight dengan glow effect
- Claimed days dengan checkmark
- Weekly bonus (treasure chest) di hari Minggu
- Konfetti animation saat klaim

**Reward Schedule:**
| Hari | Reward |
|------|--------|
| Sen | 10 Biji Kopi |
| Sel | 20 Biji Kopi |
| Rab | 30 Biji Kopi |
| Kam | 40 Biji Kopi |
| Jum | 50 Biji Kopi |
| Sab | 75 Biji Kopi |
| Min | 100 Biji Kopi + Streak Freeze |

---

## 🎯 Reading Progress (Triple Ring)

![Reading Progress](home_reading_progress_1770447620941.png)

**3 Progress Rings:**
- **Outer (Green)**: Target Chapters - 3/5 Bab (60%)
- **Middle (Blue)**: Target Time - 45/60 min (75%)
- **Inner (Orange)**: Target Books - 2/5 Buku (40%)

**Additional Elements:**
- Streak badge (🔥 14 Hari)
- Edit goals button
- Stats summary row

---

## 📅 Streak Heatmap

![Streak Heatmap](home_streak_heatmap_1770447649746.png)

**Fitur:**
- Monthly calendar view
- Color intensity berdasarkan reading time:
  - Gray: 0 menit
  - Light Green: 1-15 menit
  - Medium Green: 16-30 menit
  - Dark Green: 31+ menit
- Current streak counter
- Month navigation

---

## 🏆 Weekly Challenge

![Weekly Challenge](weekly_challenge_card_1770447923517.png)

**Komponen:**
- Challenge title & description
- Countdown timer
- Progress bar dengan percentage
- Reward info (coins + badge)
- Mini leaderboard (Top 3)

---

## ✨ For You (Personalisasi)

![For You Section](for_you_section_1770447973408.png)

**Fitur:**
- AI-powered recommendations
- Match percentage indicator (96%, 92%, etc)
- Based on reading history
- Horizontal scroll book cards

---

## 👥 Social Activity Feed

![Social Activity](social_activity_feed_1770447952818.png)

**Activity Types:**
- 📖 Started reading
- ✅ Finished book
- ⭐ Rated book
- 💬 Posted review
- 🏆 Earned achievement

---

# 3. Spesifikasi Fitur

## 3.1 Quick Actions Bar

### Deskripsi
Horizontal scrollable bar dengan 5+ tombol aksi cepat untuk navigasi langsung ke fitur penting.

### User Stories
- ✅ Sebagai user, saya ingin langsung melanjutkan buku terakhir dengan satu tap
- ✅ Sebagai user, saya ingin akses cepat ke pencarian
- ✅ Sebagai user, saya ingin melihat quest harian dengan mudah

### Business Rules
- Tombol "Lanjut Baca" hanya muncul jika ada buku yang sedang dibaca
- Badge count muncul di tombol Quest jika ada quest yang belum selesai
- Badge count di Offline menunjukkan jumlah buku terdownload

---

## 3.2 Daily Login Rewards

### Deskripsi
Sistem reward harian untuk mendorong login setiap hari dengan progressive rewards.

### User Stories
- ✅ Sebagai user, saya ingin mendapat reward setiap hari login
- ✅ Sebagai user, saya ingin melihat reward apa yang akan saya dapat
- ✅ Sebagai user, saya ingin mendapat bonus jika login berturut-turut

### Business Rules
- Reward di-reset setiap hari Senin jam 00:00 WIB
- Streak hanya dihitung jika user membaca minimal 5 menit
- Streak freeze dapat digunakan 1x per minggu
- Bonus 2x reward jika login 7 hari berturut-turut

### Reward Table

| Minggu ke- | Day 1 | Day 2 | Day 3 | Day 4 | Day 5 | Day 6 | Day 7 Bonus |
|------------|-------|-------|-------|-------|-------|-------|-------------|
| 1 | 10 | 20 | 30 | 40 | 50 | 75 | 100 + Freeze |
| 2 | 15 | 30 | 45 | 60 | 75 | 100 | 150 + Badge |
| 3 | 20 | 40 | 60 | 80 | 100 | 125 | 200 + Avatar |
| 4+ | 25 | 50 | 75 | 100 | 125 | 150 | 250 + Random |

---

## 3.3 Enhanced Reading Progress

### Deskripsi
Triple ring progress visualization dengan customizable goals.

### User Stories
- ✅ Sebagai user, saya ingin melihat progress reading saya dalam berbagai metrik
- ✅ Sebagai user, saya ingin mengatur target harian/mingguan sendiri
- ✅ Sebagai user, saya ingin melihat streak saya

### Business Rules
- Default goals: 5 chapters, 60 minutes, 1 book per week
- Goals dapat di-customize per user
- Progress ter-reset setiap Senin jam 00:00 WIB
- Streak dihitung jika minimal 1 ring completed

---

## 3.4 Reading Streak Heatmap

### Deskripsi
Calendar visualization menunjukkan konsistensi membaca per hari.

### User Stories
- ✅ Sebagai user, saya ingin melihat pola membaca saya
- ✅ Sebagai user, saya ingin termotivasi untuk konsisten
- ✅ Sebagai user, saya ingin melihat streak terpanjang saya

### Business Rules
- Warna berdasarkan total minutes read per hari
- Tap cell untuk lihat detail hari tersebut
- Streak dihitung dari consecutive non-zero days

---

## 3.5 Weekly Challenges

### Deskripsi
Time-limited challenges dengan leaderboard dan rewards.

### User Stories
- ✅ Sebagai user, saya ingin tantangan mingguan untuk motivasi
- ✅ Sebagai user, saya ingin berkompetisi dengan users lain
- ✅ Sebagai user, saya ingin mendapat reward eksklusif

### Business Rules
- 1 active challenge per kategori per minggu
- Multiple challenges dapat berjalan bersamaan
- Top 10 mendapat bonus rewards
- Challenge dimulai Senin 00:00, berakhir Minggu 23:59 WIB

### Challenge Types

| Type | Metric | Examples |
|------|--------|----------|
| Reading Marathon | Chapters | Baca 20 chapter kategori Fiqih |
| Time Challenge | Minutes | Baca total 5 jam minggu ini |
| Book Finisher | Books | Selesaikan 3 buku |
| Category Explorer | Categories | Baca dari 5 kategori berbeda |
| Social Reader | Shares | Bagikan 5 quote/review |

---

## 3.6 For You (Personalization)

### Deskripsi
AI-powered book recommendations berdasarkan reading history.

### User Stories
- ✅ Sebagai user, saya ingin rekomendasi buku yang relevan
- ✅ Sebagai user, saya ingin tahu kenapa buku ini direkomendasikan
- ✅ Sebagai user, saya ingin discover buku baru

### Business Rules
- Recommendations di-generate berdasarkan:
  - Reading history (70% weight)
  - Favorite categories (15% weight)
  - Followed authors (10% weight)
  - Similar users' preferences (5% weight)
- Refresh setiap 24 jam atau saat ada perubahan signifikan
- Minimum 8 recommendations, maximum 20

---

## 3.7 Social Activity Feed

### Deskripsi
Feed aktivitas teman-teman pembaca.

### User Stories
- ✅ Sebagai user, saya ingin melihat apa yang teman saya baca
- ✅ Sebagai user, saya ingin lihat review teman
- ✅ Sebagai user, saya ingin discover buku dari aktivitas teman

### Business Rules
- Hanya tampilkan followers/following activities
- Maximum 10 activities di home, "Lihat Semua" untuk full feed
- Group similar activities (3+ orang baca buku yang sama)
- Privacy option untuk hide activity

---

# 4. Frontend Implementation Plan

## 📁 File Structure

```
app/src/main/java/com/ujereading/app/
├── ui/
│   ├── components/
│   │   └── home/
│   │       ├── QuickActionsBar.kt
│   │       ├── QuickActionButton.kt
│   │       ├── DailyLoginRewardsCard.kt
│   │       ├── RewardDayIndicator.kt
│   │       ├── TripleProgressRing.kt
│   │       ├── ReadingProgressCard.kt
│   │       ├── StreakHeatmapCard.kt
│   │       ├── HeatmapCell.kt
│   │       ├── WeeklyChallengeCard.kt
│   │       ├── ChallengeProgressBar.kt
│   │       ├── ForYouSection.kt
│   │       ├── RecommendedBookCard.kt
│   │       ├── SocialActivityFeed.kt
│   │       ├── ActivityItem.kt
│   │       ├── RecentlyOpenedSection.kt
│   │       └── RecentBookItem.kt
│   │
│   ├── screens/
│   │   └── HomeScreen.kt (MODIFIED)
│   │
│   └── viewmodel/
│       └── HomeViewModel.kt (MODIFIED)
│
├── data/
│   ├── model/
│   │   ├── DailyReward.kt
│   │   ├── DailyRewardStatus.kt
│   │   ├── ReadingGoals.kt
│   │   ├── ReadingHeatmapData.kt
│   │   ├── WeeklyChallenge.kt
│   │   ├── ChallengeProgress.kt
│   │   ├── BookRecommendation.kt
│   │   ├── SocialActivity.kt
│   │   └── RecentBook.kt
│   │
│   ├── repository/
│   │   ├── DailyRewardsRepository.kt
│   │   ├── ChallengesRepository.kt
│   │   ├── RecommendationsRepository.kt
│   │   ├── SocialActivityRepository.kt
│   │   └── ReadingStatsRepository.kt
│   │
│   └── remote/
│       └── api/
│           ├── DailyRewardsApi.kt
│           ├── ChallengesApi.kt
│           ├── RecommendationsApi.kt
│           └── SocialActivityApi.kt
│
└── domain/
    └── usecase/
        ├── ClaimDailyRewardUseCase.kt
        ├── GetRecommendationsUseCase.kt
        ├── JoinChallengeUseCase.kt
        └── UpdateReadingGoalsUseCase.kt
```

## 🧩 Component Specifications

### QuickActionsBar.kt

```kotlin
@Composable
fun QuickActionsBar(
    navController: NavController,
    currentlyReadingBookId: String?,
    pendingQuestsCount: Int,
    offlineCount: Int,
    modifier: Modifier = Modifier
)
```

### DailyLoginRewardsCard.kt

```kotlin
@Composable
fun DailyLoginRewardsCard(
    currentWeek: Int,
    currentDay: Int,           // 1-7
    claimedDays: List<Int>,
    todayReward: DailyReward,
    isClaimedToday: Boolean,
    loginStreak: Int,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier
)

data class DailyReward(
    val day: Int,
    val coins: Int,
    val bonusItem: BonusItem? = null  // Freeze, Badge, Avatar, etc
)
```

### TripleProgressRing.kt

```kotlin
@Composable
fun TripleProgressRing(
    chaptersProgress: Float,   // 0f - 1f
    timeProgress: Float,
    booksProgress: Float,
    animationDuration: Int = 1000,
    modifier: Modifier = Modifier
)
```

### StreakHeatmapCard.kt

```kotlin
@Composable
fun StreakHeatmapCard(
    monthData: Map<LocalDate, Int>,  // Date -> minutes
    currentStreak: Int,
    longestStreak: Int,
    selectedMonth: YearMonth,
    onMonthChange: (YearMonth) -> Unit,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
)
```

### WeeklyChallengeCard.kt

```kotlin
@Composable
fun WeeklyChallengeCard(
    challenge: WeeklyChallenge,
    userProgress: Int,
    targetProgress: Int,
    timeRemaining: Duration,
    topParticipants: List<User>,
    isJoined: Boolean,
    onJoin: () -> Unit,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier
)
```

---

# 5. Backend Implementation Plan

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                      API Gateway                            │
│                   (Laravel Router)                          │
└───────────────────────────┬─────────────────────────────────┘
                            │
    ┌───────────────────────┼───────────────────────┐
    │                       │                       │
    ▼                       ▼                       ▼
┌─────────────┐     ┌─────────────┐     ┌─────────────────┐
│   Daily     │     │  Challenges │     │ Recommendations │
│  Rewards    │     │   Service   │     │    Engine       │
│  Service    │     │             │     │                 │
└──────┬──────┘     └──────┬──────┘     └────────┬────────┘
       │                   │                      │
       ▼                   ▼                      ▼
┌─────────────────────────────────────────────────────────────┐
│                     PostgreSQL Database                     │
│                                                             │
│  users | daily_rewards | challenges | recommendations |     │
│  reading_sessions | social_activities | user_follows |      │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                     Redis Cache                             │
│                                                             │
│  user_streaks | challenge_rankings | recommendations_cache  │
└─────────────────────────────────────────────────────────────┘
```

## 📁 Backend File Structure

```
api/
├── app/
│   ├── Http/
│   │   └── Controllers/
│   │       ├── DailyRewardController.php
│   │       ├── ChallengeController.php
│   │       ├── RecommendationController.php
│   │       ├── SocialActivityController.php
│   │       └── ReadingStatsController.php
│   │
│   ├── Models/
│   │   ├── DailyRewardClaim.php
│   │   ├── Challenge.php
│   │   ├── ChallengeParticipant.php
│   │   ├── BookRecommendation.php
│   │   ├── SocialActivity.php
│   │   ├── ReadingSession.php
│   │   └── UserStreak.php
│   │
│   ├── Services/
│   │   ├── DailyRewardService.php
│   │   ├── ChallengeService.php
│   │   ├── RecommendationEngine.php
│   │   ├── SocialActivityService.php
│   │   ├── StreakCalculatorService.php
│   │   └── HeatmapService.php
│   │
│   └── Jobs/
│       ├── GenerateRecommendationsJob.php
│       ├── UpdateChallengeRankingsJob.php
│       ├── ResetWeeklyGoalsJob.php
│       └── SendStreakReminderJob.php
│
├── database/
│   └── migrations/
│       ├── create_daily_reward_claims_table.php
│       ├── create_challenges_table.php
│       ├── create_challenge_participants_table.php
│       ├── create_book_recommendations_table.php
│       ├── create_social_activities_table.php
│       └── create_user_streaks_table.php
│
└── routes/
    └── api.php (MODIFIED)
```

---

# 6. Database Schema

## daily_reward_claims

```sql
CREATE TABLE daily_reward_claims (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    week_number INT NOT NULL,           -- Week of year
    year INT NOT NULL,
    day_of_week INT NOT NULL,           -- 1-7 (Mon-Sun)
    coins_earned INT NOT NULL,
    bonus_item VARCHAR(50) NULL,        -- 'streak_freeze', 'badge_xxx', etc
    claimed_at TIMESTAMP NOT NULL,
    
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY unique_daily_claim (user_id, year, week_number, day_of_week),
    INDEX idx_user_week (user_id, year, week_number)
);
```

## user_streaks

```sql
CREATE TABLE user_streaks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    streak_type ENUM('reading', 'login') NOT NULL,
    current_streak INT DEFAULT 0,
    longest_streak INT DEFAULT 0,
    last_activity_date DATE NOT NULL,
    streak_freeze_available BOOLEAN DEFAULT FALSE,
    streak_freeze_used_at TIMESTAMP NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY unique_user_streak (user_id, streak_type),
    INDEX idx_streak (current_streak DESC)
);
```

## challenges

```sql
CREATE TABLE challenges (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    challenge_type ENUM('chapters', 'minutes', 'books', 'categories') NOT NULL,
    target_count INT NOT NULL,
    category_id BIGINT NULL,            -- Optional category filter
    reward_coins INT NOT NULL,
    reward_badge VARCHAR(100) NULL,
    starts_at TIMESTAMP NOT NULL,
    ends_at TIMESTAMP NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (category_id) REFERENCES categories(id),
    INDEX idx_active_challenges (is_active, starts_at, ends_at)
);
```

## challenge_participants

```sql
CREATE TABLE challenge_participants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    challenge_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    current_progress INT DEFAULT 0,
    is_completed BOOLEAN DEFAULT FALSE,
    completed_at TIMESTAMP NULL,
    reward_claimed BOOLEAN DEFAULT FALSE,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (challenge_id) REFERENCES challenges(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY unique_participation (challenge_id, user_id),
    INDEX idx_challenge_ranking (challenge_id, current_progress DESC)
);
```

## book_recommendations

```sql
CREATE TABLE book_recommendations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    match_score DECIMAL(5,4) NOT NULL,  -- 0.0000 - 1.0000
    recommendation_reason ENUM('history', 'category', 'author', 'collaborative') NOT NULL,
    is_dismissed BOOLEAN DEFAULT FALSE,
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (book_id) REFERENCES books(id),
    INDEX idx_user_recommendations (user_id, match_score DESC, is_dismissed),
    INDEX idx_expiry (expires_at)
);
```

## social_activities

```sql
CREATE TABLE social_activities (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    activity_type ENUM('started_reading', 'finished_book', 'rated_book', 'reviewed_book', 'earned_achievement', 'joined_challenge') NOT NULL,
    target_type VARCHAR(50) NOT NULL,   -- 'book', 'challenge', 'achievement'
    target_id BIGINT NOT NULL,
    metadata JSON NULL,                 -- Rating, review snippet, etc
    visibility ENUM('public', 'followers', 'private') DEFAULT 'followers',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_activity (user_id, created_at DESC),
    INDEX idx_feed (visibility, created_at DESC)
);
```

## reading_heatmap_data

```sql
CREATE TABLE reading_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    chapter_id BIGINT NULL,
    session_date DATE NOT NULL,
    minutes_read INT NOT NULL,
    chapters_read INT DEFAULT 0,
    started_at TIMESTAMP NOT NULL,
    ended_at TIMESTAMP NULL,
    
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (book_id) REFERENCES books(id),
    INDEX idx_user_date (user_id, session_date),
    INDEX idx_heatmap (user_id, session_date, minutes_read)
);
```

## user_reading_goals

```sql
CREATE TABLE user_reading_goals (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    goal_type ENUM('daily', 'weekly', 'monthly', 'yearly') DEFAULT 'weekly',
    chapters_goal INT DEFAULT 5,
    minutes_goal INT DEFAULT 60,
    books_goal INT DEFAULT 1,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY unique_user_goal (user_id, goal_type)
);
```

---

# 7. API Endpoints

## 🎁 Daily Rewards

### GET /api/user/daily-rewards

Mendapatkan status reward harian user.

**Response:**
```json
{
    "success": true,
    "data": {
        "current_week": 5,
        "current_day": 5,
        "login_streak": 12,
        "claimed_days": [1, 2, 3, 4],
        "today_reward": {
            "day": 5,
            "coins": 50,
            "bonus_item": null
        },
        "is_claimed_today": false,
        "week_bonus": {
            "coins": 100,
            "item": "streak_freeze"
        },
        "streak_freeze_available": true
    }
}
```

### POST /api/user/daily-rewards/claim

Klaim reward hari ini.

**Response:**
```json
{
    "success": true,
    "data": {
        "coins_earned": 50,
        "bonus_item": null,
        "new_balance": 1250,
        "new_streak": 5,
        "next_reward": {
            "day": 6,
            "coins": 75
        }
    }
}
```

### POST /api/user/daily-rewards/use-freeze

Gunakan streak freeze untuk hari yang terlewat.

**Request:**
```json
{
    "date": "2026-02-06"
}
```

---

## 📊 Reading Stats & Heatmap

### GET /api/user/reading-stats

**Query Params:**
- `period`: `daily` | `weekly` | `monthly` | `yearly`

**Response:**
```json
{
    "success": true,
    "data": {
        "period": "weekly",
        "goals": {
            "chapters": { "target": 5, "current": 3 },
            "minutes": { "target": 60, "current": 45 },
            "books": { "target": 1, "current": 0 }
        },
        "streak": {
            "current": 14,
            "longest": 21,
            "status": "active"
        }
    }
}
```

### GET /api/user/reading-heatmap

**Query Params:**
- `month`: `YYYY-MM` (default: current month)

**Response:**
```json
{
    "success": true,
    "data": {
        "month": "2026-02",
        "data": {
            "2026-02-01": 45,
            "2026-02-02": 30,
            "2026-02-03": 0,
            "2026-02-04": 60,
            ...
        },
        "current_streak": 14,
        "longest_streak": 21
    }
}
```

### PUT /api/user/reading-goals

**Request:**
```json
{
    "goal_type": "weekly",
    "chapters_goal": 10,
    "minutes_goal": 120,
    "books_goal": 2
}
```

---

## 🏆 Challenges

### GET /api/challenges/active

**Response:**
```json
{
    "success": true,
    "data": [
        {
            "id": 1,
            "title": "Ramadan Reading Marathon",
            "description": "Baca 10 bab buku kategori Fiqih",
            "challenge_type": "chapters",
            "target_count": 10,
            "category": {
                "id": 1,
                "name": "Fiqih"
            },
            "reward": {
                "coins": 500,
                "badge": "ramadan_reader_2026"
            },
            "time_remaining_seconds": 14400,
            "participants_count": 234,
            "user_progress": 7,
            "is_joined": true,
            "top_participants": [
                { "id": 1, "name": "Ahmad", "avatar": "...", "progress": 10 },
                { "id": 2, "name": "Fatimah", "avatar": "...", "progress": 9 },
                { "id": 3, "name": "Umar", "avatar": "...", "progress": 8 }
            ]
        }
    ]
}
```

### POST /api/challenges/{id}/join

### GET /api/challenges/{id}/leaderboard

**Query Params:**
- `limit`: default 10

---

## ✨ Recommendations

### GET /api/recommendations/for-you

**Query Params:**
- `limit`: default 10

**Response:**
```json
{
    "success": true,
    "data": [
        {
            "book": {
                "id": 123,
                "title": "Fiqih Sunnah Jilid 2",
                "author": "Sayyid Sabiq",
                "cover_url": "...",
                "category": "Fiqih"
            },
            "match_score": 0.96,
            "reason": "history",
            "reason_text": "Karena Anda membaca Fiqih Sunnah Jilid 1"
        }
    ]
}
```

### POST /api/recommendations/{id}/dismiss

---

## 👥 Social Activity

### GET /api/social/feed

**Query Params:**
- `limit`: default 10
- `before`: cursor for pagination

**Response:**
```json
{
    "success": true,
    "data": {
        "activities": [
            {
                "id": 1,
                "user": {
                    "id": 1,
                    "name": "Ahmad",
                    "avatar": "..."
                },
                "activity_type": "started_reading",
                "target": {
                    "type": "book",
                    "id": 123,
                    "title": "Fiqih Sunnah",
                    "cover_url": "..."
                },
                "metadata": null,
                "created_at": "2026-02-07T10:30:00Z",
                "time_ago": "5 menit lalu"
            },
            {
                "id": 2,
                "user": {
                    "id": 2,
                    "name": "Fatimah",
                    "avatar": "..."
                },
                "activity_type": "rated_book",
                "target": {
                    "type": "book",
                    "id": 456,
                    "title": "Sirah Nabawiyah"
                },
                "metadata": {
                    "rating": 5,
                    "review_snippet": "Sangat recommended untuk..."
                },
                "created_at": "2026-02-07T10:00:00Z"
            }
        ],
        "next_cursor": "eyJpZCI6MTAwfQ=="
    }
}
```

### GET /api/user/recently-opened

**Query Params:**
- `limit`: default 5

**Response:**
```json
{
    "success": true,
    "data": [
        {
            "book_id": 123,
            "title": "Fiqih Sunnah",
            "cover_url": "...",
            "last_opened_at": "2026-02-07T10:30:00Z",
            "time_ago": "5 menit lalu"
        }
    ]
}
```

---

# 8. Implementation Timeline

## 📅 Phase 1: Quick Wins (Minggu 1-2)

| Task | Estimasi | Owner |
|------|----------|-------|
| Quick Actions Bar (Frontend) | 2 hari | Frontend |
| Recently Opened Section (Frontend) | 1 hari | Frontend |
| API: Recently Opened | 0.5 hari | Backend |
| Integration & Testing | 1 hari | Both |

**Deliverable:** Quick Actions Bar + Recently Opened Section live

---

## 📅 Phase 2: Gamification Core (Minggu 2-4)

| Task | Estimasi | Owner |
|------|----------|-------|
| DB Schema: Daily Rewards, Streaks | 1 hari | Backend |
| API: Daily Rewards Endpoints | 2 hari | Backend |
| Daily Login Rewards Card (Frontend) | 2 hari | Frontend |
| Triple Progress Ring (Frontend) | 2 hari | Frontend |
| DB Schema: Reading Sessions | 0.5 hari | Backend |
| API: Heatmap Endpoint | 1 hari | Backend |
| Streak Heatmap Card (Frontend) | 2 hari | Frontend |
| Integration & Testing | 2 hari | Both |

**Deliverable:** Full gamification features live

---

## 📅 Phase 3: Challenges & Personalization (Minggu 4-6)

| Task | Estimasi | Owner |
|------|----------|-------|
| DB Schema: Challenges | 1 hari | Backend |
| API: Challenges Endpoints | 2 hari | Backend |
| Challenge Ranking Job | 1 hari | Backend |
| Weekly Challenge Card (Frontend) | 2 hari | Frontend |
| Recommendation Engine | 4 hari | Backend |
| For You Section (Frontend) | 2 hari | Frontend |
| Integration & Testing | 2 hari | Both |

**Deliverable:** Challenges + Recommendations live

---

## 📅 Phase 4: Social Features (Minggu 7-10)

| Task | Estimasi | Owner |
|------|----------|-------|
| DB Schema: Social Activities | 1 hari | Backend |
| Activity Tracking Service | 2 hari | Backend |
| API: Social Feed | 2 hari | Backend |
| Social Activity Feed (Frontend) | 3 hari | Frontend |
| Privacy Settings | 1 hari | Both |
| Integration & Testing | 2 hari | Both |

**Deliverable:** Social features live

---

## 📊 Summary Timeline

```
Week 1-2:   ████░░░░░░░░░░░░░░░░  Phase 1 (Quick Wins)
Week 2-4:   ████████░░░░░░░░░░░░  Phase 2 (Gamification)
Week 4-6:   ████████████░░░░░░░░  Phase 3 (Personalization)
Week 7-10:  ████████████████████  Phase 4 (Social)
```

**Total estimasi: 8-10 minggu untuk implementasi lengkap**

---

# ✅ Checklist

## Frontend Tasks
- [ ] Quick Actions Bar
- [ ] Recently Opened Section
- [ ] Daily Login Rewards Card
- [ ] Triple Progress Ring
- [ ] Streak Heatmap Card
- [ ] Weekly Challenge Card
- [ ] For You Section
- [ ] Social Activity Feed

## Backend Tasks
- [ ] Daily Rewards API
- [ ] Reading Stats API
- [ ] Heatmap API
- [ ] Challenges API
- [ ] Recommendation Engine
- [ ] Social Activity API

## Database
- [ ] daily_reward_claims table
- [ ] user_streaks table
- [ ] challenges table
- [ ] challenge_participants table
- [ ] book_recommendations table
- [ ] social_activities table
- [ ] user_reading_goals table

---

> 📝 **Catatan Akhir**
> 
> Dokumen ini adalah panduan komprehensif untuk implementasi fitur-fitur halaman beranda UJE Reading. 
> Prioritaskan Phase 1 & 2 untuk quick wins dan engagement boost yang signifikan.
> 
> بَارَكَ اللَّهُ فِيكُمْ
