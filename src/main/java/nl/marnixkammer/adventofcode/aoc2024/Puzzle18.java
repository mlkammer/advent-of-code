package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.stream.Stream;

import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle18 {

    private static final List<Position> input = readLines("aoc2024/puzzle18_input.txt", Puzzle18::parseLine);
    private static final int numRows = 71;
    private static final int numCols = 71;
    private static final Position end = new Position(numRows - 1, numCols - 1);
    private static final int maxCorrupted = 1024;
    private static final Position start = new Position(0, 0);
    private static final Matrix<Character> grid = new Matrix<>(numRows, numCols, '.');

    public static void main(final String... args) {
        System.out.println("input: " + input);
        for (int i = 0; i < maxCorrupted; i++) {
            grid.set(input.get(i), '#');
        }
        System.out.println("grid:\n" + grid);
        final Puzzle18 puzzle = new Puzzle18();

        final long result1 = puzzle.calc1();
        System.out.println("result1: " + result1);

        final Position result2 = puzzle.calc2();
        System.out.println("result2: " + result2.invert()); // row,col == y,x
    }

    private long calc1() {
        final List<Position> path = findShortestPath();
        for (final Position p : path) {
            grid.set(p, 'O');
        }
        final int numSteps = path.size() - 1;
        System.out.println("shortest path (steps: " + numSteps + "): " + path);
        // System.out.println("with shortest path:\n" + grid);
        return numSteps;
    }

    private Position calc2() {
        for (int i = maxCorrupted; i < input.size(); i++) {
            final Position toCorrupt = input.get(i);
            grid.set(toCorrupt, '#');
            if (findShortestPath().isEmpty())
                return toCorrupt;
        }
        return end;
    }

    private List<Position> findShortestPath() {
        final Set<Position> visited = new HashSet<>();
        final SequencedSet<Position> unvisited = new LinkedHashSet<>();
        final Map<Position, Position> predecessors = new HashMap<>();
        unvisited.add(start);
        boolean endFound = false;
        while (!unvisited.isEmpty() && !endFound) {
            final Position current = unvisited.removeFirst();
            final Set<Position> toVisits = getToVisit(current, visited);
            unvisited.addAll(toVisits);
            for (final Position toVisit : toVisits) {
                predecessors.put(toVisit, current);
                if (toVisit.equals(end)) {
                    endFound = true;
                    break;
                }
            }
            visited.add(current);
        }
        if (!endFound) {
            return emptyList();
        }

        final List<Position> path = new ArrayList<>();
        path.add(end);
        Position last = end;
        while (predecessors.containsKey(last)) {
            last = predecessors.get(last);
            path.addFirst(last);
        }
        return path;
    }

    private Set<Position> getToVisit(final Position current, final Set<Position> visited) {
        return Stream.of(Direction.values())
                .map(current::move)
                .filter(newPos -> grid.exists(newPos) && grid.get(newPos) != '#' && !visited.contains(newPos))
                .collect(toSet());
    }

    private static Position parseLine(final String line) {
        return Position.parse(line).invert();
    }
}
