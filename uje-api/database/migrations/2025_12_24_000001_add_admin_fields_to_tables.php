<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->boolean('is_banned')->default(false)->after('is_admin');
            $table->timestamp('banned_at')->nullable()->after('is_banned');
            $table->string('ban_reason')->nullable()->after('banned_at');
        });

        // is_featured and is_trending already exist in create_books_table migration
        // So we skip adding them here

        Schema::table('quests', function (Blueprint $table) {
            $table->boolean('is_active')->default(true)->after('expires_at');
        });

        Schema::table('rewards', function (Blueprint $table) {
            $table->string('image_url')->nullable()->after('stock');
        });
    }

    public function down(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->dropColumn(['is_banned', 'banned_at', 'ban_reason']);
        });

        // books columns were not added by this migration

        Schema::table('quests', function (Blueprint $table) {
            $table->dropColumn('is_active');
        });

        Schema::table('rewards', function (Blueprint $table) {
            $table->dropColumn('image_url');
        });
    }
};
