package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;

import java.util.List;

import static nl.marnixkammer.adventofcode.util.Util.readLines;
import static nl.marnixkammer.adventofcode.util.Util.splitToStream;

@Log4j2
class Puzzle09 {

    private List<long[]> input;

    static void main() {
        new Puzzle09().run();
    }

    private void run() {
        input = readLines("aoc2023/puzzle09_input.txt", this::parseLine);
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
        return input.stream().mapToLong(this::predictNextValue).sum();
    }

    private Object part2() {
        return input.stream().mapToLong(this::predictPreviousValue).sum();
    }

    private long predictNextValue(final long[] numbers) {
        final long[] diffs = calculateDiffs(numbers);
        final long lastNumber = numbers[numbers.length - 1];
        if (diffs == null) {
            return lastNumber;
        }
        final long nextDiff = predictNextValue(diffs);
        return lastNumber + nextDiff;
    }

    private long predictPreviousValue(final long[] numbers) {
        final long[] diffs = calculateDiffs(numbers);
        final long firstNumber = numbers[0];
        if (diffs == null) {
            return firstNumber;
        }
        final long previousDiff = predictPreviousValue(diffs);
        return firstNumber - previousDiff;
    }

    private long[] calculateDiffs(final long[] numbers) {
        final long[] diffs = new long[numbers.length - 1];
        boolean allZeros = true;
        for (int i = 0; i < diffs.length; i++) {
            final long diff = numbers[i + 1] - numbers[i];
            if (diff != 0) {
                allZeros = false;
            }
            diffs[i] = diff;
        }
        return allZeros ? null : diffs;
    }

    private long[] parseLine(final String line) {
        return splitToStream(line).mapToLong(Long::parseLong).toArray();
    }
}
