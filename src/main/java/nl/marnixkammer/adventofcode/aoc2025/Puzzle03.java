package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;

import java.math.BigInteger;
import java.util.List;

import static java.lang.Math.max;
import static java.util.Arrays.fill;
import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle03 {

    private List<BigInteger> input;

    static void main() {
        new Puzzle03().run();
    }

    private void run() {
        input = readLines("aoc2025/puzzle03_input.txt", this::parseLine);
        log.trace("input (size {}): {}", input.size(), input);
        final long start = System.currentTimeMillis();

        final long result1 = part1();
        log.info("part1: {}", result1);

        final long result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return input.stream().mapToLong(bank -> getBankJolt(bank, 2)).sum();
    }

    private long part2() {
        return input.stream().mapToLong(bank -> getBankJolt(bank, 12)).sum();
    }

    private long getBankJolt(final BigInteger bank, final int numJolts) {
        final int[] digits = toDigits(bank.toString());
        final int[] largestJolts = new int[numJolts];
        for (int i = 0; i < digits.length; i++) {
            final int digit = digits[i];
            final int startPos = max(0, numJolts - (digits.length - i));
            for (int pos = startPos; pos < numJolts; pos++) {
                if (digit > largestJolts[pos]) {
                    largestJolts[pos] = digit;
                    fill(largestJolts, pos + 1, numJolts, 0);
                    break;
                }
            }
        }
        final long jolt = concatNumbers(largestJolts).longValueExact();
        log.trace("jolt for bank {}: {}", bank, jolt);
        return jolt;
    }

    private BigInteger parseLine(final String line) {
        return new BigInteger(line);
    }
}
