<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Contest;
use App\Models\ContestSubmission;
use App\Models\Book;
use Illuminate\Http\Request;
use Illuminate\Http\JsonResponse;

class ContestController extends Controller
{
    /**
     * List all active and upcoming contests
     */
    public function index(): JsonResponse
    {
        $contests = Contest::where('status', '!=', 'draft')
            ->with(['creator:id,name'])
            ->withCount('submissions')
            ->orderBy('end_date', 'asc')
            ->get()
            ->map(function ($contest) {
                return [
                    'id' => $contest->id,
                    'title' => $contest->title,
                    'description' => $contest->description,
                    'theme' => $contest->theme,
                    'category' => $contest->category,
                    'banner_url' => $contest->banner_url,
                    'start_date' => $contest->start_date,
                    'end_date' => $contest->end_date,
                    'status' => $contest->status,
                    'is_open' => $contest->isOpen(),
                    'submissions_count' => $contest->submissions_count,
                    'prizes' => $contest->prizes,
                ];
            });

        return response()->json([
            'data' => $contests,
        ]);
    }

    /**
     * Get contest detail
     */
    public function show(int $id): JsonResponse
    {
        $contest = Contest::with(['creator:id,name,avatar_url'])
            ->withCount('submissions')
            ->findOrFail($id);

        return response()->json([
            'data' => [
                'id' => $contest->id,
                'title' => $contest->title,
                'description' => $contest->description,
                'theme' => $contest->theme,
                'category' => $contest->category,
                'banner_url' => $contest->banner_url,
                'start_date' => $contest->start_date,
                'end_date' => $contest->end_date,
                'announcement_date' => $contest->announcement_date,
                'min_word_count' => $contest->min_word_count,
                'max_word_count' => $contest->max_word_count,
                'rules' => $contest->rules,
                'prizes' => $contest->prizes,
                'status' => $contest->status,
                'is_open' => $contest->isOpen(),
                'submissions_count' => $contest->submissions_count,
                'creator' => $contest->creator,
            ],
        ]);
    }

    /**
     * Submit a book to a contest
     */
    public function submit(Request $request, int $id): JsonResponse
    {
        $request->validate([
            'book_id' => 'required|exists:books,id',
        ]);

        $contest = Contest::findOrFail($id);
        $user = $request->user();

        // Check if contest is open
        if (!$contest->isOpen()) {
            return response()->json([
                'message' => 'Lomba tidak sedang dibuka untuk pendaftaran',
            ], 400);
        }

        // Check if user already submitted
        $existingSubmission = ContestSubmission::where('contest_id', $id)
            ->where('user_id', $user->id)
            ->first();

        if ($existingSubmission) {
            return response()->json([
                'message' => 'Anda sudah mendaftar di lomba ini',
            ], 400);
        }

        // Verify the book belongs to user
        $book = Book::where('id', $request->book_id)
            ->where('author_id', $user->id)
            ->first();

        if (!$book) {
            return response()->json([
                'message' => 'Karya tidak ditemukan atau bukan milik Anda',
            ], 400);
        }

        // Check word count (simplified - just check if book has chapters)
        $totalWords = $book->chapters()->sum('word_count');
        if ($totalWords < $contest->min_word_count) {
            return response()->json([
                'message' => "Karya minimal {$contest->min_word_count} kata. Karya Anda: {$totalWords} kata",
            ], 400);
        }

        if ($contest->max_word_count && $totalWords > $contest->max_word_count) {
            return response()->json([
                'message' => "Karya maksimal {$contest->max_word_count} kata. Karya Anda: {$totalWords} kata",
            ], 400);
        }

        // Create submission
        $submission = ContestSubmission::create([
            'contest_id' => $id,
            'user_id' => $user->id,
            'book_id' => $request->book_id,
            'status' => 'submitted',
            'submitted_at' => now(),
        ]);

        return response()->json([
            'message' => 'Berhasil mendaftar lomba!',
            'data' => [
                'id' => $submission->id,
                'status' => $submission->status,
                'submitted_at' => $submission->submitted_at,
            ],
        ], 201);
    }

    /**
     * Get user's submission for a contest
     */
    public function mySubmission(Request $request, int $id): JsonResponse
    {
        $submission = ContestSubmission::with(['book:id,title,cover_url'])
            ->where('contest_id', $id)
            ->where('user_id', $request->user()->id)
            ->first();

        if (!$submission) {
            return response()->json([
                'data' => null,
            ]);
        }

        return response()->json([
            'data' => [
                'id' => $submission->id,
                'status' => $submission->status,
                'submitted_at' => $submission->submitted_at,
                'score' => $submission->score,
                'rank' => $submission->rank,
                'book' => $submission->book,
            ],
        ]);
    }

    /**
     * Get contest results (after announcement)
     */
    public function results(int $id): JsonResponse
    {
        $contest = Contest::findOrFail($id);

        // Only show results after announcement
        if ($contest->status !== 'completed') {
            return response()->json([
                'message' => 'Hasil belum diumumkan',
            ], 400);
        }

        $winners = ContestSubmission::with([
                'user:id,name,avatar_url',
                'book:id,title,cover_url',
            ])
            ->where('contest_id', $id)
            ->whereIn('status', ['winner', 'finalist'])
            ->orderBy('rank')
            ->get()
            ->map(fn($s) => [
                'rank' => $s->rank,
                'status' => $s->status,
                'score' => $s->score,
                'user' => $s->user,
                'book' => $s->book,
            ]);

        return response()->json([
            'data' => [
                'contest' => [
                    'id' => $contest->id,
                    'title' => $contest->title,
                    'prizes' => $contest->prizes,
                ],
                'winners' => $winners,
            ],
        ]);
    }
}
