<?php

namespace App\Notifications;

use App\Channels\FcmChannel;
use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueue;
use Illuminate\Notifications\Messages\MailMessage;
use Illuminate\Notifications\Notification;

class ContentApprovedNotification extends Notification
{
    use Queueable;

    public $contentTitle;
    public $contentType;
    public $contentId;

    /**
     * Create a new notification instance.
     */
    public function __construct($contentTitle, $contentType, $contentId)
    {
        $this->contentTitle = $contentTitle;
        $this->contentType = $contentType;
        $this->contentId = $contentId;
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
        return [
            'type' => 'content_approved',
            'title' => 'Karyamu Disetujui! 🌟',
            'message' => "Karya '$this->contentTitle' ($this->contentType) telah disetujui dan diterbitkan.",
            'content_id' => $this->contentId,
            'content_type' => $this->contentType,
            'icon' => 'check_circle',
            'action_url' => "/library/$this->contentId",
        ];
    }

    public function toFcm($notifiable)
    {
        $data = $this->toArray($notifiable);
        
        return [
            'title' => $data['title'],
            'body' => $data['message'],
            'data' => [
                'type' => 'content_approved',
                'content_id' => (string) $this->contentId,
                'click_action' => 'FLUTTER_NOTIFICATION_CLICK',
            ]
        ];
    }
}
