<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\MorphTo;

class ContentModeration extends Model
{
    protected $table = 'content_moderation';

    protected $fillable = [
        'moderatable_type',
        'moderatable_id',
        'status',
        'ai_score',
        'ai_flags',
        'reviewer_id',
        'reviewed_at',
        'rejection_reason',
        'rating_id',
        'is_auto_approved',
    ];

    protected $casts = [
        'ai_flags' => 'array',
        'ai_score' => 'float',
        'reviewed_at' => 'datetime',
        'is_auto_approved' => 'boolean',
    ];

    const STATUS_PENDING = 'pending';
    const STATUS_APPROVED = 'approved';
    const STATUS_REJECTED = 'rejected';
    const STATUS_FLAGGED = 'flagged';

    /**
     * Get the parent moderatable model (book, chapter, etc)
     */
    public function moderatable(): MorphTo
    {
        return $this->morphTo();
    }

    /**
     * Get the reviewer user
     */
    public function reviewer(): BelongsTo
    {
        return $this->belongsTo(User::class, 'reviewer_id');
    }

    /**
     * Get the content rating
     */
    public function rating(): BelongsTo
    {
        return $this->belongsTo(ContentRating::class, 'rating_id');
    }

    /**
     * Scope to get pending items
     */
    public function scopePending($query)
    {
        return $query->where('status', self::STATUS_PENDING);
    }

    /**
     * Scope to get approved items
     */
    public function scopeApproved($query)
    {
        return $query->where('status', self::STATUS_APPROVED);
    }

    /**
     * Scope to get flagged items
     */
    public function scopeFlagged($query)
    {
        return $query->where('status', self::STATUS_FLAGGED);
    }

    /**
     * Approve this content
     */
    public function approve(User $reviewer, ?int $ratingId = null): void
    {
        $this->update([
            'status' => self::STATUS_APPROVED,
            'reviewer_id' => $reviewer->id,
            'reviewed_at' => now(),
            'rating_id' => $ratingId,
        ]);
    }

    /**
     * Reject this content
     */
    public function reject(User $reviewer, string $reason): void
    {
        $this->update([
            'status' => self::STATUS_REJECTED,
            'reviewer_id' => $reviewer->id,
            'reviewed_at' => now(),
            'rejection_reason' => $reason,
        ]);
    }

    /**
     * Flag for review
     */
    public function flag(): void
    {
        $this->update(['status' => self::STATUS_FLAGGED]);
    }
}
