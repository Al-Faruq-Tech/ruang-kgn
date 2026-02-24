<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\PowerUp;
use App\Models\LevelReward;

class PowerUpSeeder extends Seeder
{
    public function run(): void
    {
        // Power-ups catalog
        $powerUps = [
            [
                'name' => 'Streak Freeze',
                'description' => 'Lindungi streak kamu selama 1 hari tidak aktif',
                'type' => 'streak_freeze',
                'icon' => 'ac_unit',
                'duration_hours' => 24,
                'xp_cost' => 0,
                'coin_cost' => 200,
            ],
            [
                'name' => 'Double XP',
                'description' => 'Dapatkan 2x XP dari setiap aktivitas membaca selama 1 jam',
                'type' => 'double_xp',
                'icon' => 'bolt',
                'duration_hours' => 1,
                'xp_cost' => 0,
                'coin_cost' => 150,
            ],
            [
                'name' => 'Extra Quota',
                'description' => 'Tambah kuota pinjam buku +5 slot',
                'type' => 'extra_quota',
                'icon' => 'menu_book',
                'duration_hours' => 720, // 30 days
                'xp_cost' => 100,
                'coin_cost' => 0,
            ],
            [
                'name' => 'Queue Skip',
                'description' => 'Langsung baca buku tanpa menunggu antrean',
                'type' => 'queue_skip',
                'icon' => 'timer',
                'duration_hours' => 0, // One-time use
                'xp_cost' => 50,
                'coin_cost' => 0,
            ],
        ];

        foreach ($powerUps as $powerUp) {
            PowerUp::updateOrCreate(
                ['type' => $powerUp['type']],
                $powerUp
            );
        }

        // Level rewards
        $levelRewards = [
            ['level' => 2, 'reward_type' => 'coins', 'reward_value' => 50, 'description' => '🎉 Level 2! +50 Koin', 'badge_name' => 'First Steps'],
            ['level' => 3, 'reward_type' => 'xp', 'reward_value' => 100, 'description' => '📚 Level 3! +100 XP Bonus', 'badge_name' => null],
            ['level' => 5, 'reward_type' => 'coins', 'reward_value' => 100, 'description' => '🐛 Bookworm! +100 Koin', 'badge_name' => 'Bookworm'],
            ['level' => 7, 'reward_type' => 'xp', 'reward_value' => 200, 'description' => '⭐ Level 7! +200 XP Bonus', 'badge_name' => null],
            ['level' => 10, 'reward_type' => 'coins', 'reward_value' => 200, 'description' => '🎓 Scholar! +200 Koin + Double XP', 'badge_name' => 'Scholar'],
            ['level' => 15, 'reward_type' => 'premium_trial', 'reward_value' => 7, 'description' => '👑 Premium 7 Hari Gratis!', 'badge_name' => 'Premium Taster'],
            ['level' => 20, 'reward_type' => 'coins', 'reward_value' => 500, 'description' => '🏆 Master Reader! +500 Koin', 'badge_name' => 'Master Reader'],
        ];

        foreach ($levelRewards as $reward) {
            LevelReward::updateOrCreate(
                ['level' => $reward['level']],
                $reward
            );
        }
    }
}
