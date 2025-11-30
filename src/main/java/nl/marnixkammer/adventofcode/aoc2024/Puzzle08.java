package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.stream.Stream;

import static java.util.Collections.unmodifiableMap;
import static java.util.Collections.unmodifiableSet;
import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle08 {

    public static void main(final String... args) {
        final String resource = "aoc2024/puzzle08_input.txt";
        final List<Map<Integer, Character>> parsedLines = readLines(resource, Puzzle08::parseLine);
        final Position gridDimensions = new Position(parsedLines.size(), readLines(resource).getFirst().length());
        final Map<Character, Set<Position>> positionsPerChar = getPositionsPerChar(parsedLines);
        System.out.println("positionsPerChar: " + positionsPerChar);

        final long result1 = calc1(positionsPerChar, gridDimensions);
        System.out.println("result1: " + result1);
        final long result2 = calc2(positionsPerChar, gridDimensions);
        System.out.println("result2: " + result2);
    }

    private static long calc1(final Map<Character, Set<Position>> positionsPerChar, final Position gridDimensions) {
        return positionsPerChar.entrySet().stream()
                .flatMap(entry -> getAntinodePositions(entry.getKey(), entry.getValue(), gridDimensions, false))
                .distinct().count();
    }

    private static long calc2(final Map<Character, Set<Position>> positionsPerChar, final Position gridDimensions) {
        return positionsPerChar.entrySet().stream()
                .flatMap(entry -> getAntinodePositions(entry.getKey(), entry.getValue(), gridDimensions, true))
                .distinct().count();
    }

    private static Stream<Position> getAntinodePositions(final char antenna, final Set<Position> positions, final Position gridDimensions, final boolean includeHarmonics) {
        final Set<Position> antinodes = new HashSet<>();
        final List<Position> positionsList = positions.stream().toList();
        for (int i = 0; i < positionsList.size() - 1; i++) {
            final Position antenna1 = positionsList.get(i);
            for (Position antenna2 : positionsList.subList(i + 1, positionsList.size())) {
                final Set<Position> antinodePositions = includeHarmonics
                        ? getAntinodePositionsWithHarmonics(antenna1, antenna2, gridDimensions)
                        : getAntinodePositions(antenna1, antenna2, gridDimensions);
                antinodes.addAll(antinodePositions);
            }
        }
        System.out.println("Antinodes for antenna " + antenna + ": " + antinodes);
        return antinodes.stream();
    }

    private static Set<Position> getAntinodePositions(final Position antenna1, final Position antenna2, final Position gridDimensions) {
        final Position diff = new Position(antenna2.row() - antenna1.row(), antenna2.col() - antenna1.col());
        final Position antinode1 = antenna1.subtract(diff);
        final Position antinode2 = antenna2.add(diff);
        return Stream.of(antinode1, antinode2)
                .filter(antinode -> isWithinGrid(antinode, gridDimensions))
                .collect(toSet());
    }

    private static Set<Position> getAntinodePositionsWithHarmonics(final Position antenna1, final Position antenna2, final Position gridDimensions) {
        final Position diff = new Position(antenna2.row() - antenna1.row(), antenna2.col() - antenna1.col());
        final Set<Position> antinodes = new HashSet<>();
        antinodes.add(antenna1);
        antinodes.add(antenna2);
        Position added = antenna2.add(diff);
        while (isWithinGrid(added, gridDimensions)) {
            antinodes.add(added);
            added = added.add(diff);
        }
        Position subtracted = antenna1.subtract(diff);
        while (isWithinGrid(subtracted, gridDimensions)) {
            antinodes.add(subtracted);
            subtracted = subtracted.subtract(diff);
        }
        return unmodifiableSet(antinodes);
    }

    private static boolean isWithinGrid(final Position antinode, final Position gridDimensions) {
        return antinode.row() >= 0 && antinode.row() < gridDimensions.row()
                && antinode.col() >= 0 && antinode.col() < gridDimensions.col();
    }

    private static Map<Character, Set<Position>> getPositionsPerChar(final List<Map<Integer, Character>> parsedLines) {
        final Map<Character, Set<Position>> positionsPerChar = new HashMap<>();
        for (int row = 0; row < parsedLines.size(); row++) {
            final Map<Integer, Character> line = parsedLines.get(row);
            final int r = row;
            line.forEach((index, character) -> positionsPerChar.computeIfAbsent(character, c -> new HashSet<>())
                    .add(new Position(r, index)));
        }
        return unmodifiableMap(positionsPerChar);
    }

    private static Map<Integer, Character> parseLine(final String line) {
        final Map<Integer, Character> charsAtIndices = new HashMap<>();
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) != '.') {
                charsAtIndices.put(i, line.charAt(i));
            }
        }
        return unmodifiableMap(charsAtIndices);
    }

}
