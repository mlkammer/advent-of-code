package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.LongRange;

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
        SequencedCollection<LongRange> ranges = singletonList(LongRange.of(output, output));
        for (int i = input.size() - 1; i >= 0; i--) {
            final Instr instr = input.get(i);
            ranges = getAllowedInputRangesFor(instr, ranges);
            log.trace("After instr: {}, current number of ranges: {}", instr, ranges.size());
        }
        return ranges.stream().mapToLong(LongRange::numValues).sum();
    }

    private SequencedCollection<LongRange> getAllowedInputRangesFor(final Instr instr, final SequencedCollection<LongRange> outputRanges) {
        final SequencedCollection<LongRange> mergedRanges = new LinkedList<>();
        outputRanges.stream().flatMap(outputRange -> instr.getAllowedInputRangesFor(outputRange).stream())
                .sorted().distinct()
                .forEach(range -> addAndMergeRange(range, mergedRanges));
        return mergedRanges;
    }

    private static void addAndMergeRange(final LongRange range, final SequencedCollection<LongRange> mergedRanges) {
        if (mergedRanges.isEmpty()) {
            mergedRanges.add(range);
            return;
        }
        final LongRange lastRange = mergedRanges.getLast();
        if (lastRange.overlapsWith(range)) {
            mergedRanges.removeLast();
            mergedRanges.add(lastRange.merge(range));
        } else {
            mergedRanges.add(range);
        }
    }

    private sealed interface Instr permits Addition, Subtraction {

        Set<LongRange> getAllowedInputRangesFor(final LongRange outputRange);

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
        public Set<LongRange> getAllowedInputRangesFor(final LongRange outputRange) {
            final long bound1 = outputRange.min() - increment;
            final long bound2 = outputRange.max() - increment;
            final LongRange inputRange = LongRange.of(bound1, bound2);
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
        public Set<LongRange> getAllowedInputRangesFor(final LongRange outputRange) {
            final long bound1 = startValue - outputRange.max();
            final long bound2 = startValue - outputRange.min();
            final LongRange inputRange = LongRange.of(bound1, bound2);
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

        Set<LongRange> merge(final LongRange inputRange, final LongRange outputRange) {
            final LongRange in = constrainInput(inputRange);
            final LongRange out = constrainOutput(outputRange);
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

        private LongRange constrainInput(final LongRange range) {
            if (operator == CondOperator.LT) {
                if (range.max() < value) {
                    return range;
                }
                if (range.min() >= value) {
                    return null;
                }
                return LongRange.of(range.min(), value - 1);
            } else {
                if (range.min() > value) {
                    return range;
                }
                if (range.max() <= value) {
                    return null;
                }
                return LongRange.of(value + 1, range.max());
            }
        }

        private LongRange constrainOutput(final LongRange range) {
            if (operator == CondOperator.LT) {
                if (range.max() < value) {
                    return null;
                }
                if (range.min() >= value) {
                    return range;
                }
                return LongRange.of(value, range.max());
            } else {
                if (range.min() > value) {
                    return null;
                }
                if (range.max() <= value) {
                    return range;
                }
                return LongRange.of(range.min(), value);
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
}
