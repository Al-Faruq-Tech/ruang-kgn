<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class BlockedKeyword extends Model
{
    protected $fillable = [
        'keyword',
        'severity',
        'category',
        'is_regex',
        'is_active',
        'notes',
    ];

    protected $casts = [
        'is_regex' => 'boolean',
        'is_active' => 'boolean',
    ];

    const SEVERITY_BLOCK = 'block';
    const SEVERITY_FLAG = 'flag';
    const SEVERITY_WARN = 'warn';

    const CATEGORY_VULGAR = 'vulgar';
    const CATEGORY_SYIRIK = 'syirik';
    const CATEGORY_HATE = 'hate';
    const CATEGORY_HOAX = 'hoax';
    const CATEGORY_ADULT = 'adult';
    const CATEGORY_VIOLENCE = 'violence';
    const CATEGORY_OTHER = 'other';

    /**
     * Scope active keywords
     */
    public function scopeActive($query)
    {
        return $query->where('is_active', true);
    }

    /**
     * Scope by severity
     */
    public function scopeOfSeverity($query, string $severity)
    {
        return $query->where('severity', $severity);
    }

    /**
     * Check if text matches this keyword
     */
    public function matches(string $text): bool
    {
        if ($this->is_regex) {
            return preg_match('/' . $this->keyword . '/iu', $text) === 1;
        }
        
        return stripos($text, $this->keyword) !== false;
    }

    /**
     * Get all matching keywords in text
     */
    public static function findMatches(string $text): array
    {
        $matches = [];
        
        foreach (static::active()->get() as $keyword) {
            if ($keyword->matches($text)) {
                $matches[] = [
                    'keyword' => $keyword->keyword,
                    'severity' => $keyword->severity,
                    'category' => $keyword->category,
                ];
            }
        }
        
        return $matches;
    }
}
