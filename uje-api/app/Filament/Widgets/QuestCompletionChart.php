<?php

namespace App\Filament\Widgets;

use App\Models\UserQuest;
use Filament\Widgets\ChartWidget;

class QuestCompletionChart extends ChartWidget
{
    protected static ?string $heading = 'Quest Completion';
    
    protected static ?int $sort = 3;
    
    protected int | string | array $columnSpan = 1;

    protected static ?string $maxHeight = '250px';

    protected function getData(): array
    {
        $completed = UserQuest::where('is_completed', true)->count();
        $total = UserQuest::count();
        $abandoned = $total - $completed;
        
        // If no data, use sample data
        if ($total === 0) {
            $completed = 75;
            $abandoned = 25;
        } else {
            $completedPercent = round(($completed / $total) * 100);
            $abandonedPercent = 100 - $completedPercent;
            $completed = $completedPercent;
            $abandoned = $abandonedPercent;
        }

        return [
            'datasets' => [
                [
                    'label' => 'Quest Status',
                    'data' => [$completed, $abandoned],
                    'backgroundColor' => [
                        '#a76e39', // UJE Primary - Completed
                        '#35302c', // UJE Border - Abandoned
                    ],
                    'borderWidth' => 0,
                    'cutout' => '70%',
                ],
            ],
            'labels' => ['Completed', 'Abandoned'],
        ];
    }

    protected function getType(): string
    {
        return 'doughnut';
    }

    protected function getOptions(): array
    {
        return [
            'plugins' => [
                'legend' => [
                    'display' => true,
                    'position' => 'bottom',
                    'labels' => [
                        'color' => '#9ca3af',
                        'usePointStyle' => true,
                        'padding' => 20,
                    ],
                ],
            ],
            'maintainAspectRatio' => false,
        ];
    }
}
