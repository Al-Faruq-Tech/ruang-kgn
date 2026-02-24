<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class DiscussionRoom extends Model
{
    protected $fillable = [
        'name',
        'description',
        'icon',
        'color',
        'sort_order',
        'is_active',
        'members_only',
    ];

    protected $casts = [
        'is_active' => 'boolean',
        'members_only' => 'boolean',
    ];

    public function threads(): HasMany
    {
        return $this->hasMany(DiscussionThread::class, 'room_id');
    }

    public function scopeActive($query)
    {
        return $query->where('is_active', true)->orderBy('sort_order');
    }
}
