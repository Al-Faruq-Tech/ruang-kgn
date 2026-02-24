<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;

class UserLibrary extends Model
{
    use HasFactory;

    protected $table = 'user_library';

    protected $fillable = [
        'user_id',
        'book_id',
        'progress',
        'current_chapter',
        'status',
        'added_at',
        'due_date',
    ];

    protected $casts = [
        'progress' => 'float',
        'added_at' => 'datetime',
        'due_date' => 'datetime',
    ];

    public function user()
    {
        return $this->belongsTo(User::class);
    }

    public function book()
    {
        return $this->belongsTo(Book::class);
    }
}
