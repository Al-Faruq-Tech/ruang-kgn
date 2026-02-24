<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\Book;
use App\Models\ContentCategory;
use App\Models\ContentModeration;
use App\Models\ContentRating;
use App\Models\ContentReport;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;

class AdminModerationController extends Controller
{
    /**
     * Get moderation queue
     * GET /api/v1/admin/moderation/queue
     */
    public function queue(Request $request): JsonResponse
    {
        $status = $request->get('status', 'pending');
        $type = $request->get('type'); // book, chapter
        
        $query = ContentModeration::with(['moderatable', 'reviewer', 'rating'])
            ->orderByDesc('created_at');
        
        if ($status !== 'all') {
            $query->where('status', $status);
        }
        
        if ($type) {
            $modelClass = match ($type) {
                'book' => \App\Models\Book::class,
                'chapter' => \App\Models\Chapter::class,
                default => null,
            };
            if ($modelClass) {
                $query->where('moderatable_type', $modelClass);
            }
        }
        
        $items = $query->paginate(20);
        
        // Transform for frontend
        $items->getCollection()->transform(function ($item) {
            $content = $item->moderatable;
            return [
                'id' => $item->id,
                'type' => class_basename($item->moderatable_type),
                'content_id' => $item->moderatable_id,
                'title' => $content?->title ?? $content?->chapter_title ?? 'Unknown',
                'preview' => $content?->synopsis ?? $content?->content ?? '',
                'status' => $item->status,
                'ai_score' => $item->ai_score,
                'ai_flags' => $item->ai_flags,
                'rating' => $item->rating?->code,
                'reviewer' => $item->reviewer?->name,
                'reviewed_at' => $item->reviewed_at?->toISOString(),
                'rejection_reason' => $item->rejection_reason,
                'report_count' => $content?->reports()->pending()->count() ?? 0,
                'created_at' => $item->created_at->toISOString(),
            ];
        });
        
        return response()->json($items);
    }

    /**
     * Get moderation stats
     * GET /api/v1/admin/moderation/stats
     */
    public function stats(): JsonResponse
    {
        return response()->json([
            'pending' => ContentModeration::pending()->count(),
            'flagged' => ContentModeration::flagged()->count(),
            'approved_today' => ContentModeration::approved()
                ->whereDate('reviewed_at', today())
                ->count(),
            'rejected_today' => ContentModeration::where('status', 'rejected')
                ->whereDate('reviewed_at', today())
                ->count(),
            'pending_reports' => ContentReport::pending()->count(),
        ]);
    }

    /**
     * Get single moderation item
     * GET /api/v1/admin/moderation/{id}
     */
    public function show(int $id): JsonResponse
    {
        $item = ContentModeration::with(['moderatable', 'reviewer', 'rating'])
            ->findOrFail($id);
        
        $content = $item->moderatable;
        
        return response()->json([
            'id' => $item->id,
            'type' => class_basename($item->moderatable_type),
            'content' => $content,
            'status' => $item->status,
            'ai_score' => $item->ai_score,
            'ai_flags' => $item->ai_flags,
            'rating' => $item->rating,
            'reviewer' => $item->reviewer,
            'reviewed_at' => $item->reviewed_at,
            'rejection_reason' => $item->rejection_reason,
            'reports' => $content?->reports()->with('reporter')->get() ?? [],
            'created_at' => $item->created_at,
        ]);
    }

    /**
     * Approve content
     * POST /api/v1/admin/moderation/{id}/approve
     */
    public function approve(Request $request, int $id): JsonResponse
    {
        $validated = $request->validate([
            'rating_id' => 'nullable|exists:content_ratings,id',
        ]);
        
        $item = ContentModeration::findOrFail($id);
        $item->approve(Auth::user(), $validated['rating_id'] ?? null);
        
        // Also update the book's moderation_status if applicable
        if ($item->moderatable instanceof Book) {
            $item->moderatable->update(['moderation_status' => 'approved']);
            
            // Dispatch broadcast event to creator
            // Assuming moderatable has creator_id or user_id
            $creatorId = $item->moderatable->creator_id ?? $item->moderatable->user_id;

            // Define title
            $title = $item->moderatable->title ?? 'Unknown Content';

            if ($creatorId) {
                event(new \App\Events\StoryReviewed($creatorId, 'approved', $title, 'Karya Anda telah disetujui dan dipublikasikan.'));
                
                // Send Notification to Creator
                $creator = \App\Models\User::find($creatorId);
                if ($creator) {
                    $creator->notify(new \App\Notifications\ContentApprovedNotification($title, 'book', $item->moderatable->id));
                }
            }
        }
        
        return response()->json([
            'message' => 'Konten berhasil disetujui',
            'item' => $item->fresh(),
        ]);
    }

    /**
     * Reject content
     * POST /api/v1/admin/moderation/{id}/reject
     */
    public function reject(Request $request, int $id): JsonResponse
    {
        $validated = $request->validate([
            'reason' => 'required|string|max:1000',
        ]);
        
        $item = ContentModeration::findOrFail($id);
        $item->reject(Auth::user(), $validated['reason']);
        
        // Also update the book's moderation_status if applicable
        if ($item->moderatable instanceof Book) {
            $item->moderatable->update(['moderation_status' => 'rejected']);
            
            // Dispatch broadcast event
            $creatorId = $item->moderatable->creator_id ?? $item->moderatable->user_id;
            $title = $item->moderatable->title ?? 'Unknown Content';
            if ($creatorId) {
                event(new \App\Events\StoryReviewed($creatorId, 'rejected', $title, $validated['reason']));
            }
        }
        
        return response()->json([
            'message' => 'Konten ditolak',
            'item' => $item->fresh(),
        ]);
    }

    /**
     * Get all content reports
     * GET /api/v1/admin/moderation/reports
     */
    public function reports(Request $request): JsonResponse
    {
        $status = $request->get('status', 'pending');
        
        $query = ContentReport::with(['reportable', 'reporter', 'resolver'])
            ->orderByDesc('created_at');
        
        if ($status !== 'all') {
            $query->where('status', $status);
        }
        
        $reports = $query->paginate(20);
        
        $reports->getCollection()->transform(function ($report) {
            return [
                'id' => $report->id,
                'type' => class_basename($report->reportable_type),
                'content_title' => $report->reportable?->title ?? $report->reportable?->content ?? 'Deleted',
                'reason' => $report->reason,
                'reason_label' => $report->reason_label,
                'description' => $report->description,
                'reporter' => $report->reporter?->name,
                'status' => $report->status,
                'resolver' => $report->resolver?->name,
                'resolution_note' => $report->resolution_note,
                'resolved_at' => $report->resolved_at?->toISOString(),
                'created_at' => $report->created_at->toISOString(),
            ];
        });
        
        return response()->json($reports);
    }

    /**
     * Resolve a report
     * POST /api/v1/admin/reports/{id}/resolve
     */
    public function resolveReport(Request $request, int $id): JsonResponse
    {
        $validated = $request->validate([
            'action' => 'required|in:resolve,dismiss',
            'note' => 'required|string|max:500',
            'take_action' => 'nullable|boolean',
        ]);
        
        $report = ContentReport::findOrFail($id);
        
        if ($validated['action'] === 'resolve') {
            $report->resolve(Auth::user(), $validated['note'], $validated['take_action'] ?? false);
        } else {
            $report->dismiss(Auth::user(), $validated['note']);
        }
        
        return response()->json([
            'message' => $validated['action'] === 'resolve' ? 'Laporan diselesaikan' : 'Laporan ditolak',
            'report' => $report->fresh(),
        ]);
    }

    /**
     * Get content categories
     * GET /api/v1/admin/moderation/categories
     */
    public function categories(): JsonResponse
    {
        return response()->json([
            'categories' => ContentCategory::active()->orderBy('sort_order')->get(),
        ]);
    }

    /**
     * Get content ratings
     * GET /api/v1/admin/moderation/ratings
     */
    public function ratings(): JsonResponse
    {
        return response()->json([
            'ratings' => ContentRating::all(),
        ]);
    }
}
