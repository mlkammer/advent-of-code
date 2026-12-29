package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.stream.Stream;

import static java.lang.Integer.parseInt;
import static java.util.Collections.emptySet;
import static java.util.Collections.unmodifiableMap;
import static java.util.stream.Collectors.toSet;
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
        // First, turn the grid into a graph, where each vertex is a grid position with an incoming direction and edges
        // are determined from the allowed movement rules, with start (top left) and destination (bottom right) dummies.
        final PosWithIncomingDir startTopLeft = new PosWithIncomingDir(new Position(0, 0), DOWN);
        final PosWithIncomingDir destinationBottomRight = new PosWithIncomingDir(new Position(grid.getNumRows(), grid.getNumCols() - 1), DOWN);
        final Map<PosWithIncomingDir, Set<PosWithIncomingDir>> graph = buildGraph(startTopLeft, destinationBottomRight, minimumStraight, maximumStraight);

        // Now find the shortest path cost between the start (top left) and destination (bottom right)
        return findShortestPathAStar(graph, startTopLeft,
                destinationBottomRight, this::cost, this::heuristic)
                .orElseThrow().getDistance();
    }

    private Map<PosWithIncomingDir, Set<PosWithIncomingDir>> buildGraph(final PosWithIncomingDir startTopLeft, final PosWithIncomingDir destination, final int minimumStraight, final int maximumStraight) {
        final Map<PosWithIncomingDir, Set<PosWithIncomingDir>> graph = new HashMap<>();

        // For each position in the grid, there are 4 incoming directions, and those position + incoming direction pairs become our vertices.
        final Set<PosWithIncomingDir> vertices = grid.positions().stream().flatMap(pos ->
                Stream.of(Direction.values()).map(dir -> new PosWithIncomingDir(pos, dir)))
                .filter(v -> !isIncomingFromEdge(v))
                .collect(toSet());

        // For each vertex, add outgoing edges to the graph (if there are any).
        vertices.forEach(v -> {
            final Set<PosWithIncomingDir> connected = calculateConnectingVertices(v, minimumStraight, maximumStraight);
            if (!connected.isEmpty()) {
                graph.put(v, connected);
            }
        });

        // For the start and destination, add edges for the two connecting cells.
        graph.put(startTopLeft, Set.of(new PosWithIncomingDir(startTopLeft.pos().move(RIGHT), RIGHT),
                new PosWithIncomingDir(startTopLeft.pos().move(DOWN), DOWN)));
        graph.get(new PosWithIncomingDir(destination.pos().move(UP), DOWN)).add(destination);
        graph.get(new PosWithIncomingDir(destination.pos().move(UP), RIGHT)).add(destination);
        return unmodifiableMap(graph);
    }

    private boolean isIncomingFromEdge(final PosWithIncomingDir posWithIncomingDir) {
        final Position pos = posWithIncomingDir.pos();
        final Direction incomingDir = posWithIncomingDir.incomingDir();
        if (!grid.isOnEdge(pos)) {
            return false;
        }
        return (pos.row() == 0 && incomingDir == DOWN)
                || (pos.col() == 0 && incomingDir == RIGHT)
                || (pos.row() == grid.getNumRows() - 1 && incomingDir == UP)
                || (pos.col() == grid.getNumCols() - 1 && incomingDir == LEFT);
    }

    private Set<PosWithIncomingDir> calculateConnectingVertices(final PosWithIncomingDir posWithIncomingDir, final int minimumStraight, final int maximumStraight) {
        final Position pos = posWithIncomingDir.pos();
        final Direction dir = posWithIncomingDir.incomingDir();

        // Calculate the variable number of possible straight cells to move into (before finally turning left or right after them).
        final List<Position> forwards = new ArrayList<>();
        Position forward = pos;
        for (int i = 0; i < maximumStraight; i++) {
            if (!grid.exists(forward)) {
                break;
            }
            if (i >= minimumStraight) {
                forwards.add(forward);
            }
            forward = forward.move(dir);
        }
        if (forwards.isEmpty()) {
            return emptySet();
        }

        final Direction left = dir.turnLeft();
        final Direction right = dir.turnRight();

        // For all variable number of cells straight forward, add left and right exits to next cells.
        final Stream<PosWithIncomingDir> targets = Stream.concat(
                forwards.stream().map(straight -> new PosWithIncomingDir(straight.move(left), left)),
                forwards.stream().map(straight -> new PosWithIncomingDir(straight.move(right), right))
        );
        return targets
                .filter(v -> grid.exists(v.pos()))
                .collect(toSet());
    }

    private int cost(final PosWithIncomingDir from, final PosWithIncomingDir to) {
        final Position fromPos = from.pos();
        final Position toPos = to.pos();

        // Moving from the bottom right corner into the dummy destination vertex is always free.
        final Position bottomRight = new Position(grid.getNumRows(), grid.getNumCols() - 1);
        if (toPos.equals(bottomRight)) {
            return 0;
        }

        // If the cells are directly adjacent, we only have to pay the cost of the destination cell we're moving into.
        int cost = grid.get(toPos);
        if (fromPos.getDistanceTo(toPos) == 1) {
            return cost;
        }

        // If there were cells in between, pay the cost of those cells as well.
        Position back = toPos.move(to.incomingDir().invert());
        while (fromPos.getDistanceTo(back) >= 1) {
            cost += grid.get(back);
            back = back.move(back.getDirectionTo(fromPos));
        }
        return cost;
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

    private record PosWithIncomingDir(Position pos, Direction incomingDir) {
    }
}
