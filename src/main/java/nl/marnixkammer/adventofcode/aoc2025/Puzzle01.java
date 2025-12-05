package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;

import java.util.List;

import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle01 {

    private List<Rotation> input;

    static void main() {
        new Puzzle01().run();
    }

    private void run() {
        input = readLines("aoc2025/puzzle01_input.txt", this::parseLine);
        log.trace("input (size {}): {}", input.size(), input);
        final long start = System.currentTimeMillis();

        final int result1 = part1();
        log.info("part1: {}", result1);

        final int result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private int part1() {
        int pos = 50;
        int numZeros = 0;
        for (final Rotation rotation : input) {
            if (rotation.dir == Direction.LEFT) {
                pos -= rotation.num;
                while (pos < 0) {
                    pos += 100;
                }
            } else {
                pos += rotation.num;
                while (pos >= 100) {
                    pos -= 100;
                }
            }
            if (pos == 0) {
                numZeros++;
            }
        }
        return numZeros;
    }

    private int part2() {
        int pos = 50;
        int numZeros = 0;
        for (final Rotation rotation : input) {
            int remainingClicks = rotation.num;
            while (remainingClicks > 0) {
                pos = rotation.dir == Direction.LEFT ? pos - 1 : pos + 1;
                if (pos == 0) {
                    numZeros++;
                } else if (pos < 0) {
                    pos = 99;
                } else if (pos > 99) {
                    pos = 0;
                    numZeros++;
                }
                remainingClicks--;
            }
        }
        return numZeros;
    }

    private Rotation parseLine(final String line) {
        final char c = line.charAt(0);
        final Direction dir = c == 'L' ? Direction.LEFT : Direction.RIGHT;
        final int num = Integer.parseInt(line.substring(1));
        return new Rotation(dir, num);
    }

    record Rotation(Direction dir, int num) {
    }
}
