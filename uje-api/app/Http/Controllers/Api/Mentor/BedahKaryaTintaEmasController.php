<?php

namespace App\Http\Controllers\Api\Mentor;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;

use App\Models\BedahKaryaSubmission;
use Illuminate\Support\Facades\Validator;

class BedahKaryaTintaEmasController extends Controller
{
    /**
     * Get list of submissions for Tinta Emas review
     */
    public function index(Request $request)
    {
        $status = $request->query('status', 'pending');
        
        $submissions = BedahKaryaSubmission::with(['user:id,name,avatar_url', 'reviewer:id,name'])
            ->where('status', $status)
            ->orderBy('created_at', 'desc')
            ->get();
            
        return response()->json([
            'success' => true,
            'data' => $submissions
        ]);
    }

    /**
     * Get single submission details
     */
    public function show($id)
    {
        $submission = BedahKaryaSubmission::with(['user:id,name,avatar_url', 'reviewer:id,name'])
            ->findOrFail($id);
            
        return response()->json([
            'success' => true,
            'data' => $submission
        ]);
    }

    /**
     * Update submission status (minta revisi / setujui)
     */
    public function updateStatus(Request $request, $id)
    {
        $validator = Validator::make($request->all(), [
            'status' => 'required|in:reviewed,approved',
            'feedback' => 'required|string|min:10',
        ]);

        if ($validator->fails()) {
            return response()->json([
                'success' => false,
                'errors' => $validator->errors()
            ], 422);
        }

        $submission = BedahKaryaSubmission::findOrFail($id);
        
        $submission->status = $request->status;
        $submission->feedback = $request->feedback;
        $submission->reviewer_id = auth()->id();
        $submission->save();

        // Optional: Send notification to the author regarding the status change.

        return response()->json([
            'success' => true,
            'message' => 'Status karya berhasil diperbarui.',
            'data' => $submission
        ]);
    }
}
