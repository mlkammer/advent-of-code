package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;

import static java.lang.Integer.parseInt;
import static java.util.Collections.unmodifiableMap;
import static nl.marnixkammer.adventofcode.algo.AStarSearch.findShortestPathAStar;
import static nl.marnixkammer.adventofcode.util.Direction.*;
import static nl.marnixkammer.adventofcode.util.Util.readMatrix;

@Log4j2
class Puzzle17 {

    private Matrix<Integer> grid;

    static void main() {
        new Puzzle17().run();
    }

    private void run() {
        grid = readMatrix("aoc2023/puzzle17_input.txt", c -> parseInt(c + ""));
        log.debug("input size: {}", grid.size());
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        final int minimumStraight = 0;
        final int maximumStraight = 3;
        return calculateMinimumHeatLoss(minimumStraight, maximumStraight);
    }

    private Object part2() {
        final int minimumStraight = 4;
        final int maximumStraight = 10;
        return calculateMinimumHeatLoss(minimumStraight, maximumStraight);
    }

    private long calculateMinimumHeatLoss(int minimumStraight, int maximumStraight) {
        // Each graph vertex tracks the current position, travel direction, and number of consecutive steps.
        final PosWithIncomingDir startTopLeft = new PosWithIncomingDir(new Position(0, 0), DOWN, 0);
        final PosWithIncomingDir destinationBottomRight = new PosWithIncomingDir(new Position(grid.getNumRows(), grid.getNumCols() - 1), DOWN, 0);
        final Map<PosWithIncomingDir, Set<PosWithIncomingDir>> graph = buildGraph(startTopLeft, destinationBottomRight, minimumStraight, maximumStraight);

        // Now find the shortest path cost between the start (top left) and destination (bottom right)
        return findShortestPathAStar(graph, startTopLeft,
                destinationBottomRight, this::cost, this::heuristic)
                .orElseThrow().getDistance();
    }

    private Map<PosWithIncomingDir, Set<PosWithIncomingDir>> buildGraph(final PosWithIncomingDir startTopLeft, final PosWithIncomingDir destination, final int minimumStraight, final int maximumStraight) {
        final Map<PosWithIncomingDir, Set<PosWithIncomingDir>> graph = new HashMap<>();
        final Position bottomRight = new Position(grid.getNumRows() - 1, grid.getNumCols() - 1);

        graph.put(startTopLeft, new HashSet<>());
        graph.put(destination, new HashSet<>());

        // The first move enters a cell and starts a straight run of length one.
        for (final Direction direction : Direction.values()) {
            final Position next = startTopLeft.pos().move(direction);
            if (grid.exists(next)) {
                graph.get(startTopLeft).add(new PosWithIncomingDir(next, direction, 1));
            }
        }

        grid.positions().forEach(position -> {
            for (final Direction direction : Direction.values()) {
                for (int straight = 1; straight <= maximumStraight; straight++) {
                    final PosWithIncomingDir from = new PosWithIncomingDir(position, direction, straight);
                    final Set<PosWithIncomingDir> connected = new HashSet<>();

                    // Continuing preserves direction and increments the current run length.
                    if (straight < maximumStraight) {
                        addIfInGrid(connected, position.move(direction), direction, straight + 1);
                    }

                    // Turns are only legal after the minimum run; the turn enters the next cell.
                    if (straight >= minimumStraight) {
                        addIfInGrid(connected, position.move(direction.turnLeft()), direction.turnLeft(), 1);
                        addIfInGrid(connected, position.move(direction.turnRight()), direction.turnRight(), 1);
                    }

                    // Stopping is also disallowed until the final straight run meets the minimum.
                    if (position.equals(bottomRight) && straight >= minimumStraight) {
                        connected.add(destination);
                    }
                    graph.put(from, connected);
                }
            }
        });

        return unmodifiableMap(graph);
    }

    private void addIfInGrid(final Set<PosWithIncomingDir> connected, final Position position, final Direction direction, final int straight) {
        if (grid.exists(position)) {
            connected.add(new PosWithIncomingDir(position, direction, straight));
        }
    }

    private int cost(final PosWithIncomingDir from, final PosWithIncomingDir to) {
        // The destination is a dummy vertex outside the grid and adds no heat.
        if (to.straight() == 0) {
            return 0;
        }
        return grid.get(to.pos());
    }

    private int heuristic(final PosWithIncomingDir posWithIncomingDir) {
        // If we're already at the destination, the heuristic is 0.
        final Position destination = new Position(grid.getNumRows(), grid.getNumCols() - 1);
        if (posWithIncomingDir.pos().equals(destination)) {
            return 0;
        }

        // Otherwise, Manhattan distance to bottom right corner
        final Position bottomRight = new Position(grid.getNumRows() - 1, grid.getNumCols() - 1);
        return posWithIncomingDir.pos().getDistanceTo(bottomRight);
    }

    private record PosWithIncomingDir(Position pos, Direction incomingDir, int straight) {
    }
}
