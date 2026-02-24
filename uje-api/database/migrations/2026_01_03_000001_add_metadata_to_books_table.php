<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('books', function (Blueprint $table) {
            $table->string('publisher')->nullable()->after('author');
            $table->string('isbn')->nullable()->after('publisher');
            $table->string('language')->default('id')->after('isbn');
            $table->bigInteger('file_size')->nullable()->after('language'); // in bytes
            $table->integer('page_count')->nullable()->after('file_size');
            $table->integer('total_copies')->default(-1)->after('page_count'); // -1 = unlimited
            $table->integer('available_copies')->default(-1)->after('total_copies');
        });
    }

    public function down(): void
    {
        Schema::table('books', function (Blueprint $table) {
            $table->dropColumn([
                'publisher',
                'isbn', 
                'language',
                'file_size',
                'page_count',
                'total_copies',
                'available_copies'
            ]);
        });
    }
};
