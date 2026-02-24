<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use App\Models\Conversation;
use App\Models\Message;
use App\Models\User;

class ChatController extends Controller
{
    public function conversations()
    {
        $userId = auth()->id();
        
        $conversations = Conversation::where('user_one_id', $userId)
            ->orWhere('user_two_id', $userId)
            ->with(['userOne:id,name,avatar_url', 'userTwo:id,name,avatar_url'])
            ->orderBy('last_message_at', 'desc')
            ->get()
            ->map(function ($conversation) use ($userId) {
                $otherUser = $conversation->user_one_id === $userId ? $conversation->userTwo : $conversation->userOne;
                
                return [
                    'id' => $conversation->id,
                    'other_user' => $otherUser,
                    'last_message' => $conversation->last_message,
                    'last_message_at' => $conversation->last_message_at,
                    'unread_count' => $conversation->messages()
                        ->where('sender_id', '!=', $userId)
                        ->where('is_read', false)
                        ->count()
                ];
            });

        return response()->json([
            'data' => $conversations
        ]);
    }

    public function messages($conversationId)
    {
        $userId = auth()->id();
        
        $conversation = Conversation::where(function($q) use ($userId) {
            $q->where('user_one_id', $userId)
              ->orWhere('user_two_id', $userId);
        })->findOrFail($conversationId);

        // Mark as read
        $conversation->messages()
            ->where('sender_id', '!=', $userId)
            ->where('is_read', false)
            ->update(['is_read' => true]);

        $messages = $conversation->messages()
            ->with('sender:id,name,avatar_url')
            ->orderBy('created_at', 'asc')
            ->get();

        return response()->json([
            'data' => $messages
        ]);
    }

    public function sendMessage(Request $request, $conversationId)
    {
        $request->validate([
            'content' => 'required|string|max:2000'
        ]);

        $userId = auth()->id();
        
        $conversation = Conversation::where(function($q) use ($userId) {
            $q->where('user_one_id', $userId)
              ->orWhere('user_two_id', $userId);
        })->findOrFail($conversationId);

        $message = Message::create([
            'conversation_id' => $conversation->id,
            'sender_id' => $userId,
            'content' => $request->content,
            'is_read' => false
        ]);

        $conversation->update([
            'last_message' => $request->content,
            'last_message_at' => now()
        ]);

        return response()->json([
            'message' => 'Message sent',
            'data' => $message->load('sender:id,name,avatar_url')
        ], 201);
    }
    
    public function createConversation(Request $request)
    {
        $request->validate([
            'user_id' => 'required|exists:users,id'
        ]);
        
        $userId = auth()->id();
        $targetUserId = $request->user_id;
        
        if ($userId == $targetUserId) {
            return response()->json(['message' => 'Cannot create conversation with yourself'], 400);
        }
        
        // Check if conversation already exists
        $conversation = Conversation::where(function($q) use ($userId, $targetUserId) {
            $q->where('user_one_id', $userId)->where('user_two_id', $targetUserId);
        })->orWhere(function($q) use ($userId, $targetUserId) {
            $q->where('user_one_id', $targetUserId)->where('user_two_id', $userId);
        })->first();
        
        if (!$conversation) {
            $conversation = Conversation::create([
                'user_one_id' => $userId,
                'user_two_id' => $targetUserId,
                'last_message_at' => now(), // so it shows up in list
            ]);
        }
        
        $otherUser = $conversation->user_one_id === $userId ? $conversation->userTwo()->select('id', 'name', 'avatar_url')->first() : $conversation->userOne()->select('id', 'name', 'avatar_url')->first();
        
        return response()->json([
            'data' => [
                'id' => $conversation->id,
                'other_user' => $otherUser,
                'last_message' => $conversation->last_message,
                'last_message_at' => $conversation->last_message_at,
                'unread_count' => 0
            ]
        ]);
    }
}
