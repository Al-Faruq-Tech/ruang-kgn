<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use App\Models\User;
use App\Models\Transaction;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Illuminate\Validation\Rule;

class AdminUserController extends Controller
{
    /**
     * Get paginated list of users with filters
     */
    public function index(Request $request)
    {
        $query = User::query();

        // Search filter
        if ($search = $request->get('search')) {
            $query->where(function ($q) use ($search) {
                $q->where('name', 'like', "%{$search}%")
                  ->orWhere('email', 'like', "%{$search}%");
            });
        }

        // Role filter
        if ($role = $request->get('role')) {
            if ($role === 'admin') {
                $query->where('is_admin', true);
            } elseif ($role === 'creator') {
                $query->where('is_creator', true);
            } elseif ($role === 'reader') {
                $query->where('is_admin', false)->where('is_creator', false);
            }
        }

        // Status filter
        if ($status = $request->get('status')) {
            if ($status === 'active') {
                $query->where('is_banned', false)->whereNotNull('email_verified_at');
            } elseif ($status === 'banned') {
                $query->where('is_banned', true);
            } elseif ($status === 'pending') {
                $query->whereNull('email_verified_at');
            }
        }
        
        // Verification status filter (for santri/ustadz)
        if ($verificationStatus = $request->get('verification_status')) {
            if ($verificationStatus === 'pending') {
                $query->where('certification_status', 'pending');
            } elseif ($verificationStatus === 'approved') {
                $query->where('certification_status', 'approved');
            } elseif ($verificationStatus === 'rejected') {
                $query->where('certification_status', 'rejected');
            }
        }

        // Date range filter
        if ($from = $request->get('from')) {
            $query->where('created_at', '>=', $from);
        }
        if ($to = $request->get('to')) {
            $query->where('created_at', '<=', $to);
        }

        // Sorting
        $sortBy = $request->get('sort_by', 'created_at');
        $sortOrder = $request->get('sort_order', 'desc');
        $query->orderBy($sortBy, $sortOrder);

        $users = $query->paginate($request->get('per_page', 15));

        return response()->json([
            'data' => $users->items(),
            'meta' => [
                'current_page' => $users->currentPage(),
                'last_page' => $users->lastPage(),
                'per_page' => $users->perPage(),
                'total' => $users->total(),
            ],
        ]);
    }

    /**
     * Get single user details
     */
    public function show(User $user)
    {
        $user->load(['transactions' => function ($q) {
            $q->latest()->limit(10);
        }]);

        return response()->json([
            'data' => $user,
        ]);
    }

    /**
     * Create new user
     */
    public function store(Request $request)
    {
        $validated = $request->validate([
            'name' => 'required|string|max:255',
            'email' => 'required|email|unique:users,email',
            'password' => 'required|string|min:8',
            'is_admin' => 'boolean',
            'is_creator' => 'boolean',
            'coin_balance' => 'integer|min:0',
            'point_balance' => 'integer|min:0',
        ]);

        $validated['password'] = Hash::make($validated['password']);
        $validated['email_verified_at'] = now();

        $user = User::create($validated);

        return response()->json([
            'message' => 'User created successfully',
            'data' => $user,
        ], 201);
    }

    /**
     * Update user
     */
    public function update(Request $request, User $user)
    {
        $validated = $request->validate([
            'name' => 'sometimes|string|max:255',
            'email' => ['sometimes', 'email', Rule::unique('users')->ignore($user->id)],
            'password' => 'sometimes|string|min:8',
            'bio' => 'sometimes|nullable|string',
            'avatar_url' => 'sometimes|nullable|url',
            'is_admin' => 'sometimes|boolean',
            'is_creator' => 'sometimes|boolean',
            'coin_balance' => 'nullable|integer|min:0',
            'point_balance' => 'nullable|integer|min:0',
            'current_streak' => 'nullable|integer|min:0',
        ]);

        if (isset($validated['password'])) {
            $validated['password'] = Hash::make($validated['password']);
        }

        $user->update($validated);

        return response()->json([
            'message' => 'User updated successfully',
            'data' => $user->fresh(),
        ]);
    }

    /**
     * Delete user
     */
    public function destroy(User $user)
    {
        // Prevent deleting yourself
        if ($user->id === auth()->id()) {
            return response()->json([
                'message' => 'Cannot delete your own account',
            ], 400);
        }

        $user->delete();

        return response()->json([
            'message' => 'User deleted successfully',
        ]);
    }

    /**
     * Ban or unban user
     */
    public function toggleBan(Request $request, User $user)
    {
        // Prevent banning yourself
        if ($user->id === auth()->id()) {
            return response()->json([
                'message' => 'Cannot ban your own account',
            ], 400);
        }

        $user->is_banned = !$user->is_banned;
        $user->banned_at = $user->is_banned ? now() : null;
        $user->ban_reason = $user->is_banned ? $request->get('reason', 'Banned by admin') : null;
        $user->save();

        return response()->json([
            'message' => $user->is_banned ? 'User banned successfully' : 'User unbanned successfully',
            'data' => $user->fresh(),
        ]);
    }

    /**
     * Adjust user's coin or point balance
     */
    public function adjustBalance(Request $request, User $user)
    {
        $validated = $request->validate([
            'type' => 'required|in:coin,point',
            'amount' => 'required|integer',
            'reason' => 'required|string|max:255',
        ]);

        $field = $validated['type'] === 'coin' ? 'coin_balance' : 'point_balance';
        $newBalance = $user->{$field} + $validated['amount'];

        if ($newBalance < 0) {
            return response()->json([
                'message' => 'Insufficient balance',
            ], 400);
        }

        $user->{$field} = $newBalance;
        $user->save();

        // Log transaction
        Transaction::create([
            'user_id' => $user->id,
            'type' => $validated['amount'] > 0 ? 'earn' : 'spend',
            'amount' => abs($validated['amount']),
            'currency' => $validated['type'],
            'description' => 'Admin adjustment: ' . $validated['reason'],
            'reference_id' => 'ADMIN-' . auth()->id(),
        ]);

        return response()->json([
            'message' => 'Balance adjusted successfully',
            'data' => [
                'user_id' => $user->id,
                'new_balance' => $newBalance,
                'type' => $validated['type'],
            ],
        ]);
    }

    /**
     * Bulk ban users
     */
    public function bulkBan(Request $request)
    {
        $validated = $request->validate([
            'user_ids' => 'required|array',
            'user_ids.*' => 'exists:users,id',
            'reason' => 'string|max:255',
        ]);

        // Exclude current user
        $userIds = array_filter($validated['user_ids'], fn($id) => $id != auth()->id());

        User::whereIn('id', $userIds)->update([
            'is_banned' => true,
            'banned_at' => now(),
            'ban_reason' => $validated['reason'] ?? 'Bulk banned by admin',
        ]);

        return response()->json([
            'message' => count($userIds) . ' users banned successfully',
        ]);
    }

    /**
     * Export users to CSV
     */
    public function export(Request $request)
    {
        $users = User::all(['id', 'name', 'email', 'coin_balance', 'point_balance', 'current_streak', 'created_at']);

        $csv = "ID,Name,Email,Coins,Points,Streak,Created At\n";
        foreach ($users as $user) {
            $csv .= "{$user->id},{$user->name},{$user->email},{$user->coin_balance},{$user->point_balance},{$user->current_streak},{$user->created_at}\n";
        }

        return response($csv, 200, [
            'Content-Type' => 'text/csv',
            'Content-Disposition' => 'attachment; filename="users_export.csv"',
        ]);
    }
    
    /**
     * Approve user verification request (santri/ustadz)
     */
    public function approveVerification(Request $request, User $user)
    {
        if ($user->certification_status !== 'pending') {
            return response()->json([
                'message' => 'User tidak memiliki pengajuan verifikasi yang pending'
            ], 400);
        }
        
        $user->update([
            'is_creator' => true,
            'certification_status' => 'approved',
        ]);
        
        // Dispatch broadcast event
        event(new \App\Events\VerificationReviewed($user->id, 'approved', 'Selamat! Pengajuan verifikasi Anda telah disetujui.'));
        
        // Notification
        $user->notify(new \App\Notifications\ApplicationStatusNotification('approved'));
        
        
        return response()->json([
            'message' => 'Verifikasi ' . $user->creator_type . ' berhasil disetujui',
            'data' => $user->fresh()
        ]);
    }
    
    /**
     * Reject user verification request
     */
    public function rejectVerification(Request $request, User $user)
    {
        $request->validate([
            'reason' => 'sometimes|string|max:500'
        ]);
        
        if ($user->certification_status !== 'pending') {
            return response()->json([
                'message' => 'User tidak memiliki pengajuan verifikasi yang pending'
            ], 400);
        }
        
        $user->update([
            'is_creator' => false,
            'certification_status' => 'rejected',
            'verification_rejected_reason' => $request->reason,
        ]);
        
        // Dispatch broadcast event
        event(new \App\Events\VerificationReviewed($user->id, 'rejected', $request->reason));
        
        // Notification
        $user->notify(new \App\Notifications\ApplicationStatusNotification('rejected', $request->reason));
        
        
        return response()->json([
            'message' => 'Pengajuan verifikasi ditolak',
            'data' => $user->fresh()
        ]);
    }
    
    /**
     * Get verification requests (pending only)
     */
    public function verificationRequests(Request $request)
    {
        $query = User::where('certification_status', 'pending')
            ->orderBy('verification_requested_at', 'asc');
            
        $users = $query->paginate($request->get('per_page', 15));
        
        return response()->json([
            'data' => $users->items(),
            'meta' => [
                'current_page' => $users->currentPage(),
                'last_page' => $users->lastPage(),
                'per_page' => $users->perPage(),
                'total' => $users->total(),
            ],
        ]);
    }
}
