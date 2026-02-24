<?php

namespace Database\Seeders;

use App\Models\QuotaPackage;
use Illuminate\Database\Seeder;

class QuotaPackageSeeder extends Seeder
{
    public function run(): void
    {
        $packages = [
            [
                'name' => 'Kuota Pinjam +5',
                'amount' => 5,
                'price' => 25,
                'original_price' => null,
                'is_popular' => false,
                'is_active' => true,
                'sort_order' => 1,
            ],
            [
                'name' => 'Kuota Pinjam +15',
                'amount' => 15,
                'price' => 60,
                'original_price' => 75,
                'is_popular' => true,
                'is_active' => true,
                'sort_order' => 2,
            ],
            [
                'name' => 'Kuota Pinjam +30',
                'amount' => 30,
                'price' => 100,
                'original_price' => 150,
                'is_popular' => false,
                'is_active' => true,
                'sort_order' => 3,
            ],
        ];

        foreach ($packages as $package) {
            QuotaPackage::updateOrCreate(
                ['name' => $package['name']],
                $package
            );
        }
    }
}
