<?php

namespace App\Services;

use App\Models\BlockedKeyword;
use App\Models\Book;
use App\Models\Chapter;
use App\Models\ContentModeration;
use App\Models\User;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Support\Facades\Http;
use Illuminate\Support\Facades\Log;

class ContentModerationService
{
    /**
     * Screen content using keyword blacklist and AI
     */
    public function screenContent(string $text): ModerationResult
    {
        // Layer 1: Keyword blacklist check
        $keywordResult = $this->checkBlockedKeywords($text);
        
        // Layer 2: AI moderation (if API key is configured)
        $aiResult = $this->callAIModerationAPI($text);
        
        // Combine results
        $passed = $keywordResult['passed'] && $aiResult['passed'];
        $flags = array_merge($keywordResult['flags'], $aiResult['flags']);
        $score = $aiResult['score'];
        
        // Require review if AI confidence is low or has warnings
        $requiresReview = $score < 0.85 || !empty($keywordResult['warnings']);
        
        return new ModerationResult(
            passed: $passed,
            flags: $flags,
            score: $score,
            requiresReview: $requiresReview
        );
    }

    /**
     * Check text against blocked keywords
     */
    protected function checkBlockedKeywords(string $text): array
    {
        $matches = BlockedKeyword::findMatches($text);
        
        $blocked = array_filter($matches, fn($m) => $m['severity'] === 'block');
        $flagged = array_filter($matches, fn($m) => $m['severity'] === 'flag');
        $warnings = array_filter($matches, fn($m) => $m['severity'] === 'warn');
        
        return [
            'passed' => empty($blocked),
            'flags' => array_map(fn($m) => $m['category'], $matches),
            'blocked' => $blocked,
            'flagged' => $flagged,
            'warnings' => $warnings,
        ];
    }

    /**
     * Call OpenAI Moderation API (free)
     */
    protected function callAIModerationAPI(string $text): array
    {
        $apiKey = config('services.openai.key');
        
        // If no API key, use MOCK AI for testing purposes
        if (empty($apiKey)) {
            // Mock logic: Flag if key phrases are present
            $testKeywords = ['bad', 'spam', 'violation', 'syirik', 'haram'];
            $foundFlags = [];
            foreach ($testKeywords as $key) {
                if (stripos($text, $key) !== false) {
                    $foundFlags[] = $key;
                }
            }

            if (!empty($foundFlags)) {
                return [
                    'passed' => false,
                    'flags' => $foundFlags,
                    'score' => 0.1, // Low safety score
                    'details' => ['sexual' => 0.1, 'hate' => 0.2, 'mock_flag' => 0.9],
                ];
            }

            return [
                'passed' => true,
                'flags' => [],
                'score' => 0.99, // High safety score
                'details' => [],
            ];
        }

        try {
            $response = Http::withToken($apiKey)
                ->timeout(10)
                ->post('https://api.openai.com/v1/moderations', [
                    'input' => mb_substr($text, 0, 10000), // API limit
                ]);

            if ($response->successful()) {
                $result = $response->json()['results'][0] ?? null;
                
                if ($result) {
                    $categories = $result['categories'] ?? [];
                    $scores = $result['category_scores'] ?? [];
                    
                    // Get flagged categories
                    $flags = array_keys(array_filter($categories));
                    
                    // Calculate overall score (1 = safe, 0 = unsafe)
                    $maxScore = !empty($scores) ? max(array_values($scores)) : 0;
                    $safeScore = 1 - $maxScore;
                    
                    return [
                        'passed' => !$result['flagged'],
                        'flags' => $flags,
                        'score' => $safeScore,
                        'details' => $scores,
                    ];
                }
            }
        } catch (\Exception $e) {
            Log::warning('AI moderation API failed: ' . $e->getMessage());
        }

        // Default to safe if API fails
        return [
            'passed' => true,
            'flags' => [],
            'score' => 1.0,
        ];
    }

    /**
     * Auto-moderate a book when created/updated
     */
    public function autoModerateBook(Book $book): ContentModeration
    {
        // Combine title + synopsis for screening
        $textToScreen = $book->title . "\n\n" . ($book->synopsis ?? '');
        
        $result = $this->screenContent($textToScreen);
        
        // Create or update moderation record
        $moderation = $book->moderation()->updateOrCreate(
            ['moderatable_id' => $book->id, 'moderatable_type' => Book::class],
            [
                'status' => $this->determineStatus($result),
                'ai_score' => $result->score,
                'ai_flags' => $result->flags,
                'is_auto_approved' => $result->passed && !$result->requiresReview,
            ]
        );
        
        // Update book moderation status
        $book->update(['moderation_status' => $moderation->status]);
        
        return $moderation;
    }

    /**
     * Auto-moderate a chapter
     */
    public function autoModerateChapter(Chapter $chapter): ContentModeration
    {
        $textToScreen = ($chapter->chapter_title ?? '') . "\n\n" . ($chapter->content ?? '');
        
        $result = $this->screenContent($textToScreen);
        
        return $chapter->moderation()->updateOrCreate(
            ['moderatable_id' => $chapter->id, 'moderatable_type' => Chapter::class],
            [
                'status' => $this->determineStatus($result),
                'ai_score' => $result->score,
                'ai_flags' => $result->flags,
                'is_auto_approved' => $result->passed && !$result->requiresReview,
            ]
        );
    }

    /**
     * Determine moderation status from result
     * All new content defaults to PENDING for manual review by moderators
     */
    protected function determineStatus(ModerationResult $result): string
    {
        // If AI explicitly flags content as problematic, reject it
        if (!$result->passed) {
            return ContentModeration::STATUS_REJECTED;
        }
        
        // All other content goes to pending for moderator review
        // Moderators will manually approve content
        return ContentModeration::STATUS_PENDING;
    }

    /**
     * Manually flag content for review
     */
    public function flagForReview(Model $content, string $reason): void
    {
        $moderation = $content->moderation ?? $content->moderation()->create([
            'status' => ContentModeration::STATUS_PENDING,
        ]);
        
        $moderation->update([
            'status' => ContentModeration::STATUS_FLAGGED,
            'ai_flags' => array_merge($moderation->ai_flags ?? [], [$reason]),
        ]);
    }

    /**
     * Approve content
     */
    public function approve(Model $content, User $reviewer, ?int $ratingId = null): void
    {
        $moderation = $content->moderation;
        if ($moderation) {
            $moderation->approve($reviewer, $ratingId);
        }
        
        if ($content instanceof Book) {
            $content->update(['moderation_status' => 'approved']);
        }
    }

    /**
     * Reject content
     */
    public function reject(Model $content, User $reviewer, string $reason): void
    {
        $moderation = $content->moderation;
        if ($moderation) {
            $moderation->reject($reviewer, $reason);
        }
        
        if ($content instanceof Book) {
            $content->update(['moderation_status' => 'rejected']);
        }
    }
}

/**
 * Result class for moderation screening
 */
class ModerationResult
{
    public function __construct(
        public bool $passed,
        public array $flags,
        public float $score,
        public bool $requiresReview = false
    ) {}
}
