<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        // Power-ups catalog
        Schema::create('power_ups', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->string('description');
            $table->string('type'); // streak_freeze, double_xp, extra_quota, queue_skip
            $table->string('icon')->nullable();
            $table->integer('duration_hours')->default(24);
            $table->integer('xp_cost')->default(0);
            $table->integer('coin_cost')->default(0);
            $table->boolean('is_active')->default(true);
            $table->timestamps();
        });

        // User's owned/active power-ups
        Schema::create('user_power_ups', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->onDelete('cascade');
            $table->foreignId('power_up_id')->constrained()->onDelete('cascade');
            $table->integer('quantity')->default(1);
            $table->timestamp('activated_at')->nullable();
            $table->timestamp('expires_at')->nullable();
            $table->timestamps();
            
            $table->index(['user_id', 'power_up_id']);
        });

        // Premium subscriptions
        Schema::create('subscriptions', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->onDelete('cascade');
            $table->string('plan')->default('premium'); // premium, premium_plus
            $table->string('status')->default('active'); // active, cancelled, expired
            $table->string('payment_provider')->nullable(); // google_play, apple, manual
            $table->string('provider_subscription_id')->nullable();
            $table->timestamp('starts_at');
            $table->timestamp('ends_at');
            $table->timestamps();
            
            $table->index(['user_id', 'status']);
        });

        // Level-up rewards configuration
        Schema::create('level_rewards', function (Blueprint $table) {
            $table->id();
            $table->integer('level')->unique();
            $table->string('reward_type'); // coins, xp, power_up, badge, premium_trial
            $table->integer('reward_value')->default(0);
            $table->string('reward_data')->nullable(); // JSON for complex rewards
            $table->string('description');
            $table->string('badge_name')->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('level_rewards');
        Schema::dropIfExists('subscriptions');
        Schema::dropIfExists('user_power_ups');
        Schema::dropIfExists('power_ups');
    }
};
