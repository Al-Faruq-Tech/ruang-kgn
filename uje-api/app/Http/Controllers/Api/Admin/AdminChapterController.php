<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\Book;
use App\Models\Chapter;
use Illuminate\Http\Request;

class AdminChapterController extends Controller
{
    /**
     * Get all chapters for a book
     */
    public function index(Book $book)
    {
        $chapters = $book->chapters()
            ->orderBy('chapter_number')
            ->get();

        return response()->json([
            'data' => $chapters,
            'meta' => [
                'book_id' => $book->id,
                'book_title' => $book->title,
                'total' => $chapters->count(),
            ],
        ]);
    }

    /**
     * Get single chapter
     */
    public function show(Book $book, Chapter $chapter)
    {
        return response()->json([
            'data' => $chapter,
        ]);
    }

    /**
     * Create new chapter
     */
    public function store(Request $request, Book $book)
    {
        $validated = $request->validate([
            'title' => 'required|string|max:255',
            'content' => 'required|string',
            'chapter_number' => 'nullable|integer|min:1',
            'is_locked' => 'boolean',
            'coin_price' => 'integer|min:0',
        ]);

        // Auto-assign chapter number if not provided
        if (!isset($validated['chapter_number'])) {
            $maxChapter = $book->chapters()->max('chapter_number') ?? 0;
            $validated['chapter_number'] = $maxChapter + 1;
        }

        $validated['book_id'] = $book->id;
        $validated['is_locked'] = $validated['is_locked'] ?? false;
        $validated['coin_price'] = $validated['coin_price'] ?? 0;

        $chapter = Chapter::create($validated);

        return response()->json([
            'message' => 'Chapter created successfully',
            'data' => $chapter,
        ], 201);
    }

    /**
     * Update chapter
     */
    public function update(Request $request, Book $book, Chapter $chapter)
    {
        $validated = $request->validate([
            'title' => 'sometimes|string|max:255',
            'content' => 'sometimes|string',
            'chapter_number' => 'sometimes|integer|min:1',
            'is_locked' => 'sometimes|boolean',
            'coin_price' => 'sometimes|integer|min:0',
        ]);

        $chapter->update($validated);

        return response()->json([
            'message' => 'Chapter updated successfully',
            'data' => $chapter->fresh(),
        ]);
    }

    /**
     * Delete chapter
     */
    public function destroy(Book $book, Chapter $chapter)
    {
        $chapter->delete();

        // Reorder remaining chapters
        $book->chapters()
            ->where('chapter_number', '>', $chapter->chapter_number)
            ->decrement('chapter_number');

        return response()->json([
            'message' => 'Chapter deleted successfully',
        ]);
    }

    /**
     * Reorder chapters
     */
    public function reorder(Request $request, Book $book)
    {
        $validated = $request->validate([
            'chapter_ids' => 'required|array',
            'chapter_ids.*' => 'exists:chapters,id',
        ]);

        foreach ($validated['chapter_ids'] as $index => $chapterId) {
            Chapter::where('id', $chapterId)
                ->where('book_id', $book->id)
                ->update(['chapter_number' => $index + 1]);
        }

        return response()->json([
            'message' => 'Chapters reordered successfully',
        ]);
    }

    /**
     * Toggle chapter lock status
     */
    public function toggleLock(Book $book, Chapter $chapter)
    {
        $chapter->is_locked = !$chapter->is_locked;
        $chapter->save();

        return response()->json([
            'message' => $chapter->is_locked ? 'Chapter locked' : 'Chapter unlocked',
            'data' => ['is_locked' => $chapter->is_locked],
        ]);
    }

    /**
     * Update chapter pricing
     */
    public function updatePrice(Request $request, Book $book, Chapter $chapter)
    {
        $validated = $request->validate([
            'coin_price' => 'required|integer|min:0',
        ]);

        $chapter->coin_price = $validated['coin_price'];
        $chapter->is_locked = $validated['coin_price'] > 0;
        $chapter->save();

        return response()->json([
            'message' => 'Chapter price updated',
            'data' => [
                'coin_price' => $chapter->coin_price,
                'is_locked' => $chapter->is_locked,
            ],
        ]);
    }
}
