<?php

namespace Database\Seeders;

use App\Models\Achievement;
use Illuminate\Database\Seeder;

class AchievementSeeder extends Seeder
{
    public function run(): void
    {
        \DB::statement('SET FOREIGN_KEY_CHECKS=0;');
        \App\Models\UserAchievement::truncate();
        Achievement::truncate();
        \DB::statement('SET FOREIGN_KEY_CHECKS=1;');
        
        $achievements = [
            // === THOLABUL ILMI - Reading Milestones ===
            [
                'title' => 'Mubtadi\' (Pemula)',
                'description' => 'Khatam kitab pertama. Bismillah, awal perjalanan tholabul ilmi!',
                'icon_name' => 'AutoStories',
                'target' => 1,
                'achievement_type' => 'books_read',
            ],
            [
                'title' => 'Thalib (Pelajar)',
                'description' => 'Khatam 10 kitab. Teruslah menuntut ilmu!',
                'icon_name' => 'MenuBook',
                'target' => 10,
                'achievement_type' => 'books_read',
            ],
            [
                'title' => 'Mutafaqqih (Orang yang Paham)',
                'description' => 'Khatam 25 kitab. "Barangsiapa yang Allah kehendaki kebaikan, Allah pahamkan dia dalam agama."',
                'icon_name' => 'School',
                'target' => 25,
                'achievement_type' => 'books_read',
            ],
            [
                'title' => 'Thalibu Ilmi Mujid (Pelajar Tekun)',
                'description' => 'Khatam 50 kitab. MasyaAllah, semoga ilmunya bermanfaat!',
                'icon_name' => 'LocalLibrary',
                'target' => 50,
                'achievement_type' => 'books_read',
            ],
            [
                'title' => '\'Alim (Berilmu)',
                'description' => 'Khatam 100 kitab. Semoga Allah menjadikanmu pewaris para Nabi.',
                'icon_name' => 'EmojiEvents',
                'target' => 100,
                'achievement_type' => 'books_read',
            ],
            
            // === KONTRIBUTOR - Creator Achievements ===
            [
                'title' => 'Penulis Pertama',
                'description' => 'Publikasi karya pertama. Barakallahu fiik!',
                'icon_name' => 'EditNote',
                'target' => 1,
                'achievement_type' => 'works_published',
            ],
            [
                'title' => 'Da\'i bil Qalam (Pendakwah dengan Pena)',
                'description' => 'Publikasi 10 karya bermanfaat.',
                'icon_name' => 'Create',
                'target' => 10,
                'achievement_type' => 'works_published',
            ],
            
            // === ISTIQOMAH - Streak Achievements ===
            [
                'title' => 'Semangat 7 Hari',
                'description' => 'Streak 7 hari berturut-turut. Istiqomah!',
                'icon_name' => 'LocalFireDepartment',
                'target' => 7,
                'achievement_type' => 'streak_days',
            ],
            [
                'title' => 'Istiqomah Sebulan',
                'description' => 'Streak 30 hari berturut-turut. "Amal yang paling dicintai Allah adalah yang kontinu walau sedikit." (HR. Bukhari)',
                'icon_name' => 'Whatshot',
                'target' => 30,
                'achievement_type' => 'streak_days',
            ],
            [
                'title' => 'Istiqomah 100 Hari',
                'description' => 'Streak 100 hari. MasyaAllah tabarakallah!',
                'icon_name' => 'Stars',
                'target' => 100,
                'achievement_type' => 'streak_days',
            ],
            [
                'title' => 'Istiqomah Setahun',
                'description' => 'Streak 365 hari! Semoga Allah menjaga istiqomahmu.',
                'icon_name' => 'Diamond',
                'target' => 365,
                'achievement_type' => 'streak_days',
            ],
            
            // === NASHR - Sharing Achievements ===
            [
                'title' => 'Penyebar Faidah',
                'description' => 'Tulis 5 ulasan/faidah kitab.',
                'icon_name' => 'RateReview',
                'target' => 5,
                'achievement_type' => 'reviews_written',
            ],
            [
                'title' => 'Naashir As-Sunnah (Penolong Sunnah)',
                'description' => 'Tulis 25 ulasan untuk menyebarkan ilmu.',
                'icon_name' => 'Reviews',
                'target' => 25,
                'achievement_type' => 'reviews_written',
            ],
            
            // === DAKWAH - Social Achievements ===
            [
                'title' => 'Dai Pemula',
                'description' => 'Bagikan 5 kitab ke saudaramu.',
                'icon_name' => 'Share',
                'target' => 5,
                'achievement_type' => 'books_shared',
            ],
            [
                'title' => 'Dai Aktif',
                'description' => 'Bagikan 25 kitab. "Sampaikan dariku walau satu ayat."',
                'icon_name' => 'Campaign',
                'target' => 25,
                'achievement_type' => 'books_shared',
            ],
            
            // === MISI - Quest Achievements ===
            [
                'title' => 'Penyelesai Quest',
                'description' => 'Selesaikan 50 quest.',
                'icon_name' => 'AssignmentTurnedIn',
                'target' => 50,
                'achievement_type' => 'quests_completed',
            ],
            [
                'title' => 'Produktif Sehari',
                'description' => 'Selesaikan semua quest harian dalam satu hari.',
                'icon_name' => 'DoneAll',
                'target' => 1,
                'achievement_type' => 'all_daily_completed',
            ],
        ];
        
        foreach ($achievements as $achievement) {
            Achievement::create($achievement);
        }
        
        $this->command->info('Seeded ' . count($achievements) . ' achievements (Manhaj Salaf)');
    }
}
