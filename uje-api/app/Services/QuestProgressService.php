<?php

namespace App\Services;

use App\Models\Quest;
use App\Models\UserQuest;
use App\Models\User;
use Carbon\Carbon;

/**
 * Service for tracking quest progress automatically
 */
class QuestProgressService
{
    /**
     * Update quest progress for a specific action type
     */
    public function trackProgress(User $user, string $actionType, int $incrementBy = 1): array
    {
        $updatedQuests = [];
        
        // Find all active quests with this action type
        $quests = Quest::where('action_type', $actionType)
            ->where('is_active', true)
            ->where(function ($query) {
                $query->whereNull('expires_at')
                    ->orWhere('expires_at', '>', now());
            })
            ->get();
        
        foreach ($quests as $quest) {
            $userQuest = UserQuest::firstOrCreate(
                ['user_id' => $user->id, 'quest_id' => $quest->id],
                ['progress' => 0, 'is_completed' => false]
            );
            
            // Daily Quest Reset Logic
            if ($quest->quest_type === 'daily' && $userQuest->updated_at < Carbon::today()) {
                $userQuest->progress = 0;
                $userQuest->is_completed = false;
                $userQuest->save();
            }

            // Skip if already completed
            if ($userQuest->is_completed) {
                continue;
            }
            
            // Increment progress
            $userQuest->progress = min($userQuest->progress + $incrementBy, $quest->target);
            $userQuest->save();
            
            $updatedQuests[] = [
                'quest_id' => $quest->id,
                'title' => $quest->title,
                'progress' => $userQuest->progress,
                'target' => $quest->target,
                'ready_to_claim' => $userQuest->progress >= $quest->target,
            ];
        }
        
        // Streak update removed from here - only updated on specific actions (chapter read)
        // $this->updateStreak($user);
        
        return $updatedQuests;
    }
    
    /**
     * Track chapter read
     */
    public function trackChapterRead(User $user): array
    {
        $results = $this->trackProgress($user, 'read_chapters', 1);
        $this->updateStreak($user, 0, 1);
        return $results;
    }
    
    /**
     * Track book finished
     */
    public function trackBookFinished(User $user): array
    {
        // DB uses complete_books
        $results = $this->trackProgress($user, 'complete_books', 1);
        
        // Also track read_article as some quests use this action type for articles/books
        $resultsArticle = $this->trackProgress($user, 'read_article', 1);
        
        // Also track for weekly book reading quests (if any exist with read_books)
        // Check if there are quests with 'read_books' or if they are all 'complete_books'
        // For now trusting the DB, let's stick to complete_books, potentially adding read_books if dual logic needed
        // Assuming weekly challenge uses complete_books as well
        
        $this->updateStreak($user, 0, 1);
        
        return array_merge($results, $resultsArticle);
    }
    
    /**
     * Track review written
     */
    public function trackReviewWritten(User $user): array
    {
        return $this->trackProgress($user, 'write_review', 1);
    }
    
    /**
     * Track reading minutes
     */
    public function trackReadingMinutes(User $user, int $minutes): array
    {
        $results = $this->trackProgress($user, 'read_minutes', $minutes);
        $this->updateStreak($user, $minutes, 0);
        return $results;
    }
    
    /**
     * Track book shared
     */
    public function trackBookShared(User $user): array
    {
        return $this->trackProgress($user, 'share_quote', 1);
    }
    
    /**
     * Update user streak
     */
    public function updateStreak(User $user, int $readingMinutes = 0, int $chaptersRead = 0): void
    {
        $today = Carbon::today();
        $lastActivity = $user->last_activity_date ? Carbon::parse($user->last_activity_date) : null;
        
        // Record to streak history table
        $this->recordStreakHistory($user, $today, $readingMinutes, $chaptersRead);
        
        if ($lastActivity === null) {
            // First activity
            $user->current_streak = 1;
            $user->longest_streak = 1;
        } elseif ($lastActivity->isSameDay($today)) {
            // Already recorded today, no change to streak (but history already updated)
            return;
        } elseif ($lastActivity->diffInDays($today) === 1) {
            // Consecutive day
            $user->current_streak++;
            if ($user->current_streak > $user->longest_streak) {
                $user->longest_streak = $user->current_streak;
            }
            
            // Award Biji Kopi bonus for 7-day streak milestone
            if ($user->current_streak == 7) {
                $user->coin_balance += 50; // 50 Biji Kopi for 7-day streak
                
                // Record streak milestone transaction
                $user->transactions()->create([
                    'type' => 'earn',
                    'amount' => 50,
                    'currency' => 'coins',
                    'description' => 'Streak 7 Hari Berturut-turut!',
                    'reference_type' => 'streak_milestone',
                    'reference_id' => 7,
                ]);
            }
        } else {
            // Streak broken (unless user has streak freeze)
            if ($this->hasActiveStreakFreeze($user)) {
                // Don't break streak, consume the freeze
                $this->consumeStreakFreeze($user);
                
                // Since user is active now, increment streak (continuing the streak with freeze protection)
                $user->current_streak++;
                if ($user->current_streak > $user->longest_streak) {
                    $user->longest_streak = $user->current_streak;
                }
            } else {
                $user->current_streak = 1;
            }
        }
        
        $user->last_activity_date = $today;
        $user->save();
    }
    
    /**
     * Record activity to streak history table
     */
    private function recordStreakHistory(User $user, Carbon $date, int $readingMinutes = 0, int $chaptersRead = 0): void
    {
        // Logic moved to manual update below to avoid DB::raw casting issues
        /*
        \App\Models\StreakHistory::updateOrCreate(
            [
                'user_id' => $user->id,
                'activity_date' => $date->toDateString(),
            ],
            [
                'reading_minutes' => \DB::raw("reading_minutes + {$readingMinutes}"),
                'chapters_read' => \DB::raw("chapters_read + {$chaptersRead}"),
            ]
        );
        */
        
        // Fix: updateOrCreate with DB::raw doesn't work well, use separate logic
        $history = \App\Models\StreakHistory::firstOrNew([
            'user_id' => $user->id,
            'activity_date' => $date->toDateString(),
        ]);
        
        $history->reading_minutes = ($history->reading_minutes ?? 0) + $readingMinutes;
        $history->chapters_read = ($history->chapters_read ?? 0) + $chaptersRead;
        $history->save();
    }
    
    /**
     * Check if user has active streak freeze
     */
    private function hasActiveStreakFreeze(User $user): bool
    {
        return $user->activePowerUps()
            ->whereHas('powerUp', fn($q) => $q->where('type', 'streak_freeze'))
            ->exists();
    }
    
    /**
     * Consume streak freeze power-up
     */
    private function consumeStreakFreeze(User $user): void
    {
        $activePowerUp = $user->activePowerUps()
            ->whereHas('powerUp', fn($q) => $q->where('type', 'streak_freeze'))
            ->first();
            
        if ($activePowerUp) {
            $activePowerUp->delete();
        }
    }
}
