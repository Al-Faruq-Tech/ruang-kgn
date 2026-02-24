<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        // Content Categories - Kategori konten (Fiqih, Sains, Novel, dll)
        Schema::create('content_categories', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->string('slug')->unique();
            $table->string('icon')->nullable();
            $table->text('description')->nullable();
            $table->enum('type', ['religious', 'educational', 'entertainment', 'general'])->default('general');
            $table->boolean('is_active')->default(true);
            $table->integer('sort_order')->default(0);
            $table->timestamps();
        });

        // Content Ratings - Rating umur (A, T, M, R)
        Schema::create('content_ratings', function (Blueprint $table) {
            $table->id();
            $table->string('code', 5)->unique();
            $table->string('name');
            $table->integer('min_age')->default(0);
            $table->string('color', 20)->default('#4CAF50');
            $table->text('description')->nullable();
            $table->timestamps();
        });

        // Content Moderation - Status moderasi per konten
        Schema::create('content_moderation', function (Blueprint $table) {
            $table->id();
            $table->morphs('moderatable'); // moderatable_type, moderatable_id
            $table->enum('status', ['pending', 'approved', 'rejected', 'flagged'])->default('pending');
            $table->float('ai_score')->nullable();
            $table->json('ai_flags')->nullable();
            $table->foreignId('reviewer_id')->nullable()->constrained('users')->nullOnDelete();
            $table->timestamp('reviewed_at')->nullable();
            $table->text('rejection_reason')->nullable();
            $table->foreignId('rating_id')->nullable()->constrained('content_ratings')->nullOnDelete();
            $table->boolean('is_auto_approved')->default(false);
            $table->timestamps();
            
            $table->index(['moderatable_type', 'status']);
        });

        // Content Reports - Laporan dari user
        Schema::create('content_reports', function (Blueprint $table) {
            $table->id();
            $table->morphs('reportable'); // reportable_type, reportable_id
            $table->foreignId('reporter_id')->constrained('users')->cascadeOnDelete();
            $table->enum('reason', ['syirik', 'vulgar', 'hoax', 'hate_speech', 'plagiarism', 'misleading', 'other']);
            $table->text('description')->nullable();
            $table->enum('status', ['pending', 'resolved', 'dismissed'])->default('pending');
            $table->foreignId('resolved_by')->nullable()->constrained('users')->nullOnDelete();
            $table->text('resolution_note')->nullable();
            $table->timestamp('resolved_at')->nullable();
            $table->timestamps();
            
            $table->index(['reportable_type', 'status']);
            $table->index('reporter_id');
        });

        // Blocked Keywords - Daftar kata/frasa terlarang
        Schema::create('blocked_keywords', function (Blueprint $table) {
            $table->id();
            $table->string('keyword');
            $table->enum('severity', ['block', 'flag', 'warn'])->default('flag');
            $table->enum('category', ['vulgar', 'syirik', 'hate', 'hoax', 'adult', 'violence', 'other'])->default('other');
            $table->boolean('is_regex')->default(false);
            $table->boolean('is_active')->default(true);
            $table->text('notes')->nullable();
            $table->timestamps();
            
            $table->index(['severity', 'is_active']);
        });

        // Add category_id to books table
        Schema::table('books', function (Blueprint $table) {
            $table->foreignId('category_id')->nullable()->after('creator_id')->constrained('content_categories')->nullOnDelete();
            $table->enum('moderation_status', ['draft', 'pending', 'approved', 'rejected'])->default('approved')->after('status');
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::table('books', function (Blueprint $table) {
            $table->dropForeign(['category_id']);
            $table->dropColumn(['category_id', 'moderation_status']);
        });
        
        Schema::dropIfExists('blocked_keywords');
        Schema::dropIfExists('content_reports');
        Schema::dropIfExists('content_moderation');
        Schema::dropIfExists('content_ratings');
        Schema::dropIfExists('content_categories');
    }
};
