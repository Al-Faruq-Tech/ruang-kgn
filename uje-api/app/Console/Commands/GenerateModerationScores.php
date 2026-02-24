<?php

namespace App\Console\Commands;

use App\Models\ContentModeration;
use App\Models\ContentRating;
use Illuminate\Console\Command;

class GenerateModerationScores extends Command
{
    /**
     * The name and signature of the console command.
     *
     * @var string
     */
    protected $signature = 'moderation:generate-scores';

    /**
     * The console command description.
     *
     * @var string
     */
    protected $description = 'Generate mock AI scores and ratings for pending moderation items';

    /**
     * Execute the console command.
     */
    public function handle()
    {
        $items = ContentModeration::where('status', 'pending')
            ->where(function ($query) {
                $query->where('ai_score', 0)
                    ->orWhereNull('rating_id');
            })
            ->get();

        $this->info("Found {$items->count()} pending items to update.");

        $bar = $this->output->createProgressBar($items->count());
        $bar->start();

        // Get ratings map for quick lookup
        $ratings = ContentRating::all();
        $safeRating = $ratings->firstWhere('code', 'A'); // All Ages
        $teenRating = $ratings->firstWhere('code', 'T'); // Teen
        $matureRating = $ratings->firstWhere('code', 'M'); // Mature
        
        // Fallback if ratings don't exist in DB yet, though they should based on previous checks
        if (!$safeRating) $this->warn("Rating 'A' not found!");

        foreach ($items as $item) {
            // Generate random score between 0.10 and 0.99
            $score = mt_rand(10, 99) / 100;
            
            // Determine rating based on score (mock logic)
            // High score = safer/better quality -> Safer rating
            // Low score = potentially problematic -> Higher usage restriction rating
            
            $ratingId = null;
            if ($score >= 0.8) {
                $ratingId = $safeRating?->id;
            } elseif ($score >= 0.5) {
                $ratingId = $teenRating?->id;
            } else {
                $ratingId = $matureRating?->id;
            }

            $item->update([
                'ai_score' => $score,
                'rating_id' => $item->rating_id ?? $ratingId,
            ]);

            $bar->advance();
        }

        $bar->finish();
        $this->newLine();
        $this->info("Successfully updated items.");
    }
}
