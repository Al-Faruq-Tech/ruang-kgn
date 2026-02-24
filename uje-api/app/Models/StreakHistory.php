<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class StreakHistory extends Model
{
    protected $table = 'streak_history';
    
    protected $fillable = [
        'user_id',
        'activity_date',
        'reading_minutes',
        'chapters_read',
    ];

    protected $casts = [
        'activity_date' => 'date',
        'reading_minutes' => 'integer',
        'chapters_read' => 'integer',
    ];

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }
}
