<?php

namespace App\Notifications;

use App\Channels\FcmChannel;
use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueue;
use Illuminate\Notifications\Messages\MailMessage;
use Illuminate\Notifications\Notification;

class ContentSubmittedNotification extends Notification
{
    use Queueable;

    public $content;
    public $creator;

    /**
     * Create a new notification instance.
     */
    public function __construct($content, $creator)
    {
        $this->content = $content;
        $this->creator = $creator;
    }

    /**
     * Get the notification's delivery channels.
     *
     * @return array<int, string>
     */
    public function via(object $notifiable): array
    {
        return ['database', FcmChannel::class];
    }

    /**
     * Get the mail representation of the notification.
     */
    public function toMail(object $notifiable): MailMessage
    {
        return (new MailMessage)
            ->line('The introduction to the notification.')
            ->action('Notification Action', url('/'))
            ->line('Thank you for using our application!');
    }

    /**
     * Get the array representation of the notification.
     *
     * @return array<string, mixed>
     */
    public function toArray(object $notifiable): array
    {
        $title = $this->content->title ?? 'Untitled';
        return [
            'type' => 'content_submitted',
            'title' => 'Konten Baru Diajukan 📚',
            'message' => $this->creator->name . " mengajukan konten baru: " . $title,
            'content_id' => $this->content->id,
            'creator_id' => $this->creator->id,
            'icon' => 'library_books',
            'action_url' => '/admin/moderation',
        ];
    }

    public function toFcm($notifiable)
    {
        $data = $this->toArray($notifiable);
        
        return [
            'title' => $data['title'],
            'body' => $data['message'],
            'data' => [
                'type' => 'content_submitted',
                'content_id' => (string) $this->content->id,
                'click_action' => 'FLUTTER_NOTIFICATION_CLICK',
            ]
        ];
    }
}
