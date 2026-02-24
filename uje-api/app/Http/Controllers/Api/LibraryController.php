<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\UserLibrary;
use App\Models\Book;
use App\Services\QuestProgressService;
use Illuminate\Http\Request;

class LibraryController extends Controller
{
    protected QuestProgressService $questService;
    
    public function __construct(QuestProgressService $questService)
    {
        $this->questService = $questService;
    }
    
    public function index(Request $request)
    {
        $user = $request->user();
        $library = $user->library()->with('book')->get();
        
        return response()->json($library->map(function ($item) {
            return [
                'id' => (string) $item->id,
                'bookId' => (string) $item->book_id,
                'title' => $item->book->title,
                'author' => $item->book->author,
                'coverUrl' => $item->book->cover_url,
                'progress' => $item->progress,
                'currentChapter' => $item->current_chapter,
                'status' => strtoupper($item->status),
                'addedAt' => $item->added_at->toIso8601String(),
                'dueDate' => $item->due_date?->toIso8601String(),
            ];
        }));
    }

    public function store(Request $request)
    {
        $request->validate([
            'bookId' => 'required|exists:books,id',
            'status' => 'sometimes|in:reading,queue,borrowed,history,collection',
        ]);

        $user = $request->user();
        $status = $request->status ?? 'collection';
        
        // Borrow quota check removed
        
        $libraryItem = UserLibrary::updateOrCreate(
            ['user_id' => $user->id, 'book_id' => $request->bookId],
            [
                'status' => $status,
                'added_at' => now(),
                'due_date' => $status === 'borrowed' ? now()->addDays(14) : null,
            ]
        );

        return response()->json([
            'id' => (string) $libraryItem->id,
            'bookId' => (string) $libraryItem->book_id,
            'status' => strtoupper($libraryItem->status),
            'status' => strtoupper($libraryItem->status),
            // quota removed
        ], 201);
    }

    public function update(Request $request, $id)
    {
        $request->validate([
            'progress' => 'sometimes|numeric|min:0|max:1',
            'currentChapter' => 'sometimes|integer|min:1',
            'status' => 'sometimes|in:reading,queue,borrowed,history,collection',
        ]);

        $user = $request->user();
        $libraryItem = UserLibrary::where('user_id', $user->id)
            ->findOrFail($id);
        
        $previousChapter = $libraryItem->current_chapter;

        if ($request->has('progress')) {
            $libraryItem->progress = $request->progress;
        }
        if ($request->has('currentChapter')) {
            $libraryItem->current_chapter = $request->currentChapter;
        }

        // Track chapter read if chapter advanced OR significant progress made (for first chapter/re-reads)
        // Use cache debounce to prevent spamming for the same chapter
        $shouldTrack = false;
        if (($request->has('currentChapter') && $request->currentChapter > $previousChapter) || 
            ($request->has('progress') && $request->progress > 0.8)) {
            $shouldTrack = true;
        }

        if ($shouldTrack) {
            $chapterIdToCheck = $request->currentChapter ?? $previousChapter;
            $cacheKey = "user:{$user->id}:read_chapter:{$libraryItem->book_id}:{$chapterIdToCheck}:" . now()->format('Y-m-d');
            
            if (!\Illuminate\Support\Facades\Cache::has($cacheKey)) {
                $this->questService->trackChapterRead($user);
                \Illuminate\Support\Facades\Cache::put($cacheKey, true, 86400); // Once per day per chapter
            }
        }
        if ($request->has('status')) {
            $libraryItem->status = $request->status;
        } else {
            // Auto-update status logic if not explicitly provided
            if ($request->has('progress')) {
                if ($request->progress >= 1.0) {
                    $libraryItem->status = 'history';
                    $libraryItem->finished_at = now();
                } elseif ($request->progress > 0 && $libraryItem->status !== 'reading') {
                    $libraryItem->status = 'reading';
                }
            }
        }
        
        // Update last_read_at to track recently read
        $libraryItem->last_read_at = now();

        $libraryItem->save();

        return response()->json([
            'id' => (string) $libraryItem->id,
            'bookId' => (string) $libraryItem->book_id,
            'progress' => $libraryItem->progress,
            'currentChapter' => $libraryItem->current_chapter,
            'status' => strtoupper($libraryItem->status),
        ]);
    }

    public function destroy(Request $request, $id)
    {
        $libraryItem = UserLibrary::where('user_id', $request->user()->id)
            ->findOrFail($id);

        $libraryItem->delete();

        return response()->json(null, 204);
    }

    public function finish(Request $request, $bookId)
    {
        $user = $request->user();
        
        $libraryItem = UserLibrary::updateOrCreate(
            ['user_id' => $user->id, 'book_id' => $bookId],
            [
                'status' => 'history',
                'progress' => 1.0,
                'finished_at' => now(),
                'last_read_at' => now()
            ]
        );
        
        // Track quest progress for finishing a book
        $questUpdates = $this->questService->trackBookFinished($user);

        return response()->json([
            'message' => 'Book marked as finished',
            'bookId' => $bookId,
            'progress' => 1.0,
            'status' => 'FINISHED',
            'questUpdates' => $questUpdates,
        ]);
    }
}
