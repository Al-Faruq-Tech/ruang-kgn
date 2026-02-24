<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\User;
use Illuminate\Support\Facades\Hash;

class AdminSeeder extends Seeder
{
    public function run(): void
    {
        // Create default admin user
        User::updateOrCreate(
            ['email' => 'admin@ruangkgn.id'],
            [
                'name' => 'Admin Ruang KGN',
                'password' => Hash::make('admin123'),
                'is_admin' => true,
                'is_creator' => true,
                'coin_balance' => 9999,
                'point_balance' => 9999,
                'email_verified_at' => now(),
            ]
        );

        // Create sample reader users
        $readers = [
            ['name' => 'Sarah Jenkins', 'email' => 'sarah.j@example.com', 'current_streak' => 12],
            ['name' => 'Michael Chen', 'email' => 'm.chen88@example.com', 'current_streak' => 5],
            ['name' => 'Emily Zhang', 'email' => 'e.zhang@example.com', 'current_streak' => 45],
            ['name' => 'James Wilson', 'email' => 'james.w@example.com', 'current_streak' => 3],
            ['name' => 'Lisa Wang', 'email' => 'lisa.w@example.com', 'current_streak' => 0],
        ];

        foreach ($readers as $reader) {
            User::updateOrCreate(
                ['email' => $reader['email']],
                [
                    'name' => $reader['name'],
                    'password' => Hash::make('password123'),
                    'is_admin' => false,
                    'is_creator' => false,
                    'coin_balance' => rand(100, 5000),
                    'point_balance' => rand(50, 2000),
                    'current_streak' => $reader['current_streak'],
                    'longest_streak' => max($reader['current_streak'], rand(10, 60)),
                    'email_verified_at' => now(),
                ]
            );
        }

        // Create sample creator user
        User::updateOrCreate(
            ['email' => 'creator@example.com'],
            [
                'name' => 'John Author',
                'password' => Hash::make('password123'),
                'is_admin' => false,
                'is_creator' => true,
                'bio' => 'Passionate writer and coffee enthusiast.',
                'coin_balance' => 12500,
                'point_balance' => 3400,
                'current_streak' => 30,
                'longest_streak' => 90,
                'email_verified_at' => now(),
            ]
        );
    }
}
