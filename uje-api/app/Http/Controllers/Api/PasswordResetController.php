<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Mail;
use Illuminate\Support\Facades\Password;
use Illuminate\Support\Str;
use App\Models\User;
use Carbon\Carbon;

class PasswordResetController extends Controller
{
    public function forgotPassword(Request $request)
    {
        $request->validate(['email' => 'required|email']);

        $user = User::where('email', $request->email)->first();

        if (!$user) {
            // Return success even if email doesn't exist to prevent enumeration
            return response()->json(['message' => 'Jika email terdaftar, link reset password akan dikirim.']);
        }

        $token = Str::random(60);

        // Store token
        DB::table('password_reset_tokens')->updateOrInsert(
            ['email' => $request->email],
            [
                'email' => $request->email,
                'token' => Hash::make($token),
                'created_at' => Carbon::now()
            ]
        );

        // In a real app, send email. For this MVP/Dev environment, we'll log it or return it if debug mode?
        // Better to simulate email sending log.
        // For now, let's just log it to laravel.log so developer can see it.
        \Illuminate\Support\Facades\Log::info("Password reset token for {$user->email}: {$token}");
        \Illuminate\Support\Facades\Log::info("Reset Link: " . env('VITE_APP_URL', 'http://localhost:5173') . "/reset-password?token={$token}&email={$request->email}");

        return response()->json(['message' => 'Link reset password telah dikirim ke email Anda. (Cek log untuk dev)']);
    }

    public function resetPassword(Request $request)
    {
        $request->validate([
            'token' => 'required',
            'email' => 'required|email',
            'password' => 'required|min:8|confirmed',
        ]);

        $record = DB::table('password_reset_tokens')
            ->where('email', $request->email)
            ->first();

        if (!$record || !Hash::check($request->token, $record->token)) {
            return response()->json(['message' => 'Token tidak valid.'], 400);
        }

        // Check expiration (e.g. 60 mins)
        if (Carbon::parse($record->created_at)->addMinutes(60)->isPast()) {
            DB::table('password_reset_tokens')->where('email', $request->email)->delete();
            return response()->json(['message' => 'Token kadaluarsa.'], 400);
        }

        $user = User::where('email', $request->email)->first();
        
        if (!$user) {
            return response()->json(['message' => 'User tidak ditemukan.'], 404);
        }

        $user->forceFill([
            'password' => Hash::make($request->password)
        ])->save();

        // Delete token
        DB::table('password_reset_tokens')->where('email', $request->email)->delete();

        return response()->json(['message' => 'Password berhasil diubah. Silakan login.']);
    }
}
