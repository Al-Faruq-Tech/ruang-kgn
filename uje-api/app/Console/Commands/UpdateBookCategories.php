<?php

namespace App\Console\Commands;

use Illuminate\Console\Command;

class UpdateBookCategories extends Command
{
    /**
     * The name and signature of the console command.
     *
     * @var string
     */
    protected $signature = 'book:update-categories';

    /**
     * The console command description.
     *
     * @var string
     */
    protected $description = 'Migrate old book categories to new KGN categories';

    /**
     * Execute the console command.
     */
    public function handle()
    {
        $this->info('Updating book categories...');
        
        // Cache category IDs
        $categories = \App\Models\ContentCategory::pluck('id', 'name')->toArray();
        
        $mapping = [
            'Aqidah' => 'Keagamaan',
            'Akidah' => 'Keagamaan',
            'Hadits' => 'Keagamaan',
            'Fiqih' => 'Keagamaan',
            'Tafsir' => 'Keagamaan',
            'Sirah' => 'Keagamaan',
            'Akhlak' => 'Keagamaan',
            'Nasihat' => 'Keagamaan',
            'Wanita' => 'Keagamaan',
            'Dzikir' => 'Keagamaan',
            'Anak' => 'Pendidikan',
            'Kisah 25 Nabi' => 'Pendidikan',
            'Pelajaran Sekolah' => 'Pendidikan',
            'Tutorial & How-To' => 'Pendidikan',
            'Ekonomi & Bisnis' => 'Pengembangan Diri', // Atau Lainnya
            'Bahasa' => 'Bahasa & Sastra',
            'Inspirasi' => 'Kisah Inspiratif',
            'Sains' => 'Sains & Teknologi',
        ];
        
        // Get all books that might have old data (null category_id or old genre name)
        // Or simply all books to be safe
        $books = \App\Models\Book::all();
        
        $count = 0;
        foreach ($books as $book) {
            $oldGenre = $book->genre;
            
            // Determine new genre
            $newGenre = $mapping[$oldGenre] ?? (isset($categories[$oldGenre]) ? $oldGenre : 'Keagamaan');
            
            // Only update if it needs updating
            // Also update category_id if it is missing
            $categoryId = $categories[$newGenre] ?? null;
            
            if ($book->genre !== $newGenre || $book->category_id !== $categoryId) {
                $book->genre = $newGenre;
                $book->category_id = $categoryId;
                $book->save();
                $this->line("Updated [{$book->id}] {$book->title}: {$oldGenre} -> {$newGenre}");
                $count++;
            }
        }
        
        $this->info("Updated {$count} books successfully!");
    }
}
