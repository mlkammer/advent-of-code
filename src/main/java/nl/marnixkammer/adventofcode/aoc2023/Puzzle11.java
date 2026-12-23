package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Util.findAllPairs;
import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;

@Log4j2
class Puzzle11 {

    private Matrix<Character> universe;

    static void main() {
        new Puzzle11().run();
    }

    private void run() {
        universe = readCharMatrix("aoc2023/puzzle11_input.txt");
        log.trace("universe (size {}):\n{}", universe.size(), universe);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return calculateSumOfPairDistances(1);
    }

    private long part2() {
        return calculateSumOfPairDistances(1_000_000 - 1);
    }

    private long calculateSumOfPairDistances(final long expansionUnitCost) {
        // Find all pairs of galaxies
        final Set<Position> galaxies = universe.findPositions(c -> c == '#').collect(toSet());
        log.debug("expansionUnitCost: {}, galaxies (size {}): {}", expansionUnitCost, galaxies.size(), galaxies);
        final Set<Map.Entry<Position, Position>> pairs = findAllPairs(galaxies);
        log.trace("pairs (size {}): {}", pairs.size(), pairs);

        // See which rows and columns are empty
        final List<List<Character>> rows = universe.getRows();
        final List<List<Character>> cols = universe.getColumns();
        final int[] emptyRowIndices = IntStream.range(0, universe.getNumRows()).filter(row -> isEmpty(rows.get(row))).toArray();
        final int[] emptyColIndices = IntStream.range(0, universe.getNumCols()).filter(col -> isEmpty(cols.get(col))).toArray();
        log.trace("emptyRowIndices (size {}): {}", emptyRowIndices.length, emptyRowIndices);
        log.trace("emptyColIndices (size {}): {}", emptyColIndices.length, emptyColIndices);

        // Now calculate the sum of all pair distances
        return pairs.stream()
                .mapToLong(pair -> calculateDistance(pair.getKey(), pair.getValue(), emptyRowIndices, emptyColIndices, expansionUnitCost))
                .sum();
    }

    private long calculateDistance(final Position from, final Position to, final int[] emptyRowIndices, final int[] emptyColIndices, final long expansionUnitCost) {
        final int minRow = Math.min(from.row(), to.row());
        final int maxRow = Math.max(from.row(), to.row());
        final int minCol = Math.min(from.col(), to.col());
        final int maxCol = Math.max(from.col(), to.col());
        final int baseDistance = (maxRow - minRow) + (maxCol - minCol);
        final int numEmptyRows = countBetween(minRow, maxRow, emptyRowIndices);
        final int numEmptyCols = countBetween(minCol, maxCol, emptyColIndices);
        return baseDistance + (expansionUnitCost * numEmptyRows) + (expansionUnitCost * numEmptyCols);
    }

    private int countBetween(final int lowerBoundExcl, int upperBoundExcl, int[] numbers) {
        int count = 0;
        for (final int number : numbers) {
            if (number > lowerBoundExcl && number < upperBoundExcl) {
                count++;
            } else if (number > upperBoundExcl) {
                return count;
            }
        }
        return count;
    }

    private boolean isEmpty(final List<Character> row) {
        return row.stream().noneMatch(c -> c == '#');
    }
}
