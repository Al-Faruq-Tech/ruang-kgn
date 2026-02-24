<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\Quest;
use App\Models\Achievement;
use App\Models\CoinPackage;
use App\Models\Reward;

class GameDataSeeder extends Seeder
{
    public function run(): void
    {
        // Quests
        $quests = [
            ['title' => 'Morning Reader', 'description' => 'Read 3 articles before noon', 'quest_type' => 'daily', 'action_type' => 'read_article', 'target' => 3, 'reward' => 50, 'reward_type' => 'points', 'is_active' => true],
            ['title' => 'Daily Devotion', 'description' => 'Read for 30 minutes today', 'quest_type' => 'daily', 'action_type' => 'read_minutes', 'target' => 30, 'reward' => 75, 'reward_type' => 'points', 'is_active' => true],
            ['title' => 'Share the Love', 'description' => 'Share a quote with friends', 'quest_type' => 'daily', 'action_type' => 'share_quote', 'target' => 1, 'reward' => 25, 'reward_type' => 'points', 'is_active' => true],
            ['title' => 'Weekend Warrior', 'description' => 'Read 10 articles this week', 'quest_type' => 'weekly', 'action_type' => 'read_article', 'target' => 10, 'reward' => 200, 'reward_type' => 'points', 'is_active' => true],
            ['title' => 'Login Streak Master', 'description' => 'Maintain a 7-day login streak', 'quest_type' => 'weekly', 'action_type' => 'login_streak', 'target' => 7, 'reward' => 100, 'reward_type' => 'coins', 'is_active' => true],
        ];

        foreach ($quests as $quest) {
            Quest::updateOrCreate(['title' => $quest['title']], $quest);
        }

        // Achievements
        $achievements = [
            ['title' => 'First Book', 'description' => 'Finish reading your first book', 'icon_name' => 'book', 'target' => 1, 'achievement_type' => 'books_read'],
            ['title' => 'Bookworm', 'description' => 'Read 10 books', 'icon_name' => 'auto_stories', 'target' => 10, 'achievement_type' => 'books_read'],
            ['title' => 'Speed Reader', 'description' => 'Read for 24 hours total', 'icon_name' => 'timer', 'target' => 24, 'achievement_type' => 'hours_read'],
            ['title' => 'Critic', 'description' => 'Write 5 reviews', 'icon_name' => 'rate_review', 'target' => 5, 'achievement_type' => 'reviews_written'],
            ['title' => 'On Fire', 'description' => 'Maintain a 30-day streak', 'icon_name' => 'local_fire_department', 'target' => 30, 'achievement_type' => 'streak'],
            ['title' => 'Collector', 'description' => 'Add 50 books to your library', 'icon_name' => 'library_books', 'target' => 50, 'achievement_type' => 'library_size'],
        ];

        foreach ($achievements as $achievement) {
            Achievement::updateOrCreate(['title' => $achievement['title']], $achievement);
        }

        // Coin Packages
        $packages = [
            ['name' => 'Starter Pack', 'coins' => 100, 'bonus_coins' => 0, 'price' => 15000, 'is_popular' => false],
            ['name' => 'Value Pack', 'coins' => 500, 'bonus_coins' => 50, 'price' => 65000, 'is_popular' => true],
            ['name' => 'Premium Pack', 'coins' => 1200, 'bonus_coins' => 200, 'price' => 140000, 'is_popular' => false],
            ['name' => 'Ultimate Pack', 'coins' => 3000, 'bonus_coins' => 750, 'price' => 300000, 'is_popular' => false],
        ];

        foreach ($packages as $package) {
            CoinPackage::updateOrCreate(['name' => $package['name']], $package);
        }

        // Rewards
        $rewards = [
            ['name' => 'Premium eBook: The Silent Forest', 'description' => 'Exclusive digital copy', 'point_cost' => 500, 'reward_type' => 'digital', 'stock' => null],
            ['name' => 'UJE Coffee Mug', 'description' => 'Limited edition ceramic mug', 'point_cost' => 1200, 'reward_type' => 'physical', 'stock' => 45],
            ['name' => 'Canvas Tote Bag', 'description' => 'Eco-friendly reusable bag', 'point_cost' => 850, 'reward_type' => 'physical', 'stock' => 3],
            ['name' => 'Metal Bookmark', 'description' => 'Engraved brass bookmark', 'point_cost' => 300, 'reward_type' => 'physical', 'stock' => 120],
            ['name' => '10% Discount Voucher', 'description' => 'Valid for any coin purchase', 'point_cost' => 200, 'reward_type' => 'discount', 'stock' => null],
        ];

        foreach ($rewards as $reward) {
            Reward::updateOrCreate(['name' => $reward['name']], $reward);
        }
    }
}
