package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toCollection;
import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Direction.*;
import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;

@Log4j2
class Puzzle09 {

    private static final Map<Character, Integer> BASE_PRINT_TIME = Map.of(
            '|', 2,
            '-', 3,
            'F', 5,
            '7', 7,
            'L', 11,
            'J', 13
    );

    private Matrix<Character> grid;

    static void main() {
        new Puzzle09().run();
    }

    private void run() {
        grid = readCharMatrix("aoc2026/puzzle09_input.txt");
        log.debug("grid size: {}", grid.size());
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        determineTracePositionsFirstPass();
        log.trace("filled grid after first pass:\n{}", grid);
        return grid.positions().stream().mapToLong(this::calculatePrintTime).sum();
    }

    private Object part2() {
        final int totalNumCells = grid.getNumRows() * grid.getNumCols();
        final int numObstructedCells = (int) grid.findPositions(c -> c == '#').count();
        final int neededPathLength = totalNumCells - numObstructedCells;
        final Set<Position> knownTraces = findAllTracePositions().collect(toSet());
        final List<Position> emptyPositions = grid.findPositions(c -> c == '.').toList();

        // Build initial queue: positions with only 2 possible options first, then positions with 3 or more options
        final SequencedSet<Position> positionsToExplore = emptyPositions.stream()
                .filter(this::hasTwoOrFewerEmptyConnectionOptions)
                .collect(toCollection(LinkedHashSet::new));
        positionsToExplore.addAll(emptyPositions);
        log.debug("totalNumCells: {}, numObstructedCells: {}, knownTraces size: {}, neededPathLength: {}, positionsToExplore ({}): {}",
                totalNumCells, numObstructedCells, knownTraces.size(), neededPathLength, positionsToExplore.size(), positionsToExplore);

        int numSkipped = 0;
        while (!positionsToExplore.isEmpty()) {
            if (numSkipped > positionsToExplore.size()) {
                log.warn("Too many skipped positions, breaking out of loop. numSkipped: {}, positionsToExplore size: {}",
                        numSkipped, positionsToExplore.size());
                break;
            }
            final Position pos = positionsToExplore.removeFirst();
            if (grid.get(pos) == '#') {
                continue;
            }

            // If we can place a trace at this position for sure, place it and move on.
            final SequencedSet<Position> connectionOptions = findConnectedOrConnectionOptions(pos);
            final boolean placed = placeTraceIfSure(pos, connectionOptions, knownTraces, positionsToExplore);
            if (placed) {
                numSkipped = 0;
                continue;
            }

            // If there are only 2 options to choose from, find out if either of them would lead to a too short path.
            // If either of them does lead to a too short path, we must pick the other option for sure.
            final List<Position> emptyOptions = findEmptyConnectionOptions(pos, connectionOptions);
            if (emptyOptions.size() == 2) {
                final Position connected = findSingleConnectedPosition(pos, connectionOptions);
                final Position empty1 = emptyOptions.getFirst();
                final Position empty2 = emptyOptions.getLast();
                if (placingTraceWouldLeadToWrongPath(pos, connected, empty1, neededPathLength)) {
                    placeTrace(pos, connected, empty2, knownTraces, positionsToExplore);
                    numSkipped = 0;
                    continue;
                } else if (placingTraceWouldLeadToWrongPath(pos, connected, empty2, neededPathLength)) {
                    placeTrace(pos, connected, empty1, knownTraces, positionsToExplore);
                    numSkipped = 0;
                    continue;
                }
            }

            // Otherwise, move this position to the back of the queue to revisit it later.
            positionsToExplore.addLast(pos);
            numSkipped++;
        }
        log.trace("filled grid after second pass:\n{}", grid);
        final int numEmptyRemaining = (int) grid.findPositions(c -> c == '.').count();
        final List<Position> path = followPathUntilFirstEmpty(new Position(0, 0), new Position(0, 1));
        log.debug("numEmptyRemaining: {}, path length: {}", numEmptyRemaining, path.size());
        return grid.positions().stream().mapToLong(this::calculatePrintTime).sum();
    }

    private boolean placingTraceWouldLeadToWrongPath(final Position pos, final Position connectedPos, final Position emptyPos, final int neededPathLength) {
        // Follow the path from pos to connectedPos and further, until the first empty position after the path (or until we've come back to pos).
        final List<Position> path = followPathUntilFirstEmpty(pos, connectedPos);

        // If found path ends at emptyPos and the path is too short, it must be wrong so return true (otherwise false).
        return path.getLast().equals(emptyPos) && path.size() + 1 < neededPathLength;
    }

    private List<Position> followPathUntilFirstEmpty(final Position startPos, final Position connectedPos) {
        // Follow the path from previous to current and further, until the first empty position after the path (or until we've come back to pos).
        final List<Position> path = new ArrayList<>();
        path.add(startPos);
        Position current = connectedPos;
        Position previous = startPos;
        while (isTrace(grid.get(current))) {
            if (current.equals(startPos)) {
                return path;
            }
            path.add(current);
            final Position next = findNextPathPosition(current, previous);
            previous = current;
            current = next;
        }
        path.add(current);
        return path;
    }

    private Position findNextPathPosition(final Position current, final Position previous) {
        final Direction incomingDir = previous.getDirectionTo(current);
        final char trace = grid.get(current);
        final Direction outgoingDir = findOutgoingDirection(trace, incomingDir);
        return current.move(outgoingDir);
    }

    private Direction findOutgoingDirection(final char trace, final Direction incomingDir) {
        if (trace == '|' && incomingDir == UP || trace == 'J' && incomingDir == RIGHT || trace == 'L' && incomingDir == LEFT) {
            return UP;
        }
        if (trace == '-' && incomingDir == RIGHT || trace == 'F' && incomingDir == UP || trace == 'L' && incomingDir == DOWN) {
            return RIGHT;
        }
        if (trace == '|' && incomingDir == DOWN || trace == 'F' && incomingDir == LEFT || trace == '7' && incomingDir == RIGHT) {
            return DOWN;
        }
        if (trace == '-' && incomingDir == LEFT || trace == 'J' && incomingDir == DOWN || trace == '7' && incomingDir == UP) {
            return LEFT;
        }
        throw new IllegalStateException("Unexpected combination of trace " + trace + " and incomingDir " + incomingDir);
    }

    private void determineTracePositionsFirstPass() {
        final SequencedSet<Position> positionsToExplore = Stream.concat(getCorners(),
                getAllNonEmptyPositions().flatMap(this::findAdjacentPositions))
                .collect(toCollection(LinkedHashSet::new));
        final Set<Position> knownTraces = findAllTracePositions().collect(toSet());
        while (!positionsToExplore.isEmpty()) {
            final Position pos = positionsToExplore.removeFirst();
            if (grid.get(pos) == '#') {
                continue;
            }
            final SequencedSet<Position> connectionOptions = findConnectedOrConnectionOptions(pos);
            placeTraceIfSure(pos, connectionOptions, knownTraces, positionsToExplore);
        }
    }

    private boolean placeTraceIfSure(final Position pos, final SequencedSet<Position> connecting, final Set<Position> knownTraces, final SequencedSet<Position> positionsToExplore) {
        if (connecting.size() == 2) {
            placeTrace(pos, connecting.getFirst(), connecting.getLast(), knownTraces, positionsToExplore);
            return true;
        }
        return false;
    }

    private void placeTrace(final Position pos, final Position between1, final Position between2, final Set<Position> knownTraces, final SequencedSet<Position> positionsToExplore) {
        final char trace = determineTraceForm(pos, between1, between2);
        grid.set(pos, trace);
        findAdjacentPositions(pos).filter(p -> !knownTraces.contains(p) && grid.get(p) == '.')
                .forEach(positionsToExplore::addLast);
    }

    private boolean hasTwoOrFewerEmptyConnectionOptions(final Position pos) {
        final SequencedSet<Position> options = findConnectedOrConnectionOptions(pos);
        final int numConnected = (int) options.stream().filter(to -> isConnectedTo(pos, to)).count();
        final int numEmptyOptions = options.size() - numConnected;
        return numEmptyOptions <= 2;
    }

    private Position findSingleConnectedPosition(final Position pos, final SequencedSet<Position> options) {
        return options.stream().filter(to -> isConnectedTo(pos, to)).findFirst().orElseThrow();
    }

    private List<Position> findEmptyConnectionOptions(final Position pos, final SequencedSet<Position> options) {
        return options.stream().filter(to -> !isConnectedTo(pos, to)).toList();
    }

    private char determineTraceForm(final Position pos, final Position between1, final Position between2) {
        final Direction dir1 = pos.getDirectionTo(between1);
        final Direction dir2 = pos.getDirectionTo(between2);
        final char c1 = grid.get(between1);
        final char c2 = grid.get(between2);
        if (!canConnectTo(dir1, c1) || !canConnectTo(dir2, c2)) {
            throw new IllegalArgumentException("Cannot connect from pos " + pos + " to connecting positions: " + between1 + " and " + between2);
        }

        if (dir1 == UP && dir2 == LEFT || dir2 == UP && dir1 == LEFT) {
            return 'J';
        } else if (dir1 == UP && dir2 == RIGHT || dir2 == UP && dir1 == RIGHT) {
            return 'L';
        } else if (dir1 == DOWN && dir2 == LEFT || dir2 == DOWN && dir1 == LEFT) {
            return '7';
        } else if (dir1 == DOWN && dir2 == RIGHT || dir2 == DOWN && dir1 == RIGHT) {
            return 'F';
        } else if (dir1 == UP && dir2 == DOWN || dir2 == UP && dir1 == DOWN) {
            return '|';
        } else if (dir1 == LEFT && dir2 == RIGHT || dir2 == LEFT && dir1 == RIGHT) {
            return '-';
        } else {
            throw new IllegalStateException("Unexpected combination of connected directions: " + dir1 + ", " + dir2);
        }
    }

    private boolean isConnectedTo(final Position from, final Position to) {
        return canConnectTo(from, to) && grid.get(to) != '.';
    }

    private boolean canConnectTo(final Position from, final Position to) {
        if (!grid.exists(to)) {
            return false;
        }
        final Direction dir = from.getDirectionTo(to);
        final char c = grid.get(to);
        return canConnectTo(dir, c);
    }

    private boolean canConnectTo(final Direction dir, final char c) {
        if (c == '#') {
            return false;
        }
        if (c == '.') {
            return true;
        }
        return switch (dir) {
            case UP -> c == '7' || c == 'F' || c == '|';
            case DOWN -> c == 'J' || c == 'L' || c == '|';
            case LEFT -> c == 'L' || c == 'F' || c == '-';
            case RIGHT -> c == 'J' || c == '7' || c == '-';
        };
    }

    private Stream<Position> getCorners() {
        return Stream.of(
                new Position(0, 0),
                new Position(0, grid.getNumCols() - 1),
                new Position(grid.getNumRows() - 1, 0),
                new Position(grid.getNumRows() - 1, grid.getNumCols() - 1)
        );
    }

    private Stream<Position> getAllNonEmptyPositions() {
        return grid.findPositions(c -> c != '.');
    }

    private SequencedSet<Position> findConnectedOrConnectionOptions(final Position pos) {
        final SequencedSet<Position> possiblyConnecting = findAdjacentPositions(pos)
                .filter(p -> canConnectTo(pos.getDirectionTo(p), grid.get(p)))
                .collect(toCollection(LinkedHashSet::new));
        if (possiblyConnecting.size() == 2 && possiblyConnecting.stream().allMatch(p -> grid.get(p) == '.')) {
            return possiblyConnecting;
        }
        final SequencedSet<Position> traces = possiblyConnecting.stream()
                .filter(p -> isTrace(grid.get(p)))
                .collect(toCollection(LinkedHashSet::new));
        if (traces.size() == 2) {
            return traces;
        }
        return possiblyConnecting;
    }

    private Stream<Position> findAdjacentPositions(final Position pos) {
        return Stream.of(pos.move(UP), pos.move(RIGHT), pos.move(DOWN), pos.move(LEFT))
                .filter(grid::exists);
    }

    private Stream<Position> findAllTracePositions() {
        return grid.findPositions(Puzzle09::isTrace);
    }

    private static boolean isTrace(final char c) {
        return c != '.' && c != '#';
    }

    private long calculatePrintTime(final Position pos) {
        return BASE_PRINT_TIME.getOrDefault(grid.get(pos), 0) * calculatePositionFactor(pos);
    }

    private long calculatePositionFactor(final Position pos) {
        return 1 + pos.row() + (1000L * pos.col());
    }
}
