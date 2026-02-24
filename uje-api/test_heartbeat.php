<?php

use App\Models\User;
use Illuminate\Support\Facades\Cache;

// Create a test user if not exists
$user = User::firstOrCreate(
    ['email' => 'test@example.com'],
    ['name' => 'Test User', 'password' => bcrypt('password')]
);

echo "Initial Reading Time: " . $user->reading_time_minutes . "\n";

// Mock request
$request = Illuminate\Http\Request::create('/api/v1/reading/heartbeat', 'POST');
$request->setUserResolver(function () use ($user) {
    return $user;
});

// Create controller instance
$controller = new \App\Http\Controllers\Api\ReadingController();

// 1. First Heartbeat (Start Session)
echo "Sending 1st Heartbeat...\n";
$response = $controller->heartbeat($request);
echo "Status: " . $response->getData()->status . "\n";

// 2. Wait a bit (simulate immediate second call - should be ignored)
echo "Sending 2nd Heartbeat (Immediate)...\n";
$response = $controller->heartbeat($request);
echo "Status: " . $response->getData()->status . "\n";

// 3. Manually manipulate cache to simulate > 45s passed
$cacheKey = "user:{$user->id}:last_heartbeat";
$past = now()->subSeconds(60);
Cache::store('file')->put($cacheKey, $past, 300);

echo "Sending 3rd Heartbeat (Simulated 60s later)...\n";
$response = $controller->heartbeat($request);
echo "Status: " . $response->getData()->status . "\n";
echo "Message: " . $response->getData()->message . "\n";

$user->refresh();
echo "Final Reading Time: " . $user->reading_time_minutes . "\n";
