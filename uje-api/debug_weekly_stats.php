<?php

use App\Models\User;
use App\Models\StreakHistory;
use Carbon\Carbon;

require __DIR__.'/vendor/autoload.php';
$app = require __DIR__.'/bootstrap/app.php';
$kernel = $app->make(Illuminate\Contracts\Console\Kernel::class);
$kernel->bootstrap();

$startOfWeek = now()->startOfWeek()->format('Y-m-d');
$endOfWeek = now()->endOfWeek()->format('Y-m-d');

echo "Monitoring for changes (Ctrl+C to stop)...\n";
$lastHash = '';

while (true) {
    try {
        $latest = StreakHistory::latest('updated_at')->first();
        if ($latest) {
            $hash = $latest->updated_at . $latest->reading_minutes . $latest->chapters_read;
            if ($hash !== $lastHash) {
                echo "[" . now()->toTimeString() . "] Update Detected!\n";
                echo "User: {$latest->user_id}, Date: {$latest->activity_date}, Min: {$latest->reading_minutes}, Chaps: {$latest->chapters_read}\n";
                $lastHash = $hash;
            }
        }
        sleep(2);
    } catch (\Exception $e) {
        echo "Error: " . $e->getMessage() . "\n";
        sleep(2);
    }
}
