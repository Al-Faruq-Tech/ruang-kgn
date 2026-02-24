<?php

namespace Database\Seeders;

use App\Models\User;
use App\Models\Book;
use App\Models\Chapter;
use App\Models\Quest;
use App\Models\Achievement;
use App\Models\CoinPackage;
use App\Models\Reward;
use App\Models\Transaction;
use App\Models\UserLibrary;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;
use Carbon\Carbon;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        // Create demo user
        $user = User::firstOrCreate(
            ['email' => 'demo@ruangkgn.id'],
            [
                'name' => 'Demo User',
                'password' => Hash::make('password'),
                'is_creator' => true,
                'point_balance' => 1250,
                'coin_balance' => 450,
                'current_streak' => 7,
                'longest_streak' => 14,
            ]
        );

        // Create admin user
        User::firstOrCreate(
            ['email' => 'admin@ruangkgn.id'],
            [
                'name' => 'Admin Ruang KGN',
                'password' => Hash::make('admin123'),
                'is_admin' => true,
                'is_creator' => true,
                'point_balance' => 9999,
                'coin_balance' => 9999,
                'current_streak' => 365,
                'longest_streak' => 365,
            ]
        );

        // Create additional users for rich data
        $additionalUsers = [
            ['name' => 'Budi Santoso', 'email' => 'budi@test.com', 'point_balance' => 850, 'coin_balance' => 120, 'current_streak' => 5],
            ['name' => 'Siti Rahayu', 'email' => 'siti@test.com', 'point_balance' => 1500, 'coin_balance' => 300, 'current_streak' => 12],
            ['name' => 'Agus Pratama', 'email' => 'agus@test.com', 'point_balance' => 620, 'coin_balance' => 80, 'current_streak' => 3],
            ['name' => 'Dewi Lestari', 'email' => 'dewi@test.com', 'point_balance' => 2100, 'coin_balance' => 450, 'current_streak' => 21, 'is_creator' => true],
            ['name' => 'Rudi Hermawan', 'email' => 'rudi@test.com', 'point_balance' => 480, 'coin_balance' => 50, 'current_streak' => 2],
            ['name' => 'Putri Handayani', 'email' => 'putri@test.com', 'point_balance' => 1890, 'coin_balance' => 280, 'current_streak' => 15],
            ['name' => 'Andi Wijaya', 'email' => 'andi@test.com', 'point_balance' => 750, 'coin_balance' => 100, 'current_streak' => 8],
            ['name' => 'Maya Sari', 'email' => 'maya@test.com', 'point_balance' => 1100, 'coin_balance' => 180, 'current_streak' => 10, 'is_creator' => true],
        ];

        foreach ($additionalUsers as $userData) {
            User::firstOrCreate(
                ['email' => $userData['email']],
                array_merge($userData, ['password' => Hash::make('password123'), 'longest_streak' => $userData['current_streak'] + 5])
            );
        }

        // Create sample books
        $books = [
            [
                'title' => 'Filosofi Kopi',
                'author' => 'Dee Lestari',
                'cover_url' => 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400',
                'synopsis' => 'Sebuah perjalanan mencari makna hidup melalui secangkir kopi.',
                'genre' => 'Fiksi',
                'content_type' => 'book',
                'rating' => 4.8,
                'total_readers' => 15420,
                'is_featured' => true,
                'is_trending' => true,
                'status' => 'published',
            ],
            [
                'title' => 'Laskar Pelangi',
                'author' => 'Andrea Hirata',
                'cover_url' => 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400',
                'synopsis' => 'Kisah inspiratif anak-anak Belitung yang berjuang untuk pendidikan.',
                'genre' => 'Fiksi',
                'content_type' => 'book',
                'rating' => 4.9,
                'total_readers' => 45000,
                'is_featured' => true,
                'is_trending' => true,
                'status' => 'published',
            ],
            [
                'title' => 'Bumi Manusia',
                'author' => 'Pramoedya Ananta Toer',
                'cover_url' => 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400',
                'synopsis' => 'Novel sejarah tentang perjuangan melawan kolonialisme.',
                'genre' => 'Sejarah',
                'content_type' => 'book',
                'rating' => 4.7,
                'total_readers' => 32000,
                'is_featured' => false,
                'is_trending' => true,
                'status' => 'published',
            ],
            [
                'title' => 'Perahu Kertas',
                'author' => 'Dee Lestari',
                'cover_url' => 'https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=400',
                'synopsis' => 'Kisah cinta dan impian dua anak muda.',
                'genre' => 'Romansa',
                'content_type' => 'serial',
                'rating' => 4.5,
                'total_readers' => 18000,
                'is_featured' => true,
                'status' => 'published',
            ],
            [
                'title' => 'Cara Membuat Kopi yang Sempurna',
                'author' => 'Barista Indonesia',
                'cover_url' => 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=400',
                'synopsis' => 'Panduan lengkap membuat kopi nikmat di rumah.',
                'genre' => 'Tutorial',
                'content_type' => 'article',
                'rating' => 4.3,
                'total_readers' => 5000,
                'status' => 'published',
            ],
            [
                'title' => 'Negeri 5 Menara',
                'author' => 'Ahmad Fuadi',
                'cover_url' => 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400',
                'synopsis' => 'Kisah inspiratif tentang persahabatan dan mimpi di pondok pesantren.',
                'genre' => 'Fiksi',
                'content_type' => 'book',
                'rating' => 4.6,
                'total_readers' => 22000,
                'is_featured' => true,
                'status' => 'published',
            ],
            [
                'title' => 'Ayat-Ayat Cinta',
                'author' => 'Habiburrahman El Shirazy',
                'cover_url' => 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400',
                'synopsis' => 'Novel romantis religius tentang cinta dan pengorbanan.',
                'genre' => 'Romansa',
                'content_type' => 'book',
                'rating' => 4.7,
                'total_readers' => 28000,
                'is_trending' => true,
                'status' => 'published',
            ],
            [
                'title' => 'Dilan 1990',
                'author' => 'Pidi Baiq',
                'cover_url' => 'https://images.unsplash.com/photo-1519682337058-a94d519337bc?w=400',
                'synopsis' => 'Kisah cinta remaja di era 90-an yang menyentuh hati.',
                'genre' => 'Romansa',
                'content_type' => 'serial',
                'rating' => 4.4,
                'total_readers' => 35000,
                'is_featured' => true,
                'is_trending' => true,
                'status' => 'published',
            ],
            [
                'title' => 'Tips Produktivitas Membaca',
                'author' => 'Tim Ruang KGN',
                'cover_url' => 'https://images.unsplash.com/photo-1456513080510-7bf3a84b82f8?w=400',
                'synopsis' => 'Cara meningkatkan kualitas dan kuantitas membaca.',
                'genre' => 'Self-Help',
                'content_type' => 'article',
                'rating' => 4.2,
                'total_readers' => 3500,
                'status' => 'published',
            ],
            [
                'title' => 'Supernova: Ksatria, Puteri, dan Bintang Jatuh',
                'author' => 'Dee Lestari',
                'cover_url' => 'https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=400',
                'synopsis' => 'Novel fiksi ilmiah yang memadukan sains dan spiritualitas.',
                'genre' => 'Sci-Fi',
                'content_type' => 'book',
                'rating' => 4.8,
                'total_readers' => 19000,
                'is_featured' => true,
                'status' => 'published',
            ],
        ];

        foreach ($books as $bookData) {
            $book = Book::firstOrCreate(['title' => $bookData['title']], $bookData);
            
            // Create sample chapters
            for ($i = 1; $i <= 5; $i++) {
                Chapter::firstOrCreate(
                    ['book_id' => $book->id, 'chapter_number' => $i],
                    [
                        'title' => "Bab $i",
                        'content' => "Ini adalah konten dari bab $i untuk buku {$book->title}. Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.",
                        'is_locked' => $i > 2,
                        'coin_price' => $i > 2 ? 5 : 0,
                    ]
                );
            }
        }

        // Create quests
        $quests = [
            ['title' => 'Baca 1 Artikel', 'description' => 'Baca minimal 1 artikel hari ini', 'reward' => 10, 'reward_type' => 'points', 'target' => 1, 'quest_type' => 'daily', 'action_type' => 'read_article'],
            ['title' => 'Baca 30 Menit', 'description' => 'Baca selama 30 menit hari ini', 'reward' => 25, 'reward_type' => 'points', 'target' => 30, 'quest_type' => 'daily', 'action_type' => 'read_minutes'],
            ['title' => 'Bagikan Kutipan', 'description' => 'Bagikan 1 kutipan ke komunitas', 'reward' => 15, 'reward_type' => 'points', 'target' => 1, 'quest_type' => 'daily', 'action_type' => 'share_quote'],
            ['title' => 'Pecinta Kopi', 'description' => 'Selesaikan 3 buku bergenre kopi', 'reward' => 100, 'reward_type' => 'points', 'target' => 3, 'quest_type' => 'weekly', 'action_type' => 'complete_books'],
            ['title' => 'Baca 5 Bab', 'description' => 'Selesaikan membaca 5 bab dari buku apapun', 'reward' => 30, 'reward_type' => 'points', 'target' => 5, 'quest_type' => 'daily', 'action_type' => 'read_chapters'],
            ['title' => 'Kolektor Mingguan', 'description' => 'Tambahkan 3 buku ke library', 'reward' => 50, 'reward_type' => 'coins', 'target' => 3, 'quest_type' => 'weekly', 'action_type' => 'add_to_library'],
        ];

        foreach ($quests as $questData) {
            Quest::firstOrCreate(['title' => $questData['title']], $questData);
        }

        // Create achievements
        $achievements = [
            ['title' => 'Pembaca Pemula', 'description' => 'Selesaikan 1 buku pertama', 'icon_name' => 'book', 'target' => 1, 'achievement_type' => 'books_read'],
            ['title' => 'Kutu Buku', 'description' => 'Selesaikan 10 buku', 'icon_name' => 'library', 'target' => 10, 'achievement_type' => 'books_read'],
            ['title' => 'Pecandu Kopi', 'description' => 'Baca 100 jam total', 'icon_name' => 'coffee', 'target' => 6000, 'achievement_type' => 'reading_minutes'],
            ['title' => 'Influencer', 'description' => 'Dapat 100 likes di komunitas', 'icon_name' => 'heart', 'target' => 100, 'achievement_type' => 'likes_received'],
            ['title' => 'Streak Master', 'description' => 'Baca 30 hari berturut-turut', 'icon_name' => 'fire', 'target' => 30, 'achievement_type' => 'streak_days'],
            ['title' => 'Kolektor', 'description' => 'Tambahkan 50 buku ke library', 'icon_name' => 'collections', 'target' => 50, 'achievement_type' => 'library_count'],
        ];

        foreach ($achievements as $achievementData) {
            Achievement::firstOrCreate(['title' => $achievementData['title']], $achievementData);
        }

        // Create coin packages
        $packages = [
            ['name' => 'Starter Pack', 'coins' => 50, 'bonus_coins' => 0, 'price' => 15000, 'is_popular' => false],
            ['name' => 'Value Pack', 'coins' => 100, 'bonus_coins' => 10, 'price' => 25000, 'is_popular' => true],
            ['name' => 'Premium Pack', 'coins' => 250, 'bonus_coins' => 50, 'price' => 50000, 'is_popular' => false],
            ['name' => 'Ultimate Pack', 'coins' => 500, 'bonus_coins' => 150, 'price' => 85000, 'is_popular' => false],
            ['name' => 'Mega Pack', 'coins' => 1000, 'bonus_coins' => 400, 'price' => 150000, 'is_popular' => false],
        ];

        foreach ($packages as $packageData) {
            CoinPackage::firstOrCreate(['name' => $packageData['name']], $packageData);
        }

        // Create rewards
        $rewards = [
            ['name' => 'Diskon 10%', 'description' => 'Diskon 10% untuk pembelian buku', 'point_cost' => 500, 'reward_type' => 'discount', 'stock' => 100],
            ['name' => 'Avatar Eksklusif', 'description' => 'Avatar premium untuk profil', 'point_cost' => 750, 'reward_type' => 'avatar', 'stock' => 50],
            ['name' => 'Buku Gratis', 'description' => 'Akses gratis 1 buku pilihan', 'point_cost' => 2000, 'reward_type' => 'book', 'stock' => 20],
            ['name' => 'Pembeku Streak', 'description' => 'Lindungi streak kamu jika absen 1 hari', 'point_cost' => 200, 'reward_type' => 'streak_freeze', 'stock' => 999],
            ['name' => 'Badge Premium', 'description' => 'Badge eksklusif untuk profil', 'point_cost' => 1000, 'reward_type' => 'badge', 'stock' => 30],
            ['name' => 'Tema Gelap Eksklusif', 'description' => 'Tema tampilan premium', 'point_cost' => 800, 'reward_type' => 'theme', 'stock' => 40],
        ];

        foreach ($rewards as $rewardData) {
            Reward::firstOrCreate(['name' => $rewardData['name']], $rewardData);
        }

        // Create transactions for financial reports
        $users = User::all();
        
        // Create topup transactions (real money purchases - revenue)
        $coinPacks = [
            ['name' => 'Starter Pack', 'price' => 15000],
            ['name' => 'Value Pack', 'price' => 25000],
            ['name' => 'Premium Pack', 'price' => 50000],
            ['name' => 'Ultimate Pack', 'price' => 85000],
            ['name' => 'Mega Pack', 'price' => 150000],
        ];
        
        for ($i = 0; $i < 50; $i++) {
            $randomUser = $users->random();
            $randomPack = $coinPacks[array_rand($coinPacks)];
            $daysAgo = rand(0, 60);
            
            Transaction::create([
                'user_id' => $randomUser->id,
                'type' => 'topup',
                'amount' => $randomPack['price'],
                'currency' => 'IDR',
                'description' => $randomPack['name'],
                'created_at' => Carbon::now()->subDays($daysAgo),
                'updated_at' => Carbon::now()->subDays($daysAgo),
            ]);
        }
        
        // Create coin spending transactions (in-app coin purchases)
        for ($i = 0; $i < 30; $i++) {
            $randomUser = $users->random();
            $randomAmount = [5, 10, 15, 20, 25][array_rand([5, 10, 15, 20, 25])];
            $daysAgo = rand(0, 60);
            
            Transaction::create([
                'user_id' => $randomUser->id,
                'type' => 'purchase',
                'amount' => $randomAmount,
                'currency' => 'coins',
                'description' => 'Chapter Unlock',
                'created_at' => Carbon::now()->subDays($daysAgo),
                'updated_at' => Carbon::now()->subDays($daysAgo),
            ]);
        }

        // Create user library entries
        $allBooks = Book::all();
        foreach ($users->take(5) as $randomUser) {
            foreach ($allBooks->random(3) as $book) {
                UserLibrary::firstOrCreate(
                    ['user_id' => $randomUser->id, 'book_id' => $book->id],
                    [
                        'progress' => rand(10, 100) / 100,
                        'current_chapter' => rand(1, 5),
                        'status' => ['reading', 'queue', 'collection'][array_rand(['reading', 'queue', 'collection'])],
                    ]
                );
            }
        }

        $this->call(CompleteCategorySeeder::class);
        $this->call(ContestSeeder::class);
        $this->call(BedahKaryaSeeder::class);
        $this->call(FeedSeeder::class);
        $this->call(ChatSeeder::class);
    }
}

