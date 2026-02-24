<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Database\Eloquent\Relations\MorphOne;
use Illuminate\Database\Eloquent\Relations\MorphMany;

class Book extends Model
{
    use HasFactory;

    protected $fillable = [
        'title',
        'author',
        'publisher',
        'isbn',
        'language',
        'cover_url',
        'synopsis',
        'genre',
        'content_type',
        'rating',
        'total_readers',
        'total_chapters',
        'file_size',
        'page_count',
        'total_copies',
        'available_copies',
        'price',
        'is_featured',
        'is_trending',
        'status',
        'rejection_reason',
        'creator_id',
        'category_id',
        'moderation_status',
    ];

    protected $casts = [
        'is_featured' => 'boolean',
        'is_trending' => 'boolean',
        'rating' => 'float',
        'file_size' => 'integer',
        'page_count' => 'integer',
        'total_copies' => 'integer',
        'available_copies' => 'integer',
        'price' => 'integer',
    ];

    public function chapters(): HasMany
    {
        return $this->hasMany(Chapter::class)->orderBy('chapter_number');
    }

    public function creator(): BelongsTo
    {
        return $this->belongsTo(User::class, 'creator_id');
    }

    public function readers(): HasMany
    {
        return $this->hasMany(UserLibrary::class);
    }

    public function reviews(): HasMany
    {
        return $this->hasMany(Review::class);
    }

    public function queue(): HasMany
    {
        return $this->hasMany(BookQueue::class)->orderBy('position');
    }

    /**
     * Get the content category
     */
    public function category(): BelongsTo
    {
        return $this->belongsTo(ContentCategory::class, 'category_id');
    }

    /**
     * Get the moderation record
     */
    public function moderation(): MorphOne
    {
        return $this->morphOne(ContentModeration::class, 'moderatable');
    }

    /**
     * Get all reports for this book
     */
    public function reports(): MorphMany
    {
        return $this->morphMany(ContentReport::class, 'reportable');
    }

    /**
     * Scope to only approved content
     */
    public function scopeApproved($query)
    {
        return $query->where('moderation_status', 'approved');
    }

    /**
     * Scope to pending moderation
     */
    public function scopePending($query)
    {
        return $query->where('moderation_status', 'pending');
    }

    /**
     * Scope to get content suitable for given age
     */
    public function scopeForAge($query, int $age)
    {
        return $query->whereHas('moderation.rating', function ($q) use ($age) {
            $q->where('min_age', '<=', $age);
        });
    }

    /**
     * Check if book is moderation approved
     */
    public function isApproved(): bool
    {
        return $this->moderation_status === 'approved';
    }

    /**
     * Get content rating (A, T, M, R)
     */
    public function getContentRatingAttribute(): ?ContentRating
    {
        return $this->moderation?->rating;
    }
}
