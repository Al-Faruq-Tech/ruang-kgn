<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Cache;
use Illuminate\Support\Facades\DB;
use App\Services\QuestProgressService;

class ReadingController extends Controller
{
    /**
     * Handle reading heartbeat.
     * Expected validation: ping every ~60 seconds.
     */
    public function heartbeat(Request $request)
    {
        $user = $request->user();
        $cacheKey = "user:{$user->id}:last_heartbeat";
        $now = now();
        
        // Use default cache driver
        $lastHeartbeat = Cache::get($cacheKey);
        
        // If first ping or session timeout (> 2 minutes gap)
        // Use abs() to handle slight clock skews or future dates safely
        $diffSeconds = $lastHeartbeat ? abs($now->diffInSeconds($lastHeartbeat)) : 0;
        
        if (!$lastHeartbeat || $diffSeconds > 120) {
            Cache::put($cacheKey, $now, 300); // 5 mins TTL
            return response()->json([
                'status' => 'session_started',
                'message' => 'Reading session started/reset',
                'total_minutes' => $user->reading_time_minutes
            ]);
        }
        
        // Too fast (less than 55 seconds)
        // Client sends heartbeat every 60s. We allow 5s buffer for network latency/clock skew.
        if ($diffSeconds < 55) {
            return response()->json([
                'status' => 'ignored',
                'message' => 'Heartbeat too fast',
                'total_minutes' => $user->reading_time_minutes
            ]);
        }
        
        // Valid interval (45s - 120s) -> Credit 1 minute
        try {
            DB::beginTransaction();
            
            // 1. Update user stats
            $user->reading_time_minutes += 1;
            $user->save();
            
            // 2. Track Quest Progress
            // We use the service directly to ensure consistency
            $questService = app(QuestProgressService::class);
            $questService->trackReadingMinutes($user, 1);
            
            DB::commit();
            
            // Update timestamp
            Cache::put($cacheKey, $now, 300);
            
            return response()->json([
                'status' => 'credited',
                'message' => 'Reading time updated',
                'total_minutes' => $user->reading_time_minutes
            ]);
            
        } catch (\Exception $e) {
            DB::rollBack();
            return response()->json([
                'status' => 'error',
                'message' => 'Failed to process heartbeat: ' . $e->getMessage()
            ], 500);
        }
    }
}
