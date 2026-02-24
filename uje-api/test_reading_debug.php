<?php

use App\Models\User;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\Cache;
use Illuminate\Http\Request;

// Load app
require __DIR__ . '/vendor/autoload.php';
$app = require_once __DIR__ . '/bootstrap/app.php';
$kernel = $app->make(Illuminate\Contracts\Http\Kernel::class);
$kernel->bootstrap();

// Fake login user 1 (or any existing user)
$user = User::first();
if (!$user) {
    echo "No user found.\n";
    exit;
}

echo "Testing for user: {$user->name} (ID: {$user->id})\n";
echo "Initial Reading Time: {$user->reading_time_minutes}\n";

// Mock Request
$request = Request::create('/api/v1/reading/heartbeat', 'POST');
$app->instance('request', $request);
Auth::login($user);

$controller = new \App\Http\Controllers\Api\ReadingController();
$request->setUserResolver(function() use ($user) { return $user; });

// 1. First Ping (Reset/Start)
echo "\n--- Sending Ping #1 (Start) ---\n";
// Clear cache to ensure clean state
Cache::forget("user:{$user->id}:last_heartbeat");
$response = $controller->heartbeat($request);
echo "Response: " . $response->getContent() . "\n";

// 2. Second Ping (Too fast - 10s later)
echo "\n--- Sending Ping #2 (Too Fast - 10s simulated) ---\n";
// Manually set cache to 10s ago
Cache::put("user:{$user->id}:last_heartbeat", now()->subSeconds(10), 300);
$response = $controller->heartbeat($request);
echo "Response: " . $response->getContent() . "\n";

// 3. Third Ping (Valid - 60s later)
echo "\n--- Sending Ping #3 (Valid - 60s simulated) ---\n";
// Manually set cache to 60s ago
Cache::put("user:{$user->id}:last_heartbeat", now()->subSeconds(60), 300);
try {
    $response = $controller->heartbeat($request);
    echo "Response: " . $response->getContent() . "\n";
} catch (\Exception $e) {
    echo "ERROR: " . $e->getMessage() . "\n";
    echo $e->getTraceAsString();
}

// Check DB
$user->refresh();
echo "\nFinal Reading Time: {$user->reading_time_minutes}\n";

$streak = \App\Models\StreakHistory::where('user_id', $user->id)
    ->where('activity_date', now()->toDateString())
    ->first();
    
echo "Today's Streak Reading Minutes: " . ($streak ? $streak->reading_minutes : 'null') . "\n";
