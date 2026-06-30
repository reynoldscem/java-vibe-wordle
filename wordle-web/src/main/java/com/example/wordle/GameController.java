package com.example.wordle;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/game")
public class GameController {

    private final WordleService service;

    GameController(WordleService service) {
        this.service = service;
    }

    /** Response to creating a game — note there is no answer here. */
    record NewGameResponse(String gameId, int maxAttempts, int wordLength) {}

    record GuessRequest(String guess) {}

    /** Response to a guess. {@code answer} is populated only once the game is over. */
    record GuessResponse(boolean valid, String error, List<Tile> row,
                         int attemptsUsed, int maxAttempts,
                         boolean won, boolean over, String answer) {}

    @PostMapping
    NewGameResponse create() {
        Game game = service.newGame();
        return new NewGameResponse(game.id, WordleService.MAX_ATTEMPTS, WordleService.WORD_LENGTH);
    }

    @PostMapping("/{id}/guess")
    GuessResponse guess(@PathVariable String id, @RequestBody GuessRequest request) {
        GuessOutcome outcome = service.guess(id, request.guess());

        if (!outcome.valid()) {
            Game game = service.get(id);
            boolean over = game != null && game.isOver();
            return new GuessResponse(false, outcome.error(), null,
                    game == null ? 0 : game.attemptsUsed, WordleService.MAX_ATTEMPTS,
                    game != null && game.won, over,
                    over ? game.answer : null);
        }

        Game game = outcome.game();
        boolean over = game.isOver();
        return new GuessResponse(true, null, outcome.row(),
                game.attemptsUsed, WordleService.MAX_ATTEMPTS,
                game.won, over,
                over ? game.answer : null);   // reveal only when the game has ended
    }
}
