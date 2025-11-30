package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.lang.Math.abs;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle02 {

    private static final List<int[]> reports = readLines("aoc2024/puzzle02_input.txt", Puzzle02::parseLevels);

    public static void main(final String... args) {
        new Puzzle02().solve();
    }

    private void solve() {
        final long numSafeWithoutRemoval = reports.stream().filter(this::isSafeWithoutRemoval).count();
        log.info("Safe reports without removal: {}", numSafeWithoutRemoval);
        final long numSafeWithRemoval = reports.stream().filter(this::isSafeWithRemoval).count();
        log.info("Safe reports (with removal): {}", numSafeWithRemoval);
    }

    private boolean isSafeWithRemoval(final int[] report) {
        if (isSafeWithoutRemoval(report)) {
            return true;
        }
        for (int i = 0; i < report.length; i++) {
            if (isSafeWithoutRemoval(removeAt(i, report))) {
                return true;
            }
        }
        return false;
    }

    private int[] removeAt(final int i, final int[] report) {
        final List<Integer> list = new ArrayList<>(IntStream.of(report).boxed().toList());
        list.remove(i);
        return list.stream().mapToInt(Integer::intValue).toArray();
    }

    private boolean isSafeWithoutRemoval(final int[] report) {
        return isAllIncreasing(report) || isAllDecreasing(report);
    }

    private boolean isAllIncreasing(final int[] report) {
        if (report.length < 2) {
            return true;
        }
        for (int i = 0; i < report.length - 1; i++) {
            if (report[i] > report[i + 1] || isSafePair(report[i], report[i + 1])) {
                return false;
            }
        }
        return true;
    }

    private boolean isAllDecreasing(final int[] report) {
        if (report.length < 2) {
            return true;
        }
        for (int i = 0; i < report.length - 1; i++) {
            if (report[i] < report[i + 1] || isSafePair(report[i], report[i + 1])) {
                return false;
            }
        }
        return true;
    }

    private boolean isSafePair(final int level1, final int level2) {
        final int diff = abs(level1 - level2);
        return diff < 1 || diff > 3;
    }

    private static int[] parseLevels(final String report) {
        return Stream.of(report.split(" "))
                .mapToInt(Integer::parseInt)
                .toArray();
    }
}
