<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use App\Models\BedahKaryaSubmission;

class BedahKaryaAdminController extends Controller
{
    public function index(Request $request)
    {
        $status = $request->query('status');
        
        $query = BedahKaryaSubmission::with('user:id,name', 'reviewer:id,name');
        
        if ($status) {
            $query->where('status', $status);
        }

        $submissions = $query->orderBy('created_at', 'desc')->get();
            
        return response()->json([
            'status' => 'success',
            'data' => $submissions
        ]);
    }

    public function show($id)
    {
        $submission = BedahKaryaSubmission::with('user:id,name', 'reviewer:id,name')->findOrFail($id);

        return response()->json([
            'status' => 'success',
            'data' => $submission
        ]);
    }

    public function updateStatus(Request $request, $id)
    {
        $validated = $request->validate([
            'status' => 'required|in:pending,reviewed,approved',
            'feedback' => 'nullable|string',
        ]);

        $submission = BedahKaryaSubmission::findOrFail($id);
        
        $submission->update([
            'status' => $validated['status'],
            'feedback' => $validated['feedback'],
            'reviewer_id' => $request->user()->id
        ]);

        return response()->json([
            'status' => 'success',
            'message' => 'Status naskah berhasil diperbarui',
            'data' => $submission
        ]);
    }
}
