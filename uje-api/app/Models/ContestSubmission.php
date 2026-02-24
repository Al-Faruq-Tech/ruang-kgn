<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class ContestSubmission extends Model
{
    protected $fillable = [
        'contest_id',
        'user_id',
        'book_id',
        'status',
        'submitted_at',
        'score',
        'rank',
        'judge_notes',
    ];

    protected $casts = [
        'submitted_at' => 'datetime',
        'score' => 'decimal:2',
    ];

    public function contest(): BelongsTo
    {
        return $this->belongsTo(Contest::class);
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function book(): BelongsTo
    {
        return $this->belongsTo(Book::class);
    }

    public function judgeScores(): HasMany
    {
        return $this->hasMany(ContestJudgeScore::class, 'submission_id');
    }
}
