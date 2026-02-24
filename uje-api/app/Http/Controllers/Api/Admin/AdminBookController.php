<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\Book;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;

class AdminBookController extends Controller
{
    /**
     * Get paginated list of books with filters
     */
    public function index(Request $request)
    {
        $query = Book::query();

        // Search filter
        if ($search = $request->get('search')) {
            $query->where(function ($q) use ($search) {
                $q->where('title', 'like', "%{$search}%")
                  ->orWhere('author', 'like', "%{$search}%")
                  ->orWhere('isbn', 'like', "%{$search}%");
            });
        }

        // Genre/category filter
        if ($genre = $request->get('genre')) {
            $query->where('genre', $genre);
        }

        // Status filter
        if ($status = $request->get('status')) {
            $query->where('status', $status);
        }

        // Featured filter
        if ($request->has('is_featured')) {
            $query->where('is_featured', $request->boolean('is_featured'));
        }

        // Trending filter
        if ($request->has('is_trending')) {
            $query->where('is_trending', $request->boolean('is_trending'));
        }

        // Type filter
        if ($type = $request->get('type')) {
            $query->where('type', $type);
        }

        // Sorting
        $sortBy = $request->get('sort_by', 'created_at');
        $sortOrder = $request->get('sort_order', 'desc');
        $query->orderBy($sortBy, $sortOrder);

        // Include counts
        $query->withCount(['chapters', 'readers as read_count']);

        $books = $query->paginate($request->get('per_page', 15));

        return response()->json([
            'data' => $books->items(),
            'meta' => [
                'current_page' => $books->currentPage(),
                'last_page' => $books->lastPage(),
                'per_page' => $books->perPage(),
                'total' => $books->total(),
            ],
        ]);
    }

    /**
     * Get single book with chapters
     */
    public function show(Book $book)
    {
        $book->load(['chapters' => function ($q) {
            $q->orderBy('chapter_number');
        }]);
        $book->loadCount(['readers as read_count', 'chapters']);

        return response()->json([
            'data' => $book,
        ]);
    }

    /**
     * Create new book
     */
    public function store(Request $request)
    {
        $validated = $request->validate([
            'title' => 'required|string|max:255',
            'author' => 'required|string|max:255',
            'author_id' => 'nullable|exists:users,id',
            'synopsis' => 'nullable|string',
            'genre' => 'required|string|max:100',
            'tags' => 'nullable|array',
            'tags.*' => 'string',
            'cover_url' => 'nullable|url',
            'status' => 'in:draft,published,completed,hiatus',
            'type' => 'in:book,serial,short_story,article',
            'total_copies' => 'nullable|integer|min:-1',
            'is_featured' => 'boolean',
            'is_trending' => 'boolean',
        ]);

        $validated['status'] = $validated['status'] ?? 'draft';
        $validated['type'] = $validated['type'] ?? 'book';
        $validated['total_copies'] = $validated['total_copies'] ?? -1;
        $validated['available_copies'] = $validated['total_copies'];
        $validated['tags'] = json_encode($validated['tags'] ?? []);

        $book = Book::create($validated);

        return response()->json([
            'message' => 'Book created successfully',
            'data' => $book,
        ], 201);
    }

    /**
     * Update book
     */
    public function update(Request $request, Book $book)
    {
        $validated = $request->validate([
            'title' => 'sometimes|string|max:255',
            'author' => 'sometimes|string|max:255',
            'author_id' => 'nullable|exists:users,id',
            'synopsis' => 'sometimes|string',
            'genre' => 'sometimes|string|max:100',
            'tags' => 'nullable|array',
            'tags.*' => 'string',
            'cover_url' => 'nullable|url',
            'status' => 'sometimes|in:draft,published,completed,hiatus',
            'type' => 'sometimes|in:book,serial,short_story,article',
            'total_copies' => 'nullable|integer|min:-1',
            'is_featured' => 'sometimes|boolean',
            'is_trending' => 'sometimes|boolean',
        ]);

        if (isset($validated['tags'])) {
            $validated['tags'] = json_encode($validated['tags']);
        }

        $book->update($validated);

        return response()->json([
            'message' => 'Book updated successfully',
            'data' => $book->fresh(),
        ]);
    }

    /**
     * Delete book
     */
    public function destroy(Book $book)
    {
        // Delete associated chapters first
        $book->chapters()->delete();
        $book->delete();

        return response()->json([
            'message' => 'Book deleted successfully',
        ]);
    }

    /**
     * Toggle featured status
     */
    public function toggleFeatured(Book $book)
    {
        $book->is_featured = !$book->is_featured;
        $book->save();

        return response()->json([
            'message' => $book->is_featured ? 'Book marked as featured' : 'Book removed from featured',
            'data' => ['is_featured' => $book->is_featured],
        ]);
    }

    /**
     * Toggle trending status
     */
    public function toggleTrending(Book $book)
    {
        $book->is_trending = !$book->is_trending;
        $book->save();

        return response()->json([
            'message' => $book->is_trending ? 'Book marked as trending' : 'Book removed from trending',
            'data' => ['is_trending' => $book->is_trending],
        ]);
    }

    /**
     * Bulk update status
     */
    public function bulkUpdateStatus(Request $request)
    {
        $validated = $request->validate([
            'book_ids' => 'required|array',
            'book_ids.*' => 'exists:books,id',
            'status' => 'required|in:draft,published,completed,hiatus',
        ]);

        Book::whereIn('id', $validated['book_ids'])->update([
            'status' => $validated['status'],
        ]);

        return response()->json([
            'message' => count($validated['book_ids']) . ' books updated successfully',
        ]);
    }

    /**
     * Get available genres
     */
    public function genres()
    {
        $genres = Book::distinct()->pluck('genre')->filter()->values();

        return response()->json([
            'data' => $genres,
        ]);
    }
}
