<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\CoinPackage;
use App\Models\Reward;
use App\Models\Transaction;
use Illuminate\Http\Request;

class ShopController extends Controller
{
    public function packages()
    {
        $packages = CoinPackage::all();
        
        return response()->json($packages->map(function ($package) {
            return [
                'id' => (string) $package->id,
                'name' => $package->name,
                'coins' => $package->coins,
                'bonusCoins' => $package->bonus_coins,
                'price' => (float) $package->price,
                'isPopular' => $package->is_popular,
            ];
        }));
    }

    public function rewards()
    {
        $rewards = Reward::all();
        
        return response()->json($rewards->map(function ($reward) {
            return [
                'id' => (string) $reward->id,
                'name' => $reward->name,
                'description' => $reward->description,
                'pointCost' => $reward->point_cost,
                'rewardType' => $reward->reward_type,
                'stock' => $reward->stock,
            ];
        }));
    }

    public function redeem(Request $request, $id)
    {
        $user = $request->user();
        $reward = Reward::findOrFail($id);
        
        if ($user->coin_balance < $reward->point_cost) {
            return response()->json(['message' => 'Biji Kopi tidak cukup'], 400);
        }
        
        if ($reward->stock !== null && $reward->stock <= 0) {
            return response()->json(['message' => 'Out of stock'], 400);
        }
        
        // Deduct Biji Kopi
        $user->coin_balance -= $reward->point_cost;
        $user->save();
        
        // Handle Streak Freeze Reward
        if ($reward->reward_type === 'streak_freeze') {
            $powerUp = \App\Models\PowerUp::firstOrCreate(
                ['type' => 'streak_freeze'],
                [
                    'name' => 'Streak Freeze',
                    'description' => 'Lindungi streak kamu selama 1 hari tidak aktif',
                    'icon' => 'ac_unit',
                    'duration_hours' => 24,
                    'coin_cost' => 200
                ]
            );
            
            // Add to user power ups (stacked)
            \App\Models\UserPowerUp::create([
                'user_id' => $user->id,
                'power_up_id' => $powerUp->id,
                'activated_at' => now(), 
                'expires_at' => null 
            ]);
        }
        
        // Reduce stock
        if ($reward->stock !== null) {
            $reward->stock--;
            $reward->save();
        }
        
        // Record transaction
        $user->transactions()->create([
            'type' => 'redeem',
            'amount' => $reward->point_cost,
            'currency' => 'coins',
            'description' => 'Redeemed: ' . $reward->name,
            'reference_type' => 'reward',
            'reference_id' => $reward->id,
        ]);
        
        return response()->json([
            'message' => 'Reward redeemed successfully',
            'newBalance' => $user->coin_balance,
        ]);
    }

    public function transactions(Request $request)
    {
        $user = $request->user();
        $transactions = $user->transactions()->orderBy('created_at', 'desc')->limit(50)->get();
        
        return response()->json($transactions->map(function ($tx) {
            return [
                'id' => (string) $tx->id,
                'type' => strtoupper($tx->type),
                'amount' => $tx->amount,
                'currency' => strtoupper($tx->currency),
                'description' => $tx->description,
                'createdAt' => $tx->created_at->toIso8601String(),
            ];
        }));
    }

    // purchaseQuota method removed
}
