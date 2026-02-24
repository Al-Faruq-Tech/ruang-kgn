<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\BedahKaryaSubmission;
use App\Models\User;

class BedahKaryaSeeder extends Seeder
{
    public function run()
    {
        $users = User::where('is_admin', false)->take(5)->get();
        $admin = User::where('email', 'admin@ruangkgn.id')->first() ?? User::where('is_admin', true)->first();
        
        if ($users->isEmpty()) {
            return;
        }

        $submissions = [
            [
                'title' => 'Review Novel "Laskar Pelangi" - Keajaiban Mimpi di Belitung',
                'content' => 'Laskar Pelangi bukan hanya sekadar cerita tentang 10 anak desa yang berjuang mendapatkan pendidikan, melainkan sebuah manifesto tentang kekuatan harapan, dedikasi guru, dan persahabatan sejati. Andrea Hirata berhasil menenun kisah nyata masa kecilnya menjadi sastra yang sangat menyentuh. 

Menurut saya, kelebihan buku ini ada pada detail budaya Melayu yang kaya dan penokohan yang sangat kuat. Ikal, Lintang, Mahar, dkk terasa seperti teman kita sendiri. Namun, ada kalanya narasi terasa sedikit melompat-lompat akibat sudut pandang penceritaan.

Secara keseluruhan, buku ini wajib ada di kurikulum SD atau SMP kita karena pesan moralnya yang luar biasa mendalam.',
                'status' => 'approved',
            ],
            [
                'title' => 'Membedah Puisi "Aku" karya Chairil Anwar',
                'content' => 'Puisi "Aku" adalah simbol pendobrakan dalam sastra Indonesia. Di saat puisi-puisi Pujangga Baru masih terikat rima dan aturan yang ketat, Chairil Anwar datang dengan "Aku" yang liar, egois, dan menggugat kematian. 

"Kalau sampai waktunya / Ku mau tak seorang \'kan merayu / Tidak juga kau..." 
Baris pembuka ini benar-benar revolusioner pada masanya. Ia seolah menantang kematian dan norma yang ada. Pilihan diksi "Binatang jalang dari kumpulannya terbuang" mengukuhkan individualistis sang penyair.',
                'status' => 'pending',
            ],
            [
                'title' => 'Resensi Filosofi Kopi: Lebih dari Sekadar Minuman',
                'content' => 'Kumpulan cerita pendek dan prosa dari Dee Lestari ini menunjukkan kematangannya dalam bertutur. Cerpen utama "Filosofi Kopi" berhasil mengangkat tema yang seemingly trivial (kopi) menjadi cerminan kehidupan. Pertarungan idealisme antara Ben dan Jody sangat relate dengan industri modern saat ini. Kehadiran kopi tiwus menjadi klimaks yang sempurna. Saya sangat merekomendasikan buku ini.',
                'status' => 'reviewed',
            ],
            [
                'title' => 'Analisis Kesalahan Logika dalam Novel "Supernova"',
                'content' => 'Meskipun Supernova dianggap masterpiece fiksi ilmiah Indonesia, ada beberapa plot hole yang cukup mengganggu jika dikaji dari sudut pandang fisika murni. Pada bab 5, penjelasan tentang teori caos rasanya dipaksakan hanya untuk mencocokkan dengan narasi romansa antartokoh. Namun demikian, keberanian Dee mengangkat tema ini patut diacungi jempol.',
                'status' => 'reviewed',
            ]
        ];

        foreach ($submissions as $index => $sub) {
            $user = $users[$index % $users->count()];
            
            $status = $sub['status'];
            $reviewer_id = null;
            $feedback = null;
            
            if ($status === 'reviewed' || $status === 'approved') {
                $reviewer_id = $admin->id ?? 1;
                $feedback = $index === 3 ? 'Mohon diperbaiki bagian analisis logikanya agar lebih berdasar. Lampirkan sumber yang valid.' : 'Review yang sangat komprehensif. Pilihan kata sangat baik dan analisis sastranya mendalam. Layak dipublikasikan di jurnal bulanan KGN.';
            }

            BedahKaryaSubmission::updateOrCreate(
                ['title' => $sub['title']],
                [
                    'user_id' => $user->id,
                    'content' => $sub['content'],
                    'status' => $status,
                    'reviewer_id' => $reviewer_id,
                    'feedback' => $feedback,
                ]
            );
        }
    }
}
