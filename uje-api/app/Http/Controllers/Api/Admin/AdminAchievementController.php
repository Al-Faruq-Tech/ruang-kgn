<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\Achievement;
use Illuminate\Http\Request;

class AdminAchievementController extends Controller
{
    /**
     * Get all achievements
     */
    public function index(Request $request)
    {
        $query = Achievement::query();

        // Search filter
        if ($search = $request->get('search')) {
            $query->where(function ($q) use ($search) {
                $q->where('title', 'like', "%{$search}%")
                  ->orWhere('description', 'like', "%{$search}%");
            });
        }

        // Type filter
        if ($type = $request->get('achievement_type')) {
            $query->where('achievement_type', $type);
        }

        // Sorting
        $sortBy = $request->get('sort_by', 'created_at');
        $sortOrder = $request->get('sort_order', 'desc');
        $query->orderBy($sortBy, $sortOrder);

        // Include unlock stats
        $query->withCount([
            'userAchievements as total_unlocks' => function ($q) {
                $q->where('is_unlocked', true);
            }
        ]);

        $achievements = $query->paginate($request->get('per_page', 15));

        return response()->json([
            'data' => $achievements->items(),
            'meta' => [
                'current_page' => $achievements->currentPage(),
                'last_page' => $achievements->lastPage(),
                'per_page' => $achievements->perPage(),
                'total' => $achievements->total(),
            ],
        ]);
    }

    /**
     * Get single achievement
     */
    public function show(Achievement $achievement)
    {
        $achievement->loadCount([
            'userAchievements as total_unlocks' => function ($q) {
                $q->where('is_unlocked', true);
            }
        ]);

        return response()->json([
            'data' => $achievement,
        ]);
    }

    /**
     * Create new achievement
     */
    public function store(Request $request)
    {
        $validated = $request->validate([
            'title' => 'required|string|max:255',
            'description' => 'required|string',
            'icon_name' => 'required|string|max:100',
            'target' => 'required|integer|min:1',
            'achievement_type' => 'required|string|max:100',
        ]);

        $achievement = Achievement::create($validated);

        return response()->json([
            'message' => 'Achievement created successfully',
            'data' => $achievement,
        ], 201);
    }

    /**
     * Update achievement
     */
    public function update(Request $request, Achievement $achievement)
    {
        $validated = $request->validate([
            'title' => 'sometimes|string|max:255',
            'description' => 'sometimes|string',
            'icon_name' => 'sometimes|string|max:100',
            'target' => 'sometimes|integer|min:1',
            'achievement_type' => 'sometimes|string|max:100',
        ]);

        $achievement->update($validated);

        return response()->json([
            'message' => 'Achievement updated successfully',
            'data' => $achievement->fresh(),
        ]);
    }

    /**
     * Delete achievement
     */
    public function destroy(Achievement $achievement)
    {
        // Delete associated user achievements
        $achievement->userAchievements()->delete();
        $achievement->delete();

        return response()->json([
            'message' => 'Achievement deleted successfully',
        ]);
    }

    /**
     * Get achievement types
     */
    public function types()
    {
        $types = Achievement::distinct()->pluck('achievement_type')->filter()->values();

        return response()->json([
            'data' => $types,
        ]);
    }

    /**
     * Get available icons
     */
    public function icons()
    {
        // Common Material Symbols for achievements
        $icons = [
            'book', 'auto_stories', 'menu_book', 'library_books',
            'timer', 'schedule', 'hourglass_empty',
            'star', 'stars', 'grade', 'military_tech', 'emoji_events',
            'local_fire_department', 'whatshot', 'bolt',
            'favorite', 'thumb_up', 'recommend',
            'share', 'groups', 'person_add',
            'rate_review', 'reviews', 'comment',
            'trending_up', 'insights', 'leaderboard',
        ];

        return response()->json([
            'data' => $icons,
        ]);
    }
}
