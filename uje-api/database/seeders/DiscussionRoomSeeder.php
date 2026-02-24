<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\DiscussionRoom;

class DiscussionRoomSeeder extends Seeder
{
    public function run(): void
    {
        $rooms = [
            [
                'name' => 'Literasi & Membaca',
                'description' => 'Diskusi seputar buku, artikel, dan tips membangun budaya literasi',
                'icon' => 'menu_book',
                'color' => '#A76E39',
                'sort_order' => 1,
            ],
            [
                'name' => 'Best Practice Mengajar',
                'description' => 'Berbagi pengalaman dan metode mengajar yang efektif',
                'icon' => 'school',
                'color' => '#4CAF50',
                'sort_order' => 2,
            ],
            [
                'name' => 'Curhat Guru',
                'description' => 'Ruang berbagi keluh kesah dan dukungan sesama guru',
                'icon' => 'favorite',
                'color' => '#E91E63',
                'sort_order' => 3,
            ],
            [
                'name' => 'Tips Menulis',
                'description' => 'Diskusi teknik menulis, storytelling, dan publikasi',
                'icon' => 'edit_note',
                'color' => '#2196F3',
                'sort_order' => 4,
            ],
            [
                'name' => 'Ngobrol Santai',
                'description' => 'Obrolan ringan sambil ngopi bersama',
                'icon' => 'coffee',
                'color' => '#795548',
                'sort_order' => 5,
            ],
        ];

        foreach ($rooms as $room) {
            DiscussionRoom::firstOrCreate(
                ['name' => $room['name']],
                $room
            );
        }
    }
}
