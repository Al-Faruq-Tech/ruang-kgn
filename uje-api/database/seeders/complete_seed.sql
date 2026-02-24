-- ============================================================
-- UJE Reading App - Complete Database Seeder
-- Database: uje_reading
-- Date: 2024-12-25
-- ============================================================
-- JALANKAN SECARA BERURUTAN DI PHPMYADMIN
-- ============================================================


-- ============================================================
-- STEP 1: ALTER TABLES - Tambah kolom yang belum ada
-- ============================================================

-- Tambah kolom is_admin ke users (jika belum ada)
ALTER TABLE users ADD COLUMN IF NOT EXISTS is_admin TINYINT(1) DEFAULT 0 AFTER is_creator;

-- Tambah kolom ban ke users (jika belum ada)
ALTER TABLE users ADD COLUMN IF NOT EXISTS is_banned TINYINT(1) DEFAULT 0 AFTER is_admin;
ALTER TABLE users ADD COLUMN IF NOT EXISTS banned_at TIMESTAMP NULL AFTER is_banned;
ALTER TABLE users ADD COLUMN IF NOT EXISTS ban_reason VARCHAR(255) NULL AFTER banned_at;

-- Tambah kolom is_active ke quests (jika belum ada)
ALTER TABLE quests ADD COLUMN IF NOT EXISTS is_active TINYINT(1) DEFAULT 1 AFTER expires_at;

-- Cek books sudah punya is_featured dan is_trending
-- ALTER TABLE books ADD COLUMN IF NOT EXISTS is_featured TINYINT(1) DEFAULT 0;
-- ALTER TABLE books ADD COLUMN IF NOT EXISTS is_trending TINYINT(1) DEFAULT 0;


-- ============================================================
-- STEP 2: USERS TABLE
-- ============================================================

-- Admin User (password: admin123)
INSERT INTO users (name, email, password, is_creator, coin_balance, point_balance, current_streak, longest_streak, email_verified_at, created_at, updated_at)
VALUES ('Admin UJE', 'admin@uje.app', '$2y$12$kZXj1Z.ZF7LWRc0QjuH1ruJhP3MZthQfZJxJ0mWv4Vj4kJIcPqVMa', 1, 9999, 9999, 30, 90, NOW(), NOW(), NOW());

-- Set admin flag
UPDATE users SET is_admin = 1 WHERE email = 'admin@uje.app';

-- Sample Reader Users (password: password123)
INSERT INTO users (name, email, password, is_creator, coin_balance, point_balance, current_streak, longest_streak, email_verified_at, created_at, updated_at) VALUES
('Sarah Jenkins', 'sarah.j@example.com', '$2y$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 0, 2450, 890, 12, 25, NOW(), NOW(), NOW()),
('Michael Chen', 'm.chen88@example.com', '$2y$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 0, 3200, 1500, 5, 30, NOW(), NOW(), NOW()),
('Emily Zhang', 'e.zhang@example.com', '$2y$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 0, 1800, 750, 45, 45, NOW(), NOW(), NOW()),
('James Wilson', 'james.w@example.com', '$2y$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 0, 4100, 1200, 3, 15, NOW(), NOW(), NOW()),
('Lisa Wang', 'lisa.w@example.com', '$2y$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 0, 500, 200, 0, 10, NOW(), NOW(), NOW());

-- Creator User (password: password123)
INSERT INTO users (name, email, password, is_creator, bio, coin_balance, point_balance, current_streak, longest_streak, email_verified_at, created_at, updated_at)
VALUES ('John Author', 'creator@example.com', '$2y$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 1, 'Passionate writer and coffee enthusiast.', 12500, 3400, 30, 90, NOW(), NOW(), NOW());


-- ============================================================
-- STEP 3: BOOKS TABLE
-- ============================================================

INSERT INTO books (title, author, cover_url, synopsis, genre, content_type, rating, total_readers, total_chapters, is_featured, is_trending, created_at, updated_at) VALUES
('The Midnight Library', 'Matt Haig', 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400', 'Between life and death there is a library with infinite books.', 'Fiction', 'book', 4.8, 12400, 5, 1, 0, NOW(), NOW()),
('Dune', 'Frank Herbert', 'https://images.unsplash.com/photo-1506318137071-a8e063b4bec0?w=400', 'Set on the desert planet Arrakis, the story of Paul Atreides.', 'Sci-Fi', 'book', 4.9, 45200, 5, 1, 1, NOW(), NOW()),
('Atomic Habits', 'James Clear', 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400', 'An easy way to build good habits and break bad ones.', 'Self-Help', 'book', 4.7, 32100, 5, 0, 1, NOW(), NOW()),
('Project Hail Mary', 'Andy Weir', 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=400', 'Ryland Grace is the sole survivor on a desperate mission.', 'Sci-Fi', 'book', 4.9, 30100, 5, 1, 0, NOW(), NOW()),
('The Coffee Brewer', 'J.K. Beans', 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=400', 'A journey through artisan coffee brewing.', 'Non-Fiction', 'book', 0, 0, 0, 0, 0, NOW(), NOW()),
('Filosofi Kopi', 'Dee Lestari', 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400', 'Perjalanan mencari makna hidup melalui secangkir kopi.', 'Fiksi', 'book', 4.8, 15420, 5, 1, 1, NOW(), NOW()),
('Laskar Pelangi', 'Andrea Hirata', 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400', 'Kisah inspiratif anak-anak Belitung.', 'Fiksi', 'book', 4.9, 45000, 5, 1, 1, NOW(), NOW());


-- ============================================================
-- STEP 4: CHAPTERS TABLE (untuk 3 buku pertama)
-- Catatan: book_id harus sesuai dengan ID buku yang sudah diinsert
-- ============================================================

-- Cari ID buku pertama dan gunakan itu, atau jika ID dimulai dari 1:
INSERT INTO chapters (book_id, chapter_number, title, content, is_locked, coin_price, created_at, updated_at) VALUES
-- Book 1 chapters
(1, 1, 'Chapter 1: The Beginning', 'Between life and death there is a library. Nora Seed discovers it on the worst night of her life.', 0, 0, NOW(), NOW()),
(1, 2, 'Chapter 2: New Discoveries', 'Nora explores the library and meets Mrs Elm, her guide through infinite possibilities.', 0, 0, NOW(), NOW()),
(1, 3, 'Chapter 3: Rising Challenges', 'As Nora explores different lives, she realizes even perfect lives have challenges.', 1, 10, NOW(), NOW()),
(1, 4, 'Chapter 4: The Turn', 'A pivotal moment where Nora must decide which life truly matters.', 1, 10, NOW(), NOW()),
(1, 5, 'Chapter 5: Revelations', 'The final chapter where Nora discovers the truth about living.', 1, 10, NOW(), NOW()),
-- Book 2 chapters
(2, 1, 'Chapter 1: Arrakis', 'Paul Atreides arrives on the desert planet, the only source of spice melange.', 0, 0, NOW(), NOW()),
(2, 2, 'Chapter 2: The Fremen', 'Paul learns about the mysterious native people of Arrakis.', 0, 0, NOW(), NOW()),
(2, 3, 'Chapter 3: The Spice Must Flow', 'Political intrigue as houses compete for spice control.', 1, 10, NOW(), NOW()),
(2, 4, 'Chapter 4: Desert Power', 'Paul learns to ride the giant sandworms.', 1, 10, NOW(), NOW()),
(2, 5, 'Chapter 5: Muad''Dib', 'Paul faces his ultimate destiny.', 1, 10, NOW(), NOW()),
-- Book 3 chapters
(3, 1, 'Chapter 1: The Power of Atomic Habits', 'Small habits make a big difference over time.', 0, 0, NOW(), NOW()),
(3, 2, 'Chapter 2: Identity-Based Habits', 'Habits can change your beliefs about yourself.', 0, 0, NOW(), NOW()),
(3, 3, 'Chapter 3: Four Laws of Behavior Change', 'Make it Obvious, Attractive, Easy, Satisfying.', 1, 10, NOW(), NOW()),
(3, 4, 'Chapter 4: Building Better Habits', 'Practical strategies for habit stacking.', 1, 10, NOW(), NOW()),
(3, 5, 'Chapter 5: Advanced Tactics', 'How to break bad habits and make results last.', 1, 10, NOW(), NOW());


-- ============================================================
-- STEP 5: QUESTS TABLE
-- ============================================================

INSERT INTO quests (title, description, reward, reward_type, target, quest_type, action_type, created_at, updated_at) VALUES
('Morning Reader', 'Read 3 articles before noon', 50, 'points', 3, 'daily', 'read_article', NOW(), NOW()),
('Daily Devotion', 'Read for 30 minutes today', 75, 'points', 30, 'daily', 'read_minutes', NOW(), NOW()),
('Share the Love', 'Share a quote with friends', 25, 'points', 1, 'daily', 'share_quote', NOW(), NOW()),
('Weekend Warrior', 'Read 10 articles this week', 200, 'points', 10, 'weekly', 'read_article', NOW(), NOW()),
('Login Streak Master', 'Maintain a 7-day login streak', 100, 'coins', 7, 'weekly', 'login_streak', NOW(), NOW()),
('Bookworm Challenge', 'Complete reading one book this week', 150, 'points', 1, 'weekly', 'complete_book', NOW(), NOW());


-- ============================================================
-- STEP 6: ACHIEVEMENTS TABLE
-- ============================================================

INSERT INTO achievements (title, description, icon_name, target, achievement_type, created_at, updated_at) VALUES
('First Book', 'Finish reading your first book', 'book', 1, 'books_read', NOW(), NOW()),
('Bookworm', 'Read 10 books', 'auto_stories', 10, 'books_read', NOW(), NOW()),
('Speed Reader', 'Read for 24 hours total', 'timer', 24, 'hours_read', NOW(), NOW()),
('Critic', 'Write 5 reviews', 'rate_review', 5, 'reviews_written', NOW(), NOW()),
('On Fire', 'Maintain a 30-day streak', 'local_fire_department', 30, 'streak', NOW(), NOW()),
('Collector', 'Add 50 books to your library', 'library_books', 50, 'library_size', NOW(), NOW()),
('Early Bird', 'Read before 6 AM for 7 days', 'wb_sunny', 7, 'early_reading', NOW(), NOW()),
('Night Owl', 'Read after 10 PM for 7 days', 'dark_mode', 7, 'night_reading', NOW(), NOW());


-- ============================================================
-- STEP 7: COIN_PACKAGES TABLE
-- ============================================================

INSERT INTO coin_packages (name, coins, bonus_coins, price, is_popular, created_at, updated_at) VALUES
('Starter Pack', 100, 0, 15000.00, 0, NOW(), NOW()),
('Value Pack', 500, 50, 65000.00, 1, NOW(), NOW()),
('Premium Pack', 1200, 200, 140000.00, 0, NOW(), NOW()),
('Ultimate Pack', 3000, 750, 300000.00, 0, NOW(), NOW());


-- ============================================================
-- STEP 8: REWARDS TABLE
-- ============================================================

INSERT INTO rewards (name, description, point_cost, reward_type, stock, created_at, updated_at) VALUES
('Premium eBook: The Silent Forest', 'Exclusive digital copy', 500, 'digital', NULL, NOW(), NOW()),
('UJE Coffee Mug', 'Limited edition ceramic mug', 1200, 'physical', 45, NOW(), NOW()),
('Canvas Tote Bag', 'Eco-friendly reusable bag', 850, 'physical', 3, NOW(), NOW()),
('Metal Bookmark', 'Engraved brass bookmark', 300, 'physical', 120, NOW(), NOW()),
('10% Discount Voucher', 'Valid for any coin purchase', 200, 'discount', NULL, NOW(), NOW()),
('Premium Avatar Frame', 'Exclusive golden frame for profile', 400, 'digital', NULL, NOW(), NOW());


-- ============================================================
-- SELESAI!
-- ============================================================
-- Login:
-- admin@uje.app / admin123
-- Semua user lain / password123
-- ============================================================
