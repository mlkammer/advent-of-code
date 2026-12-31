package nl.marnixkammer.adventofcode.util;

import java.util.Comparator;

import static java.lang.Integer.parseInt;
import static java.lang.Math.abs;
import static nl.marnixkammer.adventofcode.util.Direction.*;

public record Position(int row, int col) implements Comparable<Position> {

    public static Position parse(final String s) {
        int row = parseInt(s.substring(0, s.indexOf(',')));
        int col = parseInt(s.substring(s.indexOf(',') + 1));
        return new Position(row, col);
    }

    public Position invert() {
        return new Position(col, row);
    }

    public Position negate() {
        return new Position(-row, -col);
    }

    public Position add(final Position diff) {
        return new Position(row + diff.row, col + diff.col);
    }

    public Position subtract(final Position diff) {
        return new Position(row - diff.row, col - diff.col);
    }

    public Position move(final Direction direction) {
        return move(direction, 1);
    }

    public Position move(final Direction direction, final int numSteps) {
        return switch (direction) {
            case UP -> new Position(row - numSteps, col);
            case RIGHT -> new Position(row, col + numSteps) ;
            case DOWN -> new Position(row + numSteps, col);
            case LEFT -> new Position(row, col - numSteps);
        };
    }

    public boolean isWithinDimensions(final int rows, final int cols) {
        return isWithinDimensions(0, rows, 0, cols);
    }

    public boolean isWithinDimensions(int minRow, int maxRowExcl, int minCol, int maxColExcl) {
        return row >= minRow && row < maxRowExcl && col >= minCol && col < maxColExcl;
    }

    public boolean isAdjacentTo(final Position other) {
        return abs(row - other.row()) <= 1 && abs(col - other.col()) <= 1;
    }

    public Direction getDirectionTo(final Position other) {
        if (row == other.row) {
            return col < other.col ? RIGHT : LEFT;
        } else if (col == other.col) {
            return row < other.row ? DOWN : UP;
        } else {
            throw new IllegalArgumentException("There is no straight line from " + this + " to " + other + "!");
        }
    }

    /**
     * Manhattan distance between this position and the given position.
     * @param to The position to calculate the distance to.
     * @return The manhattan distance (taxi driving around in city block grid): row difference + column difference.
     */
    public int getDistanceTo(final Position to) {
        return abs(to.row() - row) + abs(to.col() - col);
    }

    @Override
    public String toString() {
        return row + "," + col;
    }

    public String toStringWithSignum() {
        return (row >= 0 ? "+" : "") + row + "," + (col >= 0 ? "+" : "") + col;
    }

    @Override
    public int compareTo(final Position other) {
        return Comparator.comparingInt(Position::row)
                .thenComparingInt(Position::col)
                .compare(this, other);
    }
}
