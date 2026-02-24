<?php

namespace App\Filament\Widgets;

use App\Models\Book;
use App\Models\Quest;
use App\Models\Transaction;
use App\Models\User;
use Filament\Widgets\StatsOverviewWidget as BaseWidget;
use Filament\Widgets\StatsOverviewWidget\Stat;

class StatsOverview extends BaseWidget
{
    protected static ?int $sort = 1;
    
    protected int | string | array $columnSpan = 'full';

    protected function getStats(): array
    {
        $totalUsers = User::count();
        $totalBooks = Book::count();
        $activeStreaks = User::where('current_streak', '>', 0)->count();
        $totalRevenue = Transaction::where('type', 'earn')
            ->where('currency', 'coins')
            ->sum('amount');

        return [
            Stat::make('Total Users', number_format($totalUsers))
                ->description('+5% from last month')
                ->descriptionIcon('heroicon-m-arrow-trending-up')
                ->color('primary')
                ->chart([7, 3, 4, 5, 6, 3, 5, 8])
                ->icon('heroicon-o-users'),
            Stat::make('Total Books', number_format($totalBooks))
                ->description('+12 new this week')
                ->descriptionIcon('heroicon-m-arrow-trending-up')
                ->color('info')
                ->chart([3, 5, 4, 6, 7, 8, 9, 12])
                ->icon('heroicon-o-book-open'),
            Stat::make('Total Revenue', '$' . number_format($totalRevenue))
                ->description('+2.4% from last month')
                ->descriptionIcon('heroicon-m-arrow-trending-up')
                ->color('success')
                ->chart([2, 4, 3, 5, 4, 6, 5, 7])
                ->icon('heroicon-o-banknotes'),
            Stat::make('Active Streaks', number_format($activeStreaks))
                ->description('+10% this week')
                ->descriptionIcon('heroicon-m-arrow-trending-up')
                ->color('warning')
                ->chart([5, 6, 5, 7, 8, 7, 9, 10])
                ->icon('heroicon-o-fire'),
        ];
    }
}
