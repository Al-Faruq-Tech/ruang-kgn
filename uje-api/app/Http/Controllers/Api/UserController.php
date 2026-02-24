<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;

class UserController extends Controller
{
    public function me(Request $request)
    {
        $user = $request->user();
        
        // Calculate books read
        $library = $user->library ?? collect();
        $booksRead = $library->where('progress', '>=', 1)->count();

        // Calculate weekly stats
        $startOfWeek = now()->startOfWeek()->format('Y-m-d');
        $endOfWeek = now()->endOfWeek()->format('Y-m-d');
        
        $weeklyStats = \App\Models\StreakHistory::where('user_id', $user->id)
            ->whereBetween('activity_date', [$startOfWeek, $endOfWeek])
            ->get();
            
        $weeklyReadingMinutes = $weeklyStats->sum('reading_minutes');
        $weeklyChaptersRead = $weeklyStats->sum('chapters_read'); // Using chapters as proxy for engagement
        
        return response()->json([
            'data' => [
                'id' => (string) $user->id,
                'name' => $user->name,
                'email' => $user->email,
                'avatarUrl' => $user->avatar_url,
                'bio' => $user->bio,
                'is_admin' => (bool) $user->is_admin,
                'is_creator' => (bool) $user->is_creator,
                'creator_type' => $user->creator_type, // free, certified, or null
                'certification_status' => $user->certification_status, // pending, approved, rejected, or null
                'coin_balance' => $user->coin_balance ?? 0,
                // borrow_quota removed
                'current_streak' => $user->current_streak ?? 0,
                'reading_time_minutes' => $user->reading_time_minutes ?? 0,
                'books_read' => $booksRead,
                'weekly_reading_minutes' => $weeklyReadingMinutes,
                'weekly_books_read' => $weeklyChaptersRead, // Mapping caps read to "books read" weekly stat for now
                'rank' => $user->rank ?? 'Newbie',
                'streak_status' => $user->streak_status ?? 'new',
                'createdAt' => $user->created_at->toIso8601String(),
            ]
        ]);
    }

    public function update(Request $request)
    {
        $request->validate([
            'name' => 'sometimes|string|max:255',
            'bio' => 'sometimes|string|nullable',
            'avatarUrl' => 'sometimes|string|nullable',
        ]);

        $user = $request->user();
        
        if ($request->has('name')) {
            $user->name = $request->name;
        }
        if ($request->has('bio')) {
            $user->bio = $request->bio;
        }
        if ($request->has('avatarUrl')) {
            $user->avatar_url = $request->avatarUrl;
        }
        
        $user->save();

        return response()->json([
            'data' => [
                'id' => (string) $user->id,
                'name' => $user->name,
                'email' => $user->email,
                'avatarUrl' => $user->avatar_url,
                'bio' => $user->bio,
                'isCreator' => $user->is_creator,
                'createdAt' => $user->created_at->toIso8601String(),
            ]
        ]);
    }

    public function stats(Request $request)
    {
        $user = $request->user();
        $library = $user->library;
        
        $booksRead = $library->where('progress', '>=', 1)->count();
        $booksReading = $library->where('progress', '>', 0)->where('progress', '<', 1)->count();
        
        return response()->json([
            'booksRead' => $booksRead,
            'booksReading' => $booksReading,
            'totalReadingTime' => 0, // TODO: Track reading time
            'currentStreak' => $user->current_streak,
            'longestStreak' => $user->longest_streak,
            'totalReviews' => 0, // TODO: Add reviews table
        ]);
    }

    public function wallet(Request $request)
    {
        $user = $request->user();
        
        $totalPointsEarned = $user->transactions()
            ->where('currency', 'points')
            ->where('type', 'earn')
            ->sum('amount');
            
        $totalCoinsSpent = $user->transactions()
            ->where('currency', 'coins')
            ->where('type', 'spend')
            ->sum('amount');
        
        return response()->json([
            'coinBalance' => $user->coin_balance,
            'totalCoinsSpent' => (int) $totalCoinsSpent,
        ]);
    }

    public function inventory(Request $request)
    {
        $user = $request->user();

        // Active power ups
        $powerUps = \App\Models\UserPowerUp::with('powerUp')
            ->where('user_id', $user->id)
            ->where(function ($query) {
                $query->whereNull('activated_at') // Not activated yet
                      ->orWhere(function ($q) { // Or activated
                          $q->whereNotNull('activated_at')
                            ->where(function ($sq) {
                                $sq->whereNull('expires_at') // Infinite duration (e.g. Streak Freeze until consumed)
                                   ->orWhere('expires_at', '>', now()); // Or valid duration
                            });
                      });
            })
            ->get()
            ->map(function ($upt) {
                return [
                    'id' => (string) $upt->id,
                    'name' => $upt->powerUp->name ?? 'Unknown Item',
                    'type' => $upt->powerUp->type ?? 'consumable',
                    'description' => $upt->powerUp->description ?? '',
                    'icon' => $upt->powerUp->icon ?? 'inventory_2',
                    'isActive' => $upt->isActive(),
                    'expiresAt' => $upt->expires_at ? $upt->expires_at->toIso8601String() : null,
                ];
            });

        // Redeemed rewards history
        $redeemedRewards = $user->transactions()
            ->where('type', 'redeem')
            ->orderBy('created_at', 'desc')
            ->limit(20)
            ->get()
            ->map(function ($tx) {
                return [
                    'id' => (string) $tx->id,
                    'name' => str_replace('Redeemed: ', '', $tx->description),
                    'cost' => $tx->amount,
                    'date' => $tx->created_at->toIso8601String(),
                ];
            });

        return response()->json([
            // borrowQuota removed
            'powerUps' => $powerUps,
            'redeemedRewards' => $redeemedRewards
        ]);
    }

    public function saveTopics(Request $request)
    {
        $request->validate([
            'topics' => 'required|array',
            'topics.*' => 'string'
        ]);
        
        $user = $request->user();
        $user->preferred_topics = json_encode($request->topics);
        $user->save();
        
        return response()->json(['message' => 'Topics saved', 'topics' => $request->topics]);
    }
    
    public function updateFcmToken(Request $request)
    {
        $request->validate([
            'fcm_token' => 'required|string'
        ]);
        
        $user = $request->user();
        $user->fcm_token = $request->fcm_token;
        $user->save();
        
        return response()->json(['message' => 'FCM token updated']);
    }
    
    public function uploadAvatar(Request $request)
    {
        $request->validate([
            'avatar' => 'required|image|mimes:jpeg,png,jpg,gif|max:2048'
        ]);
        
        $user = $request->user();
        
        if ($request->hasFile('avatar')) {
            $file = $request->file('avatar');
            $filename = 'avatar_' . $user->id . '_' . time() . '.' . $file->getClientOriginalExtension();
            
            // Store in public/avatars
            $path = $file->storeAs('avatars', $filename, 'public');
            
            $user->avatar_url = '/storage/' . $path;
            $user->save();
            
            // Calculate books read like in me()
            $library = $user->library ?? collect();
            $booksRead = $library->where('progress', '>=', 1)->count();
            
            return response()->json([
                'data' => [
                    'id' => (string) $user->id,
                    'name' => $user->name,
                    'email' => $user->email,
                    'avatarUrl' => $user->avatar_url,
                    'bio' => $user->bio,
                    'is_admin' => (bool) $user->is_admin,
                    'is_creator' => (bool) $user->is_creator,
                    'coin_balance' => $user->coin_balance ?? 0,
                    'current_streak' => $user->current_streak ?? 0,
                    'reading_time_minutes' => $user->reading_time_minutes ?? 0,
                    'books_read' => $booksRead,
                    'createdAt' => $user->created_at->toIso8601String(),
                ]
            ]);
        }
        
        return response()->json(['message' => 'No file uploaded'], 400);
    }
    
    public function changePassword(Request $request)
    {
        $request->validate([
            'current_password' => 'required|string',
            'new_password' => 'required|string|min:8|confirmed',
        ]);
        
        $user = $request->user();
        
        if (!\Hash::check($request->current_password, $user->password)) {
            return response()->json(['message' => 'Password lama tidak cocok'], 400);
        }
        
        $user->password = \Hash::make($request->new_password);
        $user->save();
        
        return response()->json(['message' => 'Password berhasil diubah']);
    }
    
    /**
     * Update user's reading time and track quest progress
     */
    public function updateReadingTime(Request $request)
    {
        $request->validate([
            'minutes' => 'required|integer|min:1'
        ]);
        
        $user = $request->user();
        $minutes = $request->minutes;
        
        // Update total reading time
        $user->reading_time_minutes = ($user->reading_time_minutes ?? 0) + $minutes;
        $user->save();
        
        // Track quest progress for reading minutes
        $questService = app(\App\Services\QuestProgressService::class);
        $questService->trackReadingMinutes($user, $minutes);
        
        return response()->json([
            'message' => 'Reading time updated',
            'totalMinutes' => $user->reading_time_minutes,
        ]);
    }
    
    /**
     * Get user's streak history for calendar display
     * Returns activity days for a given month/year
     */
    public function streakHistory(Request $request)
    {
        $request->validate([
            'month' => 'sometimes|integer|min:1|max:12',
            'year' => 'sometimes|integer|min:2020|max:2100',
        ]);
        
        $user = $request->user();
        $month = $request->input('month', now()->month);
        $year = $request->input('year', now()->year);
        
        // Get start and end of month
        $startDate = \Carbon\Carbon::create($year, $month, 1)->startOfDay();
        $endDate = $startDate->copy()->endOfMonth();
        
        // Get streak history for the month
        $streakHistory = \App\Models\StreakHistory::where('user_id', $user->id)
            ->whereBetween('activity_date', [$startDate, $endDate])
            ->orderBy('activity_date')
            ->get();
        
        // Format active days with activity data
        $activeDays = $streakHistory->map(function ($record) {
            return [
                'date' => $record->activity_date->format('Y-m-d'),
                'day' => $record->activity_date->day,
                'readingMinutes' => $record->reading_minutes,
                'chaptersRead' => $record->chapters_read,
            ];
        });
        
        return response()->json([
            'month' => $month,
            'year' => $year,
            'currentStreak' => $user->current_streak ?? 0,
            'longestStreak' => $user->longest_streak ?? 0,
            'activeDays' => $activeDays,
            'totalActiveDays' => $activeDays->count(),
        ]);
    }
    
    public function show($id)
    {
        $user = \App\Models\User::withCount(['createdBooks', 'library'])->findOrFail($id);
        
        // Calculate books read (progress >= 1)
        $booksRead = $user->library()->where('progress', '>=', 1)->count();
        
        return response()->json([
            'data' => [
                'id' => (string) $user->id,
                'name' => $user->name,
                'avatarUrl' => $user->avatar_url,
                'bio' => $user->bio,
                'is_creator' => (bool) $user->is_creator,
                'badges' => [], // Placeholder
                'stats' => [
                    'books_read' => $booksRead,
                    'books_created' => $user->created_books_count,
                    'followers' => $user->followers()->count(),
                    'following' => $user->following()->count()
                ],
                'createdAt' => $user->created_at->toIso8601String(),
            ]
        ]);
    }
    
    /**
     * Request verification as Santri or Ustadz
     * Only verified users can write/publish content
     */
    public function requestVerification(Request $request)
    {
        $request->validate([
            'creator_type' => 'required|in:santri,ustadz',
            'institution' => 'required|string|max:255', // Nama pesantren/lembaga
            'background' => 'required|string|max:1000', // Latar belakang/alasan
            'specialty' => 'sometimes|string|max:255', // Spesialisasi (opsional)
        ]);
        
        $user = $request->user();
        
        // Cek apakah sudah pernah request
        if ($user->certification_status === 'pending') {
            return response()->json([
                'message' => 'Pengajuan verifikasi Anda masih dalam proses review',
                'status' => 'pending'
            ], 400);
        }
        
        if ($user->certification_status === 'approved') {
            return response()->json([
                'message' => 'Anda sudah terverifikasi sebagai ' . $user->creator_type,
                'status' => 'approved'
            ], 400);
        }
        
        // Update user dengan data pengajuan
        $user->update([
            'creator_type' => $request->creator_type,
            'certification_status' => 'pending',
            'verification_institution' => $request->institution,
            'verification_background' => $request->background,
            'verification_specialty' => $request->specialty,
            'verification_requested_at' => now(),
        ]);
        
        // Dispatch broadcast event for admin
        event(new \App\Events\VerificationRequested($user->name, $user->id));

        // Send Notification to Admins
        $admins = \App\Models\User::where('is_admin', true)->get();
        \Illuminate\Support\Facades\Notification::send($admins, new \App\Notifications\CreatorApplicationSubmittedNotification($user));
        

        return response()->json([
            'message' => 'Pengajuan verifikasi ' . $request->creator_type . ' berhasil dikirim. Tim kami akan meninjau dalam 1-3 hari kerja.',
            'status' => 'pending',
            'data' => [
                'creator_type' => $user->creator_type,
                'certification_status' => $user->certification_status,
            ]
        ]);
    }
    
    /**
     * Get verification status
     */
    public function verificationStatus(Request $request)
    {
        $user = $request->user();
        
        return response()->json([
            'is_creator' => (bool) $user->is_creator,
            'creator_type' => $user->creator_type,
            'certification_status' => $user->certification_status,
            'verification_institution' => $user->verification_institution,
            'verification_requested_at' => $user->verification_requested_at,
            'can_write' => $user->is_creator && $user->certification_status === 'approved',
        ]);
    }
    
    /**
     * Cancel pending verification request
     */
    public function cancelVerification(Request $request)
    {
        $user = $request->user();
        
        if ($user->certification_status !== 'pending') {
            return response()->json([
                'message' => 'Tidak ada pengajuan yang bisa dibatalkan'
            ], 400);
        }
        
        $user->update([
            'creator_type' => null,
            'certification_status' => null,
            'verification_institution' => null,
            'verification_background' => null,
            'verification_specialty' => null,
            'verification_requested_at' => null,
        ]);
        
        return response()->json([
            'message' => 'Pengajuan verifikasi berhasil dibatalkan'
        ]);
    }
}
