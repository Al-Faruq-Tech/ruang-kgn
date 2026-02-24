<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\QuotaPackage;
use App\Models\User;
use Illuminate\Http\Request;

class AdminQuotaPackageController extends Controller
{
    public function index(Request $request)
    {
        $query = QuotaPackage::query();
        
        if ($request->active_only === 'true') {
            $query->where('is_active', true);
        }
        
        $packages = $query->orderBy('sort_order')->get();
        
        return response()->json($packages->map(function ($pkg) {
            return [
                'id' => (string) $pkg->id,
                'name' => $pkg->name,
                'amount' => $pkg->amount,
                'price' => $pkg->price,
                'originalPrice' => $pkg->original_price,
                'isPopular' => $pkg->is_popular,
                'isActive' => $pkg->is_active,
                'sortOrder' => $pkg->sort_order,
                'createdAt' => $pkg->created_at->toIso8601String(),
            ];
        }));
    }

    public function show(QuotaPackage $quotaPackage)
    {
        return response()->json([
            'id' => (string) $quotaPackage->id,
            'name' => $quotaPackage->name,
            'amount' => $quotaPackage->amount,
            'price' => $quotaPackage->price,
            'originalPrice' => $quotaPackage->original_price,
            'isPopular' => $quotaPackage->is_popular,
            'isActive' => $quotaPackage->is_active,
            'sortOrder' => $quotaPackage->sort_order,
            'createdAt' => $quotaPackage->created_at->toIso8601String(),
        ]);
    }

    public function store(Request $request)
    {
        $validated = $request->validate([
            'name' => 'required|string|max:255',
            'amount' => 'required|integer|min:1',
            'price' => 'required|integer|min:0',
            'original_price' => 'nullable|integer|min:0',
            'is_popular' => 'boolean',
            'is_active' => 'boolean',
            'sort_order' => 'integer',
        ]);

        $package = QuotaPackage::create($validated);

        return response()->json([
            'message' => 'Quota package created successfully',
            'id' => (string) $package->id,
        ], 201);
    }

    public function update(Request $request, QuotaPackage $quotaPackage)
    {
        $validated = $request->validate([
            'name' => 'sometimes|string|max:255',
            'amount' => 'sometimes|integer|min:1',
            'price' => 'sometimes|integer|min:0',
            'original_price' => 'nullable|integer|min:0',
            'is_popular' => 'boolean',
            'is_active' => 'boolean',
            'sort_order' => 'integer',
        ]);

        $quotaPackage->update($validated);

        return response()->json([
            'message' => 'Quota package updated successfully',
        ]);
    }

    public function destroy(QuotaPackage $quotaPackage)
    {
        $quotaPackage->delete();

        return response()->json([
            'message' => 'Quota package deleted successfully',
        ]);
    }

    public function togglePopular(QuotaPackage $quotaPackage)
    {
        $quotaPackage->is_popular = !$quotaPackage->is_popular;
        $quotaPackage->save();

        return response()->json([
            'message' => $quotaPackage->is_popular ? 'Package marked as popular' : 'Package unmarked as popular',
            'isPopular' => $quotaPackage->is_popular,
        ]);
    }

    public function toggleActive(QuotaPackage $quotaPackage)
    {
        $quotaPackage->is_active = !$quotaPackage->is_active;
        $quotaPackage->save();

        return response()->json([
            'message' => $quotaPackage->is_active ? 'Package activated' : 'Package deactivated',
            'isActive' => $quotaPackage->is_active,
        ]);
    }

    /**
     * Adjust user quota (Admin only)
     */
    public function adjustUserQuota(Request $request, User $user)
    {
        $validated = $request->validate([
            'amount' => 'required|integer',
            'reason' => 'required|string|max:255',
        ]);

        $previousQuota = $user->borrow_quota ?? 5;
        $user->borrow_quota = max(0, $previousQuota + $validated['amount']);
        $user->save();

        // Record transaction
        $user->transactions()->create([
            'type' => $validated['amount'] > 0 ? 'earn' : 'spend',
            'amount' => abs($validated['amount']),
            'currency' => 'quota',
            'description' => "Admin adjustment: {$validated['reason']}",
            'reference_type' => 'admin_adjustment',
            'reference_id' => null,
        ]);

        return response()->json([
            'message' => "User quota adjusted by {$validated['amount']}",
            'previousQuota' => $previousQuota,
            'newQuota' => $user->borrow_quota,
        ]);
    }
}
