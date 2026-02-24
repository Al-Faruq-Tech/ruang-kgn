<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\CoinPackage;
use Illuminate\Http\Request;

class AdminCoinPackageController extends Controller
{
    /**
     * Get all coin packages
     */
    public function index(Request $request)
    {
        $query = CoinPackage::query();

        // Sorting
        $sortBy = $request->get('sort_by', 'coins');
        $sortOrder = $request->get('sort_order', 'asc');
        $query->orderBy($sortBy, $sortOrder);

        $packages = $query->get();

        return response()->json([
            'data' => $packages,
        ]);
    }

    /**
     * Get single package
     */
    public function show(CoinPackage $coinPackage)
    {
        return response()->json([
            'data' => $coinPackage,
        ]);
    }

    /**
     * Create new package
     */
    public function store(Request $request)
    {
        $validated = $request->validate([
            'name' => 'required|string|max:255',
            'coins' => 'required|integer|min:1',
            'bonus_coins' => 'integer|min:0',
            'price' => 'required|numeric|min:0',
            'is_popular' => 'boolean',
        ]);

        $validated['bonus_coins'] = $validated['bonus_coins'] ?? 0;
        $validated['is_popular'] = $validated['is_popular'] ?? false;

        $package = CoinPackage::create($validated);

        return response()->json([
            'message' => 'Coin package created successfully',
            'data' => $package,
        ], 201);
    }

    /**
     * Update package
     */
    public function update(Request $request, CoinPackage $coinPackage)
    {
        $validated = $request->validate([
            'name' => 'sometimes|string|max:255',
            'coins' => 'sometimes|integer|min:1',
            'bonus_coins' => 'sometimes|integer|min:0',
            'price' => 'sometimes|numeric|min:0',
            'is_popular' => 'sometimes|boolean',
        ]);

        $coinPackage->update($validated);

        return response()->json([
            'message' => 'Coin package updated successfully',
            'data' => $coinPackage->fresh(),
        ]);
    }

    /**
     * Delete package
     */
    public function destroy(CoinPackage $coinPackage)
    {
        $coinPackage->delete();

        return response()->json([
            'message' => 'Coin package deleted successfully',
        ]);
    }

    /**
     * Toggle popular status
     */
    public function togglePopular(CoinPackage $coinPackage)
    {
        $coinPackage->is_popular = !$coinPackage->is_popular;
        $coinPackage->save();

        return response()->json([
            'message' => $coinPackage->is_popular ? 'Package marked as popular' : 'Package unmarked as popular',
            'data' => ['is_popular' => $coinPackage->is_popular],
        ]);
    }
}
