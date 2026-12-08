package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;

@Log4j2
class Puzzle08 {

    private static final String seed = "rhkgtncq";
    private static final int passwordStart = 1320;
    private static final int passwordLength = 16;
    private static final long passwordStartOffset = 100000000000000L;

    static void main() {
        new Puzzle08().run();
    }

    private void run() {
        log.debug("seed: {}, passwordStart: {}, passwordLength: {}", seed, passwordStart, passwordLength);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private String part1() {
        final StringBuilder sb = new StringBuilder(seed);
        int copyLength = 1;
        for (int start = 0; start < passwordStart * 2; start++) {
            final char[] copy = new char[copyLength];
            sb.getChars(start, start + copyLength, copy, 0);
            final String copyStr = new StringBuilder(new String(copy)).reverse().toString();
            sb.append(copyStr);
            if (sb.length() > passwordStart + passwordLength) {
                return sb.substring(passwordStart - 1, passwordStart - 1 + passwordLength);
            }
            copyLength++;
        }
        throw new IllegalStateException();
    }

    private String part2() {
        // First, find out at which copied bit the password starts, so we can reason back towards the start later
        final long requiredLength = passwordStartOffset + passwordStart + passwordLength;
        final int neededArraySize = (int) 2e7;
        final long[] totalLengths = new long[neededArraySize];
        int lastCopyLength = seed.length();
        long totalLength = lastCopyLength;
        for (int i = 1; totalLength <= requiredLength; i++) {
            totalLength += i;
            lastCopyLength = i;
            totalLengths[i] = totalLength;
        }
        log.debug("totalLength: {}, lastCopyLength: {}", totalLength, lastCopyLength);

        // Now, for each password char, reason back towards the start what its char should have been
        final StringBuilder password = new StringBuilder();
        for (int i = 0; i < passwordLength; i++) {
            long charIndex = passwordStartOffset + passwordStart - 1 + i;
            password.append(findCharAt(charIndex, totalLengths, lastCopyLength));
        }
        return password.toString();
    }

    private char findCharAt(final long charIndex, final long[] totalLengths, final int lastCopyLength) {
        int copyLength = lastCopyLength;
        long totalLength = totalLengths[copyLength];
        if (totalLength - copyLength > charIndex) {
            copyLength--;
            totalLength = totalLengths[copyLength];
        }
        log.trace("Finding char at index: {}, lastCopyLength: {}, copyLength: {}, totalLength: {}", charIndex, lastCopyLength, copyLength, totalLength);
        final long newCharIndex = copyLength + (totalLength - charIndex) - 2;
        if (newCharIndex < seed.length()) {
            final char c = seed.charAt((int) newCharIndex);
            log.trace("Found char at index: {}: {}", newCharIndex, c);
            return c;
        }
        long newTotalLength = totalLength;
        while (newTotalLength - copyLength > newCharIndex) {
            newTotalLength -= copyLength;
            copyLength--;
        }
        return findCharAt(newCharIndex, totalLengths, copyLength);
    }
}
