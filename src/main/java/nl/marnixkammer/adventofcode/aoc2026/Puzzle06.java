package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Comparator.comparingLong;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle06 {

    private Map<Integer, Set<Integer>> input;

    static void main() {
        new Puzzle06().run();
    }

    private void run() {
        input = parseGridConnections("aoc2026/puzzle06_input.txt");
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
        final Set<Integer> cornerIds = findAllGridCornerIds();
        final int firstCornerId = cornerIds.stream().findFirst().orElseThrow();
        log.debug("cornerIds: {}, firstCornerId: {}", cornerIds, firstCornerId);

        final int gridDiameter = (int) Math.sqrt(input.size());
        final LightsGrid grid = fillInGrid(gridDiameter, firstCornerId);
        return getMiddleId(grid, gridDiameter);
    }

    private Position part2() {
        final Set<Integer> cornerIds = findAllGridCornerIds();
        log.debug("cornerIds: {}", cornerIds);

        final List<LightsGrid> grids = cornerIds.stream()
                .flatMap(this::createAllGridCombinations)
                .toList();
        log.trace("grids ({}): {}", grids.size(), grids);

        final Map<Integer, Position> wantedPositions = Map.of(
                1, new Position(47, 30),
                2, new Position(29, 59),
                3, new Position(56, 35));
        for (LightsGrid grid : grids.reversed()) {
            final Position id1Pos = grid.getPositionForId(1);
            final Position diff = wantedPositions.get(1).subtract(id1Pos);
            if (wantedPositions.entrySet().stream().allMatch(e ->
                    grid.getPositionForId(e.getKey()).add(diff).equals(e.getValue()))) {
                return grid.getPositionForId(2026).add(diff);
            }
        }
        return null;
    }

    private Stream<LightsGrid> createAllGridCombinations(final int topLeftId) {
        final LightsGrid grid1 = fillInGrid((int) Math.sqrt(input.size()), topLeftId);
        final LightsGrid grid2 = grid1.copy();
        grid2.rotateRight();
        grid2.flipHorizontally();
        return Stream.of(grid1, grid2);
    }

    private Set<Integer> findAllGridCornerIds() {
        return input.keySet().stream().filter(id -> input.get(id).size() == 2).collect(toSet());
    }

    private LightsGrid fillInGrid(final int gridDiameter, final int topLeftId) {
        final int totalNumCells = gridDiameter * gridDiameter;
        final Matrix<Integer> grid = new Matrix<>(gridDiameter, gridDiameter, 0);
        log.trace("totalNumCells: {}, gridDiameter: {}, grid size: {}", totalNumCells, gridDiameter, grid.size());

        final Map<Integer, Set<Integer>> unassignedEdges = input.entrySet().stream().collect(toMap(Map.Entry::getKey, e -> new LinkedHashSet<>(e.getValue())));
        final Map<Integer, Position> positionsById = new HashMap<>();
        fillFirstRowIntoGrid(grid, unassignedEdges, positionsById, topLeftId);
        int rowToFill = 1;
        while (!unassignedEdges.isEmpty()) {
            fillNextRowIntoGrid(grid, unassignedEdges, positionsById, rowToFill, gridDiameter);
            rowToFill++;
        }
        log.trace("num rows filled: {}, grid:\n{}", rowToFill, grid);
        return new LightsGrid(grid, positionsById);
    }

    private int getMiddleId(final Matrix<Integer> grid, final int numCols) {
        final int col = numCols / 2;
        return grid.get(col, col);
    }

    private void fillFirstRowIntoGrid(final Matrix<Integer> grid, final Map<Integer, Set<Integer>> unassignedEdges, final Map<Integer, Position> positionsById, final int topLeftId) {
        int col = 0;
        int previousId = 0;
        int nextId = topLeftId;
        while (nextId != 0) {
            final Position position = new Position(0, col);
            positionsById.put(nextId, position);
            grid.set(position, nextId);
            if (previousId != 0) {
                removeEdge(unassignedEdges, previousId, nextId);
                if (input.get(previousId).size() > input.get(nextId).size()) {
                    break;
                }
            }
            col++;
            final Set<Integer> connectedIds = unassignedEdges.get(nextId);
            if (connectedIds.size() > 2) {
                throw new IllegalStateException("too many connected ids for id " + nextId + ": " + connectedIds);
            }
            previousId = nextId;
            nextId = connectedIds.stream().min(comparingLong(connectedId ->
                    unassignedEdges.get(connectedId).size()))
                    .orElse(0);
        }
        final int numColumnsFilled = col + 1;
        log.trace("row {} filled with {} columns: {}", 0, numColumnsFilled, grid.getRows().getFirst());
    }

    private void fillNextRowIntoGrid(final Matrix<Integer> grid, final Map<Integer, Set<Integer>> unassignedEdges, final Map<Integer, Position> positionsById, final int rowToFill, final int numCols) {
        int previousId = 0;
        for (int col = 0; col < numCols; col++) {
            final Position position = new Position(rowToFill, col);
            final Position abovePos = new Position(rowToFill - 1, col);
            final int aboveId = grid.get(abovePos);
            final Set<Integer> connectedFromAbove = unassignedEdges.get(aboveId);
            if (connectedFromAbove.size() != 1) {
                throw new IllegalStateException("Expected only one unassigned edge from above, but found " + connectedFromAbove.size() + " for id " + aboveId);
            }
            final int id = connectedFromAbove.stream().findFirst().orElseThrow();
            positionsById.put(id, position);
            grid.set(position, id);
            removeEdge(unassignedEdges, aboveId, id);
            if (previousId != 0) {
                removeEdge(unassignedEdges, previousId, id);
            }
            previousId = id;
        }
        log.trace("row {} filled with {} columns: {}", rowToFill, numCols, grid.getRows().get(rowToFill));
    }

    private static void removeEdge(final Map<Integer, Set<Integer>> edges, int fromId, int toId) {
        edges.get(fromId).remove(toId);
        edges.get(toId).remove(fromId);
        if (edges.get(fromId).isEmpty()) {
            edges.remove(fromId);
        }
        if (edges.get(toId).isEmpty()) {
            edges.remove(toId);
        }
    }

    private Map<Integer, Set<Integer>> parseGridConnections(final String resourceName) {
        return changeDirectedToUndirectedGraph(readLinesStream(resourceName, this::parseLine)
                .flatMap(entry -> entry.getValue().stream().map(v -> Map.entry(entry.getKey(), v)))
                .collect(Collectors.groupingBy(Map.Entry::getKey, Collectors.mapping(Map.Entry::getValue, toSet()))));
    }

    private Map.Entry<Integer, Set<Integer>> parseLine(final String line) {
        final int firstId = Integer.parseInt(line.substring(0, line.indexOf("-")));
        final String connectedIdsStr = line.substring(line.indexOf("-") + 1);
        final Set<Integer> connectedIds = splitToStream(connectedIdsStr, ",").map(Integer::parseInt).collect(toSet());;
        return Map.entry(firstId, connectedIds);
    }

    private static class LightsGrid extends Matrix<Integer> {
        private final Map<Integer, Position> positionsById;

        public LightsGrid(final Matrix<Integer> grid, final Map<Integer, Position> positionsById) {
            super(grid);
            this.positionsById = positionsById;
        }

        public Position getPositionForId(final int id) {
            return positionsById.get(id);
        }

        public void flipHorizontally() {
            super.flipHorizontally();
            recalculatePositionsById();
        }

        public void flipVertically() {
            super.flipVertically();
            recalculatePositionsById();
        }

        public void rotateRight() {
            super.rotateRight();
            recalculatePositionsById();
        }

        public LightsGrid copy() {
            return new LightsGrid(super.copy(), new HashMap<>(positionsById));
        }

        private void recalculatePositionsById() {
            positionsById.clear();
            positions().forEach(pos -> positionsById.put(get(pos), pos));
        }
    }
}
