///usr/bin/env jbang "$0" "$@" ; exit $?
// Wordle — a JBang single-file warm-up for vibe coding with modern Java (JDK 25).
// Run:        jbang Wordle.java
// Fixed word: jbang Wordle.java --answer crane   (handy for testing)

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Random;

public class Wordle {

    // How a single tile scored: exact spot, present-elsewhere, or absent.
    enum Mark { HIT, PRESENT, MISS }

    record Tile(char letter, Mark mark) {
        String render() {
            String bg = switch (mark) {
                case HIT     -> "[42m"; // green
                case PRESENT -> "[43m"; // yellow
                case MISS    -> "[100m"; // gray
            };
            return bg + "[30;1m " + Character.toUpperCase(letter) + " [0m";
        }
    }

    // ~110 common 5-letter words: the answer is drawn from here and guesses
    // must be in here too (so you can't type "qwxyz").
    static final List<String> WORDS = List.of("""
        about above abuse actor adopt adult after again agent alarm album alert
        alike alive allow alone along alter among anger angle apart apple apply
        arena argue arise array aside asset audio avoid award aware badly baker
        bases basic beach began begin being below bench billy birth black blame
        blind block blood board boost booth bound brain brand bread break breed
        brief bring broad brown build built buyer cable carry catch cause chain
        chair chart chase cheap check chest chief child china chose civil claim
        class clean clear click clock close coach coast could count court cover
        craft crane crash cream crime cross crowd crown daily dance dealt death
        delay depth doing doubt dozen draft drama drawn dream dress drink drive
        eager early earth eight elite empty enemy enjoy enter entry equal error
        event every exact exist extra faith false fault fiber field fifth fight
        final first fixed flame flash fleet floor focus force forth forty found
        frame frank fraud fresh front fruit fully funny ghost giant given glass
        globe going grace grade grand grant grass great green gross group grown
        guard guess guest guide happy heart heavy hello horse hotel house human
        ideal image index inner input issue joint judge juice known label large
        laser later laugh layer learn lease least leave legal lemon level light
        limit local logic loose lower lucky lunch lying magic major maker march
        match maybe mayor meant medal media metal might minor minus mixed model
        money month moral motor mount mouse mouth movie music needs nerve never
        newly night noise north noted novel nurse ocean offer often order other
        ought paint panel paper party peace phase phone photo piece pilot pitch
        place plain plane plant plate point pound power press price pride prime
        print prior prize proof proud prove queen quick quiet quite radio raise
        range rapid ratio reach ready realm rebel refer relax reply right rival
        river robot rough round route royal rural scale scene scope score sense
        serve seven shall shape share sharp sheet shelf shell shift shine shirt
        shock shoot short shown sight silly since sixth sixty sized skill sleep
        slide small smart smile smoke snake solid solve sorry sound south space
        spare speak speed spend spent split spoke sport staff stage stake stand
        start state steam steel steep stern stick still stock stone stood store
        storm story strip stuck study stuff style sugar suite super sweet table
        taken taste taxes teach teeth terms thank theft their theme there these
        thick thing think third those three threw throw thumb tiger tight times
        tired title today token topic total touch tough tower track trade train
        treat trend trial tribe trick tried tries truck truly trust truth twice
        under undue union unity until upper upset urban usage usual valid value
        video virus visit vital voice waste watch water wheel where which while
        white whole whose woman world worry worse worst worth would wound write
        wrong wrote young youth""".split("\\s+"));

    public static void main(String[] args) throws IOException {
        String answer = parseFixedAnswer(args);
        if (answer == null) {
            answer = WORDS.get(new Random().nextInt(WORDS.size()));
        }

        System.out.println("\n  WORDLE — guess the 5-letter word. You have 6 tries.\n");
        var in = new BufferedReader(new InputStreamReader(System.in));

        for (int attempt = 1; attempt <= 6; attempt++) {
            System.out.print("  Guess " + attempt + "/6: ");
            String guess = in.readLine();
            if (guess == null) {               // piped input ran out
                System.out.println("\n  (no more input)");
                return;
            }
            guess = guess.trim().toLowerCase();

            String problem = validate(guess);
            if (problem != null) {
                System.out.println("  ✗ " + problem);
                attempt--;                     // a bad word doesn't burn a turn
                continue;
            }

            Tile[] row = score(guess, answer);
            System.out.print("           ");
            for (Tile t : row) System.out.print(t.render());
            System.out.println();

            if (guess.equals(answer)) {
                System.out.println("\n  🎉 Solved in " + attempt + "!\n");
                return;
            }
        }
        System.out.println("\n  💀 Out of tries — the word was: " + answer.toUpperCase() + "\n");
    }

    static String validate(String guess) {
        if (guess.length() != 5)            return "must be 5 letters";
        if (!guess.matches("[a-z]{5}"))     return "letters only";
        if (!WORDS.contains(guess))         return "not in word list";
        return null;
    }

    // Classic Wordle scoring with correct duplicate-letter handling:
    // greens are claimed first, then yellows draw from what's left over.
    static Tile[] score(String guess, String answer) {
        Tile[] row = new Tile[5];
        int[] counts = new int[26];
        for (char c : answer.toCharArray()) counts[c - 'a']++;

        for (int i = 0; i < 5; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                row[i] = new Tile(guess.charAt(i), Mark.HIT);
                counts[guess.charAt(i) - 'a']--;
            }
        }
        for (int i = 0; i < 5; i++) {
            if (row[i] != null) continue;
            char c = guess.charAt(i);
            if (counts[c - 'a'] > 0) {
                row[i] = new Tile(c, Mark.PRESENT);
                counts[c - 'a']--;
            } else {
                row[i] = new Tile(c, Mark.MISS);
            }
        }
        return row;
    }

    static String parseFixedAnswer(String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("--answer")) return args[i + 1].toLowerCase();
        }
        return null;
    }
}
