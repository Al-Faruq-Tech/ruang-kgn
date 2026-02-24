<?php

namespace App\Notifications;

use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueue;
use Illuminate\Notifications\Messages\MailMessage;
use Illuminate\Notifications\Notification;

class StorySubmitted extends Notification
{
    use Queueable;

    /**
     * Create a new notification instance.
     */
    public $book;
    public $creator;

    /**
     * Create a new notification instance.
     */
    public function __construct($book, $creator)
    {
        $this->book = $book;
        $this->creator = $creator;
    }

    /**
     * Get the notification's delivery channels.
     *
     * @return array<int, string>
     */
    public function via(object $notifiable): array
    {
        return ['database'];
    }

    /**
     * Get the array representation of the notification.
     *
     * @return array<string, mixed>
     */
    public function toArray(object $notifiable): array
    {
        return [
            'type' => 'book',
            'title' => 'Book Submission',
            'message' => '"' . $this->book->title . '" submitted for review by ' . $this->creator->name,
            'book_id' => $this->book->id,
            'creator_id' => $this->creator->id,
            'action_url' => '/mod', // Admin panel internal route
        ];
    }
}
