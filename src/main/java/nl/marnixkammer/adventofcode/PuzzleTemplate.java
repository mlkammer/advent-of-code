package nl.marnixkammer.adventofcode;

import lombok.extern.log4j.Log4j2;

import java.util.List;

import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class PuzzleTemplate {

    private List<String> input;

    public static void main(final String[] args) {
        final PuzzleTemplate puzzle = new PuzzleTemplate();
        puzzle.run();
    }

    private void run() {
        input = readLines("aoc2025/puzzleXX_example_input.txt", this::parseLine);
        log.info("input (size {}): {}", input.size(), input);
        long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        long end = System.currentTimeMillis();
        System.out.println("Took " + (end - start) + "ms.");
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
