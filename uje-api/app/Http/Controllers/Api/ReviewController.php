<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;

use App\Models\Review;
use App\Models\Book;

class ReviewController extends Controller
{
    public function index($bookId) {
        $reviews = Review::with('user:id,name,avatar_url')
            ->where('book_id', $bookId)
            ->latest()
            ->paginate(20);
        return response()->json($reviews);
    }

    public function store(Request $request, $bookId) {
        $request->validate([
            'rating' => 'required|numeric|min:1|max:5',
            'comment' => 'nullable|string'
        ]);

        $review = Review::updateOrCreate(
            ['user_id' => $request->user()->id, 'book_id' => $bookId],
            ['rating' => $request->rating, 'comment' => $request->comment]
        );
        
        // Update book average rating
        $avgRating = Review::where('book_id', $bookId)->avg('rating');
        Book::where('id', $bookId)->update(['rating' => $avgRating]);

        return response()->json($review);
    }
}
