package nl.marnixkammer.adventofcode;

import lombok.extern.log4j.Log4j2;

import java.util.List;

import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class PuzzleTemplate {

    private static final List<String> input = readLines("puzzleXX_example_input.txt", PuzzleTemplate::parseLine);

    public static void main(final String... args) {
        log.info("input (size {}): {}", input.size(), input);
        final PuzzleTemplate puzzle = new PuzzleTemplate();

        final long result1 = puzzle.calc1();
        log.info("result1: {}", result1);

        final long result2 = puzzle.calc2();
        log.info("result2: {}", result2);
    }

    private long calc1() {
        // TODO
        return 0L;
    }

    private long calc2() {
        // TODO
        return 0L;
    }

    private static String parseLine(final String line) {
        return line;
    }
}
