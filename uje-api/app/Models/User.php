<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Foundation\Auth\User as Authenticatable;
use Illuminate\Notifications\Notifiable;
use Laravel\Sanctum\HasApiTokens;

class User extends Authenticatable
{
    use HasApiTokens, HasFactory, Notifiable;

    protected $fillable = [
        'name',
        'email',
        'password',
        'avatar_url',
        'bio',
        'is_creator',
        'creator_type', // santri, ustadz
        'certification_status', // pending, approved, rejected
        'certification_document_url',
        'verification_institution', // Nama pesantren/lembaga
        'verification_background', // Latar belakang/alasan
        'verification_specialty', // Spesialisasi
        'verification_requested_at',
        'is_admin',
        'is_tinta_emas',
        'is_banned',
        'banned_at',
        'ban_reason',
        'coin_balance',
        // borrow_quota removed
        // last_quota_refill_date removed
        'current_streak',
        'longest_streak',
        'reading_time_minutes',
        'last_activity_date',
        'email_verified_at',
        'google_id',
        'facebook_id',
    ];

    /**
     * Add Biji Kopi (coins) to user balance
     */
    public function addCoins(int $amount): void
    {
        $this->coin_balance += $amount;
        $this->save();
    }



    protected $appends = ['rank', 'streak_status'];

    public function getRankAttribute(): string
    {
        $minutes = $this->reading_time_minutes ?? 0;
        
        if ($minutes >= 5000) return 'Sage';
        if ($minutes >= 1000) return 'Bibliophile';
        if ($minutes >= 300) return 'Bookworm';
        if ($minutes >= 60) return 'Reader';
        return 'Newbie';
    }

    public function getStreakStatusAttribute(): string
    {
        $lastActivity = $this->last_activity_date ? \Carbon\Carbon::parse($this->last_activity_date) : null;
        $today = \Carbon\Carbon::today();
        
        if (!$lastActivity) return 'new';
        
        if ($lastActivity->isSameDay($today)) {
            return 'active'; // Already completed today's streak
        }
        
        if ($lastActivity->diffInDays($today) === 1) {
            return 'pending'; // Streak intact, needs action today
        }
        
        // Gap > 1 day, check for freeze
        $hasFreeze = $this->activePowerUps()
             ->whereHas('powerUp', fn($q) => $q->where('type', 'streak_freeze'))
             ->exists();
             
        if ($hasFreeze) {
            return 'frozen'; // Protected by freeze
        }
        
        return 'broken'; // Streak lost
    }

    protected $hidden = [
        'password',
        'remember_token',
    ];

    protected function casts(): array
    {
        return [
            'email_verified_at' => 'datetime',
            'password' => 'hashed',
            'is_creator' => 'boolean',
            'is_admin' => 'boolean',
            'is_tinta_emas' => 'boolean',

            'reading_time_minutes' => 'integer',
            // borrow_quota removed
            'last_activity_date' => 'date',
        ];
    }

    public function library()
    {
        return $this->hasMany(UserLibrary::class);
    }

    public function quests()
    {
        return $this->hasMany(UserQuest::class);
    }

    public function achievements()
    {
        return $this->hasMany(UserAchievement::class);
    }

    public function transactions()
    {
        return $this->hasMany(Transaction::class);
    }

    public function createdBooks()
    {
        return $this->hasMany(Book::class, 'creator_id');
    }

    public function queuedBooks()
    {
        return $this->hasMany(BookQueue::class);
    }

    public function powerUps()
    {
        return $this->hasMany(UserPowerUp::class);
    }

    public function activePowerUps()
    {
        return $this->powerUps()
            ->whereNotNull('activated_at')
            ->where('expires_at', '>', now());
    }

    public function followers()
    {
        return $this->belongsToMany(User::class, 'follows', 'followed_id', 'follower_id');
    }


    public function following()
    {
        return $this->belongsToMany(User::class, 'follows', 'follower_id', 'followed_id');
    }

    /**
     * Route notifications for the FCM channel.
     *
     * @return string|null
     */
    public function routeNotificationForFcm()
    {
        return $this->fcm_token;
    }
}
