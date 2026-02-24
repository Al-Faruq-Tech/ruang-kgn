<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\MorphTo;

class ContentReport extends Model
{
    protected $fillable = [
        'reportable_type',
        'reportable_id',
        'reporter_id',
        'reason',
        'description',
        'status',
        'resolved_by',
        'resolution_note',
        'resolved_at',
    ];

    protected $casts = [
        'resolved_at' => 'datetime',
    ];

    const STATUS_PENDING = 'pending';
    const STATUS_RESOLVED = 'resolved';
    const STATUS_DISMISSED = 'dismissed';

    const REASON_SYIRIK = 'syirik';
    const REASON_VULGAR = 'vulgar';
    const REASON_HOAX = 'hoax';
    const REASON_HATE_SPEECH = 'hate_speech';
    const REASON_PLAGIARISM = 'plagiarism';
    const REASON_MISLEADING = 'misleading';
    const REASON_OTHER = 'other';

    /**
     * Get the reportable model
     */
    public function reportable(): MorphTo
    {
        return $this->morphTo();
    }

    /**
     * Get the reporter user
     */
    public function reporter(): BelongsTo
    {
        return $this->belongsTo(User::class, 'reporter_id');
    }

    /**
     * Get the resolver user
     */
    public function resolver(): BelongsTo
    {
        return $this->belongsTo(User::class, 'resolved_by');
    }

    /**
     * Scope pending reports
     */
    public function scopePending($query)
    {
        return $query->where('status', self::STATUS_PENDING);
    }

    /**
     * Resolve the report
     */
    public function resolve(User $resolver, string $note, bool $takeAction = false): void
    {
        $this->update([
            'status' => self::STATUS_RESOLVED,
            'resolved_by' => $resolver->id,
            'resolution_note' => $note,
            'resolved_at' => now(),
        ]);

        // If action needed, flag the content for review
        if ($takeAction && $this->reportable) {
            $moderation = $this->reportable->moderation ?? $this->reportable->moderation()->create([
                'status' => ContentModeration::STATUS_PENDING,
            ]);
            $moderation->flag();
        }
    }

    /**
     * Dismiss the report
     */
    public function dismiss(User $resolver, string $note): void
    {
        $this->update([
            'status' => self::STATUS_DISMISSED,
            'resolved_by' => $resolver->id,
            'resolution_note' => $note,
            'resolved_at' => now(),
        ]);
    }

    /**
     * Get human-readable reason label
     */
    public function getReasonLabelAttribute(): string
    {
        return match ($this->reason) {
            self::REASON_SYIRIK => 'Konten Syirik/Bid\'ah',
            self::REASON_VULGAR => 'Konten Vulgar/Dewasa',
            self::REASON_HOAX => 'Hoax/Informasi Palsu',
            self::REASON_HATE_SPEECH => 'Ujaran Kebencian/SARA',
            self::REASON_PLAGIARISM => 'Plagiarisme',
            self::REASON_MISLEADING => 'Konten Menyesatkan',
            self::REASON_OTHER => 'Lainnya',
            default => $this->reason,
        };
    }
}
