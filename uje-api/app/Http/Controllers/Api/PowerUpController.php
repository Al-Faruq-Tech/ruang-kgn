<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\PowerUp;
use App\Models\UserPowerUp;
use Illuminate\Http\Request;
use Carbon\Carbon;

/**
 * Power-Up Controller
 * 
 * @deprecated Power-ups feature is disabled for MVP.
 * Routes are commented out in api.php. This will be re-enabled in a future release.
 */
class PowerUpController extends Controller
{
    /**
     * List all available power-ups
     */
    public function index()
    {
        $powerUps = PowerUp::where('is_active', true)->get();

        return response()->json($powerUps->map(function ($powerUp) {
            return [
                'id' => (string) $powerUp->id,
                'name' => $powerUp->name,
                'description' => $powerUp->description,
                'type' => $powerUp->type,
                'icon' => $powerUp->icon,
                'durationHours' => $powerUp->duration_hours,
                'coinCost' => $powerUp->coin_cost,
            ];
        }));
    }

    /**
     * Get user's power-ups (owned and active)
     */
    public function userPowerUps(Request $request)
    {
        $user = $request->user();

        $userPowerUps = UserPowerUp::with('powerUp')
            ->where('user_id', $user->id)
            ->get();

        return response()->json([
            'owned' => $userPowerUps->map(function ($up) {
                return [
                    'id' => (string) $up->id,
                    'powerUpId' => (string) $up->power_up_id,
                    'name' => $up->powerUp->name,
                    'type' => $up->powerUp->type,
                    'quantity' => $up->quantity,
                    'isActive' => $up->isActive(),
                    'activatedAt' => $up->activated_at?->toIso8601String(),
                    'expiresAt' => $up->expires_at?->toIso8601String(),
                    'remainingMinutes' => $up->getRemainingMinutes(),
                ];
            }),
            'active' => $userPowerUps->filter(fn($up) => $up->isActive())->map(function ($up) {
                return [
                    'type' => $up->powerUp->type,
                    'name' => $up->powerUp->name,
                    'expiresAt' => $up->expires_at->toIso8601String(),
                    'remainingMinutes' => $up->getRemainingMinutes(),
                ];
            })->values(),
        ]);
    }

    /**
     * Purchase a power-up
     */
    public function purchase(Request $request, $id)
    {
        $user = $request->user();
        $powerUp = PowerUp::findOrFail($id);

        // Check if user can afford it
        if ($user->coin_balance < $powerUp->coin_cost) {
            return response()->json(['message' => 'Biji Kopi tidak cukup'], 400);
        }

        // Deduct cost
        $user->coin_balance -= $powerUp->coin_cost;
        $user->save();

        // Add or increment power-up quantity
        $userPowerUp = UserPowerUp::firstOrNew([
            'user_id' => $user->id,
            'power_up_id' => $powerUp->id,
        ]);

        if ($userPowerUp->exists && !$userPowerUp->isActive()) {
            $userPowerUp->quantity += 1;
        } elseif (!$userPowerUp->exists) {
            $userPowerUp->quantity = 1;
        } else {
            $userPowerUp->quantity += 1;
        }
        $userPowerUp->save();

        // Record transaction
        $user->transactions()->create([
            'type' => 'spend',
            'amount' => $powerUp->coin_cost,
            'currency' => 'coins',
            'description' => 'Purchased: ' . $powerUp->name,
            'reference_type' => 'power_up',
            'reference_id' => $powerUp->id,
        ]);

        return response()->json([
            'message' => 'Power-up berhasil dibeli!',
            'quantity' => $userPowerUp->quantity,
            'coinBalance' => $user->coin_balance,
        ]);
    }

    /**
     * Activate a power-up
     */
    public function activate(Request $request, $id)
    {
        $user = $request->user();
        $powerUp = PowerUp::findOrFail($id);

        $userPowerUp = UserPowerUp::where('user_id', $user->id)
            ->where('power_up_id', $powerUp->id)
            ->first();

        if (!$userPowerUp || $userPowerUp->quantity < 1) {
            return response()->json(['message' => 'Kamu tidak memiliki power-up ini'], 400);
        }

        if ($userPowerUp->isActive()) {
            return response()->json(['message' => 'Power-up sudah aktif'], 400);
        }

        // Activate the power-up
        $userPowerUp->quantity -= 1;
        $userPowerUp->activated_at = now();
        $userPowerUp->expires_at = now()->addHours($powerUp->duration_hours);
        $userPowerUp->save();

        return response()->json([
            'message' => $powerUp->name . ' diaktifkan!',
            'expiresAt' => $userPowerUp->expires_at->toIso8601String(),
            'remainingMinutes' => $userPowerUp->getRemainingMinutes(),
            'quantityRemaining' => $userPowerUp->quantity,
        ]);
    }

    /**
     * Check if user has active power-up of specific type
     */
    public function checkActive(Request $request, $type)
    {
        $user = $request->user();

        $activePowerUp = UserPowerUp::whereHas('powerUp', function ($q) use ($type) {
            $q->where('type', $type);
        })
            ->where('user_id', $user->id)
            ->where('expires_at', '>', now())
            ->first();

        return response()->json([
            'isActive' => $activePowerUp !== null,
            'expiresAt' => $activePowerUp?->expires_at?->toIso8601String(),
            'remainingMinutes' => $activePowerUp?->getRemainingMinutes() ?? 0,
        ]);
    }
}
