<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use App\Models\DonationCampaign;
use App\Models\DonationTransaction;

class DonationController extends Controller
{
    public function index()
    {
        $campaigns = DonationCampaign::where('status', 'active')
            ->orderBy('created_at', 'desc')
            ->get();
            
        return response()->json([
            'status' => 'success',
            'data' => $campaigns
        ]);
    }

    public function donate(Request $request, $id)
    {
        $validated = $request->validate([
            'amount' => 'required|numeric|min:1000',
        ]);

        $campaign = DonationCampaign::findOrFail($id);
        
        if ($campaign->status !== 'active') {
            return response()->json([
                'status' => 'error',
                'message' => 'Program donasi ini sudah tidak aktif'
            ], 400);
        }

        $transaction = DonationTransaction::create([
            'campaign_id' => $campaign->id,
            'user_id' => $request->user() ? $request->user()->id : null,
            'amount' => $validated['amount'],
            'status' => 'success', // Auto success for UI mockup purposes
        ]);

        // Update campaign totals
        $campaign->increment('current_amount', $validated['amount']);
        $campaign->increment('donors_count');

        return response()->json([
            'status' => 'success',
            'message' => 'Donasi berhasil. Terima kasih!',
            'data' => $transaction
        ], 201);
    }
}
