package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static java.lang.Integer.parseInt;
import static java.util.stream.Collectors.toMap;
import static nl.marnixkammer.adventofcode.util.Direction.*;
import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;

@Log4j2
class Puzzle03 {

    private Matrix<Character> input;

    static void main() {
        new Puzzle03().run();
    }

    private void run() {
        input = readCharMatrix("aoc2023/puzzle03_input.txt");
        log.debug("input (size {}):\n{}", input.size(), input);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        final Map<Position, Integer> partNumbers = getPartNumbers();
        log.debug("partNumbers: {}", partNumbers);
        return partNumbers.values().stream().mapToLong(n -> n).sum();
    }

    private Object part2() {
        final Map<Position, Integer> partNumbers = getPartNumbers();
        final Map<Position, Position> partNumbersByDigitsPositions = partNumbers.entrySet().stream()
                .flatMap(entry -> getPartNumberDigitsPositions(entry.getKey(), entry.getValue())
                        .map(pos -> Map.entry(pos, entry.getKey())))
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue));
        log.debug("partNumbersByDigitsPositions: {}", partNumbersByDigitsPositions);

        return input.findPositions(c -> c == '*')
                .mapToLong(pos -> calculateGearRatio(pos, partNumbersByDigitsPositions, partNumbers))
                .sum();
    }

    private Map<Position, Integer> getPartNumbers() {
        return input.findPositions((pos, c) -> Character.isDigit(c) && hasNoDigitToLeft(pos))
                .map(pos -> Map.entry(pos, getNumberAtPosition(pos)))
                .filter(entry -> isValidPartNumber(entry.getKey(), entry.getValue()))
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private boolean hasNoDigitToLeft(final Position pos) {
        final Position left = pos.move(LEFT);
        return !input.exists(left) || !Character.isDigit(input.get(left));
    }

    private int getNumberAtPosition(final Position pos) {
        final StringBuilder partNumber = new StringBuilder();
        Position currentPos = pos;
        char c;
        while (input.exists(currentPos) && Character.isDigit(c = input.get(currentPos))) {
            partNumber.append(c);
            currentPos = currentPos.move(RIGHT);
        }
        return parseInt(partNumber.toString());
    }

    private boolean isValidPartNumber(final Position pos, int number) {
        final Position left = pos.move(LEFT);
        if (isSymbol(left) || isSymbol(left.move(UP)) || isSymbol(left.move(DOWN))) {
            return true;
        }
        final List<Position> numberPositions = getPartNumberDigitsPositions(pos, number).toList();
        if (numberPositions.stream().anyMatch(numberPos -> isSymbol(numberPos.move(UP)) || isSymbol(numberPos.move(DOWN)))) {
            return true;
        }
        final Position right = numberPositions.getLast().move(RIGHT);
        return isSymbol(right) || isSymbol(right.move(UP)) || isSymbol(right.move(DOWN));
    }

    private boolean isSymbol(final Position pos) {
        if (!input.exists(pos)) {
            return false;
        }
        final char c = input.get(pos);
        return c != '.' && !Character.isDigit(c);
    }

    private Stream<Position> getPartNumberDigitsPositions(final Position pos, final int number) {
        final int numberLength = String.valueOf(number).length();
        return Stream.iterate(pos, p -> p.move(RIGHT)).limit(numberLength);
    }

    private long calculateGearRatio(final Position gearPos, final Map<Position, Position> partNumbersByDigitsPositions, final Map<Position, Integer> partNumbers) {
        final List<Integer> adjacentPartNumbers = getPositionsAdjacentTo(gearPos)
                .filter(partNumbersByDigitsPositions::containsKey)
                .map(pos -> partNumbers.get(partNumbersByDigitsPositions.get(pos)))
                .distinct()
                .toList();
        if (adjacentPartNumbers.size() != 2) {
            return 0;
        }
        return (long) adjacentPartNumbers.getFirst() * adjacentPartNumbers.getLast();
    }

    private Stream<Position> getPositionsAdjacentTo(final Position pos) {
        final Position left = pos.move(LEFT);
        final Position right = pos.move(RIGHT);
        return Stream.of(
                        left.move(UP), left, left.move(DOWN),
                        pos.move(UP), pos.move(DOWN),
                        right.move(UP), right, right.move(DOWN))
                .filter(input::exists);
    }
}
