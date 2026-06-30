package com.example.wordle;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Server-side game state. The {@code answer} lives only here — it is never put
 * into any response until the game is over.
 */
class Game {
    final String id;
    final String answer;
    final Instant createdAt;
    final List<List<Tile>> rows = new ArrayList<>();
    int attemptsUsed = 0;
    boolean won = false;

    Game(String id, String answer, Instant createdAt) {
        this.id = id;
        this.answer = answer;
        this.createdAt = createdAt;
    }

    boolean isOver() {
        return won || attemptsUsed >= WordleService.MAX_ATTEMPTS;
    }
}
