<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use App\Models\Contest;
use App\Models\User;
use Carbon\Carbon;

class ContestSeeder extends Seeder
{
    public function run()
    {
        $admin = User::where('email', 'admin@ruangkgn.id')->first() ?? User::where('is_admin', true)->first();

        $contests = [
            [
                'title' => 'Lomba Cipta Puisi Hardiknas 2026',
                'description' => 'Dalam rangka memperingati Hari Pendidikan Nasional 2026, Ruang KGN menyelenggarakan Lomba Cipta Puisi bertema "Guru Inspiratif, Bangsa Maju". Tuangkan apresiasimu untuk para pahlawan tanpa tanda jasa melalui bait-bait puisi terbaikmu. Puisi yang terpilih akan dimuat dalam antologi puisi KGN.',
                'theme' => 'Guru Inspiratif, Bangsa Maju',
                'category' => 'puisi',
                'start_date' => Carbon::now()->subDays(5),
                'end_date' => Carbon::now()->addDays(10),
                'announcement_date' => Carbon::now()->addDays(15),
                'min_word_count' => 50,
                'max_word_count' => 300,
                'rules' => '1. Karya orisinal dan belum pernah dipublikasikan. 2. Tidak mengandung unsur SARA. 3. Format penulisan bebas.',
                'prizes' => json_encode(['Juara 1: Rp 1.000.000 + E-Sertifikat', 'Juara 2: Rp 750.000 + E-Sertifikat', 'Juara 3: Rp 500.000 + E-Sertifikat', '10 Karya Terbaik akan dibukukan']),
                'banner_url' => 'https://images.unsplash.com/photo-1455390582262-044cdead27d8?q=80&w=600&auto=format&fit=crop',
                'status' => 'open',
                'created_by' => $admin->id ?? 1,
            ],
            [
                'title' => 'Kompetisi Cerpen Literasi KGN',
                'description' => 'Tantang kemampuan imajinasimu dalam Kompetisi Cerpen Literasi bulan ini. Kami mencari kisah-kisah fiksi yang menginspirasi pembaca untuk lebih mencintai dunia literasi dan pendidikan.',
                'theme' => 'Buku yang Mengubah Hidupku',
                'category' => 'cerpen',
                'start_date' => Carbon::now()->addDays(5),
                'end_date' => Carbon::now()->addDays(20),
                'announcement_date' => Carbon::now()->addDays(25),
                'min_word_count' => 1000,
                'max_word_count' => 3500,
                'rules' => '1. Karya orisinal. 2. Genre fiksi. 3. Terdapat pesan moral tentang pentingnya membaca.',
                'prizes' => json_encode(['Juara 1: Gadget + Merchandise KGN', 'Juara 2: Uang Pembinaan', 'Juara 3: Saldo KGN Premium']),
                'banner_url' => 'https://images.unsplash.com/photo-1474932430478-367d16b99031?q=80&w=600&auto=format&fit=crop',
                'status' => 'open',
                'created_by' => $admin->id ?? 1,
            ],
            [
                'title' => 'Sayembara Artikel Pendidikan',
                'description' => 'Bagikan gagasan, opini, dan pandanganmu mengenai perkembangan dunia pendidikan di era digital. Artikel terbaik akan dipublikasikan di blog resmi Ruang KGN dan mendapatkan apresiasi khusus.',
                'theme' => 'Transformasi Digital di Ruang Kelas',
                'category' => 'artikel',
                'start_date' => Carbon::now()->subDays(20),
                'end_date' => Carbon::now()->subDays(2),
                'announcement_date' => Carbon::now()->addDays(3),
                'min_word_count' => 500,
                'max_word_count' => 1500,
                'rules' => '1. Tulisan opini yang berdasar fakta. 2. Bahasa semi-formal. 3. Referensi dicantumkan.',
                'prizes' => json_encode(['Juara 1: Rp 1.500.000', 'Juara 2: Rp 1.000.000', 'Juara 3: Rp 500.000']),
                'banner_url' => 'https://images.unsplash.com/photo-1503676260728-1c00da094a0b?q=80&w=600&auto=format&fit=crop',
                'status' => 'judging',
                'created_by' => $admin->id ?? 1,
            ],
            [
                'title' => 'Lomba Best Practice Mengajar',
                'description' => 'Ajang berbagi pengalaman mengajar paling inovatif dan efektif yang pernah Anda terapkan di kelas. Bagikan metode, media, atau strategi pembelajaran yang berhasil meningkatkan motivasi belajar siswa.',
                'theme' => 'Inovasi Pembelajaran yang Menyenangkan',
                'category' => 'best_practice',
                'start_date' => Carbon::now()->subDays(45),
                'end_date' => Carbon::now()->subDays(15),
                'announcement_date' => Carbon::now()->subDays(5),
                'min_word_count' => 1000,
                'max_word_count' => 3000,
                'rules' => '1. Praktik nyata yang sudah diterapkan. 2. Disertai dokumentasi foto/video. 3. Melampirkan RPP/Modul aslinya.',
                'prizes' => json_encode(['Penghargaan Guru Inovatif 2026', 'Uang Tunai + Publikasi di Jurnal KGN']),
                'banner_url' => 'https://images.unsplash.com/photo-1509062522246-3755977927d7?q=80&w=600&auto=format&fit=crop',
                'status' => 'completed',
                'created_by' => $admin->id ?? 1,
            ]
        ];

        foreach ($contests as $contestData) {
            Contest::updateOrCreate(
                ['title' => $contestData['title']],
                $contestData
            );
        }
    }
}
