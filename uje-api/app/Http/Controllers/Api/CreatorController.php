<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Book;
use Illuminate\Http\Request;
use App\Models\ContentCategory;
use App\Models\ContentModeration;

class CreatorController extends Controller
{
    public function stats(Request $request)
    {
        $user = $request->user();
        
        // Hanya ustadz/santri terverifikasi yang bisa akses creator features
        if (!$user->is_creator || $user->certification_status !== 'approved') {
            return response()->json([
                'message' => 'Hanya ustadz/santri terverifikasi yang dapat mengakses fitur ini',
                'error_code' => 'VERIFICATION_REQUIRED'
            ], 403);
        }
        
        $books = $user->createdBooks;
        $totalViews = $books->sum('total_readers');
        $totalBooks = $books->count();
        $totalEarnings = $user->transactions()
            ->where('type', 'earn')
            ->where('reference_type', 'creator')
            ->sum('amount');
        
        return response()->json([
            'totalViews' => $totalViews,
            'totalBooks' => $totalBooks,
            'totalEarnings' => (int) $totalEarnings,
            'averageRating' => $books->avg('rating') ?? 0,
        ]);
    }

    public function content(Request $request)
    {
        $user = $request->user();
        
        // Hanya ustadz/santri terverifikasi
        if (!$user->is_creator || $user->certification_status !== 'approved') {
            return response()->json([
                'message' => 'Hanya ustadz/santri terverifikasi yang dapat mengakses fitur ini',
                'error_code' => 'VERIFICATION_REQUIRED'
            ], 403);
        }
        
        $books = $user->createdBooks()->with('chapters')->get();
        
        return response()->json($books->map(function ($book) {
            return [
                'id' => (string) $book->id,
                'title' => $book->title,
                'coverUrl' => $book->cover_url,
                'contentType' => strtoupper($book->content_type),
                'totalChapters' => $book->chapters->count(),
                'totalReaders' => $book->total_readers,
                'rating' => $book->rating,
                'createdAt' => $book->created_at->toIso8601String(),
                'updatedAt' => $book->updated_at->toIso8601String(),
                'moderationStatus' => $book->moderation_status ?? 'pending',
                'rejectionReason' => $book->rejection_reason,
                'totalComments' => $book->reviews()->count(),
            ];
        }));
    }

    public function store(Request $request)
    {
        $user = $request->user();
        
        // Hanya ustadz/santri terverifikasi
        if (!$user->is_creator || $user->certification_status !== 'approved') {
            return response()->json([
                'message' => 'Hanya ustadz/santri terverifikasi yang dapat menulis konten',
                'error_code' => 'VERIFICATION_REQUIRED'
            ], 403);
        }
        
        $request->validate([
            'title' => 'required|string|max:255',
            'synopsis' => 'sometimes|string',
            'genre' => 'sometimes|string',
            'contentType' => 'sometimes|in:book,serial,article,post',
            'coverUrl' => 'sometimes|string',
        ]);
        
        // Restrict article and book (ilmiah) content types to certified creators only
        $contentType = $request->contentType ?? 'serial';
        $ilmiahTypes = ['article', 'book'];
        
        if (in_array($contentType, $ilmiahTypes)) {
            if ($user->creator_type !== 'certified' || $user->certification_status !== 'approved') {
                return response()->json([
                    'message' => 'Konten ilmiah (artikel/buku) hanya bisa dibuat oleh creator bersertifikat',
                    'error_code' => 'CERTIFICATION_REQUIRED'
                ], 403);
            }
        }
        
        // Assign default category since it is required by DB
        $defaultCategory = ContentCategory::where('name', 'Umum')->first() ?? ContentCategory::first();
        
        $book = Book::create([
            'title' => $request->title,
            'author' => $user->name,
            'synopsis' => $request->synopsis,
            'genre' => $request->genre,
            'content_type' => $contentType,
            'cover_url' => $request->coverUrl,
            'creator_id' => $user->id,
            'category_id' => $defaultCategory ? $defaultCategory->id : 1,
            'moderation_status' => 'pending', 
        ]);

        // Create notification for the user
        \App\Models\Notification::create([
            'user_id' => $user->id,
            'notifiable_id' => $user->id,
            'notifiable_type' => get_class($user),
            'title' => 'Karya Sedang Ditinjau',
            'message' => 'Karya Anda "' . $book->title . '" telah berhasil disimpan dan sedang menunggu persetujuan moderator sebelum dipublikasikan.',
            'type' => 'system',
            'is_read' => false,
            'data' => [
                'type' => 'system',
                'title' => 'Karya Sedang Ditinjau',
                'message' => 'Karya Anda "' . $book->title . '" telah berhasil disimpan dan sedang menunggu persetujuan moderator sebelum dipublikasikan.'
            ],
        ]);

        // Dispatch broadcast event for admin
        event(new \App\Events\StoryCreated($book->title, $user->name));

        // Notify Admins
        $admins = \App\Models\User::where('is_admin', true)->get();
        \Illuminate\Support\Facades\Notification::send($admins, new \App\Notifications\ContentSubmittedNotification($book, $user));
        
        // Auto-moderate book using AI service
        $moderationService = app(\App\Services\ContentModerationService::class);
        $moderationService->autoModerateBook($book);
        
        return response()->json([
            'id' => (string) $book->id,
            'title' => $book->title,
        ], 201);
    }

    public function update(Request $request, $id)
    {
        $user = $request->user();
        
        // Hanya ustadz/santri terverifikasi
        if (!$user->is_creator || $user->certification_status !== 'approved') {
            return response()->json([
                'message' => 'Hanya ustadz/santri terverifikasi yang dapat mengakses fitur ini',
                'error_code' => 'VERIFICATION_REQUIRED'
            ], 403);
        }
        
        $book = Book::where('creator_id', $user->id)->findOrFail($id);
        
        $request->validate([
            'title' => 'sometimes|string|max:255',
            'synopsis' => 'sometimes|string',
            'genre' => 'sometimes|string',
            'contentType' => 'sometimes|in:book,serial,article,post',
            'coverUrl' => 'sometimes|string',
            'content' => 'sometimes|string', // For single-chapter content
        ]);
        
        $book->update([
            'title' => $request->title ?? $book->title,
            'synopsis' => $request->synopsis ?? $book->synopsis,
            'genre' => $request->genre ?? $book->genre,
            'content_type' => $request->contentType ?? $book->content_type,
            'cover_url' => $request->coverUrl ?? $book->cover_url,
        ]);
        
        // If content is provided, update or create the first chapter
        if ($request->has('content')) {
            $chapter = $book->chapters()->firstOrCreate(
                ['chapter_number' => 1],
                [
                    'title' => 'Chapter 1',
                    'content' => $request->content,
                    'word_count' => str_word_count($request->content),
                ]
            );
            $chapter->update([
                'content' => $request->content,
                'word_count' => str_word_count($request->content),
            ]);
        }
        
        return response()->json([
            'id' => (string) $book->id,
            'title' => $book->title,
            'message' => 'Content updated successfully',
        ]);
    }

    public function uploadImage(Request $request)
    {
        $request->validate([
            'image' => 'required|image|max:5120', // Max 5MB
        ]);
        
        $user = $request->user();
        
        // Hanya ustadz/santri terverifikasi
        if (!$user->is_creator || $user->certification_status !== 'approved') {
            return response()->json([
                'message' => 'Hanya ustadz/santri terverifikasi yang dapat mengakses fitur ini',
                'error_code' => 'VERIFICATION_REQUIRED'
            ], 403);
        }
        
        $path = $request->file('image')->store('content-images', 'public');
        $url = asset('storage/' . $path);
        
        return response()->json([
            'url' => $url,
            'filename' => basename($path),
        ]);
    }

    public function storeChapter(Request $request, $bookId)
    {
        $user = $request->user();
        
        // Hanya ustadz/santri terverifikasi
        if (!$user->is_creator || $user->certification_status !== 'approved') {
            return response()->json([
                'message' => 'Hanya ustadz/santri terverifikasi yang dapat mengakses fitur ini',
                'error_code' => 'VERIFICATION_REQUIRED'
            ], 403);
        }
        
        $book = Book::where('creator_id', $user->id)->findOrFail($bookId);
        
        $request->validate([
            'title' => 'required|string|max:255',
            'content' => 'required|string',
            'chapterNumber' => 'sometimes|integer|min:1',
            'status' => 'sometimes|in:draft,published',
        ]);
        
        $chapterNumber = $request->chapterNumber ?? ($book->chapters()->max('chapter_number') + 1);
        $status = $request->status ?? 'published'; // Default to published for backward compatibility or ease of use
        
        $chapter = $book->chapters()->create([
            'title' => $request->title,
            'content' => $request->content,
            'chapter_number' => $chapterNumber,
            'word_count' => str_word_count($request->content),
            'status' => $status,
        ]);
        
        return response()->json([
            'id' => (string) $chapter->id,
            'title' => $chapter->title,
            'chapterNumber' => $chapter->chapter_number,
            'status' => $chapter->status,
        ], 201);
    }

    public function updateChapter(Request $request, $bookId, $chapterId)
    {
        $user = $request->user();
        
        // Hanya ustadz/santri terverifikasi
        if (!$user->is_creator || $user->certification_status !== 'approved') {
            return response()->json([
                'message' => 'Hanya ustadz/santri terverifikasi yang dapat mengakses fitur ini',
                'error_code' => 'VERIFICATION_REQUIRED'
            ], 403);
        }
        
        $book = Book::where('creator_id', $user->id)->findOrFail($bookId);
        $chapter = $book->chapters()->findOrFail($chapterId);
        
        $request->validate([
            'title' => 'sometimes|string|max:255',
            'content' => 'sometimes|string',
            'status' => 'sometimes|in:draft,published',
        ]);
        
        $chapter->update([
            'title' => $request->title ?? $chapter->title,
            'content' => $request->content ?? $chapter->content,
            'status' => $request->status ?? $chapter->status,
            'word_count' => $request->has('content') ? str_word_count($request->content) : $chapter->word_count,
        ]);
        
        return response()->json([
            'id' => (string) $chapter->id,
            'title' => $chapter->title,
            'status' => $chapter->status,
            'message' => 'Chapter updated successfully',
        ]);
    }

    public function destroy($id)
    {
        $user = request()->user();

        // Hanya ustadz/santri terverifikasi
        if (!$user->is_creator || $user->certification_status !== 'approved') {
            return response()->json([
                'message' => 'Hanya ustadz/santri terverifikasi yang dapat mengakses fitur ini',
                'error_code' => 'VERIFICATION_REQUIRED'
            ], 403);
        }

        $book = Book::where('creator_id', $user->id)->findOrFail($id);
        
        // Delete cover image if exists (optional, good for cleanup)
        if ($book->cover_url) {
            // Logic to delete file could go here, but for now we focus on DB
            // Storage::disk('public')->delete(str_replace(asset('storage/'), '', $book->cover_url));
        }

        $book->delete();

        return response()->json([
            'message' => 'Karya berhasil dihapus',
        ]);
    }
}
