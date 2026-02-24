# Redesign Halaman Beranda UJE Reading App

Mempercantik tampilan halaman beranda dengan gaya modern dan premium, mempertahankan estetika **soft coffee** yang hangat dan nyaman.

## 📱 Design Mockup

![Home Screen Design Mockup](/home/umarullah/.gemini/antigravity/brain/00ed0ba2-33d1-4116-8027-09f416656043/home_screen_design_1769164486161.png)

---

## 🎨 Konsep Desain

### Color Palette (Tetap Soft Coffee)
| Warna | Hex Code | Penggunaan |
|-------|----------|------------|
| Primary Coffee | `#8B6B4D` | Teks utama, badge |
| Latte Gold | `#E09F56` | Aksen, highlight, CTA |
| Cream Background | `#FAF8F6` | Background utama |
| Dark Coffee | `#4A3728` | Quote card gradient |
| Warm Brown | `#C87941` | Secondary accent |

### Prinsip Design
- **Glassmorphism** - Efek transparan dengan blur untuk card layers
- **Soft Shadows** - Bayangan lembut untuk kedalaman
- **Rounded Corners** - Sudut bulat 16dp untuk kesan friendly
- **Breathable Layout** - Spacing generous untuk kenyamanan mata
- **Micro-interactions** - Animasi halus pada interaksi

---

## 🏠 Struktur Halaman Beranda

### 1. **Header Section**
```
┌─────────────────────────────────────────┐
│ ☕ UJE    [🫘 450]  [🔔]  [👤]          │
└─────────────────────────────────────────┘
```

**Perubahan:**
- Logo dengan coffee emoji lebih prominent
- Badge Biji Kopi dengan icon coffee bean dan background cream
- Avatar dengan soft border latte gold
- Optional glassmorphism background pada header

---

### 2. **Greeting Section**
```
┌─────────────────────────────────────────┐
│ Selamat sore, Umar! 🌤️                  │
│ Siap ditemani kopi dan cerita hari ini? │
└─────────────────────────────────────────┘
```

**Perubahan:**
- Typography lebih besar dan bold
- Animasi fade-in smooth saat pertama load
- Emoji dinamis sesuai waktu

---

### 3. **Weekly Reading Progress Card** ⭐
```
┌─────────────────────────────────────────┐
│  Minggu Ini 📚           [🔥 7 Hari]    │
├─────────────────────────────────────────┤
│   📖 3        📄 420        ⏱️ 5        │
│   Buku       Halaman      Jam Baca      │
│                                          │
│ ═══════════════════════════ 75%         │
└─────────────────────────────────────────┘
```

**Perubahan Desain:**
- **Glassmorphism card** dengan background semi-transparan
- **Streak badge** dengan gradient orange/blue (frozen)
- **Circular progress indicators** untuk setiap stat
- **Animated progress bar** dengan gradient fill
- **Soft inner shadow** pada card untuk kedalaman

---

### 4. **Daily Quote Card** ⭐
```
┌─────────────────────────────────────────┐
│ ╔═══════════════════════════════════╗   │
│ ║  📖 Quote Hari Ini                ║   │
│ ║                                   ║   │
│ ║  الْكَلِمَةُ الطَّيِّبَةُ صَدَقَةٌ       ║   │
│ ║  "Perkataan yang baik adalah      ║   │
│ ║   sedekah."                       ║   │
│ ║                          — Hadits ║   │
│ ╚═══════════════════════════════════╝   │
└─────────────────────────────────────────┘
```

**Perubahan Desain:**
- **Dark coffee gradient** background (`#6B4423` → `#4A3728` → `#3D2E1F`)
- **Arabic text** dengan font yang indah
- Typography kontras putih dengan opacity layers
- **Subtle grain texture** untuk nuansa kertas tua
- Corner decorations Islamic pattern

---

### 5. **Quick Category Chips**
```
┌─────────────────────────────────────────┐
│ [📿 Fiqih] [📖 Tafsir] [📜 Hadits] ... │
└─────────────────────────────────────────┘
```

**Perubahan Desain:**
- **Pill-shaped chips** dengan rounded penuh
- **Colored icons** matching chip theme
- **Subtle border** dengan color accent
- **Press effect** dengan scale animation
- Horizontal scroll dengan spacing 12dp

---

### 6. **Continue Reading Card** ⭐
```
┌─────────────────────────────────────────┐
│ ┌──────┐                                │
│ │ 📕   │  Kisah Para Nabi              │
│ │ BOOK │  60% Selesai   ════════  [▶] │
│ └──────┘                                │
└─────────────────────────────────────────┘
```

**Perubahan Desain:**
- **Book cover dengan shadow** dan slight rotation
- **Progress bar gradient** (latte gold)
- **Play button** dengan ripple effect dan background circle
- **Card elevation** lebih tinggi untuk emphasis
- Subtle hover/press effect

---

### 7. **Trending Books Section**
```
┌─────────────────────────────────────────┐
│ TRENDING 📈                    Lihat → │
├─────────────────────────────────────────┤
│ ┌────────┐ ┌────────┐ ┌────────┐       │
│ │ #1     │ │ #2     │ │ #3     │       │
│ │  📕    │ │  📗    │ │  📘    │       │
│ │        │ │        │ │        │       │
│ └────────┘ └────────┘ └────────┘       │
│ Menjemput  Adab       Tafsir           │
│ Rezeki     Harian     Al-Qur'an        │
└─────────────────────────────────────────┘
```

**Perubahan Desain:**
- **Rank badge** dengan gradient gold (#1) / silver (#2) / bronze (#3)
- **Book cover shadow** dengan blur effect
- **Hover scale animation** pada tap
- **Rating stars** kecil dibawah judul
- Smooth horizontal scroll dengan snap

---

### 8. **Latest Articles Section**
```
┌─────────────────────────────────────────┐
│ ARTIKEL TERBARU             Lihat Semua│
├─────────────────────────────────────────┤
│ ┌──────────────────────────────────────┐│
│ │ [🖼️]  Keutamaan Sholat Dhuha        ││
│ │       Excerpt text here...           ││
│ │       ⏱️ 5 menit                     ││
│ └──────────────────────────────────────┘│
└─────────────────────────────────────────┘
```

**Perubahan Desain:**
- **Thumbnail dengan rounded corners**
- **Article card** dengan subtle border
- **Read time badge** dengan icon
- **Card pressed state** dengan background shift
- Vertical spacing consistent 12dp

---

## 🔧 Perubahan Teknis yang Akan Dilakukan

### File yang Akan Dimodifikasi

#### [MODIFY] [HomeScreen.kt](file:///home/umarullah/bismillah-uje/app/src/main/java/com/ujereading/app/ui/screens/HomeScreen.kt)

1. **WeeklyReadingProgressCard** - Redesign dengan glassmorphism
2. **DailyQuoteCard** - Tambah Arabic text dan gradient
3. **TrendingBookCard** - Rank badges dengan gradient colors
4. **ContinueReadingCard** - Enhanced shadow dan layout
5. **QuickCategoryChips** - Improved styling
6. **HomeHeader** - Glassmorphism effect
7. **GreetingSection** - Enhanced typography

#### [MODIFY] [Color.kt](file:///home/umarullah/bismillah-uje/app/src/main/java/com/ujereading/app/ui/theme/Color.kt)

Tambah warna baru:
- Gradient colors untuk quote card
- Rank badge colors (gold, silver, bronze)
- Glassmorphism surface colors

#### [NEW] [Typography.kt](file:///home/umarullah/bismillah-uje/app/src/main/java/com/ujereading/app/ui/theme/Typography.kt) (jika diperlukan)

Custom font styles untuk Arabic text dan display headings.

---

## ✅ Verification Plan

### Manual Verification (oleh User)
1. Build dan jalankan aplikasi di emulator/device
2. Login dan navigasi ke halaman beranda
3. Verifikasi visual:
   - [ ] Header terlihat modern dengan soft coffee colors
   - [ ] Greeting section dengan typography yang proper
   - [ ] Weekly Progress card dengan glassmorphism effect
   - [ ] Daily Quote card dengan gradient yang indah
   - [ ] Category chips dengan warna yang sesuai
   - [ ] Trending books dengan rank badges
   - [ ] Continue reading card terlihat premium
   - [ ] Articles section dengan styling yang konsisten
4. Test interaksi:
   - [ ] Pull-to-refresh berfungsi
   - [ ] Navigasi ke detail berfungsi
   - [ ] Scroll smooth tanpa lag

---

## User Review Required

> [!IMPORTANT]
> **Mohon review desain mockup di atas.** 
> 
> Apakah ada elemen yang perlu diubah atau ditambahkan sebelum saya mulai implementasi? Beberapa pertanyaan:
> 
> 1. Apakah style glassmorphism sudah sesuai dengan visi Anda?
> 2. Apakah gradient warna pada Quote card sudah pas?
> 3. Ada preferensi khusus untuk rank badges (gradient vs solid)?
> 4. Apakah layout/urutan section sudah sesuai keinginan?
