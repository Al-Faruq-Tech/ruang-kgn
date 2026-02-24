<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\User;
use App\Models\Book;
use App\Models\Quest;
use App\Models\Transaction;
use App\Models\DonationTransaction;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Carbon\Carbon;

class AdminController extends Controller
{
    /**
     * Get dashboard statistics
     */
    public function stats(Request $request)
    {
        $now = Carbon::now();
        $days = $request->get('days', 30);
        $startDate = $now->copy()->subDays($days);
        $thirtyDaysAgo = $now->copy()->subDays(30);
        $sixtyDaysAgo = $now->copy()->subDays(60);

        // User stats
        $totalUsers = User::count();
        $usersLast30Days = User::where('created_at', '>=', $thirtyDaysAgo)->count();
        $usersPrevious30Days = User::whereBetween('created_at', [$sixtyDaysAgo, $thirtyDaysAgo])->count();
        $userGrowth = $usersPrevious30Days > 0 
            ? round((($usersLast30Days - $usersPrevious30Days) / $usersPrevious30Days) * 100, 1) 
            : 0;

        // Book stats
        $totalBooks = Book::count();
        $booksLast30Days = Book::where('created_at', '>=', $thirtyDaysAgo)->count();

        // Revenue stats (from transactions)
        $totalRevenue = Transaction::where('type', 'topup')->sum('amount');
        $revenueLast30Days = Transaction::where('type', 'topup')
            ->where('created_at', '>=', $thirtyDaysAgo)
            ->sum('amount');
        $revenuePrevious30Days = Transaction::where('type', 'topup')
            ->whereBetween('created_at', [$sixtyDaysAgo, $thirtyDaysAgo])
            ->sum('amount');
        $revenueGrowth = $revenuePrevious30Days > 0 
            ? round((($revenueLast30Days - $revenuePrevious30Days) / $revenuePrevious30Days) * 100, 1) 
            : 0;

        // Active streaks
        $activeStreaks = User::where('current_streak', '>', 0)->count();

        // Donation stats
        $totalDonation = DonationTransaction::where('status', 'success')->sum('amount');
        $donationLast30Days = DonationTransaction::where('status', 'success')
            ->where('created_at', '>=', $thirtyDaysAgo)
            ->sum('amount');
        $donationPrevious30Days = DonationTransaction::where('status', 'success')
            ->whereBetween('created_at', [$sixtyDaysAgo, $thirtyDaysAgo])
            ->sum('amount');
        $donationGrowth = $donationPrevious30Days > 0 
            ? round((($donationLast30Days - $donationPrevious30Days) / $donationPrevious30Days) * 100, 1) 
            : 0;

        // Coins in circulation
        $coinsInCirculation = User::sum('coin_balance');

        // Quest completion rate
        $totalQuestAttempts = DB::table('user_quests')->count();
        $completedQuests = DB::table('user_quests')->where('is_completed', true)->count();
        $questCompletionRate = $totalQuestAttempts > 0 
            ? round(($completedQuests / $totalQuestAttempts) * 100) 
            : 0;

        // Top books this week
        $topBooks = Book::select('books.*')
            ->withCount(['readers as read_count'])
            ->orderByDesc('read_count')
            ->limit(5)
            ->get()
            ->map(function ($book) {
                return [
                    'id' => $book->id,
                    'title' => $book->title,
                    'author' => $book->author,
                    'cover_url' => $book->cover_url,
                    'reads' => $book->read_count ?? 0,
                    'status' => $book->status,
                ];
            });

        // Reading activity (based on days parameter)
        $readingActivity = DB::table('user_library')
            ->select(DB::raw('DATE(created_at) as date'), DB::raw('COUNT(*) as count'))
            ->where('created_at', '>=', $startDate)
            ->groupBy('date')
            ->orderBy('date')
            ->get();



        return response()->json([
            'stats' => [
                'total_users' => $totalUsers,
                'user_growth' => $userGrowth,
                'total_books' => $totalBooks,
                'new_books' => $booksLast30Days,
                'total_revenue' => $totalRevenue,
                'revenue_growth' => $revenueGrowth,
                'active_streaks' => $activeStreaks,
                'coins_in_circulation' => $coinsInCirculation,
                'quest_completion_rate' => $questCompletionRate,
                'total_donation' => $totalDonation,
                'donation_growth' => $donationGrowth,
            ],
            'top_books' => $topBooks,
            'reading_activity' => $readingActivity,
            'pending_actions' => [
                'book_submissions' => \App\Models\ContentModeration::where('status', 'pending')
                    ->where('moderatable_type', \App\Models\Book::class)
                    ->count(),
                'chapter_submissions' => \App\Models\ContentModeration::where('status', 'pending')
                    ->where('moderatable_type', \App\Models\Chapter::class)
                    ->count(),
                'reports' => \App\Models\ContentReport::where('status', 'pending')->count(),
            ],
        ]);
    }

    /**
     * Get revenue report data
     */
    public function revenueReport(Request $request)
    {
        $period = $request->get('period', 'daily');
        $days = $request->get('days', 30);
        $startDate = Carbon::now()->subDays($days);

        // Determine the date format based on period
        $dateFormat = match($period) {
            'weekly' => 'YEARWEEK(created_at)',
            'monthly' => 'DATE_FORMAT(created_at, "%Y-%m")',
            default => 'DATE(created_at)',
        };

        $revenue = Transaction::where('type', 'topup')
            ->where('created_at', '>=', $startDate)
            ->selectRaw("$dateFormat as period, SUM(amount) as total")
            ->groupBy('period')
            ->orderBy('period')
            ->get();

        // Revenue by source (coin pack name)
        $revenueBySource = Transaction::where('type', 'topup')
            ->where('created_at', '>=', $startDate)
            ->selectRaw('description, SUM(amount) as total')
            ->groupBy('description')
            ->get();

        return response()->json([
            'revenue_trend' => $revenue,
            'revenue_by_source' => $revenueBySource,
            'total_revenue' => Transaction::where('type', 'topup')
                ->where('created_at', '>=', $startDate)
                ->sum('amount'),
        ]);
    }
}
