<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\Book;
use App\Models\Chapter;
use App\Models\ContentCategory;

class BookSeeder extends Seeder
{
    public function run(): void
    {
        $books = [
            // === TAUHID & AQIDAH ===
            [
                'title' => 'Kitab Tauhid',
                'author' => 'Syaikh Muhammad bin Abdul Wahhab',
                'publisher' => 'Darul Haq',
                'isbn' => '978-602-8637-01-0',
                'language' => 'id',
                'synopsis' => 'Kitab dasar memahami tauhid dan mengenal syirik. Wajib dibaca setiap Muslim untuk memurnikan ibadah kepada Allah semata.',
                'genre' => 'Aqidah',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => true,
                'rating' => 4.9,
                'total_readers' => 55000,
                'file_size' => 1572864,
                'page_count' => 200,
                'total_copies' => 100,
                'available_copies' => 50,
                'price' => 0,
            ],
            [
                'title' => 'Aqidah Wasithiyah',
                'author' => 'Syaikhul Islam Ibnu Taimiyah',
                'publisher' => 'Pustaka At-Tibyan',
                'isbn' => '978-602-8637-02-7',
                'language' => 'id',
                'synopsis' => 'Penjelasan aqidah Ahlus Sunnah wal Jamaah yang ringkas dan jelas. Diterima oleh para ulama lintas madzhab.',
                'genre' => 'Aqidah',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => false,
                'rating' => 4.9,
                'total_readers' => 42000,
                'file_size' => 1048576,
                'page_count' => 120,
                'total_copies' => 80,
                'available_copies' => 40,
                'price' => 0,
            ],
            [
                'title' => 'Ushuuluts Tsalaatsah (Tiga Landasan Utama)',
                'author' => 'Syaikh Muhammad bin Abdul Wahhab',
                'publisher' => 'Darul Haq',
                'isbn' => '978-602-8637-03-4',
                'language' => 'id',
                'synopsis' => 'Tiga pertanyaan kubur: Siapa Rabbmu? Apa agamamu? Siapa Nabimu? Pelajari jawabannya di sini.',
                'genre' => 'Aqidah',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => true,
                'rating' => 4.9,
                'total_readers' => 48000,
                'file_size' => 786432,
                'page_count' => 80,
                'total_copies' => 90,
                'available_copies' => 45,
                'price' => 0,
            ],
            [
                'title' => 'Qowaidul Arba (Empat Kaidah)',
                'author' => 'Syaikh Muhammad bin Abdul Wahhab',
                'publisher' => 'Pustaka As-Sunnah',
                'isbn' => '978-602-8637-04-1',
                'language' => 'id',
                'synopsis' => 'Empat kaidah penting untuk memahami tauhid dan membedakannya dari kesyirikan.',
                'genre' => 'Aqidah',
                'status' => 'published',
                'is_featured' => false,
                'is_trending' => false,
                'rating' => 4.8,
                'total_readers' => 28000,
                'file_size' => 524288,
                'page_count' => 60,
                'total_copies' => 70,
                'available_copies' => 35,
                'price' => 0,
            ],

            // === HADITS ===
            [
                'title' => 'Riyadhus Shalihin',
                'author' => 'Imam An-Nawawi',
                'publisher' => 'Pustaka As-Sunnah',
                'isbn' => '978-602-8637-05-8',
                'language' => 'id',
                'synopsis' => 'Kumpulan hadits-hadits shahih tentang akhlak dan adab. Disyarah oleh Syaikh Al-Utsaimin.',
                'genre' => 'Hadits',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => true,
                'rating' => 4.9,
                'total_readers' => 62000,
                'file_size' => 3145728,
                'page_count' => 600,
                'total_copies' => 100,
                'available_copies' => 50,
                'price' => 0,
            ],
            [
                'title' => 'Arba\'in An-Nawawi (40 Hadits)',
                'author' => 'Imam An-Nawawi',
                'publisher' => 'Darul Haq',
                'isbn' => '978-602-8637-06-5',
                'language' => 'id',
                'synopsis' => '40 hadits pokok yang mencakup prinsip-prinsip agama Islam. Syarah oleh Syaikh Ibnu Utsaimin.',
                'genre' => 'Hadits',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => true,
                'rating' => 4.9,
                'total_readers' => 58000,
                'file_size' => 1572864,
                'page_count' => 180,
                'total_copies' => 95,
                'available_copies' => 48,
                'price' => 0,
            ],
            [
                'title' => 'Bulughul Maram',
                'author' => 'Al-Hafizh Ibnu Hajar Al-Asqalani',
                'publisher' => 'Pustaka As-Sunnah',
                'isbn' => '978-602-8637-07-2',
                'language' => 'id',
                'synopsis' => 'Kumpulan hadits-hadits hukum (ahkam) dengan takhrij dan derajat yang jelas.',
                'genre' => 'Hadits',
                'status' => 'published',
                'is_featured' => false,
                'is_trending' => false,
                'rating' => 4.8,
                'total_readers' => 35000,
                'file_size' => 2621440,
                'page_count' => 480,
                'total_copies' => 75,
                'available_copies' => 38,
                'price' => 0,
            ],

            // === FIQIH ===
            [
                'title' => 'Minhajul Muslim',
                'author' => 'Syaikh Abu Bakar Al-Jazairi',
                'publisher' => 'Darul Haq',
                'isbn' => '978-602-8637-08-9',
                'language' => 'id',
                'synopsis' => 'Panduan lengkap Muslim dalam aqidah, ibadah, akhlak, dan muamalah. Mudah dipahami.',
                'genre' => 'Fiqih',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => true,
                'rating' => 4.9,
                'total_readers' => 52000,
                'file_size' => 3670016,
                'page_count' => 650,
                'total_copies' => 85,
                'available_copies' => 42,
                'price' => 0,
            ],
            [
                'title' => 'Shifat Shalat Nabi ﷺ',
                'author' => 'Syaikh Muhammad Nashiruddin Al-Albani',
                'publisher' => 'Pustaka Ibnu Katsir',
                'isbn' => '978-602-8637-09-6',
                'language' => 'id',
                'synopsis' => 'Tata cara shalat Nabi ﷺ berdasarkan hadits-hadits shahih. Dari takbir sampai salam.',
                'genre' => 'Fiqih',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => true,
                'rating' => 4.9,
                'total_readers' => 65000,
                'file_size' => 2097152,
                'page_count' => 320,
                'total_copies' => 100,
                'available_copies' => 50,
                'price' => 0,
            ],
            [
                'title' => 'Shahih Fiqih Sunnah',
                'author' => 'Syaikh Abu Malik Kamal',
                'publisher' => 'Pustaka At-Tazkia',
                'isbn' => '978-602-8637-10-2',
                'language' => 'id',
                'synopsis' => 'Ensiklopedi fiqih lengkap berdasarkan dalil shahih. Ditahqiq Syaikh Al-Albani dan ulama lainnya.',
                'genre' => 'Fiqih',
                'status' => 'published',
                'is_featured' => false,
                'is_trending' => false,
                'rating' => 4.8,
                'total_readers' => 38000,
                'file_size' => 4194304,
                'page_count' => 720,
                'total_copies' => 70,
                'available_copies' => 35,
                'price' => 0,
            ],

            // === TAFSIR ===
            [
                'title' => 'Tafsir As-Sa\'di',
                'author' => 'Syaikh Abdurrahman As-Sa\'di',
                'publisher' => 'Darul Haq',
                'isbn' => '978-602-8637-11-9',
                'language' => 'id',
                'synopsis' => 'Tafsir ringkas yang mudah dipahami. Fokus pada petunjuk dan hikmah ayat Al-Quran.',
                'genre' => 'Tafsir',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => true,
                'rating' => 4.9,
                'total_readers' => 48000,
                'file_size' => 5242880,
                'page_count' => 800,
                'total_copies' => 80,
                'available_copies' => 40,
                'price' => 0,
            ],
            [
                'title' => 'Tafsir Ibnu Katsir (Ringkasan)',
                'author' => 'Al-Hafizh Ibnu Katsir',
                'publisher' => 'Pustaka Ibnu Katsir',
                'isbn' => '978-602-8637-12-6',
                'language' => 'id',
                'synopsis' => 'Ringkasan tafsir bil ma\'tsur terbaik. Menafsirkan Al-Quran dengan Al-Quran, hadits, dan atsar salaf.',
                'genre' => 'Tafsir',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => false,
                'rating' => 4.9,
                'total_readers' => 42000,
                'file_size' => 4718592,
                'page_count' => 700,
                'total_copies' => 75,
                'available_copies' => 38,
                'price' => 0,
            ],

            // === SIRAH & TARIKH ===
            [
                'title' => 'Sirah Nabawiyah (Ar-Rahiq Al-Makhtum)',
                'author' => 'Syaikh Shafiyyurrahman Al-Mubarakfuri',
                'publisher' => 'Pustaka Al-Kautsar',
                'isbn' => '978-602-8637-13-3',
                'language' => 'id',
                'synopsis' => 'Pemenang lomba sirah se-dunia oleh Rabithah Alam Islami. Kisah Nabi ﷺ dari lahir hingga wafat.',
                'genre' => 'Sirah',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => true,
                'rating' => 4.9,
                'total_readers' => 55000,
                'file_size' => 3670016,
                'page_count' => 580,
                'total_copies' => 90,
                'available_copies' => 45,
                'price' => 0,
            ],

            // === AKHLAK & ADAB ===
            [
                'title' => 'Akhlak Seorang Muslim',
                'author' => 'Syaikh Muhammad Al-Ghazali',
                'publisher' => 'Pustaka Al-Kautsar',
                'isbn' => '978-602-8637-14-0',
                'language' => 'id',
                'synopsis' => 'Panduan akhlak berdasarkan Al-Quran dan Sunnah. Praktis untuk kehidupan sehari-hari.',
                'genre' => 'Akhlak',
                'status' => 'published',
                'is_featured' => false,
                'is_trending' => true,
                'rating' => 4.8,
                'total_readers' => 38000,
                'file_size' => 2097152,
                'page_count' => 320,
                'total_copies' => 70,
                'available_copies' => 35,
                'price' => 0,
            ],

            // === TARBIYAH & NASIHAT ===
            [
                'title' => 'Fawaid (Untaian Hikmah)',
                'author' => 'Ibnul Qayyim Al-Jauziyyah',
                'publisher' => 'Pustaka Imam Syafi\'i',
                'isbn' => '978-602-8637-15-7',
                'language' => 'id',
                'synopsis' => 'Mutiara-mutiara hikmah dari ulama rabbani. Menyentuh hati dan menambah iman.',
                'genre' => 'Nasihat',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => false,
                'rating' => 4.9,
                'total_readers' => 45000,
                'file_size' => 2621440,
                'page_count' => 400,
                'total_copies' => 80,
                'available_copies' => 40,
                'price' => 0,
            ],
            [
                'title' => 'Madarijus Salikin (Ringkasan)',
                'author' => 'Ibnul Qayyim Al-Jauziyyah',
                'publisher' => 'Pustaka Imam Syafi\'i',
                'isbn' => '978-602-8637-16-4',
                'language' => 'id',
                'synopsis' => 'Jalan menuju Allah: tazkiyatun nafs berdasarkan Al-Quran dan Sunnah, bukan tasawuf.',
                'genre' => 'Nasihat',
                'status' => 'published',
                'is_featured' => false,
                'is_trending' => false,
                'rating' => 4.8,
                'total_readers' => 32000,
                'file_size' => 3145728,
                'page_count' => 500,
                'total_copies' => 65,
                'available_copies' => 32,
                'price' => 0,
            ],

            // === WANITA ===
            [
                'title' => 'Jilbab Wanita Muslimah',
                'author' => 'Syaikh Muhammad Nashiruddin Al-Albani',
                'publisher' => 'Pustaka At-Tibyan',
                'isbn' => '978-602-8637-17-1',
                'language' => 'id',
                'synopsis' => 'Dalil-dalil jilbab syar\'i berdasarkan Al-Quran dan hadits shahih. Menepis syubhat.',
                'genre' => 'Wanita',
                'status' => 'published',
                'is_featured' => false,
                'is_trending' => true,
                'rating' => 4.8,
                'total_readers' => 42000,
                'file_size' => 1887436,
                'page_count' => 280,
                'total_copies' => 75,
                'available_copies' => 38,
                'price' => 0,
            ],

            // === DZIKIR & DOA ===
            [
                'title' => 'Hisnul Muslim (Benteng Muslim)',
                'author' => 'Syaikh Sa\'id bin Ali Al-Qahthani',
                'publisher' => 'Pustaka Ibnu Katsir',
                'isbn' => '978-602-8637-18-8',
                'language' => 'id',
                'synopsis' => 'Kumpulan dzikir dan doa harian yang shahih. Wajib dimiliki setiap Muslim.',
                'genre' => 'Dzikir',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => true,
                'rating' => 4.9,
                'total_readers' => 72000,
                'file_size' => 1048576,
                'page_count' => 150,
                'total_copies' => 120,
                'available_copies' => 60,
                'price' => 0,
            ],

            // === ANAK ===
            [
                'title' => 'Aqidah untuk Anak',
                'author' => 'Tim Darul Haq',
                'publisher' => 'Darul Haq',
                'isbn' => '978-602-8637-19-5',
                'language' => 'id',
                'synopsis' => 'Mengenalkan tauhid kepada anak-anak dengan bahasa sederhana dan gambar menarik.',
                'genre' => 'Anak',
                'status' => 'published',
                'is_featured' => true,
                'is_trending' => true,
                'rating' => 4.9,
                'total_readers' => 38000,
                'file_size' => 3670016,
                'page_count' => 100,
                'total_copies' => 100,
                'available_copies' => 50,
                'price' => 0,
            ],
            [
                'title' => 'Kisah 25 Nabi (Versi Shahih)',
                'author' => 'Syaikh Umar Sulaiman Al-Asyqar',
                'publisher' => 'Pustaka Al-Kautsar',
                'isbn' => '978-602-8637-20-1',
                'language' => 'id',
                'synopsis' => 'Kisah para Nabi berdasarkan Al-Quran dan hadits shahih. Tanpa israiliyat yang tidak jelas.',
                'genre' => 'Anak',
                'status' => 'published',
                'is_featured' => false,
                'is_trending' => true,
                'rating' => 4.8,
                'total_readers' => 45000,
                'file_size' => 4194304,
                'page_count' => 200,
                'total_copies' => 90,
                'available_copies' => 45,
                'price' => 0,
            ],
        ];

        // Cache category IDs
        $categories = ContentCategory::pluck('id', 'name')->toArray();

        $genreMapping = [
            'Aqidah' => 'Keagamaan',
            'Hadits' => 'Keagamaan',
            'Fiqih' => 'Keagamaan',
            'Tafsir' => 'Keagamaan',
            'Sirah' => 'Keagamaan',
            'Akhlak' => 'Keagamaan',
            'Nasihat' => 'Keagamaan',
            'Wanita' => 'Keagamaan',
            'Dzikir' => 'Keagamaan',
            'Anak' => 'Pendidikan',
        ];

        foreach ($books as $bookData) {
            $oldGenre = $bookData['genre'];
            $newCategoryName = $genreMapping[$oldGenre] ?? 'Keagamaan';
            
            // Update genre to new category name for DB storage
            $bookData['genre'] = $newCategoryName;
            $bookData['category_id'] = $categories[$newCategoryName] ?? null;

            $book = Book::updateOrCreate(
                ['title' => $bookData['title']],
                $bookData
            );

            if ($bookData['status'] === 'published') {
                // Use oldGenre to get specific chapter titles
                $chapterTitles = $this->getChapterTitles($oldGenre);
                for ($i = 1; $i <= 5; $i++) {
                    Chapter::updateOrCreate(
                        ['book_id' => $book->id, 'chapter_number' => $i],
                        [
                            'title' => $chapterTitles[$i] ?? "Bab $i",
                            'content' => $this->getContent($oldGenre, $i),
                            'is_locked' => false,
                            'coin_price' => 0,
                        ]
                    );
                }
            }
        }
    }

    private function getChapterTitles(string $genre): array
    {
        $titles = [
            'Aqidah' => [
                1 => 'Makna Laa Ilaaha Illallah',
                2 => 'Syarat-Syarat Syahadat',
                3 => 'Pembatal-Pembatal Islam',
                4 => 'Bahaya Syirik',
                5 => 'Wala\' dan Bara\'',
            ],
            'Hadits' => [
                1 => 'Hadits tentang Niat',
                2 => 'Rukun Islam dan Iman',
                3 => 'Halal, Haram, dan Syubhat',
                4 => 'Larangan Bid\'ah',
                5 => 'Nasihat dan Taubat',
            ],
            'Fiqih' => [
                1 => 'Kitab Thaharah',
                2 => 'Kitab Shalat',
                3 => 'Kitab Zakat',
                4 => 'Kitab Puasa',
                5 => 'Kitab Haji',
            ],
            'Tafsir' => [
                1 => 'Tafsir Surah Al-Fatihah',
                2 => 'Tafsir Surah Al-Ikhlas',
                3 => 'Tafsir Surah An-Nas dan Al-Falaq',
                4 => 'Tafsir Ayat Kursi',
                5 => 'Tafsir Ayat-Ayat Tauhid',
            ],
            'Sirah' => [
                1 => 'Kondisi Arab Sebelum Islam',
                2 => 'Kelahiran dan Masa Muda Nabi ﷺ',
                3 => 'Dakwah di Makkah',
                4 => 'Hijrah ke Madinah',
                5 => 'Penyempurnaan Agama',
            ],
            'Akhlak' => [
                1 => 'Ikhlas dalam Beramal',
                2 => 'Jujur dan Amanah',
                3 => 'Sabar dan Syukur',
                4 => 'Birrul Walidain',
                5 => 'Silaturrahim',
            ],
            'Nasihat' => [
                1 => 'Mengenal Hati',
                2 => 'Penyakit Hati',
                3 => 'Obat Hati',
                4 => 'Taubat Nasuha',
                5 => 'Mahabbatullah',
            ],
            'Wanita' => [
                1 => 'Kedudukan Wanita dalam Islam',
                2 => 'Hijab Syar\'i',
                3 => 'Wanita dan Ilmu',
                4 => 'Wanita Shalihah',
                5 => 'Hak dan Kewajiban',
            ],
            'Dzikir' => [
                1 => 'Dzikir Pagi',
                2 => 'Dzikir Petang',
                3 => 'Doa Sehari-hari',
                4 => 'Dzikir Setelah Shalat',
                5 => 'Doa Mustajab',
            ],
            'Anak' => [
                1 => 'Allah Rabbku',
                2 => 'Islam Agamaku',
                3 => 'Muhammad ﷺ Nabiku',
                4 => 'Aku Cinta Shalat',
                5 => 'Akhlak Anak Shalih',
            ],
        ];

        return $titles[$genre] ?? [
            1 => 'Muqaddimah',
            2 => 'Pembahasan Utama',
            3 => 'Dalil-Dalil',
            4 => 'Fawaid',
            5 => 'Penutup',
        ];
    }

    private function getContent(string $genre, int $chapter): string
    {
        $basmalah = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n\n";
        
        $contents = [
            'Aqidah' => "Tauhid adalah hak Allah atas hamba-Nya. Allah berfirman:\n\n\"Dan tidaklah Aku ciptakan jin dan manusia melainkan agar mereka beribadah kepada-Ku.\" (Adz-Dzariyat: 56)\n\nIbadah tidak akan diterima kecuali dengan dua syarat:\n1. Ikhlas untuk Allah semata\n2. Mengikuti Sunnah Rasulullah ﷺ",
            
            'Hadits' => "Dari Umar bin Khaththab رضي الله عنه, Rasulullah ﷺ bersabda:\n\n\"Sesungguhnya setiap amalan tergantung pada niatnya, dan setiap orang akan mendapatkan sesuai apa yang dia niatkan.\" (HR. Bukhari-Muslim)\n\nHadits ini adalah sepertiga ilmu, karena amalan hati, lisan, dan anggota badan kembali pada niat.",
            
            'Fiqih' => "Ibadah yang benar adalah ibadah yang sesuai dengan petunjuk Rasulullah ﷺ.\n\nBeliau bersabda: \"Shalatlah kalian sebagaimana kalian melihat aku shalat.\" (HR. Bukhari)\n\nDan beliau bersabda: \"Ambillah dariku manasik haji kalian.\" (HR. Muslim)\n\nMaka wajib bagi setiap Muslim untuk mempelajari tata cara ibadah yang benar.",
            
            'Tafsir' => "Allah ﷻ berfirman:\n\n\"Segala puji bagi Allah, Rabb semesta alam.\" (Al-Fatihah: 2)\n\nAyat ini mengandung pujian kepada Allah dengan sifat-sifat-Nya yang sempurna. Ar-Rabb bermakna Yang Mencipta, Yang Memiliki, Yang Mengatur, dan Yang Memberi nikmat.\n\nMaka tidak layak ibadah ditujukan kepada selain-Nya.",
            
            'Sirah' => "Rasulullah ﷺ diutus sebagai rahmat bagi seluruh alam.\n\nBeliau lahir di tengah-tengah masyarakat yang penuh kesyirikan, lalu Allah memilihnya untuk menyampaikan risalah tauhid.\n\nDalam setiap fase kehidupan beliau terdapat pelajaran berharga bagi umat Islam hingga hari kiamat.",
            
            'Akhlak' => "Akhlak yang mulia adalah buah dari iman dan ilmu yang benar.\n\nRasulullah ﷺ bersabda: \"Orang mukmin yang paling sempurna imannya adalah yang paling baik akhlaknya.\" (HR. At-Tirmidzi)\n\nAkhlak tidak cukup hanya dengan niat baik, tapi harus sesuai dengan tuntunan syariat.",
            
            'Nasihat' => "Hati adalah raja dari seluruh anggota tubuh.\n\nRasulullah ﷺ bersabda: \"Ketahuilah, di dalam tubuh ada segumpal daging. Jika ia baik, baiklah seluruh tubuh. Jika ia rusak, rusaklah seluruh tubuh. Ketahuilah, ia adalah hati.\" (HR. Bukhari-Muslim)\n\nMaka wajib bagi setiap Muslim menjaga hatinya dari penyakit syubhat dan syahwat.",
            
            'Wanita' => "Wanita Muslimah memiliki kedudukan mulia dalam Islam.\n\nAllah memerintahkan hijab untuk menjaga kehormatan dan kemuliaannya:\n\n\"Hai Nabi, katakanlah kepada istri-istrimu, anak-anak perempuanmu, dan istri-istri orang mukmin, hendaklah mereka mengulurkan jilbabnya ke seluruh tubuh mereka.\" (Al-Ahzab: 59)",
            
            'Dzikir' => "Dzikir adalah obat hati dan benteng dari gangguan setan.\n\nAllah berfirman: \"Ingatlah kepada-Ku, niscaya Aku akan mengingatmu.\" (Al-Baqarah: 152)\n\nDan Rasulullah ﷺ bersabda: \"Perumpamaan orang yang berdzikir kepada Rabbnya dengan yang tidak berdzikir seperti orang hidup dengan orang mati.\" (HR. Bukhari)",
            
            'Anak' => "Hai anak shalih, tahukah kamu siapa yang menciptakanmu?\n\nAllah lah yang menciptakan kamu, langit, bumi, dan seluruh alam semesta. Maka kita harus beribadah kepada Allah saja.\n\nYuk, belajar mengenal Allah melalui nama-nama dan sifat-sifat-Nya yang indah! 😊",
        ];

        return $basmalah . ($contents[$genre] ?? "Wallahu a'lam bishshawab.\n\nSemoga Allah memberikan taufiq kepada kita untuk memahami dan mengamalkan ilmu yang bermanfaat.");
    }
}
