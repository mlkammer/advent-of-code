package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.algo.AStarSearch;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;
import nl.marnixkammer.adventofcode.util.Util;

import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.lang.Math.abs;
import static java.lang.Math.max;
import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.aoc2024.Puzzle16.Cell.WALL;
import static nl.marnixkammer.adventofcode.util.Direction.*;

@Log4j2
class Puzzle16 {

    private static final Matrix<Cell> map = Util.readMatrix("aoc2024/puzzle16_input.txt", Cell::parse);
    private static final Position start = map.findPosition(cell -> cell == Cell.START).orElseThrow();
    private static final Position end = map.findPosition(cell -> cell == Cell.END).orElseThrow();
    private static final Direction startDirection = RIGHT;

    static void main() {
        System.out.println("input: " + map);
        new Puzzle16().calc();
    }

    private void calc() {
        // Build graph: each vertex is a cell + direction, edges are between corners
        final Map<PositionDirection, Set<PositionDirection>> graph = buildGraph();

        // Find path with the lowest costs
        final PositionDirection startPD = new PositionDirection(start, startDirection);
        final AStarSearch.ResultPathInfo<PositionDirection> result = new AStarSearch<>(pd1 -> graph.getOrDefault(pd1, Set.of()).stream(),
                        this::calculateDistance, _ -> 0L)
                .findShortestPath(startPD, pd -> pd.position.equals(end))
                .orElseThrow(() -> new IllegalArgumentException("End vertex not found!"));
        System.out.println("Cost of shortest path: " + result.getDistance());

        // Find all shortest paths, then count the number of distinct cells on them
        final long numCellsOnShortestPaths = result.getAllPaths().get().stream()
                .flatMap(path -> IntStream.range(0, path.size() - 1)
                        .mapToObj(i -> getCells(path.get(i).position, path.get(i + 1).position))
                        .flatMap(s -> s))
                .distinct()
                .count();
        System.out.println("Num cells on shortest paths: " + numCellsOnShortestPaths);
    }

    private Stream<Position> getCells(final Position from, final Position to) {
        final Direction direction = from.getDirectionTo(to);
        final List<Position> cells = new ArrayList<>();
        cells.add(from);
        Position next = from.move(direction);
        while (!next.equals(to)) {
            cells.add(next);
            next = next.move(direction);
        }
        cells.add(to);
        return cells.stream();
    }

    private long calculateDistance(final PositionDirection from, final PositionDirection to) {
        final Segment segment = new Segment(from.position, to.position);
        return segment.getLength() + (segment.getDirection() == from.direction ? 0 : 1000);
    }

    private Map<PositionDirection, Set<PositionDirection>> buildGraph() {
        final Map<PositionDirection, Set<PositionDirection>> edges = new HashMap<>();
        addToEdges(edges, start, startDirection);
        return edges;
    }

    private void addToEdges(final Map<PositionDirection, Set<PositionDirection>> edges, final Position pos, final Direction direction) {
        final PositionDirection current = new PositionDirection(pos, direction);
        final Set<PositionDirection> nextCorners = getNextCorners(pos, direction).collect(toSet());
        if (nextCorners.isEmpty()) {
            return;
        }
        edges.put(current, nextCorners);
        for (final PositionDirection next : nextCorners) {
            if (!edges.containsKey(next)) {
                addToEdges(edges, next.position, next.direction);
            }
        }
    }

    private Stream<PositionDirection> getNextCorners(final Position current, final Direction direction) {
        return Stream.of(direction, direction.turnLeft(), direction.turnRight())
                .filter(dir -> map.get(current.move(dir)) != WALL)
                .flatMap(dir -> findNextCorner(current, dir).stream());
    }

    private Optional<PositionDirection> findNextCorner(final Position current, final Direction direction) {
        final Position next = current.move(direction);
        if (map.get(next) == WALL) {
            return Optional.of(new PositionDirection(current, direction));
        }
        final int numWalls = getNumWalls(next);
        if (numWalls >= 3) {
            return Optional.empty();
        }
        if (numWalls < 2) {
            return Optional.of(new PositionDirection(next, direction));
        }
        return findNextCorner(next, direction);
    }

    private int getNumWalls(final Position position) {
        return (int) Stream.of(Direction.values())
                .filter(dir -> map.get(position.move(dir)) == WALL).count();
    }

    record PositionDirection(Position position, Direction direction) {

        @Override
        public String toString() {
            return "(" + direction + position + ")";
        }
    }

    record Segment(Position start, Position end) {

        public Direction getDirection() {
            if (start.row() == end.row()) {
                return start.col() < end.col() ? RIGHT : LEFT;
            }
            return start.row() < end.row() ? DOWN : UP;
        }

        public long getLength() {
            final Position diff = end.subtract(start);
            return max(abs(diff.row()), abs(diff.col()));
        }
    }

    enum Cell {
        WALL, START, END, EMPTY;

        @Override
        public String toString() {
            return switch (this) {
                case WALL -> "#";
                case START -> "S";
                case END -> "E";
                case EMPTY -> ".";
            };
        }

        static Cell parse(final char c) {
            return switch (c) {
                case '#' -> WALL;
                case '.' -> EMPTY;
                case 'S' -> START;
                case 'E' -> END;
                default -> throw new IllegalArgumentException("unknown cell: " + c);
            };
        }
    }
}
