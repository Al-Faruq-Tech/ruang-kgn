<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->string('verification_institution')->nullable()->after('certification_status');
            $table->text('verification_background')->nullable()->after('verification_institution');
            $table->string('verification_specialty')->nullable()->after('verification_background');
            $table->timestamp('verification_requested_at')->nullable()->after('verification_specialty');
        });
    }

    public function down(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->dropColumn([
                'verification_institution',
                'verification_background',
                'verification_specialty',
                'verification_requested_at',
            ]);
        });
    }
};
