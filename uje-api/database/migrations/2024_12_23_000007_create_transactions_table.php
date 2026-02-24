<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('transactions', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->onDelete('cascade');
            $table->enum('type', ['earn', 'spend', 'purchase', 'donate', 'redeem', 'topup']);
            $table->integer('amount');
            $table->enum('currency', ['points', 'coins', 'IDR']);
            $table->string('description');
            $table->string('reference_type')->nullable(); // quest, achievement, chapter, reward, etc.
            $table->unsignedBigInteger('reference_id')->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('transactions');
    }
};
