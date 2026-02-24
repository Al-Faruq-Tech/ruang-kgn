<?php

namespace App\Filament\Resources;

use App\Filament\Resources\UserResource\Pages;
use App\Models\User;
use Filament\Forms;
use Filament\Forms\Form;
use Filament\Resources\Resource;
use Filament\Tables;
use Filament\Tables\Table;

class UserResource extends Resource
{
    protected static ?string $model = User::class;

    protected static ?string $navigationIcon = 'heroicon-o-users';
    
    protected static ?string $navigationGroup = 'User Management';
    
    protected static ?int $navigationSort = 1;

    public static function form(Form $form): Form
    {
        return $form
            ->schema([
                Forms\Components\Section::make('Basic Info')
                    ->schema([
                        Forms\Components\TextInput::make('name')
                            ->required()
                            ->maxLength(255),
                        Forms\Components\TextInput::make('email')
                            ->email()
                            ->required()
                            ->maxLength(255),
                        Forms\Components\TextInput::make('avatar_url')
                            ->label('Avatar URL')
                            ->url()
                            ->maxLength(255),
                        Forms\Components\Textarea::make('bio')
                            ->rows(3)
                            ->columnSpanFull(),
                    ])->columns(2),
                    
                Forms\Components\Section::make('Role & Permissions')
                    ->schema([
                        Forms\Components\Toggle::make('is_creator')
                            ->label('Creator Status')
                            ->helperText('Allow user to publish books'),
                        Forms\Components\Toggle::make('is_admin')
                            ->label('Admin Access')
                            ->helperText('Full admin panel access'),
                    ])->columns(2),
                    
                Forms\Components\Section::make('Economy')
                    ->schema([
                        Forms\Components\TextInput::make('coin_balance')
                            ->label('Coins')
                            ->numeric()
                            ->default(0)
                            ->prefix('💰'),
                        Forms\Components\TextInput::make('point_balance')
                            ->label('Points')
                            ->numeric()
                            ->default(0)
                            ->prefix('⭐'),
                        Forms\Components\TextInput::make('borrow_quota')
                            ->label('Borrow Quota')
                            ->numeric()
                            ->default(5)
                            ->minValue(0)
                            ->prefix('📚'),
                    ])->columns(2),
                    
                Forms\Components\Section::make('Gamification')
                    ->schema([
                        Forms\Components\TextInput::make('current_streak')
                            ->label('Current Streak')
                            ->numeric()
                            ->default(0)
                            ->suffix('days'),
                        Forms\Components\TextInput::make('longest_streak')
                            ->label('Longest Streak')
                            ->numeric()
                            ->default(0)
                            ->suffix('days'),
                        Forms\Components\DatePicker::make('last_activity_date')
                            ->label('Last Active'),
                    ])->columns(3),
            ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                Tables\Columns\ImageColumn::make('avatar_url')
                    ->label('Avatar')
                    ->circular()
                    ->defaultImageUrl(fn ($record) => 'https://ui-avatars.com/api/?name=' . urlencode($record->name)),
                Tables\Columns\TextColumn::make('name')
                    ->searchable()
                    ->sortable(),
                Tables\Columns\TextColumn::make('email')
                    ->searchable()
                    ->copyable(),
                Tables\Columns\IconColumn::make('is_creator')
                    ->label('Creator')
                    ->boolean()
                    ->trueIcon('heroicon-o-check-badge')
                    ->falseIcon('heroicon-o-x-mark'),
                Tables\Columns\IconColumn::make('is_admin')
                    ->label('Admin')
                    ->boolean()
                    ->trueIcon('heroicon-o-shield-check')
                    ->falseIcon('heroicon-o-x-mark'),
                Tables\Columns\TextColumn::make('coin_balance')
                    ->label('Coins')
                    ->numeric()
                    ->sortable()
                    ->badge()
                    ->color('warning'),
                Tables\Columns\TextColumn::make('point_balance')
                    ->label('Points')
                    ->numeric()
                    ->sortable()
                    ->badge()
                    ->color('success'),
                Tables\Columns\TextColumn::make('borrow_quota')
                    ->label('Quota')
                    ->numeric()
                    ->sortable()
                    ->badge(),
                Tables\Columns\TextColumn::make('current_streak')
                    ->label('Streak')
                    ->suffix(' 🔥')
                    ->sortable(),
                Tables\Columns\TextColumn::make('created_at')
                    ->label('Joined')
                    ->dateTime('M j, Y')
                    ->sortable()
                    ->toggleable(isToggledHiddenByDefault: true),
            ])
            ->filters([
                Tables\Filters\TernaryFilter::make('is_creator')
                    ->label('Creators Only'),
                Tables\Filters\TernaryFilter::make('is_admin')
                    ->label('Admins Only'),
            ])
            ->actions([
                Tables\Actions\ViewAction::make(),
                Tables\Actions\EditAction::make(),
            ])
            ->bulkActions([
                Tables\Actions\BulkActionGroup::make([
                    Tables\Actions\DeleteBulkAction::make(),
                ]),
            ]);
    }

    public static function getRelations(): array
    {
        return [];
    }

    public static function getPages(): array
    {
        return [
            'index' => Pages\ListUsers::route('/'),
            'create' => Pages\CreateUser::route('/create'),
            'edit' => Pages\EditUser::route('/{record}/edit'),
        ];
    }
}
