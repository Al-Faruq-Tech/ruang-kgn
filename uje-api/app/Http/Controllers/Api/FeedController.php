<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use App\Models\FeedPost;

class FeedController extends Controller
{
    public function index()
    {
        $posts = FeedPost::with('user:id,name,avatar_url')
            ->orderBy('created_at', 'desc')
            ->paginate(15);
            
        return response()->json([
            'data' => $posts->items(),
            'meta' => [
                'current_page' => $posts->currentPage(),
                'last_page' => $posts->lastPage(),
                'has_more' => $posts->hasMorePages()
            ]
        ]);
    }

    public function store(Request $request)
    {
        $request->validate([
            'content' => 'required|string|max:1000',
            'type' => 'nullable|in:text,reading_update,review,achievement',
            'reference_id' => 'nullable|integer'
        ]);

        $post = FeedPost::create([
            'user_id' => auth()->id(),
            'content' => $request->content,
            'type' => $request->type ?? 'text',
            'reference_id' => $request->reference_id,
        ]);

        return response()->json([
            'message' => 'Post created successfully',
            'data' => $post->load('user:id,name,avatar_url')
        ], 201);
    }

    public function like($id)
    {
        $post = FeedPost::findOrFail($id);
        
        // Simple toggle for now, in a real app we'd track who liked what in a separate table
        $post->increment('likes_count');
        
        return response()->json([
            'message' => 'Post liked successfully',
            'likes_count' => $post->likes_count
        ]);
    }
}
