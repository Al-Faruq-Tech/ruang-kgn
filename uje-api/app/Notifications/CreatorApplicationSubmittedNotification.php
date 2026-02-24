<?php

namespace App\Notifications;

use App\Channels\FcmChannel;
use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueue;
use Illuminate\Notifications\Messages\MailMessage;
use Illuminate\Notifications\Notification;

class CreatorApplicationSubmittedNotification extends Notification
{
    use Queueable;

    public $applicant;

    /**
     * Create a new notification instance.
     */
    public function __construct($applicant)
    {
        $this->applicant = $applicant;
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
            'type' => 'creator_application',
            'title' => 'Aplikasi Creator Baru 📝',
            'message' => $this->applicant->name . " mengajukan verifikasi sebagai " . ucfirst($this->applicant->creator_type),
            'applicant_id' => $this->applicant->id,
            'icon' => 'assignment_ind',
            'action_url' => '/admin/verification',
        ];
    }

    public function toFcm($notifiable)
    {
        $data = $this->toArray($notifiable);
        
        return [
            'title' => $data['title'],
            'body' => $data['message'],
            'data' => [
                'type' => 'creator_application',
                'applicant_id' => (string) $this->applicant->id,
                'click_action' => 'FLUTTER_NOTIFICATION_CLICK',
            ]
        ];
    }
}
