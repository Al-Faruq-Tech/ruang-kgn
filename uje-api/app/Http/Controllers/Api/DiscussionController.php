<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\DiscussionRoom;
use App\Models\DiscussionThread;
use App\Models\DiscussionReply;
use App\Models\DiscussionReaction;
use Illuminate\Http\Request;
use Illuminate\Http\JsonResponse;

class DiscussionController extends Controller
{
    /**
     * List all active discussion rooms
     */
    public function rooms(): JsonResponse
    {
        $rooms = DiscussionRoom::active()
            ->withCount('threads')
            ->get()
            ->map(fn($room) => [
                'id' => $room->id,
                'name' => $room->name,
                'description' => $room->description,
                'icon' => $room->icon,
                'color' => $room->color,
                'threads_count' => $room->threads_count,
                'members_only' => $room->members_only,
            ]);

        return response()->json(['data' => $rooms]);
    }

    /**
     * Get threads in a room
     */
    public function threads(Request $request, int $roomId): JsonResponse
    {
        $room = DiscussionRoom::findOrFail($roomId);

        $threads = DiscussionThread::with(['user:id,name,avatar_url'])
            ->withCount(['replies', 'reactions'])
            ->where('room_id', $roomId)
            ->latestActivity()
            ->paginate(20);

        return response()->json([
            'room' => [
                'id' => $room->id,
                'name' => $room->name,
                'description' => $room->description,
            ],
            'data' => $threads->items(),
            'meta' => [
                'current_page' => $threads->currentPage(),
                'last_page' => $threads->lastPage(),
                'total' => $threads->total(),
            ],
        ]);
    }

    /**
     * Get thread detail with replies
     */
    public function thread(Request $request, int $threadId): JsonResponse
    {
        $thread = DiscussionThread::with([
                'user:id,name,avatar_url',
                'room:id,name',
            ])
            ->withCount(['replies', 'reactions'])
            ->findOrFail($threadId);

        // Increment view count
        $thread->incrementViewCount();

        // Get replies with nested structure
        $replies = DiscussionReply::with(['user:id,name,avatar_url'])
            ->withCount('reactions')
            ->where('thread_id', $threadId)
            ->whereNull('parent_id')
            ->orderBy('is_solution', 'desc')
            ->orderBy('created_at', 'asc')
            ->get()
            ->map(function ($reply) {
                $children = DiscussionReply::with(['user:id,name,avatar_url'])
                    ->where('parent_id', $reply->id)
                    ->orderBy('created_at', 'asc')
                    ->get();

                return [
                    'id' => $reply->id,
                    'content' => $reply->content,
                    'is_solution' => $reply->is_solution,
                    'reactions_count' => $reply->reactions_count,
                    'user' => $reply->user,
                    'created_at' => $reply->created_at,
                    'children' => $children,
                ];
            });

        // Get user's reactions if authenticated
        $userReactions = [];
        if ($request->user()) {
            $userReactions = DiscussionReaction::where('user_id', $request->user()->id)
                ->where(function ($q) use ($thread, $replies) {
                    $q->where(function ($qq) use ($thread) {
                        $qq->where('reactable_type', DiscussionThread::class)
                            ->where('reactable_id', $thread->id);
                    });
                })
                ->pluck('reaction', 'reactable_id')
                ->toArray();
        }

        return response()->json([
            'data' => [
                'id' => $thread->id,
                'title' => $thread->title,
                'content' => $thread->content,
                'is_pinned' => $thread->is_pinned,
                'is_locked' => $thread->is_locked,
                'view_count' => $thread->view_count,
                'replies_count' => $thread->replies_count,
                'reactions_count' => $thread->reactions_count,
                'user' => $thread->user,
                'room' => $thread->room,
                'created_at' => $thread->created_at,
                'last_activity_at' => $thread->last_activity_at,
            ],
            'replies' => $replies,
            'user_reactions' => $userReactions,
        ]);
    }

    /**
     * Create a new thread
     */
    public function createThread(Request $request, int $roomId): JsonResponse
    {
        $request->validate([
            'title' => 'required|string|max:255',
            'content' => 'required|string|max:10000',
        ]);

        $room = DiscussionRoom::findOrFail($roomId);

        $thread = DiscussionThread::create([
            'room_id' => $roomId,
            'user_id' => $request->user()->id,
            'title' => $request->title,
            'content' => $request->content,
            'last_activity_at' => now(),
        ]);

        return response()->json([
            'message' => 'Diskusi berhasil dibuat!',
            'data' => [
                'id' => $thread->id,
                'title' => $thread->title,
            ],
        ], 201);
    }

    /**
     * Reply to a thread
     */
    public function reply(Request $request, int $threadId): JsonResponse
    {
        $request->validate([
            'content' => 'required|string|max:5000',
            'parent_id' => 'nullable|exists:discussion_replies,id',
        ]);

        $thread = DiscussionThread::findOrFail($threadId);

        if ($thread->is_locked) {
            return response()->json([
                'message' => 'Diskusi ini sudah dikunci',
            ], 400);
        }

        $reply = DiscussionReply::create([
            'thread_id' => $threadId,
            'user_id' => $request->user()->id,
            'content' => $request->content,
            'parent_id' => $request->parent_id,
        ]);

        // Update thread activity
        $thread->update([
            'last_activity_at' => now(),
            'reply_count' => $thread->replies()->count(),
        ]);

        return response()->json([
            'message' => 'Balasan berhasil dikirim!',
            'data' => [
                'id' => $reply->id,
                'content' => $reply->content,
                'user' => $request->user()->only(['id', 'name', 'avatar_url']),
                'created_at' => $reply->created_at,
            ],
        ], 201);
    }

    /**
     * Add/toggle reaction
     */
    public function react(Request $request): JsonResponse
    {
        $request->validate([
            'type' => 'required|in:thread,reply',
            'id' => 'required|integer',
            'reaction' => 'required|string|max:10',
        ]);

        $reactableType = $request->type === 'thread' 
            ? DiscussionThread::class 
            : DiscussionReply::class;

        // Check if reaction exists
        $existing = DiscussionReaction::where('reactable_type', $reactableType)
            ->where('reactable_id', $request->id)
            ->where('user_id', $request->user()->id)
            ->where('reaction', $request->reaction)
            ->first();

        if ($existing) {
            // Remove reaction (toggle off)
            $existing->delete();
            return response()->json([
                'message' => 'Reaksi dihapus',
                'action' => 'removed',
            ]);
        }

        // Add reaction
        DiscussionReaction::create([
            'reactable_type' => $reactableType,
            'reactable_id' => $request->id,
            'user_id' => $request->user()->id,
            'reaction' => $request->reaction,
        ]);

        return response()->json([
            'message' => 'Reaksi ditambahkan',
            'action' => 'added',
        ], 201);
    }
}
