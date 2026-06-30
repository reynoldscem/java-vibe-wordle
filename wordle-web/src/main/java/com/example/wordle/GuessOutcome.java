package com.example.wordle;

import java.util.List;

/** Internal result of scoring a guess: either an error, or a scored row + game. */
record GuessOutcome(boolean valid, String error, List<Tile> row, Game game) {

    static GuessOutcome error(String message) {
        return new GuessOutcome(false, message, null, null);
    }

    static GuessOutcome ok(Game game, List<Tile> row) {
        return new GuessOutcome(true, null, row, game);
    }
}
