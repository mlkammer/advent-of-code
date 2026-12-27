package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;

import java.util.List;

import static java.lang.Math.abs;
import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle13 {

    private List<Matrix<Character>> input;

    static void main() {
        new Puzzle13().run();
    }

    private void run() {
        input = readParagraphsStream("aoc2023/puzzle13_input.txt")
                .map(p -> readCharMatrixFromLines(splitToLines(p))).toList();
        log.debug("input size: {}", input.size());
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private int part1() {
        return input.stream().mapToInt(p -> costs(p, 0)).sum();
    }

    private Object part2() {
        return input.stream().mapToInt(p -> costs(p, 1)).sum();
    }

    private int costs(final Matrix<Character> pattern, final int maxEditDistance) {
        final Matrix<Character> inverted = pattern.invert();
        final int numColumns = findNumLinesAboveReflection(inverted, maxEditDistance);
        final int numRows = findNumLinesAboveReflection(pattern, maxEditDistance);
        final int cost = numColumns + 100 * numRows;
        log.trace("cost of pattern {}:\n{}", cost, pattern);
        return cost;
    }

    private int findNumLinesAboveReflection(final Matrix<Character> pattern, final int expectedEditDistance) {
        final List<String> rows = pattern.getRows().stream().map(List::toString).toList();
        for (int row = 1; row < rows.size(); row++) {
            int currentRowDiff = 0;
            int editDistance = editDistance(rows.get(row + currentRowDiff), rows.get(row - currentRowDiff - 1));
            int totalEditDistance = editDistance;
            while (totalEditDistance <= expectedEditDistance) {
                currentRowDiff++;
                if (row - currentRowDiff - 1 < 0 || row + currentRowDiff >= rows.size()) {
                    if (totalEditDistance == expectedEditDistance) {
                        return row;
                    } else {
                        break;
                    }
                }
                editDistance = editDistance(rows.get(row + currentRowDiff), rows.get(row - currentRowDiff - 1));
                totalEditDistance += editDistance;
            }
        }
        return 0;
    }

    private static int editDistance(final String s1, final String s2) {
        if (s1.equals(s2)) {
            return 0;
        }
        if (s1.length() != s2.length()) {
            return abs(s1.length() - s2.length());
        }
        int dist = 0;
        for (int i = 0; i < s1.length(); i++) {
            if (s1.charAt(i) != s2.charAt(i)) {
                dist++;
            }
        }
        return dist;
    }
}
