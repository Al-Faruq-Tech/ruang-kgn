<?php

namespace App\Filament\Widgets;

use App\Models\Book;
use Filament\Tables;
use Filament\Tables\Table;
use Filament\Widgets\TableWidget as BaseWidget;

class TopBooksTable extends BaseWidget
{
    protected static ?string $heading = 'Top Books This Week';
    
    protected static ?int $sort = 4;
    
    protected int | string | array $columnSpan = 2;

    public function table(Table $table): Table
    {
        return $table
            ->query(
                Book::query()
                    ->orderByDesc('total_readers')
                    ->limit(5)
            )
            ->columns([
                Tables\Columns\ImageColumn::make('cover_url')
                    ->label('')
                    ->width(40)
                    ->height(56)
                    ->defaultImageUrl('https://via.placeholder.com/40x56/1e1914/a76e39?text=📖'),
                Tables\Columns\TextColumn::make('title')
                    ->label('Book Info')
                    ->description(fn (Book $record): string => $record->author)
                    ->searchable(),
                Tables\Columns\TextColumn::make('genre')
                    ->label('Category')
                    ->color('gray'),
                Tables\Columns\TextColumn::make('total_readers')
                    ->label('Reads')
                    ->numeric()
                    ->sortable()
                    ->alignEnd(),
                Tables\Columns\TextColumn::make('status')
                    ->label('Status')
                    ->badge()
                    ->color(fn (string $state): string => match ($state) {
                        'approved' => 'success',
                        'pending' => 'warning',
                        'rejected' => 'danger',
                        default => 'gray',
                    })
                    ->formatStateUsing(fn (string $state): string => match ($state) {
                        'approved' => 'Trending',
                        'pending' => 'New',
                        'rejected' => 'Rejected',
                        default => $state,
                    })
                    ->alignEnd(),
            ])
            ->paginated(false)
            ->headerActions([
                Tables\Actions\Action::make('viewAll')
                    ->label('View All')
                    ->url(route('filament.admin.resources.books.index'))
                    ->color('primary')
                    ->link(),
            ]);
    }
}
