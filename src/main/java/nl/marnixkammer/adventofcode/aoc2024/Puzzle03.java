package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

import static java.lang.Integer.parseInt;
import static nl.marnixkammer.adventofcode.util.Util.readString;

@Log4j2
class Puzzle03 {

    public static void main(final String... args) {
        final String line = readString("aoc2024/puzzle03_input.txt");
        log.info("Part 1: sum of multiplications: {}", calcSum(parseMultiplications(line)));
        log.info("Part 2: sum of multiplications without don'ts: {}", calcSum(parseMultiplications(removeDonts(line))));
    }

    private static String removeDonts(final String line) {
        return line
                .replaceAll("don't\\(\\).+?do\\(\\)", "")
                .replaceFirst("don't\\(\\).+$", "");
    }

    private static long calcSum(final List<Multiplication> multiplications) {
        return multiplications.stream().mapToLong(Multiplication::getResult).sum();
    }

    private static List<Multiplication> parseMultiplications(final String content) {
        final Pattern pattern = Pattern.compile("mul\\(\\d{1,3},\\d{1,3}\\)");
        return pattern.matcher(content).results()
                .filter(MatchResult::hasMatch)
                .map(match -> content.substring(match.start(), match.end()))
                .filter(s -> !s.isBlank())
                .map(Multiplication::of)
                .toList();
    }

    private record Multiplication(int x, int y) {
        public static Multiplication of(final String string) {
            final String x = string.substring(4, string.indexOf(','));
            final String y = string.substring(string.indexOf(',') + 1, string.indexOf(')'));
            return new Multiplication(parseInt(x), parseInt(y));
        }

        public long getResult() {
            return (long) x * y;
        }

        @Override
        public String toString() {
            return "mul(" + x + "," + y + ")";
        }
    }
}
