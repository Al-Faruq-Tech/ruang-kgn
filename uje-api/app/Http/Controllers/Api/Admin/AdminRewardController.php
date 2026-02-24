<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\Reward;
use Illuminate\Http\Request;

class AdminRewardController extends Controller
{
    /**
     * Get all rewards with filters
     */
    public function index(Request $request)
    {
        $query = Reward::query();

        // Search filter
        if ($search = $request->get('search')) {
            $query->where(function ($q) use ($search) {
                $q->where('name', 'like', "%{$search}%")
                  ->orWhere('description', 'like', "%{$search}%");
            });
        }

        // Type filter
        if ($type = $request->get('reward_type')) {
            $query->where('reward_type', $type);
        }

        // Stock filter
        if ($request->get('low_stock')) {
            $query->whereNotNull('stock')->where('stock', '<', 10);
        }

        // Sorting
        $sortBy = $request->get('sort_by', 'created_at');
        $sortOrder = $request->get('sort_order', 'desc');
        $query->orderBy($sortBy, $sortOrder);

        $rewards = $query->paginate($request->get('per_page', 15));

        return response()->json([
            'data' => $rewards->items(),
            'meta' => [
                'current_page' => $rewards->currentPage(),
                'last_page' => $rewards->lastPage(),
                'per_page' => $rewards->perPage(),
                'total' => $rewards->total(),
            ],
        ]);
    }

    /**
     * Get single reward
     */
    public function show(Reward $reward)
    {
        return response()->json([
            'data' => $reward,
        ]);
    }

    /**
     * Create new reward
     */
    public function store(Request $request)
    {
        $validated = $request->validate([
            'name' => 'required|string|max:255',
            'description' => 'required|string',
            'point_cost' => 'required|integer|min:1',
            'reward_type' => 'required|string|max:50',
            'reward_data' => 'nullable|array',
            'stock' => 'nullable|integer|min:0',
            'image_url' => 'nullable|url',
        ]);

        if (isset($validated['reward_data'])) {
            $validated['reward_data'] = json_encode($validated['reward_data']);
        }

        $reward = Reward::create($validated);

        return response()->json([
            'message' => 'Reward created successfully',
            'data' => $reward,
        ], 201);
    }

    /**
     * Update reward
     */
    public function update(Request $request, Reward $reward)
    {
        $validated = $request->validate([
            'name' => 'sometimes|string|max:255',
            'description' => 'sometimes|string',
            'point_cost' => 'sometimes|integer|min:1',
            'reward_type' => 'sometimes|string|max:50',
            'reward_data' => 'nullable|array',
            'stock' => 'nullable|integer|min:0',
            'image_url' => 'nullable|url',
        ]);

        if (isset($validated['reward_data'])) {
            $validated['reward_data'] = json_encode($validated['reward_data']);
        }

        $reward->update($validated);

        return response()->json([
            'message' => 'Reward updated successfully',
            'data' => $reward->fresh(),
        ]);
    }

    /**
     * Delete reward
     */
    public function destroy(Reward $reward)
    {
        $reward->delete();

        return response()->json([
            'message' => 'Reward deleted successfully',
        ]);
    }

    /**
     * Update stock
     */
    public function updateStock(Request $request, Reward $reward)
    {
        $validated = $request->validate([
            'stock' => 'required|integer|min:0',
        ]);

        $reward->stock = $validated['stock'];
        $reward->save();

        return response()->json([
            'message' => 'Stock updated successfully',
            'data' => ['stock' => $reward->stock],
        ]);
    }

    /**
     * Get reward types
     */
    public function types()
    {
        $types = [
            'digital' => 'Digital (eBooks, Vouchers)',
            'physical' => 'Physical (Merchandise)',
            'discount' => 'Discount Codes',
            'badge' => 'Special Badges',
        ];

        return response()->json([
            'data' => $types,
        ]);
    }

    /**
     * Get low stock items
     */
    public function lowStock()
    {
        $rewards = Reward::whereNotNull('stock')
            ->where('stock', '<', 10)
            ->orderBy('stock')
            ->get();

        return response()->json([
            'data' => $rewards,
        ]);
    }
}
