package nl.marnixkammer.adventofcode.util;

public enum CondOperator {
    GT, LT;

    public static CondOperator parse(final String operator) {
        return switch (operator) {
            case ">" -> GT;
            case "<" -> LT;
            default -> throw new IllegalArgumentException("invalid operator: " + operator);
        };
    }

    @Override
    public String toString() {
        return switch (this) {
            case GT -> ">";
            case LT -> "<";
        };
    }
}
