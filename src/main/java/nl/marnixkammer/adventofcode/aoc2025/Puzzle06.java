package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle06 {

    private List<VectorOperation> input1;
    private List<VectorOperation> input2;

    static void main() {
        new Puzzle06().run();
    }

    private void run() {
        final String resourceName = "aoc2025/puzzle06_input.txt";
        input1 = toVectorOperations(readMatrixSpaceSeparated(resourceName));
        log.debug("input1 (size {}): {}", input1.size(), input1);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        input2 = toVectorOperations2(readLines(resourceName));
        log.debug("input2 (size {}): {}", input2.size(), input2);
        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private BigInteger part1() {
        return input1.stream().map(VectorOperation::calculate)
                .reduce(BigInteger::add).orElseThrow();
    }

    private Object part2() {
        return input2.stream().map(VectorOperation::calculate)
                .reduce(BigInteger::add).orElseThrow();
    }

    private static List<VectorOperation> toVectorOperations(final Matrix<String> matrix) {
        return matrix.getColumns().stream().map(Puzzle06::toVectorOperation).toList();
    }

    private static VectorOperation toVectorOperation(final List<String> strings) {
        long[] nums = strings.subList(0, strings.size() - 1).stream().mapToLong(Long::parseLong).toArray();
        Operator operator = Operator.parse(strings.getLast());
        return new VectorOperation(nums, operator);
    }

    private static List<VectorOperation> toVectorOperations2(final List<String> lines) {
        final int[] nonSpaceIndices = getNonSpaceIndices(lines.getLast()).toArray();
        return Arrays.stream(nonSpaceIndices)
                .mapToObj(startIndex -> toVectorOperation2(lines, startIndex))
                .toList();
    }

    private static VectorOperation toVectorOperation2(final List<String> strings, final int startIndex) {
        String operatorString = strings.getLast().substring(startIndex);
        final int endIndex = findFirstNonSpaceAfterFirst(operatorString) - 1;
        if (endIndex > 0) {
            operatorString = operatorString.substring(0, endIndex);
        }
        final long[] nums = parseNumbers2(strings.subList(0, strings.size() - 1), startIndex, startIndex + endIndex);
        final Operator operator = Operator.parse(operatorString.trim());
        return new VectorOperation(nums, operator);
    }

    private static int findFirstNonSpaceAfterFirst(String s) {
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) != ' ') {
                return i;
            }
        }
        return s.length();
    }

    private static long[] parseNumbers2(final List<String> strings, final int startIndex, final int endIndexArg) {
        final int endIndex = endIndexArg > startIndex ? endIndexArg : startIndex + 3;
        return IntStream.range(startIndex, endIndex)
                .mapToLong(charColumnIndex -> parseNumber2(strings, charColumnIndex))
                .toArray();
    }

    private static long parseNumber2(List<String> strings, final int charColumnIndex) {
        int[] digits = strings.stream()
                .filter(line -> charColumnIndex < line.length() && line.charAt(charColumnIndex) != ' ')
                .mapToInt(line -> line.charAt(charColumnIndex) - '0')
                .toArray();
        return concatNumbers(digits).longValueExact();
    }

    private static IntStream getNonSpaceIndices(String line) {
        return IntStream.range(0, line.length())
                .filter(index -> line.charAt(index) != ' ');
    }

    private record VectorOperation(long[] numbers, Operator operator) {
        public BigInteger calculate() {
            return switch (operator) {
                case PLUS ->
                        BigInteger.valueOf(Arrays.stream(numbers).sum());
                case TIMES ->
                        Arrays.stream(numbers).mapToObj(BigInteger::valueOf).reduce(BigInteger.ONE, BigInteger::multiply);
            };
        }

        @Override
        public String toString() {
            return "(" + operator + Arrays.toString(numbers) + ")";
        }
    }

    private enum Operator {
        TIMES, PLUS;

        public static Operator parse(String s) {
            return switch (s) {
                case "+" -> PLUS;
                case "*" -> TIMES;
                default -> throw new IllegalArgumentException("invalid operator: " + s);
            };
        }

        @Override
        public String toString() {
            return switch (this) {
                case PLUS -> "+";
                case TIMES -> "*";
            };
        }
    }
}
