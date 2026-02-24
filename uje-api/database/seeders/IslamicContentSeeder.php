<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\Book;
use App\Models\Chapter;
use App\Models\ContentCategory;

class IslamicContentSeeder extends Seeder
{
    public function run(): void
    {
        $creatorId = 1; // Admin user
        $categories = ContentCategory::pluck('id', 'name')->toArray();

        $genreMapping = [
            'Fiqih' => 'Keagamaan',
            'Tafsir' => 'Keagamaan',
            'Hadits' => 'Keagamaan',
            'Akidah' => 'Keagamaan',
            'Sirah' => 'Keagamaan',
        ];
        
        // Islamic-themed cover images
        $coverImages = [
            'Fiqih' => [
                'https://images.unsplash.com/photo-1609599006353-e629aaabfeae?w=400', // Prayer mat
                'https://images.unsplash.com/photo-1591456983933-0c26f8d07b57?w=400', // Mosque interior
                'https://images.unsplash.com/photo-1564769625688-854519f3cd0e?w=400', // Islamic geometry
            ],
            'Tafsir' => [
                'https://images.unsplash.com/photo-1609599006353-e629aaabfeae?w=400', // Quran
                'https://images.unsplash.com/photo-1585036156171-384164a8c675?w=400', // Open Quran
                'https://images.unsplash.com/photo-1542816417-0983c9c9ad53?w=400', // Light rays
            ],
            'Hadits' => [
                'https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=400', // Islamic calligraphy
                'https://images.unsplash.com/photo-1584551246679-0daf3d275d0f?w=400', // Arabic writing
                'https://images.unsplash.com/photo-1519817650390-64a93db51149?w=400', // Old books
            ],
            'Akidah' => [
                'https://images.unsplash.com/photo-1564769625688-854519f3cd0e?w=400', // Islamic patterns
                'https://images.unsplash.com/photo-1519817914152-22d216bb9170?w=400', // Starry night
                'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400', // Light
            ],
            'Sirah' => [
                'https://images.unsplash.com/photo-1591604466107-ec97de577aff?w=400', // Desert
                'https://images.unsplash.com/photo-1466442929976-97f336a657be?w=400', // Mosque
                'https://images.unsplash.com/photo-1564769625688-854519f3cd0e?w=400', // History
                'https://images.unsplash.com/photo-1542816417-0983c9c9ad53?w=400', // Light
            ],
        ];
        
        $books = [
            // Fiqih
            ['title' => 'Panduan Shalat Lengkap', 'category' => 'Fiqih', 'author' => 'Syaikh Abdul Qadir', 'description' => 'Tata cara shalat sesuai sunnah Rasulullah ﷺ', 'content' => 'Shalat adalah tiang agama. Rasulullah ﷺ bersabda: "Shalat adalah tiang agama, barangsiapa menegakkannya maka ia telah menegakkan agama..."'],
            ['title' => 'Hukum Puasa dan Hikmahnya', 'category' => 'Fiqih', 'author' => 'Ustadz Muhammad Nuzul', 'description' => 'Memahami ibadah puasa secara mendalam', 'content' => 'Puasa Ramadhan adalah salah satu rukun Islam yang wajib dikerjakan oleh setiap muslim yang mampu...'],
            ['title' => 'Zakat: Penyucian Harta', 'category' => 'Fiqih', 'author' => 'Dr. Yusuf Al-Qardhawi', 'description' => 'Panduan lengkap zakat mal dan fitrah', 'content' => 'Allah berfirman: "Ambillah zakat dari sebagian harta mereka, dengan zakat itu kamu membersihkan dan mensucikan mereka..."'],
            
            // Tafsir
            ['title' => 'Tafsir Surah Al-Fatihah', 'category' => 'Tafsir', 'author' => 'Ibnu Katsir', 'description' => 'Memahami makna Ummul Quran', 'content' => 'Al-Fatihah adalah surah yang paling agung dalam Al-Quran. Ia disebut Ummul Kitab karena mencakup semua pokok ajaran Islam...'],
            ['title' => 'Tadabbur Juz Amma', 'category' => 'Tafsir', 'author' => 'Syaikh As-Sadi', 'description' => 'Renungan surah-surah pendek', 'content' => 'Surah-surah dalam Juz Amma memiliki keistimewaan tersendiri. Kebanyakan diturunkan di Makkah dengan tema tauhid yang kuat...'],
            ['title' => 'Kisah-kisah Al-Quran', 'category' => 'Tafsir', 'author' => 'Syaikh Abdurrahman As-Sadi', 'description' => 'Pelajaran dari kisah para Nabi', 'content' => 'Sungguh pada kisah-kisah mereka itu terdapat pengajaran bagi orang-orang yang mempunyai akal...'],
            
            // Hadits
            ['title' => 'Hadits Arbain Nawawi', 'category' => 'Hadits', 'author' => 'Imam An-Nawawi', 'description' => '42 hadits pilihan Imam Nawawi', 'content' => 'Dari Amirul Mukminin Abu Hafs Umar bin Al-Khattab radhiyallahu anhu, ia berkata: Aku mendengar Rasulullah ﷺ bersabda: "Sesungguhnya setiap amalan bergantung pada niatnya..."'],
            ['title' => 'Riyadhus Shalihin', 'category' => 'Hadits', 'author' => 'Imam An-Nawawi', 'description' => 'Kumpulan hadits tentang adab dan akhlak', 'content' => 'Imam An-Nawawi mengumpulkan hadits-hadits shahih yang berkaitan dengan adab, akhlak, dan ibadah dalam kitab yang masyhur ini...'],
            ['title' => 'Bulughul Maram', 'category' => 'Hadits', 'author' => 'Ibnu Hajar Al-Asqalani', 'description' => 'Hadits-hadits ahkam oleh Ibnu Hajar', 'content' => 'Kitab ini menjadi rujukan para ulama dalam mengambil hukum-hukum fiqih berdasarkan dalil-dalil hadits...'],
            
            // Akidah
            ['title' => 'Mengenal Asmaul Husna', 'category' => 'Akidah', 'author' => 'Syaikh Utsaimin', 'description' => '99 nama Allah dan maknanya', 'content' => 'Allah memiliki nama-nama yang baik (Asmaul Husna). Barangsiapa menghafal dan memahaminya, maka ia akan masuk surga...'],
            ['title' => 'Rukun Iman', 'category' => 'Akidah', 'author' => 'Syaikh Shalih Al-Fauzan', 'description' => 'Penjelasan 6 rukun iman', 'content' => 'Iman adalah membenarkan dengan hati, mengucapkan dengan lisan, dan mengamalkan dengan anggota badan...'],
            ['title' => 'Kitab Tauhid', 'category' => 'Akidah', 'author' => 'Syaikh Muhammad bin Abdul Wahhab', 'description' => 'Memahami hakikat tauhid', 'content' => 'Tauhid adalah mengesakan Allah dalam rububiyah, uluhiyah, dan asma wa sifat. Ini adalah pokok ajaran para Rasul...'],
            
            // Sirah
            ['title' => 'Sirah Nabawiyah', 'category' => 'Sirah', 'author' => 'Ibnu Hisyam', 'description' => 'Biografi lengkap Nabi Muhammad ﷺ', 'content' => 'Muhammad bin Abdullah dilahirkan pada tahun Gajah di kota Makkah. Beliau adalah penutup para Nabi dan Rasul...'],
            ['title' => 'Kisah Para Sahabat', 'category' => 'Sirah', 'author' => 'Dr. Raghib As-Sirjani', 'description' => 'Teladan dari generasi terbaik', 'content' => 'Para sahabat adalah generasi terbaik umat ini. Mereka berkorban jiwa dan harta demi menegakkan Islam...'],
            ['title' => 'Perang Badr', 'category' => 'Sirah', 'author' => 'Syaikh Shafiyyur Rahman', 'description' => 'Perang pertama dalam Islam', 'content' => 'Perang Badr terjadi pada 17 Ramadhan tahun 2 Hijriyah. 313 pasukan muslim menghadapi 1000 pasukan Quraisy...'],
            ['title' => 'Fathu Makkah', 'category' => 'Sirah', 'author' => 'Syaikh Shafiyyur Rahman', 'description' => 'Kisah penaklukan Makkah', 'content' => 'Pada tahun 8 Hijriyah, Rasulullah ﷺ bersama 10.000 pasukan memasuki Makkah tanpa pertumpahan darah...'],
        ];
        
        $categoryIndex = [];
        
        foreach ($books as $index => $bookData) {
            $category = $bookData['category'];
            
            // Get cover image for this category
            if (!isset($categoryIndex[$category])) {
                $categoryIndex[$category] = 0;
            }
            $coverIdx = $categoryIndex[$category] % count($coverImages[$category]);
            $coverUrl = $coverImages[$category][$coverIdx];
            $categoryIndex[$category]++;
            
            $newCategoryName = $genreMapping[$category] ?? 'Keagamaan';
            
            $book = Book::create([
                'title' => $bookData['title'],
                'author' => $bookData['author'],
                'synopsis' => $bookData['description'],
                'cover_url' => $coverUrl,
                'creator_id' => $creatorId,
                'genre' => $newCategoryName, // Use new category name
                'category_id' => $categories[$newCategoryName] ?? null,
                'content_type' => 'book',
                'moderation_status' => 'approved',
                'is_featured' => $index < 5, // First 5 are featured
                'is_trending' => $index < 8, // First 8 are trending
                'total_readers' => rand(500, 5000),
                'rating' => round(rand(42, 49) / 10, 1),
            ]);
            
            // Add chapter with content
            Chapter::create([
                'book_id' => $book->id,
                'title' => 'Pendahuluan',
                'content' => $bookData['content'],
                'chapter_number' => 1,
            ]);
        }
        
        $this->command->info('Created ' . count($books) . ' Islamic books with proper covers!');
    }
}

