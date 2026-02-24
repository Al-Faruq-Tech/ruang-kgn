<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('books', function (Blueprint $table) {
            $table->id();
            $table->string('title');
            $table->string('author');
            $table->string('cover_url')->nullable();
            $table->text('synopsis')->nullable();
            $table->string('genre')->nullable();
            $table->enum('content_type', ['book', 'serial', 'article', 'post'])->default('book');
            $table->float('rating')->default(0);
            $table->integer('total_readers')->default(0);
            $table->integer('total_chapters')->default(0);
            $table->boolean('is_featured')->default(false);
            $table->boolean('is_trending')->default(false);
            $table->foreignId('creator_id')->nullable()->constrained('users')->onDelete('set null');
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('books');
    }
};
