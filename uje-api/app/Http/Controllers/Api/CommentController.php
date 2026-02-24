<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use App\Models\Comment;

class CommentController extends Controller
{
    public function index(Request $request, $chapterId)
    {
        $comments = Comment::with('user:id,name,avatar_url')
            ->where('chapter_id', $chapterId)
            ->whereNull('parent_id') // Top level comments only for now
            ->latest()
            ->paginate(50);
            
        return response()->json($comments->map(function ($comment) {
            return [
                'id' => (string) $comment->id,
                'user' => [
                    'id' => (string) $comment->user->id,
                    'name' => $comment->user->name,
                    'avatarUrl' => $comment->user->avatar_url
                ],
                'content' => $comment->content,
                'likesCount' => $comment->likes_count,
                'replyCount' => 0, // Placeholder
                'createdAt' => $comment->created_at->toIso8601String(),
                'isOwn' => $comment->user_id == auth()->id() // Helper for UI
            ];
        }));
    }
    
    public function store(Request $request, $chapterId)
    {
        $request->validate([
            'content' => 'required|string|max:1000',
            'book_id' => 'required|exists:books,id'
        ]);
        
        $comment = Comment::create([
            'user_id' => $request->user()->id,
            'book_id' => $request->book_id,
            'chapter_id' => $chapterId,
            'content' => $request->content,
            'likes_count' => 0
        ]);
        
        return response()->json([
            'id' => (string) $comment->id,
            'user' => [
                'id' => (string) $request->user()->id,
                'name' => $request->user()->name,
                'avatarUrl' => $request->user()->avatar_url
            ],
            'content' => $comment->content,
            'likesCount' => 0,
            'replyCount' => 0,
            'createdAt' => $comment->created_at->toIso8601String(),
            'isOwn' => true
        ], 201);
    }
    
    public function destroy(Request $request, $id)
    {
        $comment = Comment::where('user_id', $request->user()->id)->findOrFail($id);
        $comment->delete();
        return response()->json(null, 204);
    }
    
    // Generic Social Endpoints
    public function socialIndex(Request $request)
    {
        $targetId = $request->target_id;
        $targetType = $request->target_type; // 'book' or 'chapter' or 'post'
        
        $query = Comment::with('user:id,name,avatar_url')
            ->whereNull('parent_id')
            ->latest();
            
        if ($targetType === 'book') {
            $query->where('book_id', $targetId);
        } elseif ($targetType === 'chapter') {
            $query->where('chapter_id', $targetId);
        } else {
            return response()->json([], 400);
        }
        
        $comments = $query->paginate($request->limit ?? 20);
            
        return response()->json($comments->map(function ($comment) {
            return [
                'id' => (string) $comment->id,
                'user' => [
                    'id' => (string) $comment->user->id,
                    'name' => $comment->user->name,
                    'avatarUrl' => $comment->user->avatar_url
                ],
                'content' => $comment->content,
                'likesCount' => $comment->likes_count,
                'replyCount' => 0,
                'createdAt' => $comment->created_at->toIso8601String(),
                'isOwn' => $comment->user_id == auth()->id()
            ];
        }));
    }
    
    public function socialStore(Request $request)
    {
        $request->validate([
            'content' => 'required|string|max:1000',
            'target_id' => 'required',
            'target_type' => 'required|in:book,chapter'
        ]);
        
        $data = [
            'user_id' => $request->user()->id,
            'content' => $request->content,
            'likes_count' => 0
        ];
        
        if ($request->target_type === 'book') {
            $data['book_id'] = $request->target_id;
        } elseif ($request->target_type === 'chapter') {
            $data['chapter_id'] = $request->target_id;
            $data['book_id'] = \App\Models\Chapter::find($request->target_id)?->book_id; // Try to fill book_id for chapters too
        }
        
        $comment = Comment::create($data);
        
        return response()->json([
            'id' => (string) $comment->id,
            'user' => [
                'id' => (string) $request->user()->id,
                'name' => $request->user()->name,
                'avatarUrl' => $request->user()->avatar_url
            ],
            'content' => $comment->content,
            'likesCount' => 0,
            'replyCount' => 0,
            'createdAt' => $comment->created_at->toIso8601String(),
            'isOwn' => true
        ], 201);
    }
}
