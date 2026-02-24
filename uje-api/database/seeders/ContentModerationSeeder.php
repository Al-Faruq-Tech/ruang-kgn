<?php

namespace Database\Seeders;

use App\Models\BlockedKeyword;
use App\Models\ContentCategory;
use App\Models\ContentRating;
use Illuminate\Database\Seeder;

class ContentModerationSeeder extends Seeder
{
    public function run(): void
    {
        // Content Ratings
        $ratings = [
            ['code' => 'A', 'name' => 'Semua Umur', 'min_age' => 0, 'color' => '#4CAF50', 'description' => 'Cocok untuk semua usia termasuk anak-anak'],
            ['code' => 'T', 'name' => 'Remaja 13+', 'min_age' => 13, 'color' => '#FFC107', 'description' => 'Tema kompleks, sesuai syariat'],
            ['code' => 'M', 'name' => 'Dewasa 17+', 'min_age' => 17, 'color' => '#FF9800', 'description' => 'Tema berat seperti perang, trauma (non-vulgar)'],
            ['code' => 'R', 'name' => 'Restricted', 'min_age' => 21, 'color' => '#F44336', 'description' => 'Konten akademis sensitif, butuh konteks'],
        ];

        foreach ($ratings as $rating) {
            ContentRating::updateOrCreate(['code' => $rating['code']], $rating);
        }

        // Content Categories - KGN aligned
        $categories = [
            // Keagamaan (consolidated)
            ['name' => 'Keagamaan', 'slug' => 'keagamaan', 'type' => 'religious', 'icon' => '🕌', 'description' => 'Fiqih, Tafsir, Hadits, Akidah, Sirah, dan ilmu-ilmu keislaman', 'sort_order' => 1],
            
            // Pendidikan & Literasi (KGN Focus)
            ['name' => 'Pendidikan', 'slug' => 'pendidikan', 'type' => 'educational', 'icon' => '📚', 'description' => 'Modul, buku ajar, dan materi pembelajaran', 'sort_order' => 2],
            ['name' => 'Best Practice Guru', 'slug' => 'best-practice-guru', 'type' => 'educational', 'icon' => '👨‍🏫', 'description' => 'Catatan mengajar, inovasi, dan pengalaman guru', 'sort_order' => 3],
            
            // Karya Tulis
            ['name' => 'Antologi', 'slug' => 'antologi', 'type' => 'educational', 'icon' => '✍️', 'description' => 'Kumpulan puisi, cerpen, dan esai', 'sort_order' => 4],
            ['name' => 'Kisah Inspiratif', 'slug' => 'inspirasi', 'type' => 'educational', 'icon' => '💡', 'description' => 'Kisah nyata yang menginspirasi dan memotivasi', 'sort_order' => 5],
            
            // Pengetahuan Umum
            ['name' => 'Sejarah', 'slug' => 'sejarah', 'type' => 'educational', 'icon' => '🏛️', 'description' => 'Sejarah dunia, peradaban, dan nasionalisme', 'sort_order' => 10],
            ['name' => 'Sains & Teknologi', 'slug' => 'sains', 'type' => 'educational', 'icon' => '🔬', 'description' => 'Ilmu pengetahuan alam dan teknologi', 'sort_order' => 11],
            ['name' => 'Bahasa & Sastra', 'slug' => 'bahasa-sastra', 'type' => 'educational', 'icon' => '📖', 'description' => 'Bahasa Arab, Inggris, Indonesia, dan sastra', 'sort_order' => 12],
            ['name' => 'Pengembangan Diri', 'slug' => 'self-improvement', 'type' => 'educational', 'icon' => '🚀', 'description' => 'Motivasi dan pengembangan potensi diri', 'sort_order' => 13],
            
            // Karya Khusus
            ['name' => 'Karya Siswa', 'slug' => 'karya-siswa', 'type' => 'educational', 'icon' => '🎓', 'description' => 'Karya siswa SD, SMP, SMA (KGN Kids & Milenial)', 'sort_order' => 20],
            
            // Umum
            ['name' => 'Lainnya', 'slug' => 'lainnya', 'type' => 'general', 'icon' => '📦', 'description' => 'Kategori umum lainnya', 'sort_order' => 99],
        ];

        foreach ($categories as $category) {
            ContentCategory::updateOrCreate(['slug' => $category['slug']], $category);
        }

        // Blocked Keywords (sample - should be expanded)
        $blockedKeywords = [
            // Syirik & Klenik
            ['keyword' => 'pesugihan', 'severity' => 'block', 'category' => 'syirik'],
            ['keyword' => 'pelet', 'severity' => 'block', 'category' => 'syirik'],
            ['keyword' => 'santet', 'severity' => 'block', 'category' => 'syirik'],
            ['keyword' => 'dukun', 'severity' => 'flag', 'category' => 'syirik'],
            ['keyword' => 'jimat', 'severity' => 'flag', 'category' => 'syirik'],
            ['keyword' => 'tumbal', 'severity' => 'block', 'category' => 'syirik'],
            
            // Vulgar (partial list - expand as needed)
            ['keyword' => 'bokep', 'severity' => 'block', 'category' => 'vulgar'],
            ['keyword' => 'porn', 'severity' => 'block', 'category' => 'vulgar'],
            ['keyword' => 'xxx', 'severity' => 'block', 'category' => 'adult'],
            
            // Hate Speech
            ['keyword' => 'kafir laknat', 'severity' => 'block', 'category' => 'hate'],
            ['keyword' => 'bunuh yahudi', 'severity' => 'block', 'category' => 'hate'],
            
            // Hoax indicators
            ['keyword' => 'forward ke 10 orang', 'severity' => 'flag', 'category' => 'hoax'],
            ['keyword' => 'viral!!!', 'severity' => 'warn', 'category' => 'hoax'],
        ];

        foreach ($blockedKeywords as $kw) {
            BlockedKeyword::updateOrCreate(
                ['keyword' => $kw['keyword']],
                array_merge($kw, ['is_active' => true])
            );
        }

        $this->command->info('Content moderation data seeded successfully!');
    }
}
