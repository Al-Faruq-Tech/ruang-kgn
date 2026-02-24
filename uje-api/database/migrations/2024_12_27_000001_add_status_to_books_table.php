<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
use Illuminate\Support\Facades\DB;

return new class extends Migration
{
    public function up(): void
    {
        // Use raw SQL to add status column with proper ENUM values including 'completed'
        DB::statement("ALTER TABLE `books` ADD COLUMN `status` ENUM('draft', 'published', 'archived', 'completed') DEFAULT 'published' AFTER `is_trending`");
    }

    public function down(): void
    {
        Schema::table('books', function (Blueprint $table) {
            $table->dropColumn('status');
        });
    }
};
