<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
use Illuminate\Support\Facades\DB;

return new class extends Migration
{
    /**
     * Run the migrations.
     * Add 'santri' and 'ustadz' to creator_type enum for verification requests
     */
    public function up(): void
    {
        // MySQL requires ALTER TABLE to modify ENUM
        DB::statement("ALTER TABLE users MODIFY COLUMN creator_type ENUM('free', 'certified', 'santri', 'ustadz') DEFAULT 'free'");
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        DB::statement("ALTER TABLE users MODIFY COLUMN creator_type ENUM('free', 'certified') DEFAULT 'free'");
    }
};
