<?php

namespace Database\Seeders;

use App\Models\StreakHistory;
use App\Models\User;
use Carbon\Carbon;
use Illuminate\Database\Seeder;

class StreakHistorySeeder extends Seeder
{
    /**
     * Seed streak history with dummy data for testing calendar visual
     */
    public function run(): void
    {
        // Get all users
        $users = User::all();
        
        if ($users->isEmpty()) {
            $this->command->info('No users found. Please run UserSeeder first.');
            return;
        }
        
        $today = Carbon::today();
        
        foreach ($users as $user) {
            $this->command->info("Seeding streak history for user: {$user->name}");
            
            // Generate random activity for the last 60 days
            $daysWithActivity = collect(range(1, 60))->filter(function () {
                // 60% chance of having activity on any given day
                return rand(1, 100) <= 60;
            });
            
            foreach ($daysWithActivity as $daysAgo) {
                $date = $today->copy()->subDays($daysAgo);
                
                StreakHistory::updateOrCreate(
                    [
                        'user_id' => $user->id,
                        'activity_date' => $date->toDateString(),
                    ],
                    [
                        'reading_minutes' => rand(5, 120), // 5-120 minutes
                        'chapters_read' => rand(1, 10),    // 1-10 chapters
                    ]
                );
            }
            
            // Ensure recent streak for current streak calculation
            // Add activity for the last N consecutive days based on user's current_streak
            $streakDays = $user->current_streak ?? rand(3, 14);
            
            for ($i = 0; $i < $streakDays; $i++) {
                $date = $today->copy()->subDays($i);
                
                StreakHistory::updateOrCreate(
                    [
                        'user_id' => $user->id,
                        'activity_date' => $date->toDateString(),
                    ],
                    [
                        'reading_minutes' => rand(15, 90),
                        'chapters_read' => rand(1, 5),
                    ]
                );
            }
        }
        
        $this->command->info('Streak history seeded successfully!');
    }
}
