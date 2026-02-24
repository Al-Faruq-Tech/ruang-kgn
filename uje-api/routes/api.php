<?php

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\UserController;
use App\Http\Controllers\Api\BookController;
use App\Http\Controllers\Api\LibraryController;
use App\Http\Controllers\Api\QuestController;
use App\Http\Controllers\Api\AchievementController;
use App\Http\Controllers\Api\DonationController;
use App\Http\Controllers\Api\FeedController;
use App\Http\Controllers\Api\ChatController;
// QuotaController removed

// Admin Controllers
use App\Http\Controllers\Api\Admin\AdminController;
use App\Http\Controllers\Api\Admin\AdminUserController;
use App\Http\Controllers\Api\Admin\AdminBookController;
use App\Http\Controllers\Api\Admin\AdminChapterController;
use App\Http\Controllers\Api\Admin\AdminQuestController;
use App\Http\Controllers\Api\Admin\AdminAchievementController;
use App\Http\Controllers\Api\Admin\AdminCoinPackageController;
use App\Http\Controllers\Api\Admin\AdminRewardController;
use App\Http\Controllers\Api\Admin\AdminQueueController;
use App\Http\Controllers\Api\Admin\AdminTransactionController;
use App\Http\Controllers\Api\Admin\AdminNotificationController;
// AdminQuotaPackageController removed
use App\Http\Controllers\Api\Admin\AdminModerationController;
use App\Http\Controllers\Api\Admin\BedahKaryaAdminController;
use App\Http\Controllers\Api\Admin\DonationAdminController;
use App\Http\Controllers\Api\ContentReportController;

Route::prefix('v1')->group(function () {
    
    // Auth routes (public) - Rate limited to prevent brute force
    Route::prefix('auth')->middleware('throttle:5,1')->group(function () {
        Route::post('/login', [AuthController::class, 'login']);
        Route::post('/register', [AuthController::class, 'register']);
        Route::post('/forgot-password', [App\Http\Controllers\Api\PasswordResetController::class, 'forgotPassword']);
        Route::post('/reset-password', [App\Http\Controllers\Api\PasswordResetController::class, 'resetPassword']);
        // tapi tidak menggunakan auth:sanctum middleware agar bisa handle expired token
        Route::post('/refresh', [AuthController::class, 'refresh']);
        Route::post('/logout', [AuthController::class, 'logout'])->middleware('auth:sanctum');
        Route::post('/social-login', [AuthController::class, 'socialLogin']);
    });
    
    // Content routes (public)
    Route::get('/explore/feed', [BookController::class, 'exploreFeed']);
    Route::get('/books/search', [BookController::class, 'search']);
    Route::get('/books', [BookController::class, 'index']);
    Route::get('/books/{id}', [BookController::class, 'show']);
    Route::get('/books/{id}/chapters', [BookController::class, 'chapters']);
    Route::get('/chapters/{id}', [BookController::class, 'chapter']);
    Route::get('/books/{bookId}/reviews', [ReviewController::class, 'index']);
    
    Route::get('/users/{id}', [UserController::class, 'show'])->where('id', '[0-9]+');
    
    // Protected routes
    Route::middleware('auth:sanctum')->group(function () {
        
        // User routes
        Route::get('/users/me', [UserController::class, 'me']);
        Route::put('/users/me', [UserController::class, 'update']);
        Route::get('/users/me/stats', [UserController::class, 'stats']);
        Route::get('/users/me/wallet', [UserController::class, 'wallet']);
        Route::get('/users/me/inventory', [UserController::class, 'inventory']);
        Route::post('/users/me/topics', [UserController::class, 'saveTopics']);
        Route::post('/users/me/fcm-token', [UserController::class, 'updateFcmToken']);
        Route::post('/users/me/avatar', [UserController::class, 'uploadAvatar']);
        Route::post('/users/me/change-password', [UserController::class, 'changePassword']);
        Route::get('/users/me/streak-history', [UserController::class, 'streakHistory']);
        Route::put('/users/me/reading-time', [UserController::class, 'updateReadingTime']);
        
        // Verification routes (untuk pengajuan menjadi penulis)
        Route::post('/users/me/request-verification', [UserController::class, 'requestVerification']);
        Route::get('/users/me/verification-status', [UserController::class, 'verificationStatus']);
        Route::delete('/users/me/cancel-verification', [UserController::class, 'cancelVerification']);
        
        // Reading Heartbeat (Secure)
        Route::post('/reading/heartbeat', [ReadingController::class, 'heartbeat']);
        Route::get('/library', [LibraryController::class, 'index']);
        Route::post('/library', [LibraryController::class, 'store']);
        Route::put('/library/{id}', [LibraryController::class, 'update']);
        Route::delete('/library/{id}', [LibraryController::class, 'destroy']);
        Route::post('/books/{id}/finish', [LibraryController::class, 'finish']);
        
        // Quest routes
        Route::get('/quests/daily', [QuestController::class, 'daily']);
        Route::get('/quests/weekly', [QuestController::class, 'weekly']);
        Route::post('/quests/{id}/complete', [QuestController::class, 'complete']);
        Route::get('/quests/streak', [QuestController::class, 'streak']);
        Route::get('/quests/leaderboard', [QuestController::class, 'leaderboard']);
        
        // Achievement routes
        Route::get('/achievements', [AchievementController::class, 'index']);
        Route::post('/achievements/{id}/claim', [AchievementController::class, 'claim']);
        
        // Bookmark routes
        Route::get('/bookmarks', [BookmarkController::class, 'index']);
        Route::post('/bookmarks', [BookmarkController::class, 'store']);
        Route::delete('/bookmarks/{id}', [BookmarkController::class, 'destroy']);
        
        // Review routes (Protected)
        Route::post('/books/{bookId}/reviews', [ReviewController::class, 'store']);
        
        // Shop routes
        Route::get('/shop/packages', [ShopController::class, 'packages']);
        Route::get('/shop/rewards', [ShopController::class, 'rewards']);
        // purchaseQuota route removed
        Route::post('/shop/redeem/{id}', [ShopController::class, 'redeem']);
        Route::get('/transactions', [ShopController::class, 'transactions']);
        
        // Quota routes removed
        
        // Queue routes
        Route::post('/books/{id}/queue/join', [QueueController::class, 'join']);
        Route::delete('/books/{id}/queue/leave', [QueueController::class, 'leave']);
        Route::get('/books/{id}/queue/status', [QueueController::class, 'status']);
        Route::post('/books/{id}/queue/skip', [QueueController::class, 'skip']);
        
        // Follow routes
        Route::post('/users/{id}/follow', [App\Http\Controllers\Api\FollowController::class, 'follow']);
        Route::delete('/users/{id}/follow', [App\Http\Controllers\Api\FollowController::class, 'unfollow']);
        Route::get('/users/{id}/follow-status', [App\Http\Controllers\Api\FollowController::class, 'check']);
        
        // Comment routes
        Route::get('/chapters/{id}/comments', [App\Http\Controllers\Api\CommentController::class, 'index']);
        Route::post('/chapters/{id}/comments', [App\Http\Controllers\Api\CommentController::class, 'store']);
        Route::delete('/comments/{id}', [App\Http\Controllers\Api\CommentController::class, 'destroy']);
        
        // [DISABLED] Power-up routes temporarily disabled for MVP
        // Route::get('/power-ups', [\App\Http\Controllers\Api\PowerUpController::class, 'index']);
        // Route::get('/power-ups/mine', [\App\Http\Controllers\Api\PowerUpController::class, 'userPowerUps']);
        // Route::post('/power-ups/{id}/purchase', [\App\Http\Controllers\Api\PowerUpController::class, 'purchase']);
        // Route::post('/power-ups/{id}/activate', [\App\Http\Controllers\Api\PowerUpController::class, 'activate']);
        // Route::get('/power-ups/active/{type}', [\App\Http\Controllers\Api\PowerUpController::class, 'checkActive']);
        
        // Creator routes
        Route::get('/creator/stats', [CreatorController::class, 'stats']);
        Route::get('/creator/content', [CreatorController::class, 'content']);
        Route::post('/creator/content', [CreatorController::class, 'store']);
        Route::put('/creator/content/{id}', [CreatorController::class, 'update']);
        Route::post('/creator/upload-image', [CreatorController::class, 'uploadImage']);
        Route::post('/creator/content/{id}/chapters', [CreatorController::class, 'storeChapter']);
        Route::put('/creator/content/{id}/chapters/{chapterId}', [CreatorController::class, 'updateChapter']);
        Route::delete('/creator/content/{id}', [CreatorController::class, 'destroy']);
        
        // Social / Generic Comments
        Route::get('/social/comments', [App\Http\Controllers\Api\CommentController::class, 'socialIndex']);
        Route::post('/social/comments', [App\Http\Controllers\Api\CommentController::class, 'socialStore']);
        Route::delete('/social/comments/{id}', [App\Http\Controllers\Api\CommentController::class, 'destroy']);
        
        // Content Reports (user submitted)
        Route::post('/reports', [ContentReportController::class, 'store']);
        Route::get('/reports/mine', [ContentReportController::class, 'myReports']);
        Route::get('/reports/reasons', [ContentReportController::class, 'reasons']);
        
        // Contest routes
        Route::get('/contests', [App\Http\Controllers\Api\ContestController::class, 'index']);
        Route::get('/contests/{id}', [App\Http\Controllers\Api\ContestController::class, 'show']);
        Route::post('/contests/{id}/submit', [App\Http\Controllers\Api\ContestController::class, 'submit']);
        Route::get('/contests/{id}/my-submission', [App\Http\Controllers\Api\ContestController::class, 'mySubmission']);
        Route::get('/contests/{id}/results', [App\Http\Controllers\Api\ContestController::class, 'results']);
        
        // Discussion routes
        Route::get('/discussions/rooms', [App\Http\Controllers\Api\DiscussionController::class, 'rooms']);
        Route::get('/discussions/rooms/{id}/threads', [App\Http\Controllers\Api\DiscussionController::class, 'threads']);
        Route::get('/discussions/threads/{id}', [App\Http\Controllers\Api\DiscussionController::class, 'thread']);
        Route::post('/discussions/rooms/{id}/threads', [App\Http\Controllers\Api\DiscussionController::class, 'createThread']);
        Route::post('/discussions/threads/{id}/replies', [App\Http\Controllers\Api\DiscussionController::class, 'reply']);
        Route::post('/discussions/react', [App\Http\Controllers\Api\DiscussionController::class, 'react']);
        
        // Bedah Karya
        Route::get('/bedah-karya', [BedahKaryaController::class, 'index']);
        Route::post('/bedah-karya', [BedahKaryaController::class, 'store']);
        
        // Kotak Amal (Giving)
        Route::get('/donations/campaigns', [DonationController::class, 'index']);
        Route::post('/donations/campaigns/{id}/donate', [DonationController::class, 'donate']);
        
        // Feed
        Route::prefix('feed')->group(function () {
            Route::get('/', [FeedController::class, 'index']);
            Route::post('/', [FeedController::class, 'store']);
            Route::post('/{id}/like', [FeedController::class, 'like']);
        });

        // Chat / Obrolan
        Route::prefix('chat')->group(function () {
            Route::get('/conversations', [ChatController::class, 'conversations']);
            Route::post('/conversations', [ChatController::class, 'createConversation']);
            Route::get('/conversations/{id}/messages', [ChatController::class, 'messages']);
            Route::post('/conversations/{id}/messages', [ChatController::class, 'sendMessage']);
        });
    });
    
    // Tinta Emas routes (requires auth + tinta_emas role)
    Route::prefix('tinta-emas')->middleware(['auth:sanctum', 'tinta_emas'])->group(function () {
        Route::get('/bedah-karya', [\App\Http\Controllers\Api\Mentor\BedahKaryaTintaEmasController::class, 'index']);
        Route::get('/bedah-karya/{id}', [\App\Http\Controllers\Api\Mentor\BedahKaryaTintaEmasController::class, 'show']);
        Route::put('/bedah-karya/{id}/status', [\App\Http\Controllers\Api\Mentor\BedahKaryaTintaEmasController::class, 'updateStatus']);
    });
    
    // Admin routes (requires auth + admin role)
    Route::prefix('admin')->middleware(['auth:sanctum', 'admin'])->group(function () {
        
        // Dashboard
        Route::get('/stats', [AdminController::class, 'stats']);
        Route::get('/reports/revenue', [AdminController::class, 'revenueReport']);
        
        // Admin Notifications
        Route::get('/notifications', [AdminNotificationController::class, 'index']);
        Route::get('/notifications/unread-count', [AdminNotificationController::class, 'unreadCount']);
        Route::post('/notifications/mark-all-read', [AdminNotificationController::class, 'markAllAsRead']);
        Route::post('/notifications/{id}/read', [AdminNotificationController::class, 'markAsRead']);
        Route::delete('/notifications/clear-all', [AdminNotificationController::class, 'clearAll']);
        Route::delete('/notifications/{id}', [AdminNotificationController::class, 'destroy']);
        
        // Users management
        Route::get('/users', [AdminUserController::class, 'index']);
        Route::get('/users/export', [AdminUserController::class, 'export']);
        
        // Verification management (santri/ustadz) - MUST be before /users/{user}
        Route::get('/users/verification-requests', [AdminUserController::class, 'verificationRequests']);
        Route::post('/users/{user}/approve-verification', [AdminUserController::class, 'approveVerification']);
        Route::post('/users/{user}/reject-verification', [AdminUserController::class, 'rejectVerification']);
        
        Route::get('/users/{user}', [AdminUserController::class, 'show']);
        Route::post('/users', [AdminUserController::class, 'store']);
        Route::put('/users/{user}', [AdminUserController::class, 'update']);
        Route::delete('/users/{user}', [AdminUserController::class, 'destroy']);
        Route::post('/users/{user}/ban', [AdminUserController::class, 'toggleBan']);
        Route::post('/users/{user}/adjust-balance', [AdminUserController::class, 'adjustBalance']);
        Route::post('/users/bulk-ban', [AdminUserController::class, 'bulkBan']);
        
        // Books management
        Route::get('/books', [AdminBookController::class, 'index']);
        Route::get('/books/genres', [AdminBookController::class, 'genres']);
        Route::get('/books/{book}', [AdminBookController::class, 'show']);
        Route::post('/books', [AdminBookController::class, 'store']);
        Route::put('/books/{book}', [AdminBookController::class, 'update']);
        Route::delete('/books/{book}', [AdminBookController::class, 'destroy']);
        Route::post('/books/{book}/toggle-featured', [AdminBookController::class, 'toggleFeatured']);
        Route::post('/books/{book}/toggle-trending', [AdminBookController::class, 'toggleTrending']);
        Route::post('/books/bulk-status', [AdminBookController::class, 'bulkUpdateStatus']);
        
        // Chapters management
        Route::get('/books/{book}/chapters', [AdminChapterController::class, 'index']);
        Route::get('/books/{book}/chapters/{chapter}', [AdminChapterController::class, 'show']);
        Route::post('/books/{book}/chapters', [AdminChapterController::class, 'store']);
        Route::put('/books/{book}/chapters/{chapter}', [AdminChapterController::class, 'update']);
        Route::delete('/books/{book}/chapters/{chapter}', [AdminChapterController::class, 'destroy']);
        Route::post('/books/{book}/chapters/reorder', [AdminChapterController::class, 'reorder']);
        Route::post('/books/{book}/chapters/{chapter}/toggle-lock', [AdminChapterController::class, 'toggleLock']);
        Route::put('/books/{book}/chapters/{chapter}/price', [AdminChapterController::class, 'updatePrice']);
        
        // Quests management
        Route::get('/quests', [AdminQuestController::class, 'index']);
        Route::get('/quests/stats', [AdminQuestController::class, 'stats']);
        Route::get('/quests/{quest}', [AdminQuestController::class, 'show']);
        Route::post('/quests', [AdminQuestController::class, 'store']);
        Route::put('/quests/{quest}', [AdminQuestController::class, 'update']);
        Route::delete('/quests/{quest}', [AdminQuestController::class, 'destroy']);
        Route::post('/quests/{quest}/toggle-active', [AdminQuestController::class, 'toggleActive']);
        Route::post('/quests/{quest}/duplicate', [AdminQuestController::class, 'duplicate']);
        
        // Achievements management
        Route::get('/achievements', [AdminAchievementController::class, 'index']);
        Route::get('/achievements/types', [AdminAchievementController::class, 'types']);
        Route::get('/achievements/icons', [AdminAchievementController::class, 'icons']);
        Route::get('/achievements/{achievement}', [AdminAchievementController::class, 'show']);
        Route::post('/achievements', [AdminAchievementController::class, 'store']);
        Route::put('/achievements/{achievement}', [AdminAchievementController::class, 'update']);
        Route::delete('/achievements/{achievement}', [AdminAchievementController::class, 'destroy']);
        
        // Coin packages management
        Route::get('/coin-packages', [AdminCoinPackageController::class, 'index']);
        Route::get('/coin-packages/{coinPackage}', [AdminCoinPackageController::class, 'show']);
        Route::post('/coin-packages', [AdminCoinPackageController::class, 'store']);
        Route::put('/coin-packages/{coinPackage}', [AdminCoinPackageController::class, 'update']);
        Route::delete('/coin-packages/{coinPackage}', [AdminCoinPackageController::class, 'destroy']);
        Route::post('/coin-packages/{coinPackage}/toggle-popular', [AdminCoinPackageController::class, 'togglePopular']);
        
        // Quota packages management removed
        
        // Rewards management
        Route::get('/rewards', [AdminRewardController::class, 'index']);
        Route::get('/rewards/types', [AdminRewardController::class, 'types']);
        Route::get('/rewards/low-stock', [AdminRewardController::class, 'lowStock']);
        Route::get('/rewards/{reward}', [AdminRewardController::class, 'show']);
        Route::post('/rewards', [AdminRewardController::class, 'store']);
        Route::put('/rewards/{reward}', [AdminRewardController::class, 'update']);
        Route::delete('/rewards/{reward}', [AdminRewardController::class, 'destroy']);
        Route::put('/rewards/{reward}/stock', [AdminRewardController::class, 'updateStock']);
        
        // Queue management
        Route::get('/queues', [AdminQueueController::class, 'index']);
        Route::get('/queues/stats', [AdminQueueController::class, 'stats']);
        Route::get('/queues/book/{bookId}', [AdminQueueController::class, 'show']);
        Route::post('/queues/{queueId}/bump', [AdminQueueController::class, 'bump']);
        Route::delete('/queues/{queueId}', [AdminQueueController::class, 'remove']);
        Route::delete('/queues/book/{bookId}/clear', [AdminQueueController::class, 'clear']);
        
        // Transactions
        Route::get('/transactions', [AdminTransactionController::class, 'index']);
        Route::get('/transactions/stats', [AdminTransactionController::class, 'stats']);
        Route::get('/transactions/types', [AdminTransactionController::class, 'types']);
        Route::get('/transactions/export', [AdminTransactionController::class, 'export']);
        Route::get('/transactions/{transaction}', [AdminTransactionController::class, 'show']);
        
        // Content Moderation
        Route::get('/moderation/queue', [AdminModerationController::class, 'queue']);
        Route::get('/moderation/stats', [AdminModerationController::class, 'stats']);
        Route::get('/moderation/categories', [AdminModerationController::class, 'categories']);
        Route::get('/moderation/ratings', [AdminModerationController::class, 'ratings']);
        Route::get('/moderation/{id}', [AdminModerationController::class, 'show']);
        Route::post('/moderation/{id}/approve', [AdminModerationController::class, 'approve']);
        Route::post('/moderation/{id}/reject', [AdminModerationController::class, 'reject']);
        
        // Content Reports Management
        Route::get('/moderation/reports', [AdminModerationController::class, 'reports']);
        Route::post('/reports/{id}/resolve', [AdminModerationController::class, 'resolveReport']);
        
        // Contest Management
        Route::get('/contests', [App\Http\Controllers\Api\Admin\AdminContestController::class, 'index']);
        Route::get('/contests/{id}', [App\Http\Controllers\Api\Admin\AdminContestController::class, 'show']);
        Route::post('/contests', [App\Http\Controllers\Api\Admin\AdminContestController::class, 'store']);
        Route::put('/contests/{id}', [App\Http\Controllers\Api\Admin\AdminContestController::class, 'update']);
        Route::delete('/contests/{id}', [App\Http\Controllers\Api\Admin\AdminContestController::class, 'destroy']);
        Route::get('/contests/{id}/submissions', [App\Http\Controllers\Api\Admin\AdminContestController::class, 'submissions']);
        Route::put('/contests/submissions/{id}/score', [App\Http\Controllers\Api\Admin\AdminContestController::class, 'scoreSubmission']);
        Route::post('/contests/{id}/judges', [App\Http\Controllers\Api\Admin\AdminContestController::class, 'assignJudge']);
        Route::delete('/contests/{contestId}/judges/{userId}', [App\Http\Controllers\Api\Admin\AdminContestController::class, 'removeJudge']);
        Route::post('/contests/{id}/announce', [App\Http\Controllers\Api\Admin\AdminContestController::class, 'announceWinners']);
        
        // Discussion Management
        Route::get('/discussions/rooms', [App\Http\Controllers\Api\Admin\AdminDiscussionController::class, 'rooms']);
        Route::post('/discussions/rooms', [App\Http\Controllers\Api\Admin\AdminDiscussionController::class, 'storeRoom']);
        Route::put('/discussions/rooms/{id}', [App\Http\Controllers\Api\Admin\AdminDiscussionController::class, 'updateRoom']);
        Route::delete('/discussions/rooms/{id}', [App\Http\Controllers\Api\Admin\AdminDiscussionController::class, 'destroyRoom']);
        Route::get('/discussions/threads', [App\Http\Controllers\Api\Admin\AdminDiscussionController::class, 'threads']);
        Route::post('/discussions/threads/{id}/pin', [App\Http\Controllers\Api\Admin\AdminDiscussionController::class, 'togglePin']);
        Route::post('/discussions/threads/{id}/lock', [App\Http\Controllers\Api\Admin\AdminDiscussionController::class, 'toggleLock']);
        Route::delete('/discussions/threads/{id}', [App\Http\Controllers\Api\Admin\AdminDiscussionController::class, 'destroyThread']);
        Route::delete('/discussions/replies/{id}', [App\Http\Controllers\Api\Admin\AdminDiscussionController::class, 'destroyReply']);
        Route::post('/discussions/replies/{id}/solution', [App\Http\Controllers\Api\Admin\AdminDiscussionController::class, 'markSolution']);
        
        // Bedah Karya Admin
        Route::get('/bedah-karya', [BedahKaryaAdminController::class, 'index']);
        Route::get('/bedah-karya/{id}', [BedahKaryaAdminController::class, 'show']);
        Route::put('/bedah-karya/{id}/status', [BedahKaryaAdminController::class, 'updateStatus']);

        // Kotak Amal Admin
        Route::get('/donations/campaigns', [DonationAdminController::class, 'index']);
        Route::post('/donations/campaigns', [DonationAdminController::class, 'store']);
        Route::get('/donations/campaigns/{id}', [DonationAdminController::class, 'show']);
        Route::get('/donations/transactions', [DonationAdminController::class, 'recentTransactions']);
    });
});
