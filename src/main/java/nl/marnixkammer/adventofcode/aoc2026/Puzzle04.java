package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;

import java.util.List;

import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle04 {

    private List<String> input;

    static void main() {
        new Puzzle04().run();
    }

    private void run() {
        input = readLines("aoc2026/puzzle04_input.txt");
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
        return input.stream().mapToInt(this::calculateCosts).sum();
    }

    private Object part2() {
        final String giantBarcode = String.join("", input);
        return calculateCosts(giantBarcode);
    }

    private int calculateCosts(final String barcode) {
        for (int length = 1; length < barcode.length(); length++) {
            final String firstPart = barcode.substring(0, length);
            final String remainder = barcode.substring(length);
            final String instructions = findInstructionsMatchingFirstPart(firstPart, remainder);
            if (instructions != null) {
                log.debug("Found instructions for barcode {} of length {}: {}", barcode, instructions.length(), instructions);
                return instructions.length();
            }
        }
        log.debug("No instructions found for barcode, using it whole (length {}): {}", barcode.length(), barcode);
        return barcode.length();
    }

    private String findInstructionsMatchingFirstPart(final String firstPart, final String rest) {
        String instructions = firstPart;
        String remainder = rest;
        while (!remainder.isEmpty()) {
            String nextPart = instructions.length() < remainder.length() ? remainder.substring(0, instructions.length()) : remainder;
            instructions = fitNextPart(instructions, nextPart);
            if (instructions == null) {
                return null;
            }
            remainder = remainder.substring(nextPart.length());
        }
        return instructions;
    }

    private String fitNextPart(final String instructions, final String nextPart) {
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < instructions.length(); i++) {
            final char instr = instructions.charAt(i);
            if (i >= nextPart.length()) {
                sb.append(instr);
                continue;
            }
            final char c = nextPart.charAt(i);
            if (instr == c || instr == '?') {
                sb.append(c);
            } else if (c == '?') {
                sb.append(instr);
            } else {
                return null;
            }
        }
        return sb.toString();
    }
}
