<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('user_library', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->onDelete('cascade');
            $table->foreignId('book_id')->constrained()->onDelete('cascade');
            $table->float('progress')->default(0);
            $table->integer('current_chapter')->default(1);
            $table->enum('status', ['reading', 'queue', 'borrowed', 'history', 'collection'])->default('collection');
            $table->timestamp('added_at')->useCurrent();
            $table->timestamp('due_date')->nullable();
            $table->timestamps();
            
            $table->unique(['user_id', 'book_id']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('user_library');
    }
};
