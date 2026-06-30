package com.example.wordle;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Two pools, as in real Wordle:
 *   ANSWERS — a curated set of common words; the secret is always drawn from here.
 *   VALID   — a broad dictionary of accepted guesses (answers are folded in too,
 *             so every possible answer is always a legal guess).
 */
final class Words {

    /** Common words used as the secret answer. */
    static final List<String> ANSWERS = List.of("""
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

    /** Accepted guesses: the broad dictionary from valid-words.txt, plus all answers. */
    static final Set<String> VALID = loadValid();

    private static Set<String> loadValid() {
        Set<String> set = new HashSet<>(ANSWERS);
        try (InputStream in = Words.class.getResourceAsStream("/valid-words.txt")) {
            if (in != null) {
                try (BufferedReader reader =
                             new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    reader.lines()
                          .map(line -> line.trim().toLowerCase())
                          .filter(w -> w.matches("[a-z]{5}"))
                          .forEach(set::add);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("could not load valid-words.txt", e);
        }
        return Set.copyOf(set);
    }

    private Words() {}
}
