<?php

namespace App\Filament\Widgets;

use App\Models\User;
use Filament\Widgets\ChartWidget;
use Illuminate\Support\Carbon;

class ReadingActivityChart extends ChartWidget
{
    protected static ?string $heading = 'Reading Activity';
    
    protected static ?int $sort = 2;
    
    protected int | string | array $columnSpan = 2;

    protected static ?string $maxHeight = '300px';

    public ?string $filter = '30d';

    protected function getFilters(): ?array
    {
        return [
            '7d' => 'Last 7 Days',
            '30d' => 'Last 30 Days',
            '90d' => 'Last 90 Days',
        ];
    }

    protected function getData(): array
    {
        $days = match($this->filter) {
            '7d' => 7,
            '90d' => 90,
            default => 30,
        };

        $labels = [];
        $data = [];

        for ($i = $days - 1; $i >= 0; $i--) {
            $date = Carbon::now()->subDays($i);
            $labels[] = $date->format('M d');
            
            // Simulate reading activity data
            // In production, replace with actual query
            $data[] = rand(50, 150);
        }

        return [
            'datasets' => [
                [
                    'label' => 'Reading Sessions',
                    'data' => $data,
                    'fill' => true,
                    'backgroundColor' => 'rgba(167, 110, 57, 0.2)',
                    'borderColor' => '#a76e39',
                    'tension' => 0.4,
                ],
            ],
            'labels' => $labels,
        ];
    }

    protected function getType(): string
    {
        return 'line';
    }

    protected function getOptions(): array
    {
        return [
            'plugins' => [
                'legend' => [
                    'display' => false,
                ],
            ],
            'scales' => [
                'y' => [
                    'grid' => [
                        'color' => 'rgba(255, 255, 255, 0.05)',
                    ],
                    'ticks' => [
                        'color' => '#6b7280',
                    ],
                ],
                'x' => [
                    'grid' => [
                        'display' => false,
                    ],
                    'ticks' => [
                        'color' => '#6b7280',
                        'maxTicksLimit' => 7,
                    ],
                ],
            ],
        ];
    }
}
