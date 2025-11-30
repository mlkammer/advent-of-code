package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static java.lang.Integer.parseInt;
import static nl.marnixkammer.adventofcode.util.Util.readLines;
import static nl.marnixkammer.adventofcode.util.Util.reverseString;

@Log4j2
class Puzzle01 {

    private List<String> input;
    private final Map<String, Integer> numberStrings = Map.of(
            "nine", 9,
            "eight", 8,
            "seven", 7,
            "six", 6,
            "five", 5,
            "four", 4,
            "three", 3,
            "two", 2,
            "one", 1,
            "zero", 0);

    static void main() {
        final Puzzle01 puzzle = new Puzzle01();
        puzzle.run();
    }

    private void run() {
        input = readLines("aoc2023/puzzle01_input.txt", this::parseLine);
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
        return input.stream().mapToLong(this::getCalibrationValue).sum();
    }

    private int getCalibrationValue(final String line) {
        final int n1 = charToDigit(line.chars().filter(Character::isDigit).findFirst().orElseThrow());
        final int n2 = charToDigit(reverseString(line).chars().filter(Character::isDigit).findFirst().orElseThrow());
        return toCalibrationValue(n1, n2);
    }

    private Object part2() {
        return input.stream().mapToLong(this::getCalibrationValue2).sum();
    }

    private int getCalibrationValue2(final String line) {
        final int n1 = findFirstNumberString(line);
        final int n2 = findLastNumberString(line);
        return toCalibrationValue(n1, n2);
    }

    private int findFirstNumberString(final String line) {
        for (int i = 0; i <= line.length() - 1; i++) {
            final int i2 = Math.min(line.length(), i + 5);
            final int n = findNumber(line.substring(i, i2));
            if (n >= 0) {
                return n;
            }
        }
        throw new NoSuchElementException();
    }

    private int findLastNumberString(final String line) {
        for (int i = line.length() - 1; i >= 0; i--) {
            final int i2 = Math.min(line.length(), i + 5);
            final int n = findNumber(line.substring(i, i2));
            if (n >= 0) {
                return n;
            }
        }
        throw new NoSuchElementException();
    }

    private int findNumber(final String substring) {
        if (Character.isDigit(substring.charAt(0))) {
            return charToDigit(substring.charAt(0));
        }
        return numberStrings.entrySet().stream()
                .filter(e -> substring.startsWith(e.getKey()))
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse(-1);
    }

    private static int toCalibrationValue(final int n1, final int n2) {
        return parseInt(String.valueOf(n1) + String.valueOf(n2));
    }

    private static int charToDigit(final int c1) {
        return c1 - '0';
    }

    private String parseLine(final String line) {
        return line;
    }
}
