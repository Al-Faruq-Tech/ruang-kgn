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
        Schema::table('user_library', function (Blueprint $table) {
            $table->timestamp('finished_at')->nullable()->after('due_date');
            $table->timestamp('last_read_at')->nullable()->after('finished_at');
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::table('user_library', function (Blueprint $table) {
            $table->dropColumn(['last_read_at', 'finished_at']);
        });
    }
};
