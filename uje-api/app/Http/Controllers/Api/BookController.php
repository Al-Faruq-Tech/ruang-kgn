<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Book;
use App\Models\Chapter;
use Illuminate\Http\Request;

class BookController extends Controller
{
    public function exploreFeed()
    {
        $featured = Book::with('category')->where('is_featured', true)->limit(10)->get();
        $trending = Book::with('category')->where('is_trending', true)->orderBy('total_readers', 'desc')->limit(10)->get();
        $serials = Book::with('category')->where('content_type', 'serial')->limit(10)->get();
        $articles = Book::with('category')->where('content_type', 'article')->limit(10)->get();
        $posts = Book::with('category')->where('content_type', 'post')->limit(10)->get();
        
        $transform = function ($book) {
            $tags = [];
            if ($book->genre) $tags[] = $book->genre;
            if ($book->category) $tags[] = $book->category->name;
            
            return [
                'id' => (string) $book->id,
                'title' => $book->title,
                'author' => $book->author,
                'coverUrl' => $book->cover_url,
                'synopsis' => $book->synopsis,
                'genre' => $book->genre,
                'tags' => $tags, // Return genre + category as tags
                'contentType' => strtoupper($book->content_type),
                'rating' => $book->rating,
                'totalReaders' => $book->total_readers,
                'totalChapters' => $book->total_chapters,
                'created_at' => $book->created_at ? $book->created_at->toIso8601String() : null,
            ];
        };
        
        return response()->json([
            'featured' => $featured->map($transform),
            'trending' => $trending->map($transform),
            'serials' => $serials->map($transform),
            'articles' => $articles->map($transform),
            'posts' => $posts->map($transform),
        ]);
    }

    public function index(Request $request)
    {
        $query = Book::query();
        
        if ($request->has('type')) {
            $query->where('content_type', $request->type);
        }
        
        if ($request->has('genre')) {
            $query->where('genre', $request->genre);
        }
        
        $books = $query->paginate(20);
        
        return response()->json($books->map(function ($book) {
            return [
                'id' => (string) $book->id,
                'title' => $book->title,
                'author' => $book->author,
                'coverUrl' => $book->cover_url,
                'synopsis' => $book->synopsis,
                'genre' => $book->genre,
                'contentType' => strtoupper($book->content_type),
                'rating' => $book->rating,
                'totalReaders' => $book->total_readers,
                'totalChapters' => $book->total_chapters,
                'created_at' => $book->created_at ? $book->created_at->toIso8601String() : null,
            ];
        }));
    }

    public function search(Request $request)
    {
        $query = $request->get('q', '');
        
        if (strlen($query) < 2) {
            return response()->json([]);
        }
        
        $books = Book::where('title', 'LIKE', "%{$query}%")
            ->orWhere('author', 'LIKE', "%{$query}%")
            ->orWhere('synopsis', 'LIKE', "%{$query}%")
            ->limit(20)
            ->get();
        
        return response()->json($books->map(function ($book) {
            return [
                'id' => (string) $book->id,
                'title' => $book->title,
                'author' => $book->author,
                'coverUrl' => $book->cover_url,
                'synopsis' => $book->synopsis,
                'genre' => $book->genre,
                'contentType' => strtoupper($book->content_type),
                'rating' => $book->rating,
                'totalReaders' => $book->total_readers,
                'totalChapters' => $book->total_chapters,
                'created_at' => $book->created_at ? $book->created_at->toIso8601String() : null,
            ];
        }));
    }

    public function show($id)
    {
        $book = Book::with(['chapters', 'queue'])->findOrFail($id);
        
        // Real-time stats
        $currentBorrowers = $book->readers()->where('status', 'READING')->count();
        $queueCount = $book->queue()->where('is_active', false)->count();
        
        return response()->json([
            'id' => (string) $book->id,
            'title' => $book->title,
            'author' => $book->author,
            'author_name' => $book->author, // alias for Android model
            'author_id' => $book->creator_id,
            'coverUrl' => $book->cover_url,
            'cover_url' => $book->cover_url,
            'synopsis' => $book->synopsis ?? '',
            'genre' => $book->genre,
            'tags' => $book->genre ? [$book->genre] : [],
            'contentType' => strtoupper($book->content_type ?? 'BOOK'),
            'status' => strtoupper($book->status ?? 'COMPLETED'),
            'type' => strtoupper($book->content_type ?? 'BOOK'),
            'rating' => (float) ($book->rating ?? 0),
            'review_count' => $book->total_readers ?? 0,
            'totalReaders' => $book->total_readers ?? 0,
            'totalChapters' => $book->chapters->count(),
            // New metadata fields
            'publisher' => $book->publisher ?? 'Tidak diketahui',
            'isbn' => $book->isbn ?? '-',
            'language' => $book->language ?? 'id',
            'file_size' => $book->file_size ?? 0,
            'page_count' => $book->page_count ?? 0,
            'total_copies' => $book->total_copies ?? -1,
            'available_copies' => $book->available_copies ?? -1,
            // Real-time stats
            'current_borrowers' => $currentBorrowers,
            'queue_count' => $queueCount,
            'price' => $book->price ?? 0,
            'created_at' => $book->created_at ? $book->created_at->toIso8601String() : null,
        ]);
    }

    public function chapters($id)
    {
        $book = Book::with('chapters')->findOrFail($id);
        
        return response()->json($book->chapters->map(function ($chapter) {
            return [
                'id' => (string) $chapter->id,
                'content_id' => (string) $chapter->book_id,
                'title' => $chapter->title,
                'sequence_number' => $chapter->chapter_number,
                'chapterNumber' => $chapter->chapter_number,
                'is_locked' => $chapter->is_locked,
                'isLocked' => $chapter->is_locked,
                'coin_price' => $chapter->coin_price ?? 0,
                'coinPrice' => $chapter->coin_price ?? 0,
            ];
        }));
    }

    public function chapter($id)
    {
        $chapter = Chapter::findOrFail($id);
        
        return response()->json([
            'id' => (string) $chapter->id,
            'bookId' => (string) $chapter->book_id,
            'title' => $chapter->title,
            'content' => $chapter->content,
            'chapterNumber' => $chapter->chapter_number,
            'isLocked' => $chapter->is_locked,
            'coinPrice' => $chapter->coin_price,
        ]);
    }
}
