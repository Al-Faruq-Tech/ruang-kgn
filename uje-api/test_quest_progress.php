<?php

use App\Models\User;
use App\Models\Quest;
use App\Models\UserQuest;
use App\Services\QuestProgressService;

require __DIR__.'/vendor/autoload.php';
$app = require_once __DIR__.'/bootstrap/app.php';
$kernel = $app->make(Illuminate\Contracts\Console\Kernel::class);
$kernel->bootstrap();

// Get the first user
$user = User::first();
if (!$user) {
    die("No user found.\n");
}

echo "Testing for user: {$user->name} (ID: {$user->id})\n";
$service = app(QuestProgressService::class);

// --- Part 1: Test Read Minutes ---
echo "\n--- Testing 'read_minutes' ---\n";
$quest = Quest::where('action_type', 'read_minutes')->where('quest_type', 'daily')->first();

if ($quest) {
    echo "Testing Quest: {$quest->title} (Action: {$quest->action_type})\n";
    $uq = UserQuest::where('user_id', $user->id)->where('quest_id', $quest->id)->first();
    $initial = $uq ? $uq->progress : 0;
    echo "Initial: {$initial}\n";
    
    $service->trackReadingMinutes($user, 5);
    
    $uq = $uq ? $uq->fresh() : UserQuest::where('user_id', $user->id)->where('quest_id', $quest->id)->first();
    $final = $uq ? $uq->progress : 0;
    echo "Final: {$final}\n";
} else {
    echo "No quest found for read_minutes.\n";
}

// --- Part 2: Test Read Article / Finish Book ---
echo "\n--- Testing 'finish_book' / 'read_article' ---\n";
$quest = Quest::where('action_type', 'read_article')->where('quest_type', 'daily')->first();

if ($quest) {
    echo "Testing Quest: {$quest->title} (Action: {$quest->action_type})\n";
    $uq = UserQuest::where('user_id', $user->id)->where('quest_id', $quest->id)->first();
    $initial = $uq ? $uq->progress : 0;
    echo "Initial: {$initial}\n";
    
    $service->trackBookFinished($user);
    
    $uq = $uq ? $uq->fresh() : UserQuest::where('user_id', $user->id)->where('quest_id', $quest->id)->first();
    $final = $uq ? $uq->progress : 0;
    echo "Final: {$final}\n";
} else {
    echo "No quest found for read_article.\n";
}

// --- Part 3: Test Read Chapters ---
echo "\n--- Testing 'read_chapters' ---\n";
$quest = Quest::where('action_type', 'read_chapters')->where('quest_type', 'daily')->first();

if ($quest) {
    echo "Testing Quest: {$quest->title} (Action: {$quest->action_type})\n";
    $uq = UserQuest::where('user_id', $user->id)->where('quest_id', $quest->id)->first();
    $initial = $uq ? $uq->progress : 0;
    echo "Initial: {$initial}\n";
    
    $service->trackChapterRead($user);
    
    $uq = $uq ? $uq->fresh() : UserQuest::where('user_id', $user->id)->where('quest_id', $quest->id)->first();
    $final = $uq ? $uq->progress : 0;
    echo "Final: {$final}\n";
} else {
    echo "No quest found for read_chapters.\n";
}

// --- Part 4: Test Share Quote ---
echo "\n--- Testing 'share_quote' ---\n";
$quest = Quest::where('action_type', 'share_quote')->where('quest_type', 'daily')->first();

if ($quest) {
    echo "Testing Quest: {$quest->title} (Action: {$quest->action_type})\n";
    $uq = UserQuest::where('user_id', $user->id)->where('quest_id', $quest->id)->first();
    $initial = $uq ? $uq->progress : 0;
    echo "Initial: {$initial}\n";
    
    $service->trackBookShared($user);
    
    $uq = $uq ? $uq->fresh() : UserQuest::where('user_id', $user->id)->where('quest_id', $quest->id)->first();
    $final = $uq ? $uq->progress : 0;
    echo "Final: {$final}\n";
    
    if ($final > $initial) {
        echo "SUCCESS: Share quote logic works.\n";
    } else {
        echo "FAILURE: Share quote logic failed.\n";
    }
} else {
    echo "No quest found for share_quote.\n";
}
