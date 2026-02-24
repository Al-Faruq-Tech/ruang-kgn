<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class Reward extends Model
{
    use HasFactory;

    protected $fillable = [
        'name',
        'description',
        'point_cost',
        'reward_type',
        'reward_data',
        'stock',
    ];

    protected $casts = [
        'reward_data' => 'array',
    ];
}
