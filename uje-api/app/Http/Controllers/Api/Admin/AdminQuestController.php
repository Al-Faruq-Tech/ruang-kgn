<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\Quest;
use Illuminate\Http\Request;

class AdminQuestController extends Controller
{
    /**
     * Get all quests with filters
     */
    public function index(Request $request)
    {
        $query = Quest::query();

        // Search filter
        if ($search = $request->get('search')) {
            $query->where(function ($q) use ($search) {
                $q->where('title', 'like', "%{$search}%")
                  ->orWhere('description', 'like', "%{$search}%");
            });
        }

        // Type filter
        if ($type = $request->get('quest_type')) {
            $query->where('quest_type', $type);
        }

        // Status filter
        if ($request->has('is_active')) {
            $query->where('is_active', $request->boolean('is_active'));
        }

        // Sorting
        $sortBy = $request->get('sort_by', 'created_at');
        $sortOrder = $request->get('sort_order', 'desc');
        $query->orderBy($sortBy, $sortOrder);

        // Include completion stats
        $query->withCount([
            'userQuests as total_attempts',
            'userQuests as completed_count' => function ($q) {
                $q->where('is_completed', true);
            }
        ]);

        $quests = $query->paginate($request->get('per_page', 15));

        return response()->json([
            'data' => $quests->items(),
            'meta' => [
                'current_page' => $quests->currentPage(),
                'last_page' => $quests->lastPage(),
                'per_page' => $quests->perPage(),
                'total' => $quests->total(),
            ],
        ]);
    }

    /**
     * Get single quest
     */
    public function show(Quest $quest)
    {
        $quest->loadCount([
            'userQuests as total_attempts',
            'userQuests as completed_count' => function ($q) {
                $q->where('is_completed', true);
            }
        ]);

        return response()->json([
            'data' => $quest,
        ]);
    }

    /**
     * Create new quest
     */
    public function store(Request $request)
    {
        $validated = $request->validate([
            'title' => 'required|string|max:255',
            'description' => 'required|string',
            'reward' => 'required|integer|min:1',
            'reward_type' => 'in:points,coins',
            'target' => 'required|integer|min:1',
            'quest_type' => 'required|in:daily,weekly',
            'action_type' => 'nullable|string|max:100',
            'expires_at' => 'nullable|date',
            'is_active' => 'boolean',
        ]);

        $validated['reward_type'] = $validated['reward_type'] ?? 'points';
        $validated['is_active'] = $validated['is_active'] ?? true;

        $quest = Quest::create($validated);

        return response()->json([
            'message' => 'Quest created successfully',
            'data' => $quest,
        ], 201);
    }

    /**
     * Update quest
     */
    public function update(Request $request, Quest $quest)
    {
        $validated = $request->validate([
            'title' => 'sometimes|string|max:255',
            'description' => 'sometimes|string',
            'reward' => 'sometimes|integer|min:1',
            'reward_type' => 'sometimes|in:points,coins',
            'target' => 'sometimes|integer|min:1',
            'quest_type' => 'sometimes|in:daily,weekly',
            'action_type' => 'nullable|string|max:100',
            'expires_at' => 'nullable|date',
            'is_active' => 'sometimes|boolean',
        ]);

        $quest->update($validated);

        return response()->json([
            'message' => 'Quest updated successfully',
            'data' => $quest->fresh(),
        ]);
    }

    /**
     * Delete quest
     */
    public function destroy(Quest $quest)
    {
        // Delete associated user progress
        $quest->userQuests()->delete();
        $quest->delete();

        return response()->json([
            'message' => 'Quest deleted successfully',
        ]);
    }

    /**
     * Toggle active status
     */
    public function toggleActive(Quest $quest)
    {
        $quest->is_active = !$quest->is_active;
        $quest->save();

        return response()->json([
            'message' => $quest->is_active ? 'Quest activated' : 'Quest deactivated',
            'data' => ['is_active' => $quest->is_active],
        ]);
    }

    /**
     * Duplicate quest
     */
    public function duplicate(Quest $quest)
    {
        $newQuest = $quest->replicate();
        $newQuest->title = $quest->title . ' (Copy)';
        $newQuest->is_active = false;
        $newQuest->save();

        return response()->json([
            'message' => 'Quest duplicated successfully',
            'data' => $newQuest,
        ], 201);
    }

    /**
     * Get quest statistics
     */
    public function stats()
    {
        $totalQuests = Quest::count();
        $activeQuests = Quest::where('is_active', true)->count();
        $dailyQuests = Quest::where('quest_type', 'daily')->count();
        $weeklyQuests = Quest::where('quest_type', 'weekly')->count();

        return response()->json([
            'data' => [
                'total_quests' => $totalQuests,
                'active_quests' => $activeQuests,
                'daily_quests' => $dailyQuests,
                'weekly_quests' => $weeklyQuests,
            ],
        ]);
    }
}
