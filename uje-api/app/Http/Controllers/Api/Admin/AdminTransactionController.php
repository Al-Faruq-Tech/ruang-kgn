<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\Transaction;
use Illuminate\Http\Request;
use Carbon\Carbon;

class AdminTransactionController extends Controller
{
    /**
     * Get paginated transactions with filters
     */
    public function index(Request $request)
    {
        $query = Transaction::with('user:id,name,email');

        // Search filter
        if ($search = $request->get('search')) {
            $query->where(function ($q) use ($search) {
                $q->where('id', 'like', "%{$search}%")
                  ->orWhere('description', 'like', "%{$search}%")
                  ->orWhereHas('user', function ($q2) use ($search) {
                      $q2->where('name', 'like', "%{$search}%")
                         ->orWhere('email', 'like', "%{$search}%");
                  });
            });
        }

        // Type filter
        if ($type = $request->get('type')) {
            $query->where('type', $type);
        }

        // Currency filter
        if ($currency = $request->get('currency')) {
            $query->where('currency', $currency);
        }

        // Date range
        if ($from = $request->get('from')) {
            $query->where('created_at', '>=', $from);
        }
        if ($to = $request->get('to')) {
            $query->where('created_at', '<=', $to);
        }

        // Sorting
        $sortBy = $request->get('sort_by', 'created_at');
        $sortOrder = $request->get('sort_order', 'desc');
        $query->orderBy($sortBy, $sortOrder);

        $transactions = $query->paginate($request->get('per_page', 20));

        return response()->json([
            'data' => $transactions->items(),
            'meta' => [
                'current_page' => $transactions->currentPage(),
                'last_page' => $transactions->lastPage(),
                'per_page' => $transactions->perPage(),
                'total' => $transactions->total(),
            ],
        ]);
    }

    /**
     * Get single transaction
     */
    public function show(Transaction $transaction)
    {
        $transaction->load('user:id,name,email');

        return response()->json([
            'data' => $transaction,
        ]);
    }

    /**
     * Get transaction statistics
     */
    public function stats(Request $request)
    {
        $days = $request->get('days', 30);
        $startDate = Carbon::now()->subDays($days);

        // Revenue (topup transactions)
        $totalRevenue = Transaction::where('type', 'topup')->sum('amount');
        $revenueInPeriod = Transaction::where('type', 'topup')
            ->where('created_at', '>=', $startDate)
            ->sum('amount');

        // Spending
        $totalSpent = Transaction::where('type', 'spend')->sum('amount');
        $spentInPeriod = Transaction::where('type', 'spend')
            ->where('created_at', '>=', $startDate)
            ->sum('amount');

        // Points distributed and redeemed
        $pointsDistributed = Transaction::where('type', 'earn')
            ->where('currency', 'point')
            ->sum('amount');
        $pointsRedeemed = Transaction::where('type', 'redeem')
            ->where('currency', 'point')
            ->sum('amount');

        // Transaction counts by type
        $countsByType = Transaction::selectRaw('type, COUNT(*) as count')
            ->groupBy('type')
            ->pluck('count', 'type');

        return response()->json([
            'data' => [
                'total_revenue' => $totalRevenue,
                'revenue_in_period' => $revenueInPeriod,
                'total_spent' => $totalSpent,
                'spent_in_period' => $spentInPeriod,
                'points_distributed' => $pointsDistributed,
                'points_redeemed' => $pointsRedeemed,
                'counts_by_type' => $countsByType,
                'period_days' => $days,
            ],
        ]);
    }

    /**
     * Export transactions to CSV
     */
    public function export(Request $request)
    {
        $query = Transaction::with('user:id,name,email');

        // Apply filters
        if ($type = $request->get('type')) {
            $query->where('type', $type);
        }
        if ($from = $request->get('from')) {
            $query->where('created_at', '>=', $from);
        }
        if ($to = $request->get('to')) {
            $query->where('created_at', '<=', $to);
        }

        $transactions = $query->orderBy('created_at', 'desc')->get();

        $csv = "ID,User,Type,Amount,Currency,Description,Date\n";
        foreach ($transactions as $tx) {
            $csv .= "{$tx->id},{$tx->user->name},{$tx->type},{$tx->amount},{$tx->currency},\"{$tx->description}\",{$tx->created_at}\n";
        }

        return response($csv, 200, [
            'Content-Type' => 'text/csv',
            'Content-Disposition' => 'attachment; filename="transactions_export.csv"',
        ]);
    }

    /**
     * Get transaction types
     */
    public function types()
    {
        $types = [
            'topup' => 'Top Up (Purchase)',
            'spend' => 'Spend (Unlock Content)',
            'earn' => 'Earn (Quest Rewards)',
            'redeem' => 'Redeem (Shop)',
            'donation' => 'Donation',
        ];

        return response()->json([
            'data' => $types,
        ]);
    }
}
