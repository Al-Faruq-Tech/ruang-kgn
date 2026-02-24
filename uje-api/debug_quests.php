<?php

use App\Models\Quest;

require __DIR__.'/vendor/autoload.php';
$app = require_once __DIR__.'/bootstrap/app.php';
$kernel = $app->make(Illuminate\Contracts\Console\Kernel::class);
$kernel->bootstrap();

$quests = Quest::all();

foreach ($quests as $quest) {
    echo "ID: {$quest->id} | Title: {$quest->title} | Type: {$quest->quest_type} | Action: {$quest->action_type} | Target: {$quest->target}\n";
}
