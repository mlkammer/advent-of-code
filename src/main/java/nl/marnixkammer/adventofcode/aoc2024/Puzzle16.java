package nl.marnixkammer.adventofcode.aoc2024;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;
import nl.marnixkammer.adventofcode.util.Util;

import java.util.*;
import java.util.stream.Stream;

import static java.lang.Math.abs;
import static java.lang.Math.max;
import static java.lang.String.join;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.*;
import static nl.marnixkammer.adventofcode.aoc2024.Puzzle16.Cell.WALL;
import static nl.marnixkammer.adventofcode.util.Direction.*;

@Log4j2
class Puzzle16 {

    private static final Matrix<Cell> map = Util.readMatrix("aoc2024/puzzle16_input.txt", Cell::parse);
    private static final Position start = map.findPosition(cell -> cell == Cell.START).orElseThrow();
    private static final Position end = map.findPosition(cell -> cell == Cell.END).orElseThrow();
    private static final Direction startDirection = RIGHT;

    public static void main(final String... args) {
        System.out.println("input: " + map);
        new Puzzle16().calc();
    }

    private void calc() {
        final Map<PositionDirection, Set<PositionDirection>> edges = new HashMap<>();
        addToEdges(edges, start, startDirection);
        // edges.forEach(this::printEdges);

        final Set<PositionDirection> visited = new HashSet<>();
        final SortedSet<Vertex> unvisited = edges.keySet().stream().map(Vertex::new).collect(toCollection(TreeSet::new));
        final Map<PositionDirection, Vertex> verticesByKey = unvisited.stream().collect(toMap(Vertex::getPositionDirection, identity()));
        final PositionDirection startPos = new PositionDirection(start, startDirection);
        final Vertex startVertex = verticesByKey.get(startPos);
        startVertex.distance = 0;
        unvisited.remove(startVertex);
        unvisited.add(startVertex);
        final Map<PositionDirection, Set<PositionDirection>> predecessors = new HashMap<>();
        Vertex endVertex = null;
        while (!unvisited.isEmpty()) {
            final Vertex current = unvisited.removeFirst();
            if (current.positionDirection.position.equals(end)) {
                endVertex = current;
                break;
            }
            for (final PositionDirection toVisit : edges.get(current.positionDirection)) {
                final Vertex toVisitVertex = verticesByKey.get(toVisit);
                if (toVisitVertex == null) {
                    continue;
                }
                final long edgeDistance = current.distance + calculateDistance(current.positionDirection, toVisit.position);
                if (edgeDistance <= toVisitVertex.distance && !visited.contains(toVisit)) {
                    if (edgeDistance < toVisitVertex.distance) {
                        unvisited.remove(toVisitVertex);
                        toVisitVertex.distance = edgeDistance;
                        unvisited.add(toVisitVertex);
                    }
                    predecessors.computeIfAbsent(toVisit, x -> new HashSet<>()).add(current.positionDirection);
                }
            }
            unvisited.remove(current);
            visited.add(current.positionDirection);
        }

        if (endVertex == null) {
            throw new IllegalArgumentException("End vertex not found!");
        }
        // System.out.println("Shortest paths: " + pathsToString(predecessors, startPos, endVertex.positionDirection));
        final long endDistance = endVertex.distance;
        System.out.println("Cost of shortest path: " + endDistance);

        final List<Position> cellsOnShortestPaths = getCellsOnShortestPaths(predecessors, startPos, endVertex.positionDirection)
                .distinct()
                .sorted()
                .toList();
        System.out.println("Num cells on shortest paths: " + cellsOnShortestPaths.size());
        // System.out.println("Cells on shortest paths: " + cellsOnShortestPaths);
    }

    private void printEdges(final PositionDirection from, final Set<PositionDirection> to) {
        System.out.println("edges from " + from + " to: " + to);
    }

    private Stream<Position> getCellsOnShortestPaths(final Map<PositionDirection, Set<PositionDirection>> predecessors, final PositionDirection start, final PositionDirection to) {
        if (to.equals(start)) {
            return Stream.of(start.position);
        }
        return predecessors.get(to).stream()
                .flatMap(from -> Stream.concat(getCells(from.position, to.position), getCellsOnShortestPaths(predecessors, start, from)));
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

    private String pathsToString(final Map<PositionDirection, Set<PositionDirection>> predecessors, final PositionDirection start, final PositionDirection end) {
        final List<String> segments = new ArrayList<>();
        addPathStrings(predecessors, start, end, segments);
        return join(", ", segments);
    }

    private void addPathStrings(final Map<PositionDirection, Set<PositionDirection>> predecessors, final PositionDirection start, final PositionDirection to, final List<String> segments) {
        if (to.equals(start)) {
            return;
        }
        final Set<PositionDirection> fromPredecessors = predecessors.get(to);
        fromPredecessors.forEach(from -> {
            segments.addFirst(from.position + "->" + to.position);
            addPathStrings(predecessors, start, from, segments);
        });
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

    private long calculateDistance(final PositionDirection from, Position to) {
        final Segment segment = new Segment(from.position, to);
        return segment.getLength() + (segment.getDirection() == from.direction ? 0 : 1000);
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

    @Data
    @RequiredArgsConstructor
    private static class Vertex implements Comparable<Vertex> {
        private final PositionDirection positionDirection;
        private long distance = Long.MAX_VALUE;

        @Override
        public int compareTo(final Vertex other) {
            final Comparator<Vertex> vertexComparator = Comparator.comparingLong(Vertex::getDistance)
                    .thenComparing(v -> v.getPositionDirection().position)
                    .thenComparing(v -> v.getPositionDirection().direction);
            return vertexComparator
                    .compare(this, other);
        }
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
