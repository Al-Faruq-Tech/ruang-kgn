<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use App\Models\DonationCampaign;
use App\Models\DonationTransaction;

class DonationAdminController extends Controller
{
    public function index()
    {
        $campaigns = DonationCampaign::withCount('transactions')
            ->orderBy('created_at', 'desc')
            ->get();
            
        return response()->json([
            'status' => 'success',
            'data' => $campaigns
        ]);
    }

    public function store(Request $request)
    {
        $validated = $request->validate([
            'title' => 'required|string|max:255',
            'description' => 'required|string',
            'target_amount' => 'required|numeric|min:0',
            'end_date' => 'nullable|date|after_or_equal:today',
        ]);

        $campaign = DonationCampaign::create([
            'title' => $validated['title'],
            'description' => $validated['description'],
            'target_amount' => $validated['target_amount'],
            'status' => 'active',
            'end_date' => $validated['end_date'],
        ]);

        return response()->json([
            'status' => 'success',
            'message' => 'Program donasi berhasil dibuat',
            'data' => $campaign
        ], 201);
    }

    public function show($id)
    {
        $campaign = DonationCampaign::with('transactions.user:id,name')->findOrFail($id);

        return response()->json([
            'status' => 'success',
            'data' => $campaign
        ]);
    }

    public function recentTransactions()
    {
        $transactions = DonationTransaction::with('user:id,name', 'campaign:id,title')
            ->orderBy('created_at', 'desc')
            ->limit(20)
            ->get();

        return response()->json([
            'status' => 'success',
            'data' => $transactions
        ]);
    }
}
