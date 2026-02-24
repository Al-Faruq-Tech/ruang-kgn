<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class DonationCampaign extends Model
{
    protected $fillable = [
        'title',
        'description',
        'target_amount',
        'current_amount',
        'status',
        'donors_count',
        'end_date',
    ];

    protected $casts = [
        'end_date' => 'date',
        'target_amount' => 'decimal:2',
        'current_amount' => 'decimal:2',
    ];

    public function transactions()
    {
        return $this->hasMany(DonationTransaction::class, 'campaign_id');
    }
}
