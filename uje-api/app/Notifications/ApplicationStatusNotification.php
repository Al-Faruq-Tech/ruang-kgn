<?php

namespace App\Notifications;

use App\Channels\FcmChannel;
use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueue;
use Illuminate\Notifications\Messages\MailMessage;
use Illuminate\Notifications\Notification;

class ApplicationStatusNotification extends Notification
{
    use Queueable;

    public $status;
    public $reason;

    /**
     * Create a new notification instance.
     */
    public function __construct(string $status, ?string $reason = null)
    {
        $this->status = $status;
        $this->reason = $reason;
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
        $title = $this->status === 'approved' 
            ? 'Aplikasi Creator Diterima 🎉' 
            : 'Update Status Aplikasi Creator';
            
        if ($this->status === 'rejected') {
            $title = 'Aplikasi Creator Ditolak';
        }

        $message = "Status aplikasi anda sekarang: " . ucfirst($this->status);
        if ($this->reason) {
            $message .= ". Alasan: " . $this->reason;
        }

        return [
            'type' => 'application_status',
            'status' => $this->status,
            'title' => $title,
            'message' => $message,
            'icon' => 'verified_user',
            'action_url' => '/profile',
        ];
    }

    public function toFcm($notifiable)
    {
        $data = $this->toArray($notifiable);
        
        return [
            'title' => $data['title'],
            'body' => $data['message'],
            'data' => [
                'type' => 'application_status',
                'status' => $this->status,
                'click_action' => 'FLUTTER_NOTIFICATION_CLICK',
            ]
        ];
    }
}
