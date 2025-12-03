package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

import static java.lang.Long.parseLong;
import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.util.Util.readLines;
import static nl.marnixkammer.adventofcode.util.Util.toCharStream;

@Log4j2
class Puzzle03 {

    private List<BigInteger> input;

    static void main() {
        new Puzzle03().run();
    }

    private void run() {
        input = readLines("aoc2025/puzzle03_input.txt", this::parseLine);
        log.debug("input (size {}): {}", input.size(), input);
        long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        return input.stream().mapToLong(bank -> getBankJolt(bank, 2)).sum();
    }

    private Object part2() {
        return input.stream().mapToLong(bank -> getBankJolt(bank, 12)).sum();
    }

    private long getBankJolt(final BigInteger bank, final int numJolts) {
        final List<Character> chars = toCharStream(bank.toString()).toList();
        final int[] largestJolts = new int[numJolts];
        for (int c = 0; c < chars.size(); c++) {
            final int digit = chars.get(c) - '0';
            final int startPos = Math.max(0, numJolts - (chars.size() - c));
            for (int pos = startPos; pos < numJolts; pos++) {
                if (digit > largestJolts[pos]) {
                    largestJolts[pos] = digit;
                    for (int otherPos = pos + 1; otherPos < numJolts; otherPos++) {
                        largestJolts[otherPos] = 0;
                    }
                    break;
                }
            }
        }
        final long jolt = getJolt(largestJolts);
        log.trace("jolt for bank {}: {}", bank, jolt);
        return jolt;
    }

    private long getJolt(final int[] digits) {
        return parseLong(Arrays.stream(digits).mapToObj(d -> d + "").collect(joining()));
    }

    private BigInteger parseLine(final String line) {
        return new BigInteger(line);
    }
}
