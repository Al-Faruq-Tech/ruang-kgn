<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Book;
use App\Models\Chapter;
use App\Models\Comment;
use App\Models\ContentReport;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;

class ContentReportController extends Controller
{
    /**
     * Submit a content report
     * POST /api/v1/reports
     */
    public function store(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'reportable_type' => 'required|in:book,chapter,comment',
            'reportable_id' => 'required|string',
            'reason' => 'required|in:syirik,vulgar,hoax,hate_speech,plagiarism,misleading,other',
            'description' => 'nullable|string|max:1000',
        ]);

        // Map type to model class
        $modelClass = match ($validated['reportable_type']) {
            'book' => Book::class,
            'chapter' => Chapter::class,
            'comment' => Comment::class,
            default => null,
        };

        if (!$modelClass) {
            return response()->json(['message' => 'Invalid reportable type'], 400);
        }

        // Verify content exists
        $content = $modelClass::find($validated['reportable_id']);
        if (!$content) {
            return response()->json(['message' => 'Content not found'], 404);
        }

        // Check if user already reported this content
        $existingReport = ContentReport::where('reportable_type', $modelClass)
            ->where('reportable_id', $validated['reportable_id'])
            ->where('reporter_id', Auth::id())
            ->where('status', 'pending')
            ->first();

        if ($existingReport) {
            return response()->json(['message' => 'Anda sudah melaporkan konten ini'], 409);
        }

        // Create report
        $report = ContentReport::create([
            'reportable_type' => $modelClass,
            'reportable_id' => $validated['reportable_id'],
            'reporter_id' => Auth::id(),
            'reason' => $validated['reason'],
            'description' => $validated['description'],
            'status' => 'pending',
        ]);

        // Auto-flag if 3+ reports
        $reportCount = ContentReport::where('reportable_type', $modelClass)
            ->where('reportable_id', $validated['reportable_id'])
            ->where('status', 'pending')
            ->count();

        if ($reportCount >= 3) {
            // Flag for review
            $moderation = $content->moderation ?? $content->moderation()->create([
                'status' => 'pending',
            ]);
            $moderation->update(['status' => 'flagged']);
        }

        return response()->json([
            'message' => 'Laporan berhasil dikirim. Tim kami akan meninjau konten ini.',
            'report_id' => $report->id,
        ], 201);
    }

    /**
     * Get user's submitted reports
     * GET /api/v1/reports/mine
     */
    public function myReports(Request $request): JsonResponse
    {
        $reports = ContentReport::where('reporter_id', Auth::id())
            ->with('reportable')
            ->orderByDesc('created_at')
            ->paginate(20);

        return response()->json($reports);
    }

    /**
     * Get report reasons (for UI dropdown)
     * GET /api/v1/reports/reasons
     */
    public function reasons(): JsonResponse
    {
        return response()->json([
            'reasons' => [
                ['value' => 'syirik', 'label' => 'Konten Syirik/Bid\'ah'],
                ['value' => 'vulgar', 'label' => 'Konten Vulgar/Dewasa'],
                ['value' => 'hoax', 'label' => 'Hoax/Informasi Palsu'],
                ['value' => 'hate_speech', 'label' => 'Ujaran Kebencian/SARA'],
                ['value' => 'plagiarism', 'label' => 'Plagiarisme'],
                ['value' => 'misleading', 'label' => 'Konten Menyesatkan'],
                ['value' => 'other', 'label' => 'Lainnya'],
            ]
        ]);
    }
}
