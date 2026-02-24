<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\BookQueue;
use App\Models\UserLibrary;
use Illuminate\Http\Request;

class QueueController extends Controller
{
    public function join(Request $request, $bookId)
    {
        $user = $request->user();
        
        $existing = BookQueue::where('user_id', $user->id)
            ->where('book_id', $bookId)
            ->first();
            
        if ($existing) {
            return $this->formatQueueResponse($existing, true);
        }
        
        // Check if there are available copies and no queue - make user active immediately
        $book = \App\Models\Book::find($bookId);
        $currentActiveCount = BookQueue::where('book_id', $bookId)->where('is_active', true)->count();
        $waitingQueueCount = BookQueue::where('book_id', $bookId)->where('is_active', false)->count();
        $availableCopies = $book->total_copies > 0 ? $book->total_copies : 999;
        
        // Active only if copies available AND no one waiting ahead
        $isActive = ($currentActiveCount < $availableCopies) && ($waitingQueueCount == 0);
        $position = $isActive ? 0 : (BookQueue::where('book_id', $bookId)->where('is_active', false)->max('position') ?? 0) + 1;
        
        $queueEntry = BookQueue::create([
            'user_id' => $user->id,
            'book_id' => $bookId,
            'position' => $position,
            'is_active' => $isActive,
            'estimated_wait_days' => $isActive ? 0 : $position * 7,
        ]);
        
        // Also add to user library with appropriate status
        UserLibrary::updateOrCreate(
            ['user_id' => $user->id, 'book_id' => $bookId],
            ['status' => $isActive ? 'reading' : 'queue']
        );
        
        return $this->formatQueueResponse($queueEntry, true);
    }

    public function leave(Request $request, $bookId)
    {
        $user = $request->user();
        
        $queueEntry = BookQueue::where('user_id', $user->id)
            ->where('book_id', $bookId)
            ->first();
            
        if (!$queueEntry) {
            return response()->json([
                'is_in_queue' => false,
                'queue_entry' => null
            ]);
        }
        
        $position = $queueEntry->position;
        $queueEntry->delete();
        
        // Update positions for users behind
        BookQueue::where('book_id', $bookId)
            ->where('position', '>', $position)
            ->decrement('position');
        
        return response()->json([
            'is_in_queue' => false,
            'queue_entry' => null
        ]);
    }

    public function status(Request $request, $bookId)
    {
        $user = $request->user();
        
        $queueEntry = BookQueue::where('user_id', $user->id)
            ->where('book_id', $bookId)
            ->first();
        
        return $this->formatQueueResponse($queueEntry, $queueEntry !== null);
    }
    
    /**
     * Skip queue by using coins
     */
    public function skip(Request $request, $bookId)
    {
        $user = $request->user();
        $coinCost = 50;
        
        // Check if user has enough coins
        if ($user->coin_balance < $coinCost) {
            return response()->json([
                'message' => 'Koin tidak cukup',
                'required' => $coinCost,
                'current' => $user->coin_balance
            ], 400);
        }
        
        // Deduct coins
        $user->coin_balance -= $coinCost;
        $user->save();
        
        // Create transaction record
        $user->transactions()->create([
            'type' => 'spend',
            'amount' => $coinCost,
            'currency' => 'coins',
            'description' => 'Lompat antrean buku',
            'reference_id' => $bookId,
            'reference_type' => 'book'
        ]);
        
        // Get or create queue entry and make it active
        $queueEntry = BookQueue::firstOrCreate(
            ['user_id' => $user->id, 'book_id' => $bookId],
            ['position' => 0, 'estimated_wait_days' => 0]
        );
        
        $queueEntry->is_active = true;
        $queueEntry->position = 0;
        $queueEntry->save();
        
        // Update library status to reading
        UserLibrary::updateOrCreate(
            ['user_id' => $user->id, 'book_id' => $bookId],
            ['status' => 'reading']
        );
        
        return $this->formatQueueResponse($queueEntry, true);
    }
    
    private function formatQueueResponse($queueEntry, bool $isInQueue)
    {
        if (!$queueEntry) {
            return response()->json([
                'is_in_queue' => false,
                'queue_entry' => null
            ]);
        }
        
        return response()->json([
            'is_in_queue' => $isInQueue,
            'queue_entry' => [
                'content_id' => (string) $queueEntry->book_id,
                'user_id' => (string) $queueEntry->user_id,
                'entry_time' => $queueEntry->created_at?->toIso8601String() ?? now()->toIso8601String(),
                'current_position' => $queueEntry->position,
                'estimated_wait_minutes' => ($queueEntry->estimated_wait_days ?? 0) * 24 * 60,
                'is_active' => (bool) ($queueEntry->is_active ?? ($queueEntry->position === 0)),
                'due_time' => null
            ]
        ]);
    }
}

