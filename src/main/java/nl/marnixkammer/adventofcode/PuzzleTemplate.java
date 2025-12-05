package nl.marnixkammer.adventofcode;

import lombok.extern.log4j.Log4j2;

import java.util.List;

import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class PuzzleTemplate {

    private List<String> input;

    static void main() {
        new PuzzleTemplate().run();
    }

    private void run() {
        input = readLines("aoc2025/puzzleXX_input.txt", this::parseLine);
        log.debug("input (size {}): {}", input.size(), input);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        // TODO
        return 0L;
    }

    private Object part2() {
        // TODO
        return 0L;
    }

    private String parseLine(final String line) {
        return line;
    }
}
