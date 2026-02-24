<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\DiscussionRoom;
use App\Models\DiscussionThread;
use App\Models\DiscussionReply;
use Illuminate\Http\Request;
use Illuminate\Http\JsonResponse;

class AdminDiscussionController extends Controller
{
    // Room management
    public function rooms(): JsonResponse
    {
        $rooms = DiscussionRoom::withCount('threads')
            ->orderBy('sort_order')
            ->get();

        return response()->json(['data' => $rooms]);
    }

    public function storeRoom(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'name' => 'required|string|max:100',
            'description' => 'nullable|string|max:500',
            'icon' => 'nullable|string|max:50',
            'color' => 'nullable|string|max:20',
            'sort_order' => 'nullable|integer',
            'is_active' => 'nullable|boolean',
            'members_only' => 'nullable|boolean',
        ]);

        $room = DiscussionRoom::create($validated);

        return response()->json([
            'message' => 'Ruang diskusi berhasil dibuat!',
            'data' => $room,
        ], 201);
    }

    public function updateRoom(Request $request, int $id): JsonResponse
    {
        $room = DiscussionRoom::findOrFail($id);

        $validated = $request->validate([
            'name' => 'sometimes|string|max:100',
            'description' => 'nullable|string|max:500',
            'icon' => 'nullable|string|max:50',
            'color' => 'nullable|string|max:20',
            'sort_order' => 'nullable|integer',
            'is_active' => 'nullable|boolean',
            'members_only' => 'nullable|boolean',
        ]);

        $room->update($validated);

        return response()->json([
            'message' => 'Ruang diskusi berhasil diupdate!',
            'data' => $room->fresh(),
        ]);
    }

    public function destroyRoom(int $id): JsonResponse
    {
        $room = DiscussionRoom::findOrFail($id);
        $room->delete();

        return response()->json(['message' => 'Ruang diskusi berhasil dihapus!']);
    }

    // Thread moderation
    public function threads(Request $request): JsonResponse
    {
        $query = DiscussionThread::with([
                'user:id,name',
                'room:id,name',
            ])
            ->withCount('replies');

        if ($request->room_id) {
            $query->where('room_id', $request->room_id);
        }

        if ($request->search) {
            $query->where('title', 'like', "%{$request->search}%");
        }

        $threads = $query->orderBy('created_at', 'desc')
            ->paginate($request->per_page ?? 20);

        return response()->json([
            'data' => $threads->items(),
            'meta' => [
                'current_page' => $threads->currentPage(),
                'last_page' => $threads->lastPage(),
                'total' => $threads->total(),
            ],
        ]);
    }

    public function togglePin(int $id): JsonResponse
    {
        $thread = DiscussionThread::findOrFail($id);
        $thread->update(['is_pinned' => !$thread->is_pinned]);

        return response()->json([
            'message' => $thread->is_pinned ? 'Thread di-pin!' : 'Thread di-unpin!',
            'is_pinned' => $thread->is_pinned,
        ]);
    }

    public function toggleLock(int $id): JsonResponse
    {
        $thread = DiscussionThread::findOrFail($id);
        $thread->update(['is_locked' => !$thread->is_locked]);

        return response()->json([
            'message' => $thread->is_locked ? 'Thread dikunci!' : 'Thread dibuka!',
            'is_locked' => $thread->is_locked,
        ]);
    }

    public function destroyThread(int $id): JsonResponse
    {
        $thread = DiscussionThread::findOrFail($id);
        $thread->delete();

        return response()->json(['message' => 'Thread berhasil dihapus!']);
    }

    public function destroyReply(int $id): JsonResponse
    {
        $reply = DiscussionReply::findOrFail($id);
        $reply->delete();

        // Update thread reply count
        $reply->thread->updateReplyCount();

        return response()->json(['message' => 'Balasan berhasil dihapus!']);
    }

    public function markSolution(int $replyId): JsonResponse
    {
        $reply = DiscussionReply::findOrFail($replyId);
        
        // Unmark other solutions in this thread
        DiscussionReply::where('thread_id', $reply->thread_id)
            ->where('id', '!=', $replyId)
            ->update(['is_solution' => false]);

        $reply->update(['is_solution' => !$reply->is_solution]);

        return response()->json([
            'message' => $reply->is_solution ? 'Ditandai sebagai solusi!' : 'Tanda solusi dihapus!',
            'is_solution' => $reply->is_solution,
        ]);
    }
}
