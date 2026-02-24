<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Bookmark extends Model
{
    protected $fillable = ['user_id', 'book_id', 'chapter_id', 'position', 'text', 'note'];

    public function book()
    {
        return $this->belongsTo(Book::class);
    }
}
