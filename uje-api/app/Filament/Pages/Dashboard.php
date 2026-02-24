<?php

namespace App\Filament\Pages;

use App\Filament\Widgets\PendingActionsWidget;
use App\Filament\Widgets\QuestCompletionChart;
use App\Filament\Widgets\ReadingActivityChart;
use App\Filament\Widgets\StatsOverview;
use App\Filament\Widgets\TopBooksTable;
use Filament\Pages\Dashboard as BaseDashboard;

class Dashboard extends BaseDashboard
{
    protected static ?string $navigationIcon = 'heroicon-o-home';

    protected static string $view = 'filament.pages.dashboard';

    public function getWidgets(): array
    {
        return [
            StatsOverview::class,
            ReadingActivityChart::class,
            QuestCompletionChart::class,
            TopBooksTable::class,
            PendingActionsWidget::class,
        ];
    }

    public function getColumns(): int | string | array
    {
        return [
            'default' => 1,
            'sm' => 2,
            'md' => 3,
            'lg' => 3,
            'xl' => 3,
        ];
    }

    protected function getHeaderWidgets(): array
    {
        return [];
    }

    public function getGreeting(): string
    {
        $hour = now()->hour;
        
        if ($hour < 12) {
            return 'Good Morning';
        } elseif ($hour < 17) {
            return 'Good Afternoon';
        } else {
            return 'Good Evening';
        }
    }

    public function getAdminName(): string
    {
        return auth()->user()?->name ?? 'Admin';
    }
}
