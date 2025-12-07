package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.Arrays;
import java.util.List;

import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;

@Log4j2
class Puzzle07 {

    private Matrix<Character> input;
    private Matrix<Long> numPaths;

    static void main() {
        new Puzzle07().run();
    }

    private void run() {
        input = readCharMatrix("aoc2025/puzzle07_input.txt");
        log.trace("input (size {}):\n{}", input.size(), input);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        numPaths = new Matrix<>(input.getNumRows(), input.getNumCols(), 0L);
        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        final int[] colsWithBeam = new int[input.getNumCols()];
        final int initialBeamPos = input.getRows().getFirst().indexOf('S');
        int numSplitted = 0;
        colsWithBeam[initialBeamPos] = 1;
        for (int row = 0; row < input.getNumRows() - 1; row++) {
            final List<Character> cells = input.getRows().get(row);
            for (int col = 0; col < input.getNumCols(); col++) {
                int num = colsWithBeam[col];
                if (num > 0 && cells.get(col).equals('^')) {
                    if (col > 0 && !cells.get(col - 1).equals('^')) {
                        colsWithBeam[col - 1] += colsWithBeam[col];
                        input.set(new Position(row + 1, col - 1), '|');
                    }
                    if (col < input.getNumCols() - 1 && !cells.get(col + 1).equals('^')) {
                        colsWithBeam[col + 1] += colsWithBeam[col];
                        input.set(new Position(row + 1, col + 1), '|');
                    }
                    colsWithBeam[col] = 0;
                    input.set(new Position(row + 1, col), '.');
                    numSplitted++;
                } else if (num > 0 && input.get(new Position(row + 1, col)) != '^') {
                    input.set(new Position(row + 1, col), '|');
                }
            }
        }
        log.trace("numSplitted: {}, grid:\n{}", numSplitted, input);
        log.trace("colsWithBeam (sum: {}): {}", Arrays.stream(colsWithBeam).sum(), colsWithBeam);
        return numSplitted;
    }

    private Object part2() {
        final int initialBeamPos = input.getRows().getFirst().indexOf('S');
        numPaths.set(new Position(0, initialBeamPos), 1L);
        for (int row = 0; row < input.getNumRows() - 1; row++) {
            final List<Character> cells = input.getRows().get(row);
            final List<Long> rowNumPaths = numPaths.getRows().get(row);
            for (int col = 0; col < input.getNumCols(); col++) {
                final char cell = cells.get(col);
                final long num = rowNumPaths.get(col);
                if (cell == '^') {
                    rowNumPaths.set(col - 1, rowNumPaths.get(col - 1) + num);
                    rowNumPaths.set(col + 1, rowNumPaths.get(col + 1) + num);
                    rowNumPaths.set(col, 0L);
                }
            }
            for (int col = 0; col < input.getNumCols(); col++) {
                numPaths.set(new Position(row + 1, col), numPaths.get(new Position(row, col)));
            }
            log.trace("numPaths:\n{}", numPaths);
        }
        final List<Long> lastRowNumPaths = numPaths.getRows().getLast();
        final long sumPaths = lastRowNumPaths.stream().mapToLong(i -> i).sum();
        log.trace("numPaths (sum: {}): {}", sumPaths, lastRowNumPaths);
        return sumPaths;
    }
}
