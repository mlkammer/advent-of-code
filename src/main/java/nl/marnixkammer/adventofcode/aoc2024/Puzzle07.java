package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.List;
import java.util.stream.LongStream;

import static java.lang.Long.parseLong;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle07 {

    public static void main(final String... args) {
        final List<Calibration> calibrations = readLines("aoc2024/puzzle07_input.txt", Calibration::of);
        System.out.println("calibrations: " + calibrations);
        final long result1 = calc(calibrations);
        System.out.println("result1: " + result1);
    }

    private static long calc(final List<Calibration> calibrations) {
        return calibrations.stream()
                .filter(Puzzle07::isValid)
                .mapToLong(Calibration::result)
                .sum();
    }

    private static boolean isValid(final Calibration calibration) {
        final List<Long> components = calibration.components;
        final long n1 = components.getFirst();
        final List<Long> remainder = components.subList(1, components.size());
        return tryOperands(n1, remainder)
                .anyMatch(result -> result == calibration.result);
    }

    private static LongStream tryOperands(final long n1, final List<Long> components) {
        if (components.isEmpty()) {
            return LongStream.of(n1);
        }
        final long n2 = components.getFirst();
        final List<Long> remainder = components.subList(1, components.size());
        return LongStream.concat(LongStream.concat(
                        tryOperands(n1 + n2, remainder),
                        tryOperands(n1 * n2, remainder)),
                tryOperands(concatenate(n1, n2), remainder));
    }

    private static long concatenate(long n1, long n2) {
        return parseLong(("" + n1) + n2);
    }

    record Calibration(long result, List<Long> components) {

        public static Calibration of(final String line) {
            final long result = parseLong(line.substring(0, line.indexOf(':')));
            final List<Long> components = Arrays.stream(line.substring(line.indexOf(':') + 1).split(" "))
                    .filter(number -> !number.isBlank())
                    .mapToLong(Long::parseLong)
                    .boxed()
                    .toList();
            return new Calibration(result, components);
        }
    }
}
