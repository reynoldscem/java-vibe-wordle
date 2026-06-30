package com.example.wordle;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * All Wordle rules live here. The controller is a thin HTTP shell over this.
 * Games are held in memory keyed by a short-lived token and expire after a TTL.
 */
@Service
public class WordleService {

    static final int MAX_ATTEMPTS = 6;
    static final int WORD_LENGTH = 5;
    private static final Duration TTL = Duration.ofMinutes(30);

    private final Map<String, Game> games = new ConcurrentHashMap<>();
    private final Random random = new Random();

    /** Mint a new game with a random answer and return it (token = game.id). */
    public Game newGame() {
        evictExpired();
        String id = UUID.randomUUID().toString();
        String answer = Words.ANSWERS.get(random.nextInt(Words.ANSWERS.size()));
        Game game = new Game(id, answer, Instant.now());
        games.put(id, game);
        return game;
    }

    /** Look up a live (non-expired) game, or null. */
    public Game get(String id) {
        Game game = games.get(id);
        if (game == null) {
            return null;
        }
        if (expired(game)) {
            games.remove(id);
            return null;
        }
        return game;
    }

    /** Validate and score one guess, mutating the game's state. */
    public GuessOutcome guess(String id, String raw) {
        Game game = get(id);
        if (game == null) {
            return GuessOutcome.error("game not found or expired");
        }
        if (game.isOver()) {
            return GuessOutcome.error("game is already over");
        }

        String guess = raw == null ? "" : raw.trim().toLowerCase();
        String problem = validate(guess);
        if (problem != null) {
            return GuessOutcome.error(problem);   // invalid words do not burn a turn
        }

        List<Tile> row = score(guess, game.answer);
        game.rows.add(row);
        game.attemptsUsed++;
        if (guess.equals(game.answer)) {
            game.won = true;
        }
        return GuessOutcome.ok(game, row);
    }

    private String validate(String guess) {
        if (guess.length() != WORD_LENGTH) {
            return "must be " + WORD_LENGTH + " letters";
        }
        if (!guess.matches("[a-z]{5}")) {
            return "letters only";
        }
        if (!Words.VALID.contains(guess)) {
            return "not in word list";
        }
        return null;
    }

    /**
     * Classic Wordle scoring with correct duplicate-letter handling: greens are
     * claimed first, then yellows draw from whatever letters are left over.
     */
    static List<Tile> score(String guess, String answer) {
        Mark[] marks = new Mark[WORD_LENGTH];
        int[] counts = new int[26];
        for (char c : answer.toCharArray()) {
            counts[c - 'a']++;
        }
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                marks[i] = Mark.HIT;
                counts[guess.charAt(i) - 'a']--;
            }
        }
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (marks[i] != null) {
                continue;
            }
            char c = guess.charAt(i);
            if (counts[c - 'a'] > 0) {
                marks[i] = Mark.PRESENT;
                counts[c - 'a']--;
            } else {
                marks[i] = Mark.MISS;
            }
        }
        List<Tile> row = new ArrayList<>(WORD_LENGTH);
        for (int i = 0; i < WORD_LENGTH; i++) {
            row.add(new Tile(String.valueOf(guess.charAt(i)), marks[i]));
        }
        return row;
    }

    private boolean expired(Game game) {
        return Instant.now().isAfter(game.createdAt.plus(TTL));
    }

    private void evictExpired() {
        games.values().removeIf(this::expired);
    }
}
