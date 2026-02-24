<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class PowerUp extends Model
{
    use HasFactory;

    protected $fillable = [
        'name',
        'description',
        'type',
        'icon',
        'duration_hours',
        'xp_cost',
        'coin_cost',
        'is_active',
    ];

    protected $casts = [
        'is_active' => 'boolean',
    ];

    public function userPowerUps()
    {
        return $this->hasMany(UserPowerUp::class);
    }
}
