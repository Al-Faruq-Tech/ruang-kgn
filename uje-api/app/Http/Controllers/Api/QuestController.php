<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Quest;
use App\Models\UserQuest;
use Illuminate\Http\Request;
use Carbon\Carbon;

class QuestController extends Controller
{
    public function daily(Request $request)
    {
        $user = $request->user();
        $dailyQuests = Quest::where('quest_type', 'daily')->get();
        
        return response()->json($dailyQuests->map(function ($quest) use ($user) {
            $userQuest = UserQuest::where('user_id', $user->id)
                ->where('quest_id', $quest->id)
                ->first();
            
            return [
                'id' => (string) $quest->id,
                'title' => $quest->title,
                'description' => $quest->description,
                'reward' => $quest->reward,
                'rewardType' => strtoupper($quest->reward_type),
                'progress' => $userQuest ? $userQuest->progress : 0,
                'target' => $quest->target,
                'isCompleted' => $userQuest ? $userQuest->is_completed : false,
                'expiresAt' => $quest->expires_at?->toIso8601String(),
            ];
        }));
    }

    public function weekly(Request $request)
    {
        $user = $request->user();
        $weeklyQuest = Quest::where('quest_type', 'weekly')->first();
        
        if (!$weeklyQuest) {
            return response()->json(null);
        }
        
        $userQuest = UserQuest::where('user_id', $user->id)
            ->where('quest_id', $weeklyQuest->id)
            ->first();
        
        $daysRemaining = $weeklyQuest->expires_at 
            ? Carbon::now()->diffInDays($weeklyQuest->expires_at, false)
            : 7;
        
        return response()->json([
            'id' => (string) $weeklyQuest->id,
            'title' => $weeklyQuest->title,
            'description' => $weeklyQuest->description,
            'reward' => $weeklyQuest->reward,
            'progress' => $userQuest ? $userQuest->progress : 0,
            'target' => $weeklyQuest->target,
            'daysRemaining' => max(0, $daysRemaining),
            'participants' => UserQuest::where('quest_id', $weeklyQuest->id)->count(),
            'isCompleted' => $userQuest ? (bool)$userQuest->is_completed : false,
        ]);
    }

    public function complete(Request $request, $id)
    {
        $user = $request->user();
        $quest = Quest::findOrFail($id);
        
        $userQuest = UserQuest::firstOrCreate(
            ['user_id' => $user->id, 'quest_id' => $quest->id],
            ['progress' => 0]
        );
        
        if ($userQuest->is_completed) {
            return response()->json(['message' => 'Quest already completed'], 400);
        }
        
        if ($userQuest->progress < $quest->target) {
            return response()->json(['message' => 'Quest not ready to complete'], 400);
        }
        
        $userQuest->is_completed = true;
        $userQuest->completed_at = now();
        $userQuest->save();
        
        // Award Biji Kopi reward
        $user->coin_balance += $quest->reward;
        $user->save();
        
        // Record transaction
        $user->transactions()->create([
            'type' => 'earn',
            'amount' => $quest->reward,
            'currency' => 'coins',
            'description' => 'Quest completed: ' . $quest->title,
            'reference_type' => 'quest',
            'reference_id' => $quest->id,
        ]);
        
        return response()->json([
            'questId' => (string) $quest->id,
            'rewardEarned' => $quest->reward,
            'newBalance' => $user->coin_balance,
        ]);
    }

    public function streak(Request $request)
    {
        $user = $request->user();
        
        return response()->json([
            'currentStreak' => $user->current_streak,
            'longestStreak' => $user->longest_streak,
            'lastActivityDate' => $user->last_activity_date?->toIso8601String(),
            'streakStatus' => $user->streak_status,
        ]);
    }
    
    public function leaderboard(Request $request)
    {
        $type = $request->query('type', 'coins'); // coins, streak, books
        $limit = min((int) $request->query('limit', 10), 50);
        
        $query = \App\Models\User::query();
        
        switch ($type) {
            case 'streak':
                $query->orderBy('current_streak', 'desc');
                break;
            case 'books':
                $query->withCount(['library as books_read' => fn($q) => $q->where('status', 'history')])
                    ->orderBy('books_read', 'desc');
                break;
            default: // coins (Biji Kopi)
                $query->orderBy('coin_balance', 'desc');
                break;
        }
        
        $users = $query->limit($limit)->get();
        $currentUser = $request->user();
        $currentUserRank = 0;
        
        // Find current user's rank
        switch ($type) {
            case 'streak':
                $currentUserRank = \App\Models\User::where('current_streak', '>', $currentUser->current_streak)->count() + 1;
                break;
            case 'books':
                $userBooksCount = $currentUser->library()->where('status', 'history')->count();
                $currentUserRank = \App\Models\User::withCount(['library as books_read' => fn($q) => $q->where('status', 'history')])
                    ->having('books_read', '>', $userBooksCount)
                    ->count() + 1;
                break;
            default:
                $currentUserRank = \App\Models\User::where('coin_balance', '>', $currentUser->coin_balance)->count() + 1;
                break;
        }
        
        return response()->json([
            'type' => $type,
            'leaderboard' => $users->map(function ($user, $index) use ($type) {
                $value = match($type) {
                    'streak' => $user->current_streak,
                    'books' => $user->books_read ?? 0,
                    default => $user->coin_balance,
                };
                
                return [
                    'rank' => $index + 1,
                    'userId' => (string) $user->id,
                    'displayName' => $user->display_name,
                    'avatarUrl' => $user->avatar_url,
                    'value' => $value,
                ];
            }),
            'currentUserRank' => $currentUserRank,
        ]);
    }
}
