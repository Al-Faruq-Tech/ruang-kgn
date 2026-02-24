<?php

namespace App\Console\Commands;

use Illuminate\Console\Command;
use App\Models\User;
use Illuminate\Support\Facades\Cache;
use Illuminate\Http\Request;
use App\Http\Controllers\Api\ReadingController;

class TestHeartbeat extends Command
{
    protected $signature = 'test:heartbeat';
    protected $description = 'Test reading heartbeat logic';

    public function handle()
    {
        $this->info("Starting Heartbeat Test...");

        // Create or get test user
        $user = User::firstOrCreate(
            ['email' => 'test_heartbeat@example.com'],
            ['name' => 'Heartbeat Tester', 'password' => bcrypt('password')]
        );
        
        // Reset stats for clear testing
        $user->reading_time_minutes = 100;
        $user->save();
        
        // Clear cache
        $cacheKey = "user:{$user->id}:last_heartbeat";
        Cache::store('file')->forget($cacheKey);

        $this->line("Initial Reading Time: " . $user->reading_time_minutes);

        // Mock request context
        $request = Request::create('/api/v1/reading/heartbeat', 'POST');
        $request->setUserResolver(function () use ($user) {
            return $user;
        });

        $controller = new ReadingController();

        // 1. First Heartbeat (Start Session)
        $this->info(">> Sending 1st Heartbeat...");
        $response = $controller->heartbeat($request);
        $data = $response->getData();
        $this->line("Status: " . $data->status);
        $this->line("Message: " . $data->message);
        
        // Verify User Stats
        $user->refresh();
        $this->line("Reading Time After 1st: " . $user->reading_time_minutes);
        
        // 2. Immediate Second Heartbeat (Should be ignored)
        $this->info(">> Sending 2nd Heartbeat (Immediate)...");
        $response = $controller->heartbeat($request);
        $data = $response->getData();
        $this->line("Status: " . $data->status);
        
        // 3. Simulate Time Passage (65 seconds)
        $this->info(">> Simulating 65s passage...");
        $past = now()->subSeconds(65);
        Cache::store('file')->put($cacheKey, $past, 300);
        
        // 4. Third Heartbeat (Should Credit)
        $this->info(">> Sending 3rd Heartbeat...");
        $response = $controller->heartbeat($request);
        $data = $response->getData();
        $this->line("Status: " . $data->status);
        $this->line("Message: " . $data->message);
        $this->line("Returned Total Minutes: " . ($data->total_minutes ?? 'N/A'));
        
        $user->refresh();
        $this->line("Final Reading Time: " . $user->reading_time_minutes);
        
        // Check StreakHistory
        $today = now()->toDateString();
        $history = \App\Models\StreakHistory::where('user_id', $user->id)
            ->where('activity_date', $today)
            ->first();
            
        if ($history) {
            $this->info("StreakHistory Found:");
            $this->line("Reading Minutes: " . $history->reading_minutes);
            $this->line("Chapters Read: " . $history->chapters_read);
        } else {
            $this->error("StreakHistory NOT FOUND for today!");
        }
    }
}
