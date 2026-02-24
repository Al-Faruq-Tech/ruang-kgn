<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class Achievement extends Model
{
    use HasFactory;

    protected $fillable = [
        'title',
        'description',
        'icon_name',
        'target',
        'achievement_type',
    ];

    public function userAchievements()
    {
        return $this->hasMany(UserAchievement::class);
    }
}
