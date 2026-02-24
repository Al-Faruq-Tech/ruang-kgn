<?php

namespace Database\Seeders;

use Illuminate\Database\Console\Seeds\WithoutModelEvents;
use Illuminate\Database\Seeder;
use App\Models\User;
use App\Models\FeedPost;

class FeedSeeder extends Seeder
{
    public function run(): void
    {
        $users = User::all();

        if ($users->isEmpty()) {
            return;
        }

        $posts = [
            [
                'content' => 'Baru saja menyelesaikan membaca cerita "Menembus Batas". Sangat inspiratif dan memberikan sudut pandang baru!',
                'type' => 'review',
                'likes' => 15,
                'comments' => 3
            ],
            [
                'content' => 'Alhamdulillah, hari ini berhasil mempertahankan streak membaca 7 hari berturut-turut. Konsistensi adalah kuncinya!',
                'type' => 'achievement',
                'likes' => 24,
                'comments' => 5
            ],
            [
                'content' => 'Adakah rekomendasi buku fiksi sejarah Islam yang bagus untuk dibaca akhir pekan ini? Mohon sarannya ya teman-teman.',
                'type' => 'text',
                'likes' => 8,
                'comments' => 12
            ],
            [
                'content' => 'Bab 4 dari buku "Sejarah Kopi" benar-benar membuka mata saya tentang perjalanan panjang secangkir kopi.',
                'type' => 'reading_update',
                'likes' => 11,
                'comments' => 2
            ],
            [
                'content' => 'Terima kasih Ustadz Ahmad atas pemaparan materi bedah karya semalam. Sangat bermanfaat untuk menulis cerpen reliji.',
                'type' => 'text',
                'likes' => 32,
                'comments' => 0
            ],
            [
                'content' => 'Review singkat "Laskar Pelangi" - Karya legendaris yang tidak pernah membosankan untuk dibaca ulang.',
                'type' => 'review',
                'likes' => 45,
                'comments' => 8
            ],
            [
                'content' => 'Sedang menyusun outline untuk lomba menulis cerpen bulan depan. Bismillah, semoga lancar.',
                'type' => 'text',
                'likes' => 18,
                'comments' => 4
            ],
        ];

        foreach ($posts as $postData) {
            $user = $users->random();
            
            FeedPost::create([
                'user_id' => $user->id,
                'content' => $postData['content'],
                'type' => $postData['type'],
                'likes_count' => $postData['likes'],
                'comments_count' => $postData['comments'],
                'created_at' => now()->subHours(rand(1, 48))
            ]);
        }
    }
}
