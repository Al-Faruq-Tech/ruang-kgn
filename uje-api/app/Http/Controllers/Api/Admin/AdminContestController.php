<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\Contest;
use App\Models\ContestSubmission;
use App\Models\ContestJudge;
use Illuminate\Http\Request;
use Illuminate\Http\JsonResponse;

class AdminContestController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $query = Contest::with(['creator:id,name'])
            ->withCount(['submissions', 'judges']);

        if ($request->status) {
            $query->where('status', $request->status);
        }

        $contests = $query->orderBy('created_at', 'desc')
            ->paginate($request->per_page ?? 15);

        return response()->json([
            'data' => $contests->items(),
            'meta' => [
                'current_page' => $contests->currentPage(),
                'last_page' => $contests->lastPage(),
                'total' => $contests->total(),
            ],
        ]);
    }

    public function show(int $id): JsonResponse
    {
        $contest = Contest::with([
                'creator:id,name',
                'judges.user:id,name,email',
            ])
            ->withCount('submissions')
            ->findOrFail($id);

        return response()->json(['data' => $contest]);
    }

    public function store(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'title' => 'required|string|max:255',
            'description' => 'required|string',
            'theme' => 'nullable|string|max:255',
            'category' => 'required|in:cerpen,puisi,artikel,esai,best_practice',
            'start_date' => 'required|date',
            'end_date' => 'required|date|after:start_date',
            'announcement_date' => 'nullable|date|after:end_date',
            'min_word_count' => 'nullable|integer|min:100',
            'max_word_count' => 'nullable|integer|min:100',
            'rules' => 'nullable|string',
            'prizes' => 'nullable|array',
            'banner_url' => 'nullable|string|url',
            'status' => 'nullable|in:draft,open,judging,completed',
        ]);

        $validated['created_by'] = $request->user()->id;
        $contest = Contest::create($validated);

        return response()->json([
            'message' => 'Lomba berhasil dibuat!',
            'data' => $contest,
        ], 201);
    }

    public function update(Request $request, int $id): JsonResponse
    {
        $contest = Contest::findOrFail($id);

        $validated = $request->validate([
            'title' => 'sometimes|string|max:255',
            'description' => 'sometimes|string',
            'theme' => 'nullable|string|max:255',
            'category' => 'sometimes|in:cerpen,puisi,artikel,esai,best_practice',
            'start_date' => 'sometimes|date',
            'end_date' => 'sometimes|date',
            'announcement_date' => 'nullable|date',
            'min_word_count' => 'nullable|integer|min:100',
            'max_word_count' => 'nullable|integer|min:100',
            'rules' => 'nullable|string',
            'prizes' => 'nullable|array',
            'banner_url' => 'nullable|string',
            'status' => 'nullable|in:draft,open,judging,completed',
        ]);

        $contest->update($validated);

        return response()->json([
            'message' => 'Lomba berhasil diupdate!',
            'data' => $contest->fresh(),
        ]);
    }

    public function destroy(int $id): JsonResponse
    {
        $contest = Contest::findOrFail($id);
        $contest->delete();

        return response()->json(['message' => 'Lomba berhasil dihapus!']);
    }

    public function submissions(int $id): JsonResponse
    {
        $submissions = ContestSubmission::with([
                'user:id,name,email,avatar_url',
                'book:id,title,cover_url',
            ])
            ->where('contest_id', $id)
            ->orderBy('submitted_at', 'desc')
            ->get();

        return response()->json(['data' => $submissions]);
    }

    public function scoreSubmission(Request $request, int $submissionId): JsonResponse
    {
        $validated = $request->validate([
            'score' => 'required|numeric|min:0|max:100',
            'rank' => 'nullable|integer|min:1',
            'status' => 'nullable|in:judging,winner,finalist,participant',
            'judge_notes' => 'nullable|string',
        ]);

        $submission = ContestSubmission::findOrFail($submissionId);
        $submission->update($validated);

        return response()->json([
            'message' => 'Nilai berhasil disimpan!',
            'data' => $submission->fresh(),
        ]);
    }

    public function assignJudge(Request $request, int $contestId): JsonResponse
    {
        $validated = $request->validate([
            'user_id' => 'required|exists:users,id',
        ]);

        ContestJudge::firstOrCreate([
            'contest_id' => $contestId,
            'user_id' => $validated['user_id'],
        ]);

        return response()->json(['message' => 'Juri berhasil ditambahkan!']);
    }

    public function removeJudge(int $contestId, int $userId): JsonResponse
    {
        ContestJudge::where('contest_id', $contestId)
            ->where('user_id', $userId)
            ->delete();

        return response()->json(['message' => 'Juri berhasil dihapus!']);
    }

    public function announceWinners(Request $request, int $id): JsonResponse
    {
        $contest = Contest::findOrFail($id);
        $contest->update(['status' => 'completed']);

        return response()->json(['message' => 'Pemenang berhasil diumumkan!']);
    }
}
