package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.List;

import static nl.marnixkammer.adventofcode.algo.BfsSearch.findShortestPathLengthBFS;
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

    static void main() {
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
        return findShortestPathLengthBFS(grid, start, end).orElseThrow();
    }

    private Position calc2() {
        for (int i = maxCorrupted; i < input.size(); i++) {
            final Position toCorrupt = input.get(i);
            grid.set(toCorrupt, '#');
            if (findShortestPathLengthBFS(grid, start, end).isEmpty())
                return toCorrupt;
        }
        return end;
    }

    private static Position parseLine(final String line) {
        return Position.parse(line).invert();
    }
}
