<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Contest extends Model
{
    protected $fillable = [
        'title',
        'description',
        'theme',
        'category',
        'start_date',
        'end_date',
        'announcement_date',
        'min_word_count',
        'max_word_count',
        'rules',
        'prizes',
        'status',
        'banner_url',
        'created_by',
    ];

    protected $casts = [
        'start_date' => 'datetime',
        'end_date' => 'datetime',
        'announcement_date' => 'datetime',
        'prizes' => 'array',
    ];

    public function creator(): BelongsTo
    {
        return $this->belongsTo(User::class, 'created_by');
    }

    public function submissions(): HasMany
    {
        return $this->hasMany(ContestSubmission::class);
    }

    public function judges(): HasMany
    {
        return $this->hasMany(ContestJudge::class);
    }

    public function isOpen(): bool
    {
        return $this->status === 'open' 
            && now()->between($this->start_date, $this->end_date);
    }

    public function scopeActive($query)
    {
        return $query->where('status', 'open')
            ->where('start_date', '<=', now())
            ->where('end_date', '>=', now());
    }

    public function scopeUpcoming($query)
    {
        return $query->where('status', 'open')
            ->where('start_date', '>', now());
    }
}
