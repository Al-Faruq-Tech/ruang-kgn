<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\Hash;
use Illuminate\Validation\ValidationException;

class AuthController extends Controller
{
    public function register(Request $request)
    {
        $request->validate([
            'name' => 'required|string|max:255',
            'email' => 'required|string|email|max:255|unique:users',
            'password' => 'required|string|min:8|confirmed',
        ]);

        $user = User::create([
            'name' => $request->name,
            'email' => $request->email,
            'password' => Hash::make($request->password),
            'coin_balance' => 0,
            'coin_balance' => 0,
            // borrow_quota removed
            'is_creator' => false, // Hanya ustadz/santri terverifikasi yang bisa menulis
            'is_creator' => false, // Hanya ustadz/santri terverifikasi yang bisa menulis
            'creator_type' => null, // null = reader, 'santri' = santri, 'ustadz' = ustadz
            'certification_status' => null,
        ]);

        $token = $user->createToken('auth_token')->plainTextToken;

        return response()->json([
            'user' => [
                'id' => $user->id,
                'name' => $user->name,
                'email' => $user->email,
                // borrow_quota removed
            ],
            'access_token' => $token,
            'token_type' => 'Bearer',
        ], 201);
    }

    public function login(Request $request)
    {
        $request->validate([
            'email' => 'required|email',
            'password' => 'required',
        ]);

        $user = User::where('email', $request->email)->first();

        if (!$user || !Hash::check($request->password, $user->password)) {
            throw ValidationException::withMessages([
                'email' => ['The provided credentials are incorrect.'],
            ]);
        }

        $token = $user->createToken('auth_token')->plainTextToken;

        return response()->json([
            'user' => [
                'id' => $user->id,
                'name' => $user->name,
                'email' => $user->email,
                'is_admin' => (bool) $user->is_admin,
                'is_creator' => (bool) $user->is_creator,
                // borrow_quota removed
            ],
            'access_token' => $token,
            'token_type' => 'Bearer',
        ]);
    }

    public function logout(Request $request)
    {
        $request->user()->currentAccessToken()->delete();

        return response()->json(['message' => 'Logged out successfully']);
    }

    public function refresh(Request $request)
    {
        // Try to get user from Bearer token in header manually
        $token = $request->bearerToken();
        
        if (!$token) {
            return response()->json([
                'message' => 'Unauthenticated.',
                'error' => 'No token provided'
            ], 401);
        }
        
        // Try to find the token in personal_access_tokens
        $accessToken = \Laravel\Sanctum\PersonalAccessToken::findToken($token);
        
        if (!$accessToken) {
            return response()->json([
                'message' => 'Unauthenticated.',
                'error' => 'Invalid or expired token'
            ], 401);
        }
        
        $user = $accessToken->tokenable;
        
        if (!$user) {
            return response()->json([
                'message' => 'Unauthenticated.',
                'error' => 'User not found'
            ], 401);
        }
        
        // Delete old tokens and create new one
        $user->tokens()->delete();
        $newToken = $user->createToken('auth_token')->plainTextToken;

        return response()->json([
            'access_token' => $newToken,
            'token_type' => 'Bearer',
        ]);
    }
    public function socialLogin(Request $request)
    {
        $request->validate([
            'token' => 'required',
            'provider' => 'required|in:google,facebook',
        ]);

        $token = $request->input('token');
        $provider = $request->input('provider');
        $socialIdColumn = $provider . '_id';

        try {
            // Verify Firebase ID Token
            $verifiedIdToken = app('firebase.auth')->verifyIdToken($token);
            $uid = $verifiedIdToken->claims()->get('sub');
            $email = $verifiedIdToken->claims()->get('email');
            $name = $verifiedIdToken->claims()->get('name') ?? $email;
            $photoUrl = $verifiedIdToken->claims()->get('picture');

            // Find user by social ID or Email
            $user = User::where($socialIdColumn, $uid)
                ->orWhere('email', $email)
                ->first();

            if ($user) {
                // Link social ID if not already linked
                if (!$user->$socialIdColumn) {
                    $user->$socialIdColumn = $uid;
                    // Update avatar if missing
                    if (!$user->avatar_url && $photoUrl) {
                        $user->avatar_url = $photoUrl;
                    }
                    $user->save();
                }
            } else {
                // Register new user
                $user = User::create([
                    'name' => $name,
                    'email' => $email,
                    'password' => Hash::make(\Illuminate\Support\Str::random(16)), // Random password
                    'avatar_url' => $photoUrl,
                    $socialIdColumn => $uid,
                    'coin_balance' => 0,
                    'is_creator' => false,
                ]);
            }

            $sanctumToken = $user->createToken('auth_token')->plainTextToken;

            return response()->json([
                'user' => [
                    'id' => $user->id,
                    'name' => $user->name,
                    'email' => $user->email,
                    'avatar_url' => $user->avatar_url,
                    'is_admin' => (bool) $user->is_admin,
                    'is_creator' => (bool) $user->is_creator,
                ],
                'access_token' => $sanctumToken,
                'token_type' => 'Bearer',
            ]);

        } catch (\Exception $e) {
            return response()->json([
                'message' => 'Invalid Token',
                'error' => $e->getMessage(),
            ], 401);
        }
    }
}
