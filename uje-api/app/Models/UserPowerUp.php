<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Carbon\Carbon;

class UserPowerUp extends Model
{
    use HasFactory;

    protected $fillable = [
        'user_id',
        'power_up_id',
        'quantity',
        'activated_at',
        'expires_at',
    ];

    protected $casts = [
        'activated_at' => 'datetime',
        'expires_at' => 'datetime',
    ];

    public function user()
    {
        return $this->belongsTo(User::class);
    }

    public function powerUp()
    {
        return $this->belongsTo(PowerUp::class);
    }

    public function isActive(): bool
    {
        if (!$this->activated_at) {
            return false;
        }
        
        if (!$this->expires_at) {
            return true;
        }
        
        return $this->expires_at->isFuture();
    }

    public function getRemainingMinutes(): int
    {
        if (!$this->isActive()) {
            return 0;
        }
        
        return Carbon::now()->diffInMinutes($this->expires_at, false);
    }
}
