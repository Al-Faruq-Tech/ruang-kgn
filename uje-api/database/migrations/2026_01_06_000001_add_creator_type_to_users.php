<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        Schema::table('users', function (Blueprint $table) {
            // Creator type: null = not creator, free = creator bebas, certified = creator bersertifikat
            $table->enum('creator_type', ['free', 'certified'])->nullable()->after('is_creator');
            
            // Certification status for pending verification
            $table->enum('certification_status', ['pending', 'approved', 'rejected'])->nullable()->after('creator_type');
            
            // Document URL for certification proof
            $table->string('certification_document_url')->nullable()->after('certification_status');
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->dropColumn(['creator_type', 'certification_status', 'certification_document_url']);
        });
    }
};
