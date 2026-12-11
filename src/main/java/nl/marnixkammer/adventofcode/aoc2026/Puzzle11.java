package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;

import java.util.LinkedList;
import java.util.List;
import java.util.SequencedCollection;
import java.util.Set;

import static java.lang.Long.parseLong;
import static java.util.Collections.*;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle11 {

    private List<Instr> input;

    static void main() {
        new Puzzle11().run();
    }

    private void run() {
        input = readLines("aoc2026/puzzle11_input.txt", Instr::parse);
        log.debug("input (size {}): {}", input.size(), input);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        long currentValue = 2026;
        final List<Instr> instructions = input;
        for (final Instr instr : instructions) {
            currentValue = instr.map(currentValue);
        }
        return currentValue;
    }

    private long part2() {
        final long output = 2026;
        SequencedCollection<Range> ranges = singletonList(Range.of(output, output));
        for (int i = input.size() - 1; i >= 0; i--) {
            final Instr instr = input.get(i);
            ranges = getAllowedInputRangesFor(instr, ranges);
            log.trace("After instr: {}, current number of ranges: {}", instr, ranges.size());
        }
        return ranges.stream().mapToLong(Range::numValues).sum();
    }

    private SequencedCollection<Range> getAllowedInputRangesFor(final Instr instr, final SequencedCollection<Range> outputRanges) {
        final SequencedCollection<Range> mergedRanges = new LinkedList<>();
        outputRanges.stream().flatMap(outputRange -> instr.getAllowedInputRangesFor(outputRange).stream())
                .sorted().distinct()
                .forEach(range -> addAndMergeRange(range, mergedRanges));
        return mergedRanges;
    }

    private static void addAndMergeRange(final Range range, final SequencedCollection<Range> mergedRanges) {
        if (mergedRanges.isEmpty()) {
            mergedRanges.add(range);
            return;
        }
        final Range lastRange = mergedRanges.getLast();
        if (lastRange.overlapsWith(range)) {
            mergedRanges.removeLast();
            mergedRanges.add(lastRange.merge(range));
        } else {
            mergedRanges.add(range);
        }
    }

    private sealed interface Instr permits Addition, Subtraction {

        Set<Range> getAllowedInputRangesFor(final Range outputRange);

        default long map(final long input) {
            final Condition condition = condition();
            if (condition != null && !condition.check(input)) {
                return input;
            }
            return calc(input);
        }

        long calc(final long input);

        Condition condition();

        static Instr parse(final String line) {
            final String assignment = line.substring(6);
            final String[] parts = assignment.split(" ");
            final String operator = parts[1];
            return switch (operator) {
                case "+" -> new Addition(parseLong(parts[2]), Condition.parse(parts));
                case "-" -> new Subtraction(parseLong(parts[0]), Condition.parse(parts));
                default -> throw new IllegalArgumentException("invalid instruction: " + line);
            };
        }
    }

    private record Addition(long increment, Condition condition) implements Instr {
        @Override
        public Set<Range> getAllowedInputRangesFor(final Range outputRange) {
            final long bound1 = outputRange.min - increment;
            final long bound2 = outputRange.max - increment;
            final Range inputRange = Range.of(bound1, bound2);
            return condition != null ? condition.merge(inputRange, outputRange) : singleton(inputRange);
        }

        @Override
        public long calc(long input) {
            return input + increment;
        }

        @Override
        public String toString() {
            return "acc = acc + " + increment + (condition != null ? " " + condition : "");
        }
    }

    private record Subtraction(long startValue, Condition condition) implements Instr {
        @Override
        public Set<Range> getAllowedInputRangesFor(final Range outputRange) {
            final long bound1 = startValue - outputRange.max;
            final long bound2 = startValue - outputRange.min;
            final Range inputRange = Range.of(bound1, bound2);
            return condition != null ? condition.merge(inputRange, outputRange) : singleton(inputRange);
        }

        @Override
        public long calc(long input) {
            return startValue - input;
        }

        @Override
        public String toString() {
            return "acc = " + startValue + " - acc" + (condition != null ? " " + condition : "");
        }
    }

    private record Condition(CondOperator operator, long value) {

        Set<Range> merge(final Range inputRange, final Range outputRange) {
            final Range in = constrainInput(inputRange);
            final Range out = constrainOutput(outputRange);
            if (in == null && out == null) {
                return emptySet();
            }
            if (in == null || out == null) {
                return singleton(in != null ? in : out);
            }
            if (in.overlapsWith(out)) {
                return singleton(in.merge(out));
            }
            return Set.of(in, out);
        }

        private Range constrainInput(final Range range) {
            if (operator == CondOperator.LT) {
                if (range.max() < value) {
                    return range;
                }
                if (range.min() >= value) {
                    return null;
                }
                return Range.of(range.min(), value - 1);
            } else {
                if (range.min() > value) {
                    return range;
                }
                if (range.max() <= value) {
                    return null;
                }
                return Range.of(value + 1, range.max());
            }
        }

        private Range constrainOutput(final Range range) {
            if (operator == CondOperator.LT) {
                if (range.max() < value) {
                    return null;
                }
                if (range.min() >= value) {
                    return range;
                }
                return Range.of(value, range.max());
            } else {
                if (range.min() > value) {
                    return null;
                }
                if (range.max() <= value) {
                    return range;
                }
                return Range.of(range.min(), value);
            }
        }

        boolean check(final long input) {
            return switch (operator) {
                case GT -> input > value;
                case LT -> input < value;
            };
        }

        static Condition parse(final String[] lineParts) {
            if (lineParts.length != 7) {
                return null;
            }
            return new Condition(CondOperator.parse(lineParts[5]), parseLong(lineParts[6]));
        }

        @Override
        public String toString() {
            return "if acc " + operator + " " + value;
        }
    }

    private enum CondOperator {
        GT, LT;

        static CondOperator parse(final String operator) {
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

    private record Range(long min, long max) implements Comparable<Range> {

        private Range {
            if (min > max) {
                throw new IllegalArgumentException("invalid range: " + min + ".." + max);
            }
        }

        static Range of(final long bound1, final long bound2) {
            return bound1 < bound2 ? new Range(bound1, bound2) : new Range(bound2, bound1);
        }

        Range merge(final Range other) {
            if (!overlapsWith(other)) {
                throw new IllegalArgumentException("Cannot merge ranges " + this + " and " + other + ", they don't overlap");
            }
            long newMin = Math.min(min, other.min);
            if (newMin == Long.MIN_VALUE) {
                newMin = Math.max(min, other.min);
            }
            long newMax = Math.max(max, other.max);
            if (newMax == Long.MAX_VALUE) {
                newMax = Math.min(max, other.max);
            }
            return new Range(newMin, newMax);
        }

        boolean overlapsWith(final Range other) {
            final Range r1 = compareTo(other) < 0 ? this : other;
            final Range r2 = (r1 == this) ? other : this;
            return r1.min <= r2.max && r1.max + 1 >= r2.min;
        }

        long numValues() {
            return max - min + 1;
        }

        @Override
        public String toString() {
            return min == max ? min + "" : min + ".." + max;
        }

        @Override
        public int compareTo(final Range other) {
            if (min != other.min) {
                return Long.compare(min, other.min);
            } else {
                return Long.compare(max, other.max);
            }
        }
    }
}
