<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class ContentRating extends Model
{
    protected $fillable = [
        'code',
        'name',
        'min_age',
        'color',
        'description',
    ];

    /**
     * Check if a given age meets this rating's requirement
     */
    public function isAppropriateFor(int $age): bool
    {
        return $age >= $this->min_age;
    }

    /**
     * Scope to get ratings appropriate for age
     */
    public function scopeForAge($query, int $age)
    {
        return $query->where('min_age', '<=', $age);
    }
}
