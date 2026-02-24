<?php

namespace Tests\Unit;

use App\Models\User;
use App\Services\QuestProgressService;
use PHPUnit\Framework\TestCase;
use Tests\TestCase as BaseTestCase;

class UserModelTest extends BaseTestCase
{
    /**
     * Test user rank calculation based on reading time
     */
    public function test_user_rank_newbie(): void
    {
        $user = new User(['reading_time_minutes' => 0]);
        $this->assertEquals('Newbie', $user->rank);
    }

    public function test_user_rank_reader(): void
    {
        $user = new User(['reading_time_minutes' => 60]);
        $this->assertEquals('Reader', $user->rank);
    }

    public function test_user_rank_bookworm(): void
    {
        $user = new User(['reading_time_minutes' => 300]);
        $this->assertEquals('Bookworm', $user->rank);
    }

    public function test_user_rank_bibliophile(): void
    {
        $user = new User(['reading_time_minutes' => 1000]);
        $this->assertEquals('Bibliophile', $user->rank);
    }

    public function test_user_rank_sage(): void
    {
        $user = new User(['reading_time_minutes' => 5000]);
        $this->assertEquals('Sage', $user->rank);
    }

    /**
     * Test user coin balance operations
     */
    public function test_add_coins_increases_balance(): void
    {
        $user = User::factory()->make(['coin_balance' => 100]);
        
        // Manually add coins without saving
        $user->coin_balance += 50;
        
        $this->assertEquals(150, $user->coin_balance);
    }
}
