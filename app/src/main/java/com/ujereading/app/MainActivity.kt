package com.ujereading.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavBackStackEntry
import com.ujereading.app.ui.screens.LoginScreen
import com.ujereading.app.ui.screens.SplashScreen
import com.ujereading.app.ui.screens.RegisterScreen
import com.ujereading.app.ui.screens.ForgotPasswordScreen
import com.ujereading.app.ui.screens.SearchScreen
import com.ujereading.app.ui.screens.EditProfileScreen
import com.ujereading.app.ui.screens.TransactionHistoryScreen
import com.ujereading.app.ui.screens.AchievementsScreen
import com.ujereading.app.ui.screens.TopicSelectionScreen
import com.ujereading.app.ui.screens.HomeScreen
import com.ujereading.app.ui.screens.PlaceholderScreen
import com.ujereading.app.ui.screens.ExploreScreen
import com.ujereading.app.ui.screens.BookDetailScreen
import com.ujereading.app.ui.screens.ArticleDetailScreen
import com.ujereading.app.ui.screens.PostDetailScreen
import com.ujereading.app.ui.screens.SerialDetailScreen
import com.ujereading.app.ui.screens.ReaderScreen
import com.ujereading.app.ui.screens.CreatorDashboardScreen
import com.ujereading.app.ui.screens.CreateStoryScreen
import com.ujereading.app.ui.screens.WritePartScreen
import com.ujereading.app.ui.screens.EditorScreen
import com.ujereading.app.ui.screens.LibraryScreen
import com.ujereading.app.ui.screens.ProfileScreen
import com.ujereading.app.ui.screens.AboutKgnScreen
import com.ujereading.app.ui.screens.ShopScreen
import com.ujereading.app.ui.screens.QuestScreen
import com.ujereading.app.ui.screens.ChangePasswordScreen
import com.ujereading.app.ui.screens.NotificationsScreen
import com.ujereading.app.ui.screens.MyWritingsScreen
import com.ujereading.app.ui.screens.SettingsScreen
import com.ujereading.app.ui.screens.VerificationRequestScreen
import com.ujereading.app.ui.screens.ContestListScreen
import com.ujereading.app.ui.screens.GameScreen
import com.ujereading.app.ui.screens.SocialScreen
import com.ujereading.app.ui.screens.ContestDetailScreen
import com.ujereading.app.ui.screens.DiscussionThreadsScreen
import com.ujereading.app.ui.screens.DiscussionDetailScreen
import com.ujereading.app.ui.screens.DiscussionScreen
import com.ujereading.app.ui.screens.UserProfileScreen
import com.ujereading.app.ui.screens.DMScreen
import com.ujereading.app.ui.screens.ChatScreen
import com.ujereading.app.ui.screens.CreateThreadScreen
import com.ujereading.app.ui.screens.BedahKaryaScreen
import com.ujereading.app.ui.screens.GivingScreen
import com.ujereading.app.ui.screens.UploadKaryaScreen
import com.ujereading.app.ui.screens.ReviewDetailScreen
import com.ujereading.app.ui.screens.ConflictMaterialScreen
import com.ujereading.app.ui.screens.ShowDontTellMaterialScreen
import com.ujereading.app.ui.screens.WebinarVideoScreen
import com.ujereading.app.ui.screens.bedahkarya.TintaEmasDashboardScreen
import com.ujereading.app.ui.screens.bedahkarya.TintaEmasReviewDetailScreen
import com.ujereading.app.ui.theme.RuangKGNTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.ujereading.app.data.local.UserPreferences
import kotlinx.coroutines.delay

import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var userPreferences: UserPreferences

    @Inject
    lateinit var realTimeService: com.ujereading.app.data.service.RealTimeService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Connect RealTimeService
        lifecycleScope.launch {
            kotlinx.coroutines.flow.combine(
                userPreferences.userId,
                userPreferences.accessToken
            ) { userId, token ->
                Pair(userId, token)
            }.collect { (userId, token) ->
                if (userId != null && token != null) {
                    realTimeService.connect(userId, token)
                } else {
                    realTimeService.disconnect()
                }
            }
        }

        // Listen for RealTime Events
        lifecycleScope.launch {
            realTimeService.events.collect { event ->
                when (event) {
                    is com.ujereading.app.data.service.RealTimeEvent.StoryReviewed -> {
                        // Show Notification/Toast
                        // Parsing JSON in a real app, simpler here
                        android.widget.Toast.makeText(this@MainActivity, "Story Update: ${event.data}", android.widget.Toast.LENGTH_LONG).show()
                    }
                    is com.ujereading.app.data.service.RealTimeEvent.VerificationReviewed -> {
                         android.widget.Toast.makeText(this@MainActivity, "Verification Update: ${event.data}", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        setContent {
            // val context = LocalContext.current // Not used for prefs anymore
            // val userPreferences = remember { UserPreferences(context) } // Injected
            val darkModeEnabled by userPreferences.darkModeEnabled.collectAsState(initial = false)
            
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            // Determine theme based on user preference
            val isDarkTheme = darkModeEnabled
            
            RuangKGNTheme(darkTheme = isDarkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    
                    NavHost(navController = navController, startDestination = "splash") {
                        composable("splash") {
                            SplashScreen(
                                onNavigateToHome = {
                                    navController.navigate("home") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                },
                                onNavigateToLogin = {
                                    navController.navigate("login") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("login") {
                            LoginScreen(navController)
                        }
                        composable("forgot_password") {
                            ForgotPasswordScreen(navController)
                        }
                        composable("register") {
                            RegisterScreen(navController)
                        }
                        composable("change_password") {
                            ChangePasswordScreen(navController)
                        }
                        composable("topic_selection") {
                            TopicSelectionScreen(navController)
                        }
                        composable("home") {
                            HomeScreen(navController)
                        }
                        composable("explore") {
                            ExploreScreen(navController)
                        }
                        composable("training") {
                            com.ujereading.app.ui.screens.TrainingScreen(navController)
                        }
                        composable("writing_material") {
                            com.ujereading.app.ui.screens.WritingMaterialScreen(navController)
                        }
                        composable("conflict_material") {
                            com.ujereading.app.ui.screens.ConflictMaterialScreen(navController)
                        }
                        composable("show_dont_tell_material") {
                            com.ujereading.app.ui.screens.ShowDontTellMaterialScreen(navController)
                        }
                        composable("webinar_video") {
                            com.ujereading.app.ui.screens.WebinarVideoScreen(navController)
                        }
                        composable("library") {
                            LibraryScreen(navController)
                        }
                        // Alias for bottom navigation "collection" tab
                        composable("collection") {
                            LibraryScreen(navController)
                        }
                        // Route for "create" button in bottom navigation
                        composable("inventory") {
                            com.ujereading.app.ui.screens.InventoryScreen(navController)
                        }

                        composable("create") {
                            CreatorDashboardScreen(navController)
                        }
                        composable("profile") {
                            ProfileScreen(navController)
                        }
                        composable("shop") {
                            ShopScreen(navController)
                        }
                        composable("search") {
                            SearchScreen(navController)
                        }
                        composable("quest") {
                            QuestScreen(navController)
                        }
                        composable("notifications") {
                            NotificationsScreen(navController)
                        }
                        composable("settings") {
                            SettingsScreen(navController)
                        }
                        composable("about_kgn") {
                            AboutKgnScreen(navController)
                        }
                        composable("edit_profile") {
                            EditProfileScreen(navController)
                        }
                        composable("transactions") {
                            TransactionHistoryScreen(navController)
                        }
                        // [DISABLED] Achievements screen temporarily disabled for MVP
                        // composable("achievements") {
                        //     AchievementsScreen(navController)
                        // }
                        composable("creator_dashboard") {
                            CreatorDashboardScreen(navController)
                        }
                        composable("verification_request") {
                            VerificationRequestScreen(navController)
                        }
                        composable("my_writings") {
                            MyWritingsScreen(navController)
                        }
                        composable("create_story") {
                            CreateStoryScreen(navController)
                        }
                        composable("write_part/{storyId}/{partNumber}") { backStackEntry ->
                            val storyId = backStackEntry.arguments?.getString("storyId") ?: ""
                            val partNumber = backStackEntry.arguments?.getString("partNumber")?.toIntOrNull() ?: 1
                            WritePartScreen(navController, storyId, partNumber)
                        }
                        composable(
                            "editor?draftId={draftId}&workId={workId}",
                            arguments = listOf(
                                androidx.navigation.navArgument("draftId") { 
                                    type = androidx.navigation.NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                },
                                androidx.navigation.navArgument("workId") { 
                                    type = androidx.navigation.NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) {
                            EditorScreen(navController)
                        }
                        // Fallback for simple editor route
                        composable("editor") {
                            EditorScreen(navController)
                        }
                        composable("book_detail/{bookId}") { backStackEntry ->
                            val bookId = backStackEntry.arguments?.getString("bookId") ?: "1"
                            BookDetailScreen(navController, bookId)
                        }
                        // Fallback for old navigation without parameter
                        composable("book_detail") {
                            BookDetailScreen(navController, "1")
                        }
                        composable("article_detail/{articleId}") { backStackEntry ->
                            val articleId = backStackEntry.arguments?.getString("articleId") ?: "1"
                            ArticleDetailScreen(navController)
                        }
                        composable("article_detail") {
                            ArticleDetailScreen(navController)
                        }
                        composable("post_detail/{postId}") { backStackEntry ->
                            val postId = backStackEntry.arguments?.getString("postId") ?: "1"
                            PostDetailScreen(navController)
                        }
                        composable("post_detail") {
                            PostDetailScreen(navController)
                        }
                        composable("serial_detail") {
                            SerialDetailScreen(navController)
                        }
                        composable(
                            "reader/{id}?chapter={chapter}&type={type}",
                            arguments = listOf(
                                androidx.navigation.navArgument("id") { type = androidx.navigation.NavType.StringType },
                                androidx.navigation.navArgument("chapter") { type = androidx.navigation.NavType.IntType; defaultValue = 1 },
                                androidx.navigation.navArgument("type") { type = androidx.navigation.NavType.StringType; defaultValue = "book" }
                            )
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("id") ?: "1"
                            val chapter = backStackEntry.arguments?.getInt("chapter") ?: 1
                            val type = backStackEntry.arguments?.getString("type") ?: "book"
                            ReaderScreen(navController, bookId = id, startChapter = chapter, type = type) 
                        }
                        
                        // Lomba Menulis routes
                        // Game & Social Routes
                        composable("game") {
                            GameScreen(navController = navController)
                        }
                        
                        composable("social") {
                            SocialScreen(navController = navController)
                        }

                        // Lomba Menulis routes
                        composable("contests") {
                            // Redirect to Game Screen with Contest Tab active if possible, or just Game Screen
                            GameScreen(navController = navController) 
                        }
                        composable("contest_detail/{contestId}") { backStackEntry ->
                            val contestId = backStackEntry.arguments?.getString("contestId")?.toIntOrNull() ?: 0
                            ContestDetailScreen(
                                navController = navController,
                                contestId = contestId
                            )
                        }
                        
                        // Grup Diskusi routes
                        composable("discussions") {
                            SocialScreen(navController = navController)
                        }
                        
                        composable("discussion_threads/{roomId}") { backStackEntry ->
                            val roomId = backStackEntry.arguments?.getString("roomId")?.toIntOrNull() ?: 0
                            DiscussionThreadsScreen(
                                navController = navController,
                                roomId = roomId
                            )
                        }

                        composable("thread_detail/{threadId}") { backStackEntry ->
                            val threadId = backStackEntry.arguments?.getString("threadId")?.toIntOrNull() ?: 0
                            DiscussionDetailScreen(
                                navController = navController,
                                threadId = threadId
                            )
                        }

                        // Social Features - New Routes
                        composable("user_profile/{userId}") { backStackEntry ->
                            val userId = backStackEntry.arguments?.getString("userId") ?: ""
                            UserProfileScreen(navController, userId)
                        }

                        composable("dm_list") {
                            DMScreen(navController)
                        }

                        composable("dm_chat/{userId}") { backStackEntry ->
                            val userId = backStackEntry.arguments?.getString("userId") ?: ""
                            ChatScreen(navController, userId)
                        }
                        
                        composable("create_thread/{roomId}") { backStackEntry ->
                            val roomId = backStackEntry.arguments?.getString("roomId")?.toIntOrNull() ?: 0
                            CreateThreadScreen(navController, roomId)
                        }

                        // New features
                        composable("bedah_karya") {
                            BedahKaryaScreen(navController)
                        }
                        composable("upload_karya") {
                            UploadKaryaScreen(navController)
                        }
                        composable("review_detail/{id}") { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("id") ?: "1"
                            ReviewDetailScreen(navController, isReviewed = id.toIntOrNull()?.rem(2) == 0)
                        }
                        composable("tinta_emas_dashboard") {
                            TintaEmasDashboardScreen(navController)
                        }
                        composable("tinta_emas_review_detail/{id}") { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("id") ?: "1"
                            TintaEmasReviewDetailScreen(navController, submissionId = id.toIntOrNull() ?: 1)
                        }
                        composable("giving") {
                            GivingScreen(navController)
                        }

                    }
                }
            }
        }
    }
}
