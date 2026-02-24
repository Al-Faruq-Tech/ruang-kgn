<?php

namespace Tests\Feature;

use App\Models\Book;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class BookApiTest extends TestCase
{
    use RefreshDatabase;

    /**
     * Test explore feed endpoint
     */
    public function test_can_get_explore_feed(): void
    {
        Book::factory()->count(5)->create(['status' => 'published']);

        $response = $this->getJson('/api/v1/explore/feed');

        $response->assertStatus(200)
            ->assertJsonStructure([
                'featured',
                'trending',
                'serials',
            ]);
    }

    /**
     * Test book search
     */
    public function test_can_search_books(): void
    {
        Book::factory()->create([
            'title' => 'The Coffee Brewer',
            'status' => 'published',
        ]);

        $response = $this->getJson('/api/v1/books/search?q=coffee');

        $response->assertStatus(200);
    }

    /**
     * Test get book details
     */
    public function test_can_get_book_details(): void
    {
        $book = Book::factory()->create(['status' => 'published']);

        $response = $this->getJson("/api/v1/books/{$book->id}");

        $response->assertStatus(200)
            ->assertJsonStructure([
                'id',
                'title',
                'author',
                'synopsis',
            ]);
    }

    /**
     * Test authenticated user can add book to library
     */
    public function test_authenticated_user_can_add_to_library(): void
    {
        $user = User::factory()->create();
        $book = Book::factory()->create(['status' => 'published']);

        $response = $this->actingAs($user, 'sanctum')
            ->postJson('/api/v1/library', [
                'book_id' => $book->id,
            ]);

        $response->assertStatus(201);
        
        $this->assertDatabaseHas('user_library', [
            'user_id' => $user->id,
            'book_id' => $book->id,
        ]);
    }

    /**
     * Test user can get their library
     */
    public function test_user_can_get_library(): void
    {
        $user = User::factory()->create();

        $response = $this->actingAs($user, 'sanctum')
            ->getJson('/api/v1/library');

        $response->assertStatus(200);
    }
}
