<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class ContestJudgeScore extends Model
{
    protected $fillable = [
        'submission_id',
        'judge_id',
        'score',
        'notes',
    ];

    protected $casts = [
        'score' => 'decimal:2',
    ];

    public function submission(): BelongsTo
    {
        return $this->belongsTo(ContestSubmission::class, 'submission_id');
    }

    public function judge(): BelongsTo
    {
        return $this->belongsTo(User::class, 'judge_id');
    }
}
