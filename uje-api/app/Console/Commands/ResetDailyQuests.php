<?php

namespace App\Console\Commands;

use App\Models\Quest;
use App\Models\UserQuest;
use Carbon\Carbon;
use Illuminate\Console\Command;

class ResetDailyQuests extends Command
{
    protected $signature = 'quests:reset-daily';
    
    protected $description = 'Reset all daily quest progress at midnight';

    public function handle(): int
    {
        $this->info('Starting daily quest reset...');
        
        // Get all daily quests
        $dailyQuests = Quest::where('quest_type', 'daily')->get();
        
        // Reset user progress for daily quests
        $resetCount = UserQuest::whereIn('quest_id', $dailyQuests->pluck('id'))
            ->update([
                'progress' => 0,
                'is_completed' => false,
                'completed_at' => null
            ]);
            
        $this->info("Reset progress for {$resetCount} user quest records");
        
        // Update expires_at for all daily quests
        Quest::where('quest_type', 'daily')
            ->update(['expires_at' => Carbon::tomorrow()]);
            
        $this->info('Updated expires_at for all daily quests to tomorrow');
        
        // Also check weekly quests - reset if week ended
        $this->resetWeeklyIfNeeded();
        
        $this->info('Daily quest reset completed successfully!');
        
        return Command::SUCCESS;
    }
    
    private function resetWeeklyIfNeeded(): void
    {
        $now = Carbon::now();
        
        // Reset weekly quests that have expired
        $expiredWeekly = Quest::where('quest_type', 'weekly')
            ->where('expires_at', '<', $now)
            ->get();
            
        if ($expiredWeekly->isEmpty()) {
            return;
        }
        
        // Reset user progress for expired weekly quests
        UserQuest::whereIn('quest_id', $expiredWeekly->pluck('id'))
            ->update([
                'progress' => 0,
                'is_completed' => false,
                'completed_at' => null
            ]);
            
        // Update expires_at to end of next week
        Quest::where('quest_type', 'weekly')
            ->where('expires_at', '<', $now)
            ->update(['expires_at' => Carbon::now()->endOfWeek()]);
            
        $this->info('Also reset expired weekly challenges');
    }
}
