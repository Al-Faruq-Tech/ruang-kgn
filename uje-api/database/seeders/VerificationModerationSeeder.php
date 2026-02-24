<?php

namespace Database\Seeders;

use App\Models\User;
use App\Models\Book;
use App\Models\Chapter;
use App\Models\ContentModeration;
use App\Models\ContentReport;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;
use Carbon\Carbon;

class VerificationModerationSeeder extends Seeder
{
    public function run(): void
    {
        $this->seedVerificationRequests();
        $this->seedContentModerationQueue();
        $this->seedContentReports();
    }

    /**
     * Create users with pending verification requests (untuk menjadi penulis/ustadz)
     */
    private function seedVerificationRequests(): void
    {
        $verificationUsers = [
            [
                'name' => 'Ustadz Ahmad Fauzi',
                'email' => 'ustadz.ahmad@pesantren.id',
                'is_creator' => true,
                'certification_status' => 'pending',
                'creator_type' => 'free',
                'verification_institution' => 'Pondok Pesantren Darussalam Gontor',
                'verification_background' => 'Lulusan Ma\'had Aly dengan spesialisasi Fiqih Muamalah. Telah mengajar di pesantren selama 8 tahun. Pernah menulis 3 buku tentang fiqih kontemporer yang diterbitkan oleh Penerbit Gema Insani.',
                'verification_specialty' => 'Fiqih Muamalah & Ekonomi Syariah',
                'verification_requested_at' => Carbon::now()->subDays(2),
            ],
            [
                'name' => 'Ustadzah Fatimah Azzahra',
                'email' => 'fatimah.azzahra@gmail.com',
                'is_creator' => true,
                'certification_status' => 'pending',
                'creator_type' => 'free',
                'verification_institution' => 'UIN Syarif Hidayatullah Jakarta',
                'verification_background' => 'S2 Tafsir Hadits dari UIN Jakarta. Aktif mengisi kajian rutin di beberapa majelis taklim. Kolumnis di majalah Alia dan Ummi.',
                'verification_specialty' => 'Tafsir Al-Quran & Kajian Wanita',
                'verification_requested_at' => Carbon::now()->subDays(5),
            ],
            [
                'name' => 'Muhammad Rizki Santri',
                'email' => 'rizki.santri@student.ac.id',
                'is_creator' => true,
                'certification_status' => 'pending',
                'creator_type' => 'free',
                'verification_institution' => 'Pondok Pesantren Lirboyo Kediri',
                'verification_background' => 'Santri tingkat Ulya (akhir) di PP Lirboyo. Aktif menulis artikel keislaman di blog pesantren. Pernah juara 2 Musabaqah Qiraatil Kutub tingkat nasional.',
                'verification_specialty' => 'Nahwu Shorof & Kitab Kuning',
                'verification_requested_at' => Carbon::now()->subDays(1),
            ],
            [
                'name' => 'Habib Hasan Al-Munawwar',
                'email' => 'habib.hasan@majelis.org',
                'is_creator' => true,
                'certification_status' => 'pending',
                'creator_type' => 'free',
                'verification_institution' => 'Majelis Ta\'lim Nurul Musthofa',
                'verification_background' => 'Keturunan Habib dengan silsilah terhubung ke Rasulullah SAW. Aktif berdakwah di Jakarta dan sekitarnya. Memimpin majelis dzikir dan sholawat mingguan.',
                'verification_specialty' => 'Tasawuf & Akhlak',
                'verification_requested_at' => Carbon::now()->subDays(3),
            ],
            [
                'name' => 'Dr. Abdul Rahman, MA',
                'email' => 'abdul.rahman@uii.ac.id',
                'is_creator' => true,
                'certification_status' => 'pending',
                'creator_type' => 'free',
                'verification_institution' => 'Universitas Islam Indonesia',
                'verification_background' => 'Dosen tetap Fakultas Ilmu Agama Islam UII. S3 Islamic Studies dari International Islamic University Malaysia. Penulis 5 buku tentang pemikiran Islam kontemporer.',
                'verification_specialty' => 'Pemikiran Islam & Studi Perbandingan Agama',
                'verification_requested_at' => Carbon::now()->subDays(7),
            ],
            [
                'name' => 'Aisyah Nur Hidayati',
                'email' => 'aisyah.nh@santri.pesantren.id',
                'is_creator' => true,
                'certification_status' => 'pending',
                'creator_type' => 'free',
                'verification_institution' => 'Pondok Pesantren Al-Hikmah Benda',
                'verification_background' => 'Santriwati kelas akhir yang aktif dalam kepenulisan. Admin media sosial pesantren dengan 50K followers. Sering menulis konten dakwah untuk remaja.',
                'verification_specialty' => 'Dakwah Digital & Remaja',
                'verification_requested_at' => Carbon::now()->subHours(12),
            ],
        ];

        foreach ($verificationUsers as $userData) {
            $email = $userData['email'];
            unset($userData['email']);
            User::firstOrCreate(
                ['email' => $email],
                array_merge($userData, [
                    'password' => Hash::make('password123'),
                    'point_balance' => rand(100, 500),
                    'coin_balance' => rand(10, 100),
                    'current_streak' => rand(1, 10),
                    'longest_streak' => rand(10, 30),
                ])
            );
        }

        $this->command->info('Created ' . count($verificationUsers) . ' verification request users');
    }

    /**
     * Create books/chapters with pending moderation
     */
    private function seedContentModerationQueue(): void
    {
        // Get or create creator users
        $creators = User::where('is_creator', true)->take(3)->get();
        if ($creators->isEmpty()) {
            $creators = collect([User::first()]);
        }

        $pendingBooks = [
            [
                'title' => 'Panduan Lengkap Shalat Khusyuk',
                'author' => 'Ustadz Ahmad Fauzi',
                'cover_url' => 'https://images.unsplash.com/photo-1609599006353-e629aaabfeae?w=400',
                'synopsis' => 'Buku panduan praktis untuk mencapai kekhusyukan dalam shalat berdasarkan Al-Quran dan Sunnah.',
                'genre' => 'Fiqih',
                'content_type' => 'book',
                'status' => 'draft',
                'moderation_status' => 'pending',
            ],
            [
                'title' => 'Kisah Sahabat Nabi: Teladan yang Terlupakan',
                'author' => 'Ahmad Maulana',
                'cover_url' => 'https://images.unsplash.com/photo-1585036156171-384164a8c675?w=400',
                'synopsis' => 'Mengulas kisah-kisah inspiratif para sahabat Nabi yang jarang dikenal.',
                'genre' => 'Sirah',
                'content_type' => 'serial',
                'status' => 'draft',
                'moderation_status' => 'pending',
            ],
            [
                'title' => 'Ekonomi Syariah untuk Milenial',
                'author' => 'Dr. Firdaus Economic',
                'cover_url' => 'https://images.unsplash.com/photo-1554224155-6726b3ff858f?w=400',
                'synopsis' => 'Panduan investasi dan keuangan halal untuk generasi muda.',
                'genre' => 'Ekonomi',
                'content_type' => 'book',
                'status' => 'draft',
                'moderation_status' => 'pending',
            ],
            [
                'title' => 'Cerpen Islami: Cinta dalam Diam',
                'author' => 'Rina Wardani',
                'cover_url' => 'https://images.unsplash.com/photo-1474932430478-367dbb6832c1?w=400',
                'synopsis' => 'Kumpulan cerpen yang mengangkat tema cinta dalam koridor syariat Islam.',
                'genre' => 'Cerpen',
                'content_type' => 'serial',
                'status' => 'draft',
                'moderation_status' => 'pending',
            ],
            [
                'title' => 'Rahasia Sukses Bisnis Rasulullah',
                'author' => 'Haji Sulaiman',
                'cover_url' => 'https://images.unsplash.com/photo-1450101499163-c8848c66ca85?w=400',
                'synopsis' => 'Menggali prinsip-prinsip bisnis yang diajarkan Rasulullah SAW.',
                'genre' => 'Bisnis',
                'content_type' => 'book',
                'status' => 'draft',
                'moderation_status' => 'pending',
            ],
        ];

        foreach ($pendingBooks as $index => $bookData) {
            $creator = $creators[$index % $creators->count()];
            $bookData['creator_id'] = $creator->id;
            
            $book = Book::create($bookData);

            // Create moderation record
            ContentModeration::create([
                'moderatable_type' => 'App\\Models\\Book',
                'moderatable_id' => $book->id,
                'status' => 'pending',
                'ai_score' => rand(70, 95) / 100,
                'ai_flags' => json_encode([]),
            ]);

            // Create 2-3 chapters for each book
            $chapterCount = rand(2, 3);
            for ($i = 1; $i <= $chapterCount; $i++) {
                $chapter = Chapter::create([
                    'book_id' => $book->id,
                    'title' => "Bab $i: " . $this->getChapterTitle($i),
                    'chapter_number' => $i,
                    'content' => $this->generateSampleContent($book->title, $i),
                    'is_locked' => false,
                    'coin_price' => 0,
                    'status' => 'draft',
                ]);

                ContentModeration::create([
                    'moderatable_type' => 'App\\Models\\Chapter',
                    'moderatable_id' => $chapter->id,
                    'status' => 'pending',
                    'ai_score' => rand(75, 98) / 100,
                    'ai_flags' => json_encode([]),
                ]);
            }
        }

        // Create some flagged content
        $flaggedBooks = [
            [
                'title' => 'Konten Mencurigakan - Perlu Review',
                'author' => 'Anonymous',
                'cover_url' => 'https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=400',
                'synopsis' => 'Konten yang terdeteksi mengandung kata-kata mencurigakan oleh sistem AI.',
                'genre' => 'Lainnya',
                'content_type' => 'article',
                'status' => 'draft',
                'moderation_status' => 'pending',
            ],
        ];

        foreach ($flaggedBooks as $bookData) {
            $bookData['creator_id'] = $creators->first()->id;
            $book = Book::create($bookData);

            ContentModeration::create([
                'moderatable_type' => 'App\\Models\\Book',
                'moderatable_id' => $book->id,
                'status' => 'flagged',
                'ai_score' => 0.45,
                'ai_flags' => json_encode(['suspicious_keywords', 'low_confidence']),
            ]);
        }

        $this->command->info('Created ' . count($pendingBooks) . ' pending books with chapters + 1 flagged content');
    }

    /**
     * Create content reports from users
     */
    private function seedContentReports(): void
    {
        $users = User::take(5)->get();
        $books = Book::where('status', 'published')->take(5)->get();

        if ($users->isEmpty() || $books->isEmpty()) {
            $this->command->warn('Skipping content reports - no users or books found');
            return;
        }

        $reports = [
            [
                'reason' => 'hoax',
                'description' => 'Saya rasa konten ini mengandung informasi yang tidak akurat tentang sejarah Islam. Beberapa fakta yang disebutkan tidak sesuai dengan referensi yang sahih.',
            ],
            [
                'reason' => 'misleading',
                'description' => 'Judul artikel ini menjanjikan "tips sukses instan" tapi isinya tidak sesuai. Terkesan clickbait.',
            ],
            [
                'reason' => 'plagiarism',
                'description' => 'Sepertinya konten ini adalah copy-paste dari buku lain tanpa menyebutkan sumber.',
            ],
            [
                'reason' => 'other',
                'description' => 'Ada beberapa kesalahan penulisan ayat Al-Quran yang perlu diperbaiki. Tolong dicek kembali.',
            ],
            [
                'reason' => 'vulgar',
                'description' => 'Ada kalimat yang kurang pantas di bagian tengah chapter ini.',
            ],
        ];

        foreach ($reports as $index => $reportData) {
            $reporter = $users[$index % $users->count()];
            $book = $books[$index % $books->count()];

            ContentReport::create([
                'reportable_type' => 'App\\Models\\Book',
                'reportable_id' => $book->id,
                'reporter_id' => $reporter->id,
                'reason' => $reportData['reason'],
                'description' => $reportData['description'],
                'status' => 'pending',
                'created_at' => Carbon::now()->subDays(rand(0, 7)),
            ]);
        }

        $this->command->info('Created ' . count($reports) . ' content reports');
    }

    private function getChapterTitle(int $num): string
    {
        $titles = [
            1 => 'Pendahuluan',
            2 => 'Pembahasan Utama',
            3 => 'Pendalaman Materi',
            4 => 'Studi Kasus',
            5 => 'Kesimpulan',
        ];
        return $titles[$num] ?? "Bagian $num";
    }

    private function generateSampleContent(string $bookTitle, int $chapterNum): string
    {
        return "Ini adalah konten dari Bab $chapterNum untuk buku \"$bookTitle\".

بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيْمِ

Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. 

Dalam bab ini, kita akan membahas tentang pentingnya ilmu dalam kehidupan sehari-hari. Sebagaimana sabda Rasulullah SAW: \"Menuntut ilmu adalah kewajiban bagi setiap muslim.\"

Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur.

Semoga bermanfaat bagi para pembaca.

Wallahu a'lam bissawab.";
    }
}
