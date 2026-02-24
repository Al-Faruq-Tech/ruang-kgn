<?php

namespace App\Http\Controllers\Api\Admin;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;

class AdminNotificationController extends Controller
{
    /**
     * Get all notifications for the authenticated admin
     */
    public function index(Request $request)
    {
        $limit = $request->get('limit', 10);
        
        $notifications = Auth::user()
            ->notifications()
            ->latest()
            ->paginate($limit);
            
        return response()->json($notifications);
    }
    
    /**
     * Get unread notification count
     */
    public function unreadCount()
    {
        return response()->json([
            'count' => Auth::user()->unreadNotifications()->count()
        ]);
    }
    
    /**
     * Mark a specific notification as read
     */
    public function markAsRead($id)
    {
        $notification = Auth::user()
            ->notifications()
            ->where('id', $id)
            ->firstOrFail();
            
        $notification->markAsRead();
        
        return response()->json(['message' => 'Notifikasi ditandai sudah dibaca']);
    }
    
    /**
     * Mark all notifications as read
     */
    public function markAllAsRead()
    {
        Auth::user()->unreadNotifications->markAsRead();
        
        return response()->json(['message' => 'Semua notifikasi ditandai sudah dibaca']);
    }
    
    /**
     * Delete a notification
     */
    public function destroy($id)
    {
        $notification = Auth::user()
            ->notifications()
            ->where('id', $id)
            ->firstOrFail();
            
        $notification->delete();
        
        return response()->json(['message' => 'Notifikasi dihapus']);
    }
    
    /**
     * Clear all notifications
     */
    public function clearAll()
    {
        Auth::user()->notifications()->delete();
        
        return response()->json(['message' => 'Semua notifikasi dihapus']);
    }
}
