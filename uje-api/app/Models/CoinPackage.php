<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class CoinPackage extends Model
{
    use HasFactory;

    protected $fillable = [
        'name',
        'coins',
        'bonus_coins',
        'price',
        'is_popular',
    ];

    protected $casts = [
        'is_popular' => 'boolean',
        'price' => 'decimal:2',
    ];
}
