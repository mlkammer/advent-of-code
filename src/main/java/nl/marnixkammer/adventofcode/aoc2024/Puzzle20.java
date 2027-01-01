package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;
import static nl.marnixkammer.adventofcode.algo.BfsSearch.findShortestPathBFS;
import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;

@Log4j2
class Puzzle20 {

    private static final Matrix<Character> grid = readCharMatrix("aoc2024/puzzle20_input.txt");

    private static List<Position> path;
    private static Map<Position, Integer> pathPositionIndices;

    static void main() {
        log.trace("input:\n{}", grid);
        final Puzzle20 puzzle = new Puzzle20();
        final Position start = grid.findPosition(c -> c == 'S').orElseThrow();
        final Position end = grid.findPosition(c -> c == 'E').orElseThrow();
        path = findShortestPathBFS(grid, start, end);
        pathPositionIndices = IntStream.range(0, path.size()).boxed().collect(toMap(i -> path.get(i), identity()));
        log.info("shortest path (length {}): {}", path.size(), path);
        final int minSavings = 100;

        final long result1 = puzzle.countValidCheats(2, minSavings);
        log.info("result1: {}", result1);

        final long result2 = puzzle.countValidCheats(20, minSavings);
        log.info("result2: {}", result2);
    }

    private long countValidCheats(final int maxDistance, final int minSavings) {
        final List<Position> pathWithoutEnd = path.subList(0, path.size() - 1);
        return pathWithoutEnd.stream()
                .mapToLong(from -> countValidCheats(from, maxDistance, minSavings))
                .sum();
    }

    private long countValidCheats(final Position from, final int maxDistance, final int minSavings) {
        long count = 0;
        for (int r = -maxDistance; r <= maxDistance; r++) {
            for (int c = -maxDistance; c <= maxDistance; c++) {
                final Position to = from.add(new Position(r, c));
                final int distance = from.getDistanceTo(to);
                if (distance <= 0 || distance > maxDistance || !pathPositionIndices.containsKey(to)) {
                    continue;
                }
                if (calcSavings(from, to, distance) >= minSavings) {
                    count++;
                }
            }
        }
        return count;
    }

    private int calcSavings(final Position from, final Position to, final int distanceBetweenFromAndTo) {
        final int indexFrom = pathPositionIndices.get(from);
        final int indexTo = pathPositionIndices.get(to);
        return (indexTo - indexFrom) - distanceBetweenFromAndTo;
    }
}
