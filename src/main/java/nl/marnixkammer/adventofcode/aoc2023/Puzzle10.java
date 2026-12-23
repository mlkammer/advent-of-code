package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.algo.MatrixUtil;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.LinkedHashSet;
import java.util.SequencedSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Collections.singleton;
import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Direction.*;
import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;

@Log4j2
class Puzzle10 {

    private Matrix<Character> grid;

    static void main() {
        new Puzzle10().run();
    }

    private void run() {
        grid = readCharMatrix("aoc2023/puzzle10_input.txt");
        log.debug("grid size: {}", grid.size());
        log.trace("grid:\n{}", grid);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        final Position start = grid.findPosition(c -> c == 'S').orElseThrow();
        final Matrix<Character> usedGrid = new Matrix<>(grid.getNumRows(), grid.getNumCols(), ' ');
        usedGrid.set(start, grid.get(start));
        log.debug("start: {}", start);
        Set<Position> previous = singleton(start);
        Set<Position> connected = findAdjacentPositions(start).filter(to -> isConnectedTo(start, to)).collect(toSet());
        int distance = 1;
        while (true) {
            connected.forEach(pos -> usedGrid.set(pos, grid.get(pos)));
            final Set<Position> previousConnected = previous;
            final Set<Position> nextConnected = connected.stream().flatMap(from -> findAdjacentPositions(from)
                    .filter(to -> !previousConnected.contains(to) && isConnectedTo(from, to)))
                    .collect(toSet());
            if (nextConnected.size() == 1) {
                nextConnected.forEach(pos -> usedGrid.set(pos, grid.get(pos)));
                distance++;
                break;
            }
            if (connected.containsAll(nextConnected)) {
                break;
            }
            previous = connected;
            connected = nextConnected;
            distance++;
        }
        grid = usedGrid;
        return distance;
    }

    private Object part2() {
        log.trace("used grid with loop:\n{}", grid);

        // First, convert the old start position 'S' to a regular connecting piece of pipe, so that it won't break the loop
        final Position oldStart = grid.findPosition(c -> c == 'S').orElseThrow();
        final SequencedSet<Position> connectedToOldStart = findAdjacentPositions(oldStart)
                .filter(to -> isConnectedTo(oldStart, to))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        final char oldStartPipe = determineTraceForm(oldStart, connectedToOldStart.getFirst(), connectedToOldStart.getLast());
        log.debug("old start position: {}, should be pipe there: {}", oldStart, oldStartPipe);
        grid.set(oldStart, oldStartPipe);

        // We start at the top-left-most pipe tile of the loop, meaning that to its north and west its 'O' (Outside)
        final Position start = grid.findPosition(c -> c != ' ').orElseThrow();
        log.debug("using start for new loop: {}", start);
        Stream.of(start.move(UP), start.move(LEFT), start.move(UP).move(LEFT))
                .filter(grid::exists)
                .forEach(pos -> grid.set(pos, 'O'));

        // Start walking down the loop clockwise.
        Position previous = start;
        Position current = start.move(RIGHT);
        while (true) {
            // Advance one step further, until we've found the start again (loop complete).
            final Position previousPos = previous;
            final Position currentPos = current;
            final Position next = findAdjacentPositions(current)
                    .filter(adjacent -> !previousPos.equals(adjacent) && isConnectedTo(currentPos, adjacent))
                    .findFirst().orElseThrow();
            if (next.equals(start)) {
                break;
            }

            // Mark everything to the left of the clockwise path as 'O' (Outside) and to the right as 'I' (Inside).
            markAdjacentInsideAndOutsideCells(current, next);
            previous = current;
            current = next;
        }
        log.trace("grid after determining initial inner/outer sides of path:\n{}", grid);

        // Flood-fill all 'I' cells into remaining adjacent empty areas
        final Set<Position> initialEnclosedCells = grid.findPositions(c -> c == 'I').collect(toSet());
        MatrixUtil.floodFill(grid, initialEnclosedCells, ' ', 'I');
        log.trace("grid after flood-filling:\n{}", grid);

        // Now simply count the total number of 'I' cells
        return grid.findPositions(c -> c == 'I').count();
    }

    private void markAdjacentInsideAndOutsideCells(final Position prev, final Position pos) {
        final Stream<Position> outside = determineAdjacentLeftCells(prev, pos);
        final Stream<Position> inside = determineAdjacentLeftCells(pos, prev);
        final Predicate<Position> isEmpty = p -> grid.exists(p) && grid.get(p) == ' ';
        outside.filter(isEmpty).forEach(p -> grid.set(p, 'O'));
        inside.filter(isEmpty).forEach(p -> grid.set(p, 'I'));
    }

    private Stream<Position> determineAdjacentLeftCells(final Position prev, final Position pos) {
        final char c = grid.get(pos);
        if (c == 'F' && prev.move(UP).equals(pos)) {
            return Stream.of(pos.move(UP), pos.move(LEFT));
        }
        if (c == '-' && prev.move(RIGHT).equals(pos)) {
            return Stream.of(pos.move(UP));
        }
        if (c == '7' && prev.move(RIGHT).equals(pos)) {
            return Stream.of(pos.move(UP), pos.move(RIGHT));
        }
        if (c == '|' && prev.move(DOWN).equals(pos)) {
            return Stream.of(pos.move(RIGHT));
        }
        if (c == 'J' && prev.move(DOWN).equals(pos)) {
            return Stream.of(pos.move(RIGHT), pos.move(DOWN));
        }
        if (c == '-' && prev.move(LEFT).equals(pos)) {
            return Stream.of(pos.move(DOWN));
        }
        if (c == 'L' && prev.move(LEFT).equals(pos)) {
            return Stream.of(pos.move(DOWN), pos.move(LEFT));
        }
        if (c == '|' && prev.move(UP).equals(pos)) {
            return Stream.of(pos.move(LEFT));
        }
        return Stream.empty();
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
        final Direction dirBackwards = to.getDirectionTo(from);
        final char toChar = grid.get(to);
        final char fromChar = grid.get(from);
        return canConnectTo(dir, toChar) && (fromChar == 'S' || canConnectTo(dirBackwards, fromChar));
    }

    private boolean canConnectTo(final Direction dir, final char c) {
        if (c == '.') {
            return false;
        }
        return switch (dir) {
            case UP -> c == '7' || c == 'F' || c == '|';
            case DOWN -> c == 'J' || c == 'L' || c == '|';
            case LEFT -> c == 'L' || c == 'F' || c == '-';
            case RIGHT -> c == 'J' || c == '7' || c == '-';
        };
    }

    private Stream<Position> findAdjacentPositions(final Position pos) {
        return Stream.of(pos.move(UP), pos.move(RIGHT), pos.move(DOWN), pos.move(LEFT))
                .filter(grid::exists);
    }
}
