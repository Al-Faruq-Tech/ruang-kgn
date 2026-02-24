<?php

namespace Database\Seeders;

use Illuminate\Database\Console\Seeds\WithoutModelEvents;
use Illuminate\Database\Seeder;
use App\Models\User;
use App\Models\Conversation;
use App\Models\Message;

class ChatSeeder extends Seeder
{
    public function run(): void
    {
        $users = User::all();

        if ($users->count() < 4) {
            return;
        }

        $demoUser = $users->where('email', 'demo@ruangkgn.id')->first();
        if (!$demoUser) {
            $demoUser = $users->first();
        }

        // Create 3 conversations for demo user
        $chatPartners = $users->where('id', '!=', $demoUser->id)->random(3);

        $chatHistories = [
            [
                ['sender' => 'partner', 'content' => 'Assalamualaikum, apa kabar akhi?'],
                ['sender' => 'demo', 'content' => 'Waalaikumsalam, alhamdulillah baik. Antum gimana?'],
                ['sender' => 'partner', 'content' => 'Alhamdulillah. Kemarin ane baca tulisan antum tentang sejarah kopi, mantap banget!'],
                ['sender' => 'demo', 'content' => 'Syukron. Masih banyak belajar juga nih.'],
            ],
            [
                ['sender' => 'demo', 'content' => 'Permisi ustadz, boleh tanya soal bedah karya kemarin?'],
                ['sender' => 'partner', 'content' => 'Silakan, ada bagian mana yang kurang jelas?'],
                ['sender' => 'demo', 'content' => 'Di bagian penokohan, saya agak kesulitan bikin karakternya hidup.'],
                ['sender' => 'partner', 'content' => 'Coba perbanyak deskripsi "show" daripada "tell". Nanti saya kirimkan materinya ya.'],
                ['sender' => 'demo', 'content' => 'Siap ustadz, ditunggu materinya.'],
            ],
            [
                ['sender' => 'partner', 'content' => 'Udah daftar lomba cerpen bulan ini belum?'],
                ['sender' => 'demo', 'content' => 'Belum nih, masih cari ide.'],
                ['sender' => 'partner', 'content' => 'Ayo ikutan, hadiahnya lumayan loh buat nambah poin.'],
            ]
        ];

        foreach ($chatPartners as $index => $partner) {
            $conversation = Conversation::create([
                'user_one_id' => $demoUser->id,
                'user_two_id' => $partner->id,
            ]);

            $history = $chatHistories[$index % count($chatHistories)];
            $lastMessage = null;
            $lastMessageAt = null;

            foreach ($history as $msgData) {
                $senderId = $msgData['sender'] === 'demo' ? $demoUser->id : $partner->id;
                $isRead = true; // Make the last message from partner unread if we want

                $lastMessageAt = now()->subMinutes(rand(1, 1000));
                
                $message = Message::create([
                    'conversation_id' => $conversation->id,
                    'sender_id' => $senderId,
                    'content' => $msgData['content'],
                    'is_read' => $isRead,
                    'created_at' => $lastMessageAt,
                    'updated_at' => $lastMessageAt,
                ]);

                $lastMessage = $msgData['content'];
            }

            // If the last message is from partner, maybe make it unread
            if ($history[count($history)-1]['sender'] === 'partner') {
                $message->update(['is_read' => false]);
            }

            $conversation->update([
                'last_message' => $lastMessage,
                'last_message_at' => $lastMessageAt
            ]);
        }
    }
}
