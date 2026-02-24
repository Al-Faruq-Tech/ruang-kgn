<?php

namespace Database\Seeders;

use App\Models\Book;
use App\Models\Chapter;
use App\Models\ContentCategory;
use App\Models\User;
use Illuminate\Database\Seeder;
use Illuminate\Support\Str;

class CompleteCategorySeeder extends Seeder
{
    /**
     * Run the database seeds.
     */
    public function run(): void
    {
        $categories = [
            'Fiqih' => [
                'description' => 'Ilmu tentang hukum-hukum syariat praktis.',
                'image' => 'https://images.unsplash.com/photo-1590053155708-3d5f4c5417b7?q=80&w=600&auto=format&fit=crop'
            ],
            'Tafsir' => [
                'description' => 'Penjelasan makna ayat-ayat Al-Quran.',
                'image' => 'https://images.unsplash.com/photo-1589829085413-56de8ae18c73?q=80&w=600&auto=format&fit=crop'
            ],
            'Hadits' => [
                'description' => 'Kumpulan ucapan dan perbuatan Nabi Muhammad SAW.',
                'image' => 'https://images.unsplash.com/photo-1585036156171-384164a8c675?q=80&w=600&auto=format&fit=crop'
            ],
            'Akidah' => [
                'description' => 'Keyakinan dasar dalam Islam.',
                'image' => 'https://images.unsplash.com/photo-1609599006353-e629aaabfeae?q=80&w=600&auto=format&fit=crop'
            ],
            'Sirah' => [
                'description' => 'Sejarah perjalanan hidup Nabi Muhammad SAW.',
                'image' => 'https://images.unsplash.com/photo-1564121211835-e88c852648ab?q=80&w=600&auto=format&fit=crop'
            ],
        ];

        $admin = User::first();
        if (!$admin) {
            $admin = User::factory()->create(['name' => 'Admin UJE', 'role' => 'admin']);
        }

        foreach ($categories as $name => $data) {
            // 1. Create or Get Category
            $category = ContentCategory::updateOrCreate(
                ['slug' => Str::slug($name)],
                [
                    'name' => $name,
                    'description' => $data['description'],
                    'icon' => $data['image'],
                    'is_active' => true
                ]
            );

            $this->command->info("Processing Category: $name");

            // 2. Create Content for each type
            $this->createBooksForCategory($category, $admin);
            $this->createSerialsForCategory($category, $admin);
            $this->createArticlesForCategory($category, $admin);
            $this->createPostsForCategory($category, $admin);
        }
    }

    private function createBooksForCategory($category, $creator)
    {
        for ($i = 1; $i <= 3; $i++) {
            $title = "Buku {$category->name} #$i";
            $book = Book::create([
                'title' => $title,
                'author' => 'Ustadz ' . fake()->firstName,
                'publisher' => 'Pustaka UJE',
                'synopsis' => "Buku ini membahas secara mendalam mengenai topik-topik penting dalam {$category->name}. Sangat cocok untuk pemula maupun penuntut ilmu tingkat lanjut. Membahas berbagai persoalan kontemporer dengan perspektif {$category->name}.",
                'category_id' => $category->id,
                'creator_id' => $creator->id,
                'cover_url' => $this->getCoverImage($category->name, 'book', $i),
                'content_type' => 'book',
                'genre' => $category->name, // Important for legacy filter
                'status' => 'completed',
                'language' => 'id',
                'is_featured' => $i === 1,
                'is_trending' => $i === 2,
                'rating' => fake()->randomFloat(1, 4.0, 5.0),
                'total_readers' => fake()->numberBetween(100, 5000),
                'total_chapters' => 5,
                'price' => $i === 3 ? 15000 : 0, // One paid book
                'moderation_status' => 'approved',
                'page_count' => fake()->numberBetween(100, 300),
            ]);

            // Create chapters
            for ($c = 1; $c <= 5; $c++) {
                Chapter::create([
                    'book_id' => $book->id,
                    'title' => "Bab $c: Pembahasan $c",
                    'content' => fake()->paragraphs(5, true),
                    'chapter_number' => $c,
                    'is_locked' => $book->price > 0 && $c > 1,
                    'coin_price' => $book->price > 0 && $c > 1 ? 5 : 0,
                ]);
            }
        }
    }

    private function createSerialsForCategory($category, $creator)
    {
        for ($i = 1; $i <= 2; $i++) {
            $title = "Serial {$category->name}: Episode $i";
            $book = Book::create([
                'title' => $title,
                'author' => 'Syaikh ' . fake()->firstName,
                'synopsis' => "Ikuti perjalanan pembelajaran {$category->name} dalam format serial yang menarik ini. Episode $i membahas fundamental penting.",
                'category_id' => $category->id,
                'creator_id' => $creator->id,
                'cover_url' => $this->getCoverImage($category->name, 'serial', $i),
                'content_type' => 'serial',
                'genre' => $category->name,
                'status' => 'published',
                'rating' => fake()->randomFloat(1, 4.0, 5.0),
                'total_readers' => fake()->numberBetween(50, 2000),
                'total_chapters' => 3,
                'moderation_status' => 'approved',
            ]);

            for ($c = 1; $c <= 3; $c++) {
                Chapter::create([
                    'book_id' => $book->id,
                    'title' => "Bagian $c",
                    'content' => fake()->paragraphs(3, true),
                    'chapter_number' => $c,
                    'is_locked' => false,
                ]);
            }
        }
    }

    private function createArticlesForCategory($category, $creator)
    {
        for ($i = 1; $i <= 2; $i++) {
            Book::create([
                'title' => "Artikel {$category->name}: Topik $i",
                'author' => 'Redaksi UJE',
                'synopsis' => "Artikel singkat namun padat tentang isu terkini dalam kacamata {$category->name}.",
                'category_id' => $category->id,
                'creator_id' => $creator->id,
                'cover_url' => $this->getCoverImage($category->name, 'article', $i),
                'content_type' => 'article',
                'genre' => $category->name,
                'status' => 'completed',
                'rating' => fake()->randomFloat(1, 4.0, 5.0),
                'total_readers' => fake()->numberBetween(20, 1000),
                'total_chapters' => 1,
                'moderation_status' => 'approved',
            ]);
            // Articles usually don't have separate chapters table entries in this schema, 
            // or if they do, it's just one chapter. Let's add one chapter.
             Chapter::create([
                'book_id' => Book::latest()->first()->id,
                'title' => "Full Article",
                'content' => fake()->paragraphs(6, true),
                'chapter_number' => 1,
                'is_locked' => false,
            ]);
        }
    }

    private function createPostsForCategory($category, $creator)
    {
         for ($i = 1; $i <= 2; $i++) {
            Book::create([
                'title' => "Kajian {$category->name} #$i",
                'author' => 'Member UJE',
                'synopsis' => "Catatan kajian rutin tentang {$category->name}.",
                'category_id' => $category->id,
                'creator_id' => $creator->id,
                'cover_url' => null, // Posts might not have covers
                'content_type' => 'post',
                'genre' => $category->name,
                'status' => 'completed',
                'rating' => fake()->randomFloat(1, 3.5, 5.0),
                'total_readers' => fake()->numberBetween(10, 500),
                'total_chapters' => 1,
                'moderation_status' => 'approved',
            ]);
        }
    }

    private function getCoverImage($category, $type, $index)
    {
        // Deterministic but random-looking images from Unsplash
        $keywords = "$category,islamic,book";
        return "https://source.unsplash.com/random/400x600/?$keywords&sig=" . md5($category . $type . $index);
    }
}
