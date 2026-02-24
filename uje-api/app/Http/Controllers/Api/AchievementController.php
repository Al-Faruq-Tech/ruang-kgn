<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Achievement;
use App\Models\UserAchievement;
use Illuminate\Http\Request;

class AchievementController extends Controller
{
    public function index(Request $request)
    {
        $user = $request->user();
        $achievements = Achievement::all();
        
        // Update progress for each achievement based on user stats
        foreach ($achievements as $achievement) {
            $this->updateAchievementProgress($user, $achievement);
        }
        
        return response()->json($achievements->map(function ($achievement) use ($user) {
            $userAchievement = UserAchievement::where('user_id', $user->id)
                ->where('achievement_id', $achievement->id)
                ->first();
            
            return [
                'id' => (string) $achievement->id,
                'title' => $achievement->title,
                'description' => $achievement->description,
                'iconName' => $achievement->icon_name,
                'achievementType' => $achievement->achievement_type,
                'isUnlocked' => $userAchievement ? $userAchievement->is_unlocked : false,
                'unlockedAt' => $userAchievement?->unlocked_at?->toIso8601String(),
                'progress' => $userAchievement ? $userAchievement->progress : 0,
                'target' => $achievement->target,
            ];
        }));
    }
    
    public function claim(Request $request, $id)
    {
        $user = $request->user();
        $achievement = Achievement::findOrFail($id);
        
        $userAchievement = UserAchievement::where('user_id', $user->id)
            ->where('achievement_id', $achievement->id)
            ->first();
            
        if (!$userAchievement) {
            return response()->json(['message' => 'Achievement not started'], 400);
        }
        
        if ($userAchievement->is_unlocked) {
            return response()->json(['message' => 'Achievement already claimed'], 400);
        }
        
        if ($userAchievement->progress < $achievement->target) {
            return response()->json([
                'message' => 'Achievement not yet completed',
                'progress' => $userAchievement->progress,
                'target' => $achievement->target
            ], 400);
        }
        
        // Unlock the achievement
        $userAchievement->is_unlocked = true;
        $userAchievement->unlocked_at = now();
        $userAchievement->save();
        
        // Award Biji Kopi bonus for unlocking achievement (instead of XP)
        $bonusCoins = $this->getAchievementReward($achievement);
        $user->coin_balance += $bonusCoins;
        $user->save();
        
        // Record achievement reward transaction
        $user->transactions()->create([
            'type' => 'earn',
            'amount' => $bonusCoins,
            'currency' => 'coins',
            'description' => 'Pencapaian: ' . $achievement->title,
            'reference_type' => 'achievement',
            'reference_id' => $achievement->id,
        ]);
        
        return response()->json([
            'message' => 'Achievement unlocked!',
            'achievementId' => (string) $achievement->id,
            'title' => $achievement->title,
            'bonusCoins' => $bonusCoins,
            'newCoinBalance' => $user->coin_balance,
        ]);
    }
    
    /**
     * Update achievement progress based on user stats
     */
    private function updateAchievementProgress($user, $achievement): void
    {
        $progress = $this->calculateProgress($user, $achievement);
        
        if ($progress > 0) {
            UserAchievement::updateOrCreate(
                ['user_id' => $user->id, 'achievement_id' => $achievement->id],
                ['progress' => min($progress, $achievement->target)]
            );
        }
    }
    
    /**
     * Calculate progress based on achievement type
     */
    private function calculateProgress($user, $achievement): int
    {
        return match($achievement->achievement_type) {
            'books_read' => $user->library()->where('status', 'history')->count(),
            'works_published' => $user->books()->count(),
            'streak_days' => $user->current_streak,
            'reviews_written' => 0, // Would need reviews table
            'books_shared' => 0, // Would need shares tracking
            'quests_completed' => $user->userQuests()->where('is_completed', true)->count(),
            'all_daily_completed' => $this->checkAllDailyCompleted($user) ? 1 : 0,
            default => 0,
        };
    }
    
    /**
     * Check if user completed all daily quests today
     */
    private function checkAllDailyCompleted($user): bool
    {
        $dailyQuests = \App\Models\Quest::where('quest_type', 'daily')
            ->where('is_active', true)
            ->get();
            
        if ($dailyQuests->isEmpty()) {
            return false;
        }
        
        foreach ($dailyQuests as $quest) {
            $userQuest = $user->userQuests()
                ->where('quest_id', $quest->id)
                ->where('is_completed', true)
                ->whereDate('completed_at', today())
                ->first();
                
            if (!$userQuest) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Get XP reward for achievement
     */
    private function getAchievementReward($achievement): int
    {
        return match($achievement->achievement_type) {
            'books_read' => $achievement->target * 10,
            'works_published' => $achievement->target * 25,
            'streak_days' => $achievement->target * 5,
            'reviews_written' => $achievement->target * 3,
            'quests_completed' => 50,
            'all_daily_completed' => 100,
            default => 25,
        };
    }
}
