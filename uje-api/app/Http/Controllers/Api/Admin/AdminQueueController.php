<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class AdminQueueController extends Controller
{
    /**
     * Get all book queues with filters
     */
    public function index(Request $request)
    {
        $query = DB::table('book_queues')
            ->join('users', 'book_queues.user_id', '=', 'users.id')
            ->join('books', 'book_queues.book_id', '=', 'books.id')
            ->select(
                'book_queues.*',
                'users.name as user_name',
                'users.email as user_email',
                'books.title as book_title',
                'books.author as book_author'
            );

        // Search filter
        if ($search = $request->get('search')) {
            $query->where(function ($q) use ($search) {
                $q->where('users.name', 'like', "%{$search}%")
                  ->orWhere('books.title', 'like', "%{$search}%");
            });
        }

        // Book filter
        if ($bookId = $request->get('book_id')) {
            $query->where('book_queues.book_id', $bookId);
        }

        // Sorting
        $query->orderBy('book_queues.book_id')
              ->orderBy('book_queues.position');

        $queues = $query->paginate($request->get('per_page', 20));

        return response()->json([
            'data' => $queues->items(),
            'meta' => [
                'current_page' => $queues->currentPage(),
                'last_page' => $queues->lastPage(),
                'per_page' => $queues->perPage(),
                'total' => $queues->total(),
            ],
        ]);
    }

    /**
     * Get queue for specific book
     */
    public function show($bookId)
    {
        $queue = DB::table('book_queues')
            ->join('users', 'book_queues.user_id', '=', 'users.id')
            ->where('book_queues.book_id', $bookId)
            ->select(
                'book_queues.*',
                'users.name as user_name',
                'users.email as user_email'
            )
            ->orderBy('book_queues.position')
            ->get();

        return response()->json([
            'data' => $queue,
        ]);
    }

    /**
     * Bump user up in queue
     */
    public function bump(Request $request, $queueId)
    {
        $queue = DB::table('book_queues')->find($queueId);

        if (!$queue) {
            return response()->json([
                'message' => 'Queue entry not found',
            ], 404);
        }

        if ($queue->position <= 1) {
            return response()->json([
                'message' => 'User is already at the top of the queue',
            ], 400);
        }

        // Swap with user above
        DB::table('book_queues')
            ->where('book_id', $queue->book_id)
            ->where('position', $queue->position - 1)
            ->update(['position' => $queue->position]);

        DB::table('book_queues')
            ->where('id', $queueId)
            ->update(['position' => $queue->position - 1]);

        return response()->json([
            'message' => 'User bumped up in queue',
        ]);
    }

    /**
     * Remove user from queue
     */
    public function remove($queueId)
    {
        $queue = DB::table('book_queues')->find($queueId);

        if (!$queue) {
            return response()->json([
                'message' => 'Queue entry not found',
            ], 404);
        }

        // Delete the entry
        DB::table('book_queues')->where('id', $queueId)->delete();

        // Reorder remaining queue
        DB::table('book_queues')
            ->where('book_id', $queue->book_id)
            ->where('position', '>', $queue->position)
            ->decrement('position');

        return response()->json([
            'message' => 'User removed from queue',
        ]);
    }

    /**
     * Clear entire queue for a book
     */
    public function clear($bookId)
    {
        DB::table('book_queues')
            ->where('book_id', $bookId)
            ->delete();

        return response()->json([
            'message' => 'Queue cleared successfully',
        ]);
    }

    /**
     * Get queue statistics
     */
    public function stats()
    {
        $totalQueued = DB::table('book_queues')->count();
        $booksWithQueues = DB::table('book_queues')
            ->distinct('book_id')
            ->count('book_id');
        $avgWaitDays = DB::table('book_queues')
            ->avg('estimated_wait_days');

        return response()->json([
            'data' => [
                'total_queued' => $totalQueued,
                'books_with_queues' => $booksWithQueues,
                'avg_wait_days' => round($avgWaitDays ?? 0, 1),
            ],
        ]);
    }
}
