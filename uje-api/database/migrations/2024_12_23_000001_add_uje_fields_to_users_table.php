<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->string('avatar_url')->nullable()->after('email');
            $table->text('bio')->nullable();
            $table->boolean('is_admin')->default(false);
            $table->boolean('is_creator')->default(false);
            $table->integer('point_balance')->default(0);
            $table->integer('coin_balance')->default(0);
            $table->integer('current_streak')->default(0);
            $table->integer('longest_streak')->default(0);
            $table->date('last_activity_date')->nullable();
        });
    }

    public function down(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->dropColumn([
                'avatar_url', 'bio', 'is_admin', 'is_creator', 
                'point_balance', 'coin_balance',
                'current_streak', 'longest_streak', 'last_activity_date'
            ]);
        });
    }
};
