package nl.marnixkammer.adventofcode.util;

public enum Direction implements Comparable<Direction> {
    UP, RIGHT, DOWN, LEFT;

    public static Direction parseDirection(final char c) {
        return switch (c) {
            case '<' -> LEFT;
            case '>' -> RIGHT;
            case '^' -> UP;
            case 'v' -> DOWN;
            default -> throw new IllegalArgumentException("unknown direction: " + c);
        };
    }

    public Direction invert() {
        return switch (this) {
            case UP -> DOWN;
            case RIGHT -> LEFT;
            case DOWN -> UP;
            case LEFT -> RIGHT;
        };
    }

    public Direction turnLeft() {
        return switch (this) {
            case UP -> LEFT;
            case RIGHT -> UP;
            case DOWN -> RIGHT;
            case LEFT -> DOWN;
        };
    }

    public Direction turnRight() {
        return switch (this) {
            case UP -> RIGHT;
            case RIGHT -> DOWN;
            case DOWN -> LEFT;
            case LEFT -> UP;
        };
    }

    @Override
    public String toString() {
        return Character.toString(toChar());
    }

    public char toChar() {
        return switch (this) {
            case UP -> '^';
            case RIGHT -> '>';
            case DOWN -> 'v';
            case LEFT -> '<';
        };
    }
}
