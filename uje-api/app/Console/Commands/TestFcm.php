<?php

namespace App\Console\Commands;

use App\Models\User;
use App\Notifications\ApplicationStatusNotification;
use App\Notifications\ContentApprovedNotification;
use Illuminate\Console\Command;

class TestFcm extends Command
{
    /**
     * The name and signature of the console command.
     *
     * @var string
     */
    protected $signature = 'test:fcm {user_id} {type=status}';

    /**
     * The console command description.
     *
     * @var string
     */
    protected $description = 'Send a test FCM notification to a user';

    /**
     * Execute the console command.
     */
    public function handle()
    {
        $userId = $this->argument('user_id');
        $type = $this->argument('type');

        $user = User::find($userId);

        if (!$user) {
            $this->error("User not found: $userId");
            return;
        }

        if (!$user->fcm_token) {
            $this->warn("User $userId has no fcm_token set. Notification might only go to database.");
        }

        $this->info("Sending $type notification to user {$user->name} (ID: $userId, Token: " . substr($user->fcm_token ?? 'NULL', 0, 10) . "...)");

        switch ($type) {
            case 'status':
                $user->notify(new ApplicationStatusNotification('approved'));
                break;
            case 'content':
                $user->notify(new ContentApprovedNotification('Test Book', 'book', 1));
                break;
            default:
                $this->error("Unknown type: $type");
                return;
        }

        $this->info("Notification sent!");
    }
}
