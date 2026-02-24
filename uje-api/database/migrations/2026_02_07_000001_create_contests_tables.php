<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        // Contests table
        Schema::create('contests', function (Blueprint $table) {
            $table->id();
            $table->string('title');
            $table->text('description');
            $table->string('theme')->nullable();
            $table->enum('category', ['cerpen', 'puisi', 'artikel', 'esai', 'best_practice'])->default('cerpen');
            $table->dateTime('start_date');
            $table->dateTime('end_date');
            $table->dateTime('announcement_date')->nullable();
            $table->integer('min_word_count')->default(500);
            $table->integer('max_word_count')->nullable();
            $table->text('rules')->nullable();
            $table->json('prizes')->nullable(); // [{rank: 1, title: "Juara 1", reward: "Badge + 1000 XP"}]
            $table->enum('status', ['draft', 'open', 'judging', 'completed'])->default('draft');
            $table->string('banner_url')->nullable();
            $table->foreignId('created_by')->nullable()->constrained('users')->nullOnDelete();
            $table->timestamps();
        });

        // Contest submissions
        Schema::create('contest_submissions', function (Blueprint $table) {
            $table->id();
            $table->foreignId('contest_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->foreignId('book_id')->constrained()->cascadeOnDelete();
            $table->enum('status', ['pending', 'submitted', 'judging', 'winner', 'finalist', 'participant'])->default('pending');
            $table->dateTime('submitted_at')->nullable();
            $table->decimal('score', 5, 2)->nullable();
            $table->integer('rank')->nullable();
            $table->text('judge_notes')->nullable();
            $table->timestamps();

            $table->unique(['contest_id', 'user_id']); // One submission per user per contest
        });

        // Contest judges
        Schema::create('contest_judges', function (Blueprint $table) {
            $table->id();
            $table->foreignId('contest_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->dateTime('assigned_at')->useCurrent();
            $table->timestamps();

            $table->unique(['contest_id', 'user_id']);
        });

        // Individual judge scores (for multi-judge scoring)
        Schema::create('contest_judge_scores', function (Blueprint $table) {
            $table->id();
            $table->foreignId('submission_id')->constrained('contest_submissions')->cascadeOnDelete();
            $table->foreignId('judge_id')->constrained('users')->cascadeOnDelete();
            $table->decimal('score', 5, 2);
            $table->text('notes')->nullable();
            $table->timestamps();

            $table->unique(['submission_id', 'judge_id']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('contest_judge_scores');
        Schema::dropIfExists('contest_judges');
        Schema::dropIfExists('contest_submissions');
        Schema::dropIfExists('contests');
    }
};
