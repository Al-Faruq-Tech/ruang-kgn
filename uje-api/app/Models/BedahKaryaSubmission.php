<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class BedahKaryaSubmission extends Model
{
    protected $fillable = [
        'user_id',
        'title',
        'content',
        'status',
        'reviewer_id',
        'feedback',
    ];

    public function user()
    {
        return $this->belongsTo(User::class);
    }

    public function reviewer()
    {
        return $this->belongsTo(User::class, 'reviewer_id');
    }
}
