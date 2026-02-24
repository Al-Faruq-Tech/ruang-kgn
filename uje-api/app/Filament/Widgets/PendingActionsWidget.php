<?php

namespace App\Filament\Widgets;

use App\Models\Book;
use Filament\Widgets\Widget;
use Illuminate\Support\Collection;

class PendingActionsWidget extends Widget
{
    protected static string $view = 'filament.widgets.pending-actions-widget';
    
    protected static ?int $sort = 5;
    
    protected int | string | array $columnSpan = 1;

    public function getPendingBooks(): Collection
    {
        return Book::where('status', 'pending')
            ->latest()
            ->limit(3)
            ->get();
    }

    public function getPendingCount(): int
    {
        return Book::where('status', 'pending')->count();
    }

    public function approveBook(int $bookId): void
    {
        Book::find($bookId)?->update(['status' => 'approved']);
        $this->dispatch('$refresh');
    }

    public function rejectBook(int $bookId): void
    {
        Book::find($bookId)?->update(['status' => 'rejected']);
        $this->dispatch('$refresh');
    }
}
