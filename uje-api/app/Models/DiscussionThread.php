<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Database\Eloquent\Relations\MorphMany;

class DiscussionThread extends Model
{
    protected $fillable = [
        'room_id',
        'user_id',
        'title',
        'content',
        'is_pinned',
        'is_locked',
        'view_count',
        'reply_count',
        'last_activity_at',
    ];

    protected $casts = [
        'is_pinned' => 'boolean',
        'is_locked' => 'boolean',
        'last_activity_at' => 'datetime',
    ];

    public function room(): BelongsTo
    {
        return $this->belongsTo(DiscussionRoom::class, 'room_id');
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function replies(): HasMany
    {
        return $this->hasMany(DiscussionReply::class, 'thread_id');
    }

    public function reactions(): MorphMany
    {
        return $this->morphMany(DiscussionReaction::class, 'reactable');
    }

    public function incrementViewCount(): void
    {
        $this->increment('view_count');
    }

    public function updateReplyCount(): void
    {
        $this->update(['reply_count' => $this->replies()->count()]);
    }

    public function scopeLatestActivity($query)
    {
        return $query->orderBy('is_pinned', 'desc')
            ->orderBy('last_activity_at', 'desc');
    }
}
