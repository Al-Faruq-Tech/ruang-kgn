<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use App\Models\Follow;
use App\Models\User;

class FollowController extends Controller
{
    public function follow(Request $request, $id)
    {
        $userToFollow = User::findOrFail($id);
        $currentUser = $request->user();
        
        if ($currentUser->id == $userToFollow->id) {
            return response()->json(['message' => 'Cannot follow yourself'], 400);
        }
        
        Follow::firstOrCreate([
            'follower_id' => $currentUser->id,
            'followed_id' => $userToFollow->id
        ]);
        
        return response()->json(['message' => 'Followed successfully', 'is_following' => true]);
    }
    
    public function unfollow(Request $request, $id)
    {
        $userToUnfollow = User::findOrFail($id);
        $currentUser = $request->user();
        
        Follow::where('follower_id', $currentUser->id)
              ->where('followed_id', $userToUnfollow->id)
              ->delete();
              
        return response()->json(['message' => 'Unfollowed successfully', 'is_following' => false]);
    }
    
    public function check(Request $request, $id)
    {
        $isFollowing = Follow::where('follower_id', $request->user()->id)
                             ->where('followed_id', $id)
                             ->exists();
                             
        return response()->json(['is_following' => $isFollowing]);
    }
}
