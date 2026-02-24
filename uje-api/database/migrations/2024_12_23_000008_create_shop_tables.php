<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('coin_packages', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->integer('coins');
            $table->integer('bonus_coins')->default(0);
            $table->decimal('price', 10, 2);
            $table->boolean('is_popular')->default(false);
            $table->timestamps();
        });

        Schema::create('rewards', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->string('description');
            $table->integer('point_cost');
            $table->string('reward_type'); // discount, item, badge, etc.
            $table->json('reward_data')->nullable();
            $table->integer('stock')->nullable();
            $table->timestamps();
        });

        Schema::create('book_queues', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->onDelete('cascade');
            $table->foreignId('book_id')->constrained()->onDelete('cascade');
            $table->integer('position');
            $table->integer('estimated_wait_days')->default(7);
            $table->timestamp('joined_at')->useCurrent();
            $table->timestamps();
            
            $table->unique(['user_id', 'book_id']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('book_queues');
        Schema::dropIfExists('rewards');
        Schema::dropIfExists('coin_packages');
    }
};
