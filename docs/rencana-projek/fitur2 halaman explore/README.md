# 🔍 Fitur-Fitur Halaman Explore UJE Reading

> **Dokumen Lengkap: Riset, Design, Frontend & Backend Plan**
> 
> بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ
> 
> **Versi:** 1.0 | **Tanggal:** 7 Februari 2026

---

## 📋 Daftar Isi

1. [Overview](#1-overview)
2. [Analisis Fitur Saat Ini](#2-analisis-fitur-saat-ini)
3. [Riset Pasar](#3-riset-pasar)
4. [Fitur Baru yang Direkomendasikan](#4-fitur-baru-yang-direkomendasikan)
5. [Design Specifications](#5-design-specifications)
6. [Frontend Implementation Plan](#6-frontend-implementation-plan)
7. [Backend Implementation Plan](#7-backend-implementation-plan)
8. [Database Schema](#8-database-schema)
9. [API Endpoints](#9-api-endpoints)
10. [Implementation Timeline](#10-implementation-timeline)

---

# 1. Overview

## 🎯 Tujuan

Mengubah halaman Explore menjadi **pusat discovery konten Islami terbaik** dengan:

- **Advanced Search & Filters** - Pencarian cerdas dengan filters komprehensif
- **AI Personalization** - Rekomendasi berdasarkan preferensi user
- **Content Curation** - Featured, trending, dan editorial picks
- **Social Discovery** - Discover dari aktivitas komunitas
- **Islamic Calendar Integration** - Konten seasonal (Ramadan, Hajj, dll)

## 📊 Metrik Target

| Metrik | Saat Ini | Target |
|--------|----------|--------|
| Books Discovered per Session | Baseline | +50% |
| Search Conversion Rate | Baseline | +35% |
| Content Click-Through Rate | Baseline | +40% |
| Time on Explore Page | Baseline | +30% |

---

# 2. Analisis Fitur Saat Ini

## 📱 Current Implementation

```
ExploreScreen.kt (254 lines)
├── Header with title "Jelajah"
├── Search button (navigates to SearchScreen)
├── 5 Category Tabs: Fiqih, Tafsir, Hadits, Akidah, Sirah
├── HorizontalPager for tab content
└── RakBukuSection (book list filtered by category)

ExploreSections.kt (591 lines)
├── RuangSerialSection - Serial content rows
├── RakBukuSection - Book list with filtering
├── KlipArtikelSection - Article grid
├── MimbarKaryaSection - Community posts
├── ArticleCard, BookListItem, SerialCard
└── Filter chips (currently disabled)
```

## 🔍 Current Limitations

| Area | Masalah | Dampak |
|------|---------|--------|
| **Search** | Hanya tombol, redirect ke screen lain | UX tidak seamless |
| **Categories** | Hanya 5 kategori hardcoded | Tidak scalable |
| **Filters** | Dinonaktifkan | User tidak bisa refine results |
| **Discovery** | Tidak ada featured/trending | Konten bagus tidak highlight |
| **Personalization** | Tidak ada | Semua user lihat hal yang sama |
| **Content Types** | Mixed dalam satu view | Sulit membedakan buku vs artikel |

---

# 3. Riset Pasar

## 📚 Insight dari Kompetitor

### Kindle (2024-2025)
- **Redesigned Home Screen** dengan quick access to recently opened
- **AI Reading Features**: "Recaps", "Story So Far", "Ask This Book"
- **Workspaces** untuk organize content
- **Google Drive/OneDrive integration**

### Goodreads (2024-2025)
- **Streamlined homepage** dengan clearer navigation
- **Prominent search bar** dengan better visibility
- **Genre tags** sebagai clickable elements
- **Seasonal Reading Challenges**
- Users want: **half-star ratings, mood-based recommendations, advanced stats**

### Islamic Apps Best Practices
- **Quranic Content**: Multiple translations, tafsir, audio recitations
- **Hadith Collections**: Searchable, categorized
- **Calendar Integration**: Hijri dates, Islamic events
- **Learning Resources**: Courses, quizzes, tutorials

## 🎯 Key Trends 2024-2025

| Trend | Deskripsi |
|-------|-----------|
| **AI-Driven Personalization** | Dynamic interfaces that adapt in real-time |
| **Advanced Filters** | Fast, flexible, visual feedback |
| **Smart Search** | Autocomplete, fuzzy matching, voice search |
| **Dark Mode** | Eye-friendly, battery efficient |
| **Minimalist Design** | Clean UI, ample white space |
| **Micro-interactions** | Smooth animations, responsive feedback |

---

# 4. Fitur Baru yang Direkomendasikan

## 🔴 Prioritas Tinggi

### 4.1 Enhanced Search Bar (Inline)

**Deskripsi:** Search bar langsung di Explore page (bukan redirect)

**Fitur:**
- Inline search bar dengan autocomplete
- Voice search button
- Recent searches
- Trending searches
- Search suggestions berdasarkan typing

**Wireframe:**
```
┌─────────────────────────────────────────────────┐
│  🔍 Cari buku, penulis, atau topik...    🎤    │
└─────────────────────────────────────────────────┘
     ↓ (on focus)
┌─────────────────────────────────────────────────┐
│ Pencarian Terkini                               │
│   📖 Fiqih Sunnah                              │
│   👤 Imam Nawawi                               │
│                                                 │
│ Trending Sekarang 🔥                            │
│   📖 Kitab Tauhid                              │
│   📖 Riyadhus Shalihin                         │
└─────────────────────────────────────────────────┘
```

---

### 4.2 Dynamic Category System

**Deskripsi:** Kategori yang dapat di-scroll dengan badge content count

**Kategori yang direkomendasikan:**
| Kategori | Icon | Priority |
|----------|------|----------|
| Fiqih | ⚖️ | P0 |
| Tafsir | 📖 | P0 |
| Hadits | 📜 | P0 |
| Akidah | 🕌 | P0 |
| Sirah | 📚 | P0 |
| Akhlak | ❤️ | P1 |
| Sejarah Islam | 🏛️ | P1 |
| Doa & Dzikir | 🤲 | P1 |
| Parenting Islami | 👨‍👩‍👧 | P2 |
| Ekonomi Syariah | 💰 | P2 |
| Tasawuf | ✨ | P2 |
| Pendidikan | 🎓 | P2 |

**Wireframe:**
```
┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐
│ ⚖️ Fiqih│ │📖Tafsir│ │📜Hadits│ │🕌Akidah│ │📚Sirah │ →
│   125  │ │   89   │ │   156  │ │   45   │ │   78   │
│ [GOLD] │ │        │ │        │ │        │ │        │
└────────┘ └────────┘ └────────┘ └────────┘ └────────┘
```

---

### 4.3 Featured Content Carousel

**Deskripsi:** Hero carousel untuk highlight konten terbaik

**Content Types:**
- Editorial Picks (kurated manual)
- Trending This Week
- New Releases
- Seasonal Content (Ramadan, Idul Adha, dll)

**Wireframe:**
```
┌─────────────────────────────────────────────────────┐
│  ┌─────────────────────────────────────────────┐   │
│  │  ⭐ PILIHAN EDITOR                          │   │
│  │                                              │   │
│  │  [Book Cover]  Fiqih Sunnah Jilid 1         │   │
│  │                Sayyid Sabiq                  │   │
│  │                ⭐ 4.9 · 2.3k pembaca         │   │
│  │                                              │   │
│  │                [Baca Sekarang]               │   │
│  │                                              │   │
│  └─────────────────────────────────────────────┘   │
│                      ● ○ ○ ○ ○                     │
└─────────────────────────────────────────────────────┘
```

---

### 4.4 Advanced Filters

**Deskripsi:** Filter panel yang komprehensif

**Filter Options:**
| Filter | Values |
|--------|--------|
| Content Type | Buku, Serial, Artikel, Ceramah |
| Rating | ⭐ 4+, ⭐ 3+, All |
| Status | Selesai, Ongoing |
| Length | Pendek (<50 hal), Sedang, Panjang (>300 hal) |
| Language | Indonesia, Arab, Bilingual |
| Availability | Free, Premium, Offline |
| Sort By | Terbaru, Populer, Rating, A-Z |

**Wireframe:**
```
┌─────────────────────────────────────────────────────┐
│  Filter Results                              [Reset]│
├─────────────────────────────────────────────────────┤
│  Tipe Konten                                        │
│  [✓ Buku] [✓ Serial] [ Artikel] [ Ceramah]          │
│                                                     │
│  Rating Minimum                                     │
│  [⭐4+] [⭐3+] [Semua]                              │
│                                                     │
│  Status                                             │
│  [✓ Selesai] [✓ Ongoing]                           │
│                                                     │
│  Urutkan                                            │
│  [▼ Terpopuler            ]                        │
├─────────────────────────────────────────────────────┤
│  [Terapkan Filter]                    123 hasil    │
└─────────────────────────────────────────────────────┘
```

---

## 🟡 Prioritas Sedang

### 4.5 "For You" Personalized Section

**Deskripsi:** Rekomendasi AI berdasarkan reading history

**Algorithm Factors:**
- Categories frequently read (40%)
- Authors followed (25%)
- Similar users' preferences (20%)
- Reading completion rate (15%)

**Wireframe:**
```
┌─────────────────────────────────────────────────────┐
│  ✨ Untuk Kamu                        [Lihat Semua]│
│  Berdasarkan bacaan terakhir Anda                  │
│                                                     │
│  ┌─────┐ ┌─────┐ ┌─────┐ ┌─────┐ ┌─────┐           │
│  │Cover│ │Cover│ │Cover│ │Cover│ │Cover│  →        │
│  │     │ │     │ │     │ │     │ │     │           │
│  │96%  │ │92%  │ │88%  │ │85%  │ │82%  │           │
│  └─────┘ └─────┘ └─────┘ └─────┘ └─────┘           │
│   Title   Title   Title   Title   Title            │
└─────────────────────────────────────────────────────┘
```

---

### 4.6 Trending & Popular Section

**Deskripsi:** Konten yang sedang viral di platform

**Sub-sections:**
- 🔥 Trending Hari Ini
- 📈 Naik Peringkat
- ⭐ Rating Tertinggi Minggu Ini
- 📖 Paling Banyak Dibaca

**Wireframe:**
```
┌─────────────────────────────────────────────────────┐
│  🔥 Trending Hari Ini                 [Lihat Semua]│
│                                                     │
│  1. ┌─────┐ Fiqih Sunnah Jilid 3      ↗️ +23%      │
│     │Cover│ Sayyid Sabiq                           │
│     └─────┘ ⭐ 4.8 · 1.2k readers                  │
│                                                     │
│  2. ┌─────┐ Riyadhus Shalihin         ↗️ +18%      │
│     │Cover│ Imam Nawawi                            │
│     └─────┘ ⭐ 4.9 · 3.4k readers                  │
│                                                     │
│  3. ┌─────┐ Tafsir Ibnu Katsir        ↗️ +15%      │
│     │Cover│ Ibnu Katsir                            │
│     └─────┘ ⭐ 4.7 · 890 readers                   │
└─────────────────────────────────────────────────────┘
```

---

### 4.7 New Releases Section

**Deskripsi:** Buku dan konten terbaru

**Wireframe:**
```
┌─────────────────────────────────────────────────────┐
│  🆕 Baru Rilis                        [Lihat Semua]│
│  Konten terbaru minggu ini                          │
│                                                     │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐                │
│  │  Cover  │ │  Cover  │ │  Cover  │  →            │
│  │   NEW   │ │   NEW   │ │   NEW   │               │
│  └─────────┘ └─────────┘ └─────────┘               │
│    Title       Title       Title                    │
│    Author      Author      Author                   │
│    2 hari lalu 3 hari lalu 5 hari lalu             │
└─────────────────────────────────────────────────────┘
```

---

### 4.8 Authors Spotlight

**Deskripsi:** Highlight penulis/ustadz verified

**Wireframe:**
```
┌─────────────────────────────────────────────────────┐
│  👤 Penulis Pilihan                   [Lihat Semua]│
│                                                     │
│  ┌───────────────────────────────────────────────┐ │
│  │  [Avatar]  Ust. Abdul Somad         [✓ Ikuti] │ │
│  │            12 Karya · 45k Pengikut            │ │
│  │            "Berbagi ilmu, meraih berkah"      │ │
│  └───────────────────────────────────────────────┘ │
│                                                     │
│  ┌───────────────────────────────────────────────┐ │
│  │  [Avatar]  Dr. Zakir Naik           [✓ Ikuti] │ │
│  │            8 Karya · 32k Pengikut             │ │
│  │            "Comparative Religion Expert"      │ │
│  └───────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────┘
```

---

### 4.9 Islamic Calendar Section

**Deskripsi:** Konten berdasarkan kalender Islami

**Events & Content:**
| Event | Content Suggestions |
|-------|---------------------|
| Ramadan | Fasting fiqih, tadarus guides, iftar recipes |
| Idul Fitri | Zakat guides, Eid sunnahs |
| Dzulhijjah | Hajj guides, Qurban fiqih |
| Maulid Nabi | Sirah content |
| Isra Mi'raj | Related articles |

**Wireframe:**
```
┌─────────────────────────────────────────────────────┐
│  📅 Spesial Ramadhan 1447H              [15 Hari]  │
│                                                     │
│  ┌─────────────────────────────────────────────┐   │
│  │  🌙 Persiapan Ramadhan                      │   │
│  │                                              │   │
│  │  [Cover] [Cover] [Cover] [Cover]   →        │   │
│  │  Fiqih   Tadarus  Doa    Tarawih            │   │
│  │  Puasa   Guide    Sahur  Guide              │   │
│  └─────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────┘
```

---

## 🟢 Prioritas Rendah (Future)

### 4.10 Reading Clubs Discovery

**Deskripsi:** Discover dan join reading clubs

### 4.11 Live Sessions

**Deskripsi:** Live kajian/diskusi dari ustadz

### 4.12 AI Book Assistant

**Deskripsi:** Chat AI untuk rekomendasi buku

### 4.13 Audio Content Section

**Deskripsi:** Ceramah dan podcast Islami

### 4.14 Mood-Based Discovery

**Deskripsi:** "I'm feeling..." untuk rekomendasi berdasarkan mood

---

# 5. Design Specifications

## 🎨 Design System (Consistent with Home Page)

### Color Palette

```
Primary Coffee    : #5D4037
Gold Accent       : #FFD54F → #FFC107
Warm Background   : #FFF8E1 → #FFF3E0
Glass Surface     : #FFFBF5 (85% opacity)

Category Selected : Linear gradient (#FFD54F → #FFA726)
Category Unselected: #FFFFFF with #8D6E63 border
Search Bar        : #FFFBF5 with subtle shadow
```

### Component Specifications

#### SearchBar Component
```kotlin
@Composable
fun ExploreSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onVoiceSearch: () -> Unit,
    recentSearches: List<String>,
    trendingSearches: List<String>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
)
```

#### CategoryChips Component
```kotlin
@Composable
fun CategoryChipsRow(
    categories: List<Category>,
    selectedCategory: Category?,
    onCategorySelected: (Category) -> Unit,
    modifier: Modifier = Modifier
)

data class Category(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val contentCount: Int
)
```

#### FeaturedCarousel Component
```kotlin
@Composable
fun FeaturedCarousel(
    items: List<FeaturedContent>,
    onItemClick: (FeaturedContent) -> Unit,
    autoScrollInterval: Long = 5000L,
    modifier: Modifier = Modifier
)

data class FeaturedContent(
    val id: String,
    val type: FeaturedType,  // EDITOR_PICK, TRENDING, NEW_RELEASE, SEASONAL
    val book: Book,
    val headline: String,
    val subheadline: String?
)
```

#### FilterSheet Component
```kotlin
@Composable
fun FilterBottomSheet(
    currentFilters: ExploreFilters,
    onApply: (ExploreFilters) -> Unit,
    onReset: () -> Unit,
    resultCount: Int,
    modifier: Modifier = Modifier
)

data class ExploreFilters(
    val contentTypes: Set<ContentType>,
    val minRating: Float?,
    val status: Set<ContentStatus>,
    val lengthRange: LengthRange?,
    val language: Language?,
    val availability: Availability?,
    val sortBy: SortOption
)
```

---

# 6. Frontend Implementation Plan

## 📁 File Structure

```
app/src/main/java/com/ujereading/app/
├── ui/
│   ├── components/
│   │   └── explore/
│   │       ├── ExploreSearchBar.kt
│   │       ├── CategoryChipsRow.kt
│   │       ├── FeaturedCarousel.kt
│   │       ├── FeaturedCard.kt
│   │       ├── FilterBottomSheet.kt
│   │       ├── FilterChip.kt
│   │       ├── TrendingSection.kt
│   │       ├── TrendingBookRow.kt
│   │       ├── NewReleasesSection.kt
│   │       ├── ForYouSection.kt
│   │       ├── AuthorSpotlightCard.kt
│   │       ├── IslamicCalendarSection.kt
│   │       └── ContentTypeToggle.kt
│   │
│   ├── screens/
│   │   └── ExploreScreen.kt (MODIFIED - Major refactor)
│   │
│   └── viewmodel/
│       └── ExploreViewModel.kt (MODIFIED)
│
├── data/
│   ├── model/
│   │   ├── Category.kt (NEW)
│   │   ├── FeaturedContent.kt (NEW)
│   │   ├── ExploreFilters.kt (NEW)
│   │   ├── TrendingItem.kt (NEW)
│   │   ├── SearchSuggestion.kt (NEW)
│   │   └── IslamicEvent.kt (NEW)
│   │
│   ├── repository/
│   │   ├── ExploreRepository.kt (MODIFIED)
│   │   ├── SearchRepository.kt (NEW)
│   │   └── TrendingRepository.kt (NEW)
│   │
│   └── remote/
│       └── api/
│           ├── ExploreApi.kt (MODIFIED)
│           └── SearchApi.kt (NEW)
│
└── domain/
    └── usecase/
        ├── GetFeaturedContentUseCase.kt
        ├── SearchBooksUseCase.kt
        ├── GetTrendingUseCase.kt
        └── GetPersonalizedRecommendationsUseCase.kt
```

## 🔄 ExploreScreen Refactored Structure

```kotlin
@Composable
fun ExploreScreen(navController: NavController) {
    val viewModel: ExploreViewModel = hiltViewModel()
    
    Scaffold(
        topBar = { /* Removed - now part of content */ },
        bottomBar = { UJEBottomNavigation(...) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues)
        ) {
            // 1. Header & Search
            item { ExploreHeader() }
            item { ExploreSearchBar(...) }
            
            // 2. Categories
            item { CategoryChipsRow(...) }
            
            // 3. Featured Carousel
            item { FeaturedCarousel(...) }
            
            // 4. For You (if logged in)
            if (viewModel.isLoggedIn) {
                item { ForYouSection(...) }
            }
            
            // 5. Trending
            item { TrendingSection(...) }
            
            // 6. New Releases
            item { NewReleasesSection(...) }
            
            // 7. Authors Spotlight
            item { AuthorsSpotlightSection(...) }
            
            // 8. Islamic Calendar (if applicable)
            if (viewModel.hasUpcomingEvent) {
                item { IslamicCalendarSection(...) }
            }
            
            // 9. Browse by Category
            item { 
                CategoryBrowseSection(
                    selectedCategory = selectedCategory,
                    books = filteredBooks
                ) 
            }
        }
    }
    
    // Filter Bottom Sheet
    if (showFilters) {
        FilterBottomSheet(...)
    }
}
```

---

# 7. Backend Implementation Plan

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
│   Search    │     │  Featured   │     │    Trending     │
│   Service   │     │   Service   │     │    Analytics    │
│             │     │             │     │                 │
└──────┬──────┘     └──────┬──────┘     └────────┬────────┘
       │                   │                      │
       ▼                   ▼                      ▼
┌─────────────────────────────────────────────────────────────┐
│                     PostgreSQL Database                     │
│                                                             │
│  books | categories | featured_content | search_logs |      │
│  trending_stats | islamic_events | author_profiles |        │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                   Elasticsearch / Meilisearch               │
│                   (Full-text search)                        │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                     Redis Cache                             │
│                                                             │
│  trending_cache | featured_cache | search_suggestions |     │
└─────────────────────────────────────────────────────────────┘
```

## 📁 Backend File Structure

```
api/
├── app/
│   ├── Http/
│   │   └── Controllers/
│   │       ├── ExploreController.php (MODIFIED)
│   │       ├── SearchController.php (NEW)
│   │       ├── FeaturedController.php (NEW)
│   │       ├── TrendingController.php (NEW)
│   │       ├── CategoryController.php (MODIFIED)
│   │       └── IslamicCalendarController.php (NEW)
│   │
│   ├── Models/
│   │   ├── FeaturedContent.php (NEW)
│   │   ├── SearchLog.php (NEW)
│   │   ├── TrendingStat.php (NEW)
│   │   ├── IslamicEvent.php (NEW)
│   │   └── Category.php (MODIFIED)
│   │
│   ├── Services/
│   │   ├── SearchService.php (NEW)
│   │   ├── TrendingCalculatorService.php (NEW)
│   │   ├── PersonalizationService.php (NEW)
│   │   ├── IslamicCalendarService.php (NEW)
│   │   └── FeaturedCurationService.php (NEW)
│   │
│   └── Jobs/
│       ├── UpdateTrendingStatsJob.php (NEW)
│       ├── IndexSearchContentJob.php (NEW)
│       ├── GeneratePersonalizedFeedJob.php (NEW)
│       └── SyncIslamicCalendarJob.php (NEW)
│
├── database/
│   └── migrations/
│       ├── create_featured_content_table.php
│       ├── create_search_logs_table.php
│       ├── create_trending_stats_table.php
│       ├── create_islamic_events_table.php
│       ├── add_icon_to_categories_table.php
│       └── add_content_count_to_categories_table.php
│
└── routes/
    └── api.php (MODIFIED)
```

---

# 8. Database Schema

## categories (MODIFIED)

```sql
ALTER TABLE categories ADD COLUMN icon VARCHAR(50) NULL;
ALTER TABLE categories ADD COLUMN content_count INT DEFAULT 0;
ALTER TABLE categories ADD COLUMN display_order INT DEFAULT 0;
ALTER TABLE categories ADD COLUMN is_featured BOOLEAN DEFAULT FALSE;
```

## featured_content

```sql
CREATE TABLE featured_content (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    content_id BIGINT NOT NULL,
    content_type ENUM('book', 'serial', 'article') NOT NULL,
    featured_type ENUM('editor_pick', 'trending', 'new_release', 'seasonal') NOT NULL,
    headline VARCHAR(255) NOT NULL,
    subheadline VARCHAR(255) NULL,
    background_color VARCHAR(7) NULL,
    priority INT DEFAULT 0,
    starts_at TIMESTAMP NULL,
    ends_at TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_by BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_active_featured (is_active, featured_type, priority DESC),
    INDEX idx_date_range (starts_at, ends_at)
);
```

## search_logs

```sql
CREATE TABLE search_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NULL,
    query VARCHAR(255) NOT NULL,
    results_count INT DEFAULT 0,
    clicked_result_id BIGINT NULL,
    clicked_result_type VARCHAR(50) NULL,
    filters_applied JSON NULL,
    session_id VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_query (query),
    INDEX idx_user_searches (user_id, created_at DESC),
    INDEX idx_trending (created_at, query)
);
```

## trending_stats

```sql
CREATE TABLE trending_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    content_id BIGINT NOT NULL,
    content_type ENUM('book', 'serial', 'article') NOT NULL,
    date DATE NOT NULL,
    views INT DEFAULT 0,
    reads_started INT DEFAULT 0,
    reads_completed INT DEFAULT 0,
    bookmarks INT DEFAULT 0,
    shares INT DEFAULT 0,
    trend_score DECIMAL(10,4) DEFAULT 0,
    trend_change DECIMAL(10,4) DEFAULT 0,
    
    UNIQUE KEY unique_content_date (content_id, content_type, date),
    INDEX idx_trending (date, trend_score DESC)
);
```

## islamic_events

```sql
CREATE TABLE islamic_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    name_ar VARCHAR(255) NULL,
    description TEXT NULL,
    hijri_month INT NOT NULL,
    hijri_day INT NULL,
    event_type ENUM('holiday', 'observance', 'season') NOT NULL,
    duration_days INT DEFAULT 1,
    suggested_categories JSON NULL,   -- ["fiqih-puasa", "doa-ramadan"]
    suggested_tags JSON NULL,
    is_annual BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

# 9. API Endpoints

## 🔍 Search

### GET /api/explore/search

**Query Params:**
- `q`: search query
- `type`: book, serial, article, all
- `category`: category slug
- `rating`: minimum rating
- `status`: completed, ongoing
- `sort`: popular, newest, rating, relevance
- `page`, `per_page`

**Response:**
```json
{
    "success": true,
    "data": {
        "results": [
            {
                "id": 123,
                "type": "book",
                "title": "Fiqih Sunnah",
                "author": "Sayyid Sabiq",
                "cover_url": "...",
                "rating": 4.8,
                "readers_count": 2300,
                "highlight": "...tentang <em>fiqih</em> ibadah..."
            }
        ],
        "total": 156,
        "page": 1,
        "per_page": 20
    }
}
```

### GET /api/explore/search/suggestions

**Query Params:**
- `q`: partial query

**Response:**
```json
{
    "success": true,
    "data": {
        "suggestions": [
            { "type": "query", "text": "fiqih sunnah" },
            { "type": "book", "id": 123, "text": "Fiqih Sunnah Jilid 1" },
            { "type": "author", "id": 45, "text": "Sayyid Sabiq" }
        ],
        "recent": ["fiqih puasa", "hadits shahih"],
        "trending": ["ramadan 2026", "kitab tauhid"]
    }
}
```

---

## ⭐ Featured

### GET /api/explore/featured

**Response:**
```json
{
    "success": true,
    "data": [
        {
            "id": 1,
            "featured_type": "editor_pick",
            "headline": "Pilihan Editor",
            "subheadline": "Bacaan wajib bulan ini",
            "content": {
                "id": 123,
                "type": "book",
                "title": "Fiqih Sunnah Jilid 1",
                "author": "Sayyid Sabiq",
                "cover_url": "...",
                "rating": 4.9,
                "readers_count": 2300
            }
        }
    ]
}
```

---

## 📈 Trending

### GET /api/explore/trending

**Query Params:**
- `period`: today, week, month
- `category`: optional category filter
- `limit`: default 10

**Response:**
```json
{
    "success": true,
    "data": [
        {
            "rank": 1,
            "content": {
                "id": 123,
                "type": "book",
                "title": "Fiqih Sunnah",
                "author": "Sayyid Sabiq",
                "cover_url": "...",
                "rating": 4.8
            },
            "trend_score": 89.5,
            "trend_change": 23.4,
            "trend_direction": "up"
        }
    ]
}
```

---

## 📚 Categories

### GET /api/explore/categories

**Response:**
```json
{
    "success": true,
    "data": [
        {
            "id": 1,
            "slug": "fiqih",
            "name": "Fiqih",
            "icon": "balance_scale",
            "content_count": 125,
            "is_featured": true
        }
    ]
}
```

### GET /api/explore/categories/{slug}/content

**Query Params:**
- `type`, `rating`, `status`, `sort`, `page`, `per_page`

---

## 📅 Islamic Calendar

### GET /api/explore/islamic-calendar/upcoming

**Response:**
```json
{
    "success": true,
    "data": {
        "current_event": {
            "id": 1,
            "name": "Ramadan",
            "days_remaining": 15,
            "start_date": "2026-03-01",
            "end_date": "2026-03-30"
        },
        "suggested_content": [
            {
                "id": 123,
                "title": "Fiqih Puasa Lengkap",
                "category": "Fiqih"
            }
        ]
    }
}
```

---

## ✨ Personalization

### GET /api/explore/for-you

**Headers:** Authorization: Bearer {token}

**Response:**
```json
{
    "success": true,
    "data": {
        "recommendations": [
            {
                "content": { ... },
                "match_score": 0.96,
                "reason": "Karena Anda membaca buku-buku Fiqih"
            }
        ],
        "based_on": {
            "recent_reads": ["Fiqih Sunnah Jilid 1"],
            "favorite_categories": ["Fiqih", "Hadits"]
        }
    }
}
```

---

# 10. Implementation Timeline

## 📅 Phase 1: Search Enhancement (Minggu 1-2)

| Task | Estimasi | Owner |
|------|----------|-------|
| Inline Search Bar UI | 2 hari | Frontend |
| Search Suggestions API | 1 hari | Backend |
| Recent/Trending Searches | 1 hari | Backend |
| Voice Search Integration | 1 hari | Frontend |
| Integration & Testing | 1 hari | Both |

**Deliverable:** Enhanced inline search with autocomplete

---

## 📅 Phase 2: Featured & Categories (Minggu 2-3)

| Task | Estimasi | Owner |
|------|----------|-------|
| Featured Carousel UI | 2 hari | Frontend |
| Featured Content Admin | 1 hari | Backend |
| Dynamic Categories API | 1 hari | Backend |
| Category Chips UI | 1 hari | Frontend |
| Integration & Testing | 1 hari | Both |

**Deliverable:** Featured carousel + dynamic categories

---

## 📅 Phase 3: Filters & Trending (Minggu 3-5)

| Task | Estimasi | Owner |
|------|----------|-------|
| Filter Bottom Sheet UI | 2 hari | Frontend |
| Filters API Implementation | 2 hari | Backend |
| Trending Stats Collector | 2 hari | Backend |
| Trending Section UI | 2 hari | Frontend |
| Integration & Testing | 2 hari | Both |

**Deliverable:** Advanced filters + trending section

---

## 📅 Phase 4: Personalization & Calendar (Minggu 5-7)

| Task | Estimasi | Owner |
|------|----------|-------|
| Personalization Engine | 3 hari | Backend |
| For You Section UI | 2 hari | Frontend |
| Islamic Calendar Service | 2 hari | Backend |
| Calendar Section UI | 1 hari | Frontend |
| Integration & Testing | 2 hari | Both |

**Deliverable:** Personalized recommendations + Islamic calendar

---

## 📊 Summary Timeline

```
Week 1-2:   ████░░░░░░░░░░░░░░░░  Phase 1 (Search)
Week 2-3:   ████████░░░░░░░░░░░░  Phase 2 (Featured)
Week 3-5:   ████████████░░░░░░░░  Phase 3 (Filters)
Week 5-7:   ████████████████░░░░  Phase 4 (Personalization)
```

**Total estimasi: 6-7 minggu untuk implementasi lengkap**

---

# ✅ Checklist

## Frontend Tasks
- [ ] Inline Search Bar with autocomplete
- [ ] Category Chips Row
- [ ] Featured Carousel
- [ ] Filter Bottom Sheet
- [ ] Trending Section
- [ ] New Releases Section
- [ ] For You Section
- [ ] Authors Spotlight
- [ ] Islamic Calendar Section
- [ ] Refactor ExploreScreen.kt

## Backend Tasks
- [ ] Search API with filters
- [ ] Search Suggestions API
- [ ] Featured Content API
- [ ] Categories with icons/counts
- [ ] Trending Stats Collector
- [ ] Trending API
- [ ] Personalization Engine
- [ ] Islamic Calendar API

## Database
- [ ] Modify categories table
- [ ] Create featured_content table
- [ ] Create search_logs table
- [ ] Create trending_stats table
- [ ] Create islamic_events table

---

# 🎨 Design Mockups

> **Note:** Design mockups akan di-generate setelah quota reset (~18:58 WIB)
> 
> Mockups yang akan dibuat:
> 1. Explore Header with Search Bar
> 2. Category Chips Row
> 3. Featured Carousel
> 4. Filter Bottom Sheet
> 5. Trending Section
> 6. For You Section
> 7. New Releases Section
> 8. Authors Spotlight
> 9. Islamic Calendar Section
> 10. Full Explore Screen

---

> 📝 **Catatan Akhir**
> 
> Dokumen ini adalah panduan komprehensif untuk redesign halaman Explore UJE Reading.
> Fokus utama adalah pada **Search Enhancement** dan **Content Discovery** untuk meningkatkan 
> book discovery rate dan user engagement.
> 
> بَارَكَ اللَّهُ فِيكُمْ
