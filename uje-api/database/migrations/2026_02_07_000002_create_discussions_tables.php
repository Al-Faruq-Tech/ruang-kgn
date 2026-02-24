<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        // Discussion rooms (categories)
        Schema::create('discussion_rooms', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->text('description')->nullable();
            $table->string('icon')->default('forum'); // Material icon name
            $table->string('color')->default('#A76E39'); // Accent color
            $table->integer('sort_order')->default(0);
            $table->boolean('is_active')->default(true);
            $table->boolean('members_only')->default(false); // KGN members only
            $table->timestamps();
        });

        // Discussion threads
        Schema::create('discussion_threads', function (Blueprint $table) {
            $table->id();
            $table->foreignId('room_id')->constrained('discussion_rooms')->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->string('title');
            $table->text('content');
            $table->boolean('is_pinned')->default(false);
            $table->boolean('is_locked')->default(false);
            $table->integer('view_count')->default(0);
            $table->integer('reply_count')->default(0);
            $table->dateTime('last_activity_at')->useCurrent();
            $table->timestamps();

            $table->index(['room_id', 'is_pinned', 'last_activity_at']);
        });

        // Discussion replies
        Schema::create('discussion_replies', function (Blueprint $table) {
            $table->id();
            $table->foreignId('thread_id')->constrained('discussion_threads')->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->text('content');
            $table->foreignId('parent_id')->nullable()->constrained('discussion_replies')->cascadeOnDelete();
            $table->boolean('is_solution')->default(false);
            $table->timestamps();

            $table->index(['thread_id', 'created_at']);
        });

        // Discussion reactions (polymorphic for threads and replies)
        Schema::create('discussion_reactions', function (Blueprint $table) {
            $table->id();
            $table->morphs('reactable'); // reactable_type, reactable_id
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->string('reaction', 10); // 👍❤️😂💡🔥
            $table->timestamps();

            $table->unique(['reactable_type', 'reactable_id', 'user_id', 'reaction'], 'disc_react_unique');
        });

        // Thread tags for filtering
        Schema::create('discussion_tags', function (Blueprint $table) {
            $table->id();
            $table->string('name');
            $table->string('color')->default('#6B7280');
            $table->timestamps();
        });

        // Thread-tag pivot
        Schema::create('discussion_thread_tag', function (Blueprint $table) {
            $table->foreignId('thread_id')->constrained('discussion_threads')->cascadeOnDelete();
            $table->foreignId('tag_id')->constrained('discussion_tags')->cascadeOnDelete();
            $table->primary(['thread_id', 'tag_id']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('discussion_thread_tag');
        Schema::dropIfExists('discussion_tags');
        Schema::dropIfExists('discussion_reactions');
        Schema::dropIfExists('discussion_replies');
        Schema::dropIfExists('discussion_threads');
        Schema::dropIfExists('discussion_rooms');
    }
};
