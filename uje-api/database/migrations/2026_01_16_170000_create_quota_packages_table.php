<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('quota_packages', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->integer('amount');
            $table->integer('price');
            $table->integer('original_price')->nullable();
            $table->boolean('is_popular')->default(false);
            $table->boolean('is_active')->default(true);
            $table->integer('sort_order')->default(0);
            $table->timestamps();
        });

        // Add last_quota_refill_date to users for daily refill tracking
        Schema::table('users', function (Blueprint $table) {
            $table->date('last_quota_refill_date')->nullable()->after('borrow_quota');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('quota_packages');
        
        Schema::table('users', function (Blueprint $table) {
            $table->dropColumn('last_quota_refill_date');
        });
    }
};
