<?php

namespace App\Channels;

use Illuminate\Notifications\Notification;
use Kreait\Firebase\Contract\Messaging;
use Kreait\Firebase\Messaging\CloudMessage;
use Kreait\Firebase\Messaging\Notification as FirebaseNotification;

class FcmChannel
{
    protected $messaging;

    public function __construct(Messaging $messaging)
    {
        $this->messaging = $messaging;
    }

    /**
     * Send the given notification.
     */
    public function send($notifiable, Notification $notification)
    {
        if (! method_exists($notification, 'toFcm')) {
            return;
        }

        // Get the token from the notifiable (User)
        // assuming routeNotificationFor('fcm') or just using fcm_token attribute
        $token = $notifiable->routeNotificationFor('fcm');

        if (! $token) {
            return;
        }

        $data = $notification->toFcm($notifiable);
        
        // If the data returned is already a CloudMessage, use it
        if ($data instanceof CloudMessage) {
            $message = $data;
        } else {
            // Build message from array/object
            $fcmNotification = FirebaseNotification::create(
                $data['title'] ?? 'Notification',
                $data['body'] ?? ''
            );
            
            $message = CloudMessage::withTarget('token', $token)
                ->withNotification($fcmNotification)
                ->withData($data['data'] ?? []);
        }

        try {
            $this->messaging->send($message);
        } catch (\Throwable $e) {
            // Log error or ignore
            \Log::error('FCM Send Error: ' . $e->getMessage());
        }
    }
}
