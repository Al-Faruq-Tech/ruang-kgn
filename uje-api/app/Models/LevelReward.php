<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class LevelReward extends Model
{
    use HasFactory;

    protected $fillable = [
        'level',
        'reward_type',
        'reward_value',
        'reward_data',
        'description',
        'badge_name',
    ];

    /**
     * Get reward for a specific level
     */
    public static function getForLevel(int $level): ?self
    {
        return static::where('level', $level)->first();
    }

    /**
     * Apply this reward to a user
     */
    public function applyTo(User $user): array
    {
        $result = ['success' => true, 'message' => $this->description];

        switch ($this->reward_type) {
            case 'coins':
                $user->coin_balance += $this->reward_value;
                $user->save();
                $result['coins_earned'] = $this->reward_value;
                break;

            case 'xp':
                $user->xp_balance += $this->reward_value;
                $user->save();
                $result['xp_earned'] = $this->reward_value;
                break;

            case 'power_up':
                // Grant power-up to user
                $powerUp = PowerUp::find($this->reward_value);
                if ($powerUp) {
                    UserPowerUp::updateOrCreate(
                        ['user_id' => $user->id, 'power_up_id' => $powerUp->id],
                        ['quantity' => \DB::raw('quantity + 1')]
                    );
                    $result['power_up'] = $powerUp->name;
                }
                break;

            case 'badge':
                $result['badge'] = $this->badge_name;
                break;

            case 'premium_trial':
                // Grant premium trial days
                $subscription = Subscription::create([
                    'user_id' => $user->id,
                    'plan' => 'premium',
                    'status' => 'active',
                    'payment_provider' => 'level_reward',
                    'starts_at' => now(),
                    'ends_at' => now()->addDays($this->reward_value),
                ]);
                $result['premium_days'] = $this->reward_value;
                break;
        }

        return $result;
    }
}
