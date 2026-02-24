<?php

namespace Database\Seeders;

use App\Models\Quest;
use Illuminate\Database\Seeder;
use Carbon\Carbon;

class QuestSeeder extends Seeder
{
    public function run(): void
    {
        // Clear existing data
        \DB::statement('SET FOREIGN_KEY_CHECKS=0;');
        \App\Models\UserQuest::truncate();
        Quest::truncate();
        \DB::statement('SET FOREIGN_KEY_CHECKS=1;');
        
        // Daily Quests - Manhaj Salaf
        $dailyQuests = [
            [
                'title' => 'Tilawah Al-Quran',
                'description' => 'Baca minimal 1 halaman Al-Quran hari ini. "Bacalah Al-Quran, karena ia akan datang sebagai pemberi syafaat." (HR. Muslim)',
                'reward' => 15,
                'reward_type' => 'points',
                'target' => 1,
                'quest_type' => 'daily',
                'action_type' => 'read_chapter',
                'expires_at' => Carbon::tomorrow(),
                'is_active' => true,
            ],
            [
                'title' => 'Tholabul Ilmi',
                'description' => 'Baca 1 bab kitab ilmu. "Barangsiapa menempuh jalan untuk menuntut ilmu, Allah mudahkan baginya jalan ke surga." (HR. Muslim)',
                'reward' => 10,
                'reward_type' => 'points',
                'target' => 1,
                'quest_type' => 'daily',
                'action_type' => 'read_chapter',
                'expires_at' => Carbon::tomorrow(),
                'is_active' => true,
            ],
            [
                'title' => 'Khatam 1 Kitab',
                'description' => 'Selesaikan membaca 1 kitab sampai akhir. Ilmu yang bermanfaat adalah sedekah jariyah.',
                'reward' => 50,
                'reward_type' => 'points',
                'target' => 1,
                'quest_type' => 'daily',
                'action_type' => 'finish_book',
                'expires_at' => Carbon::tomorrow(),
                'is_active' => true,
            ],
            [
                'title' => 'Tulis Faidah',
                'description' => 'Tulis ulasan/faidah dari kitab yang dibaca. Berbagi ilmu adalah kewajiban.',
                'reward' => 15,
                'reward_type' => 'points',
                'target' => 1,
                'quest_type' => 'daily',
                'action_type' => 'write_review',
                'expires_at' => Carbon::tomorrow(),
                'is_active' => true,
            ],
            [
                'title' => 'Muraja\'ah 30 Menit',
                'description' => 'Habiskan 30 menit untuk muraja\'ah (mengulang) ilmu. Ilmu itu dengan belajar, hilm dengan tahallum.',
                'reward' => 20,
                'reward_type' => 'points',
                'target' => 30,
                'quest_type' => 'daily',
                'action_type' => 'read_minutes',
                'expires_at' => Carbon::tomorrow(),
                'is_active' => true,
            ],
            [
                'title' => 'Dakwah bil Hikmah',
                'description' => 'Bagikan 1 kitab bermanfaat ke saudaramu. "Sampaikan dariku walau satu ayat." (HR. Bukhari)',
                'reward' => 5,
                'reward_type' => 'coins',
                'target' => 1,
                'quest_type' => 'daily',
                'action_type' => 'share_book',
                'expires_at' => Carbon::tomorrow(),
                'is_active' => true,
            ],
        ];
        
        foreach ($dailyQuests as $quest) {
            Quest::create($quest);
        }
        
        // Weekly Challenge
        Quest::create([
            'title' => 'Thalib Mujid (Pelajar Tekun)',
            'description' => 'Khatam 3 kitab dalam seminggu. "Barangsiapa yang Allah kehendaki kebaikan, Allah pahamkan dia dalam agama." (HR. Bukhari-Muslim)',
            'reward' => 100,
            'reward_type' => 'points',
            'target' => 3,
            'quest_type' => 'weekly',
            'action_type' => 'read_books',
            'expires_at' => Carbon::now()->endOfWeek(),
            'is_active' => true,
        ]);
        
        Quest::create([
            'title' => 'Istiqomah 7 Hari',
            'description' => 'Pertahankan streak membaca 7 hari berturut-turut. Amal yang paling dicintai Allah adalah yang istiqomah.',
            'reward' => 75,
            'reward_type' => 'points',
            'target' => 7,
            'quest_type' => 'weekly',
            'action_type' => 'maintain_streak',
            'expires_at' => Carbon::now()->endOfWeek(),
            'is_active' => true,
        ]);
        
        $this->command->info('Seeded ' . count($dailyQuests) . ' daily quests dan 2 weekly challenges (Manhaj Salaf)');
    }
}
