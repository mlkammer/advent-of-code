package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.stream.Stream;

import static nl.marnixkammer.adventofcode.util.Util.readLines;
import static nl.marnixkammer.adventofcode.util.Util.toCharStream;

@Log4j2
class Puzzle21 {

    private static final List<String> input = readLines("aoc2024/puzzle21_input.txt");
    private static final Map<String, Long> memoized = new HashMap<>();

    public static void main(final String... args) {
        log.info("input: " + input);
        final Puzzle21 puzzle = new Puzzle21();

        final long result1 = puzzle.calcSumComplexities(2);
        log.info("result1: " + result1);

        final long result2 = puzzle.calcSumComplexities(25);
        log.info("result2: " + result2);
    }

    private long calcSumComplexities(final int recursions) {
        return input.stream()
                .mapToLong(numSequence -> calcComplexity(numSequence, recursions))
                .sum();
    }

    private long calcComplexity(final String numSequence, final int recursions) {
        final long num = parseNumericPart(numSequence);
        final long length = calcShortestLengthForNumSequence(numSequence, recursions);
        final long complexity = num * length;
        log.info("shortest length {} * number {} = complexity {}", length, num, complexity);
        return complexity;
    }

    private long calcShortestLengthForNumSequence(final String numSequence, final int recursions) {
        final List<String> dirSequences = getDirSequencesForNumSequence(numSequence);
        log.debug("direction sequences for {}: {}", numSequence, dirSequences);
        return dirSequences.stream()
                .mapToLong(dirSequence -> calcShortestLengthForDirSequence(dirSequence, recursions))
                .min()
                .orElseThrow();
    }

    private long calcShortestLengthForDirSequence(final String dirSequence, final int recursions) {
        long shortestLength = calcShortestLengthForDirectionChars('A', dirSequence.charAt(0), recursions - 1);
        for (int i = 0; i < dirSequence.length() - 1; i++) {
            final char c1 = dirSequence.charAt(i);
            final char c2 = dirSequence.charAt(i + 1);
            shortestLength += calcShortestLengthForDirectionChars(c1, c2, recursions - 1);
        }
        return shortestLength;
    }

    private long calcShortestLengthForDirectionChars(final char c1, final char c2, final int recursions) {
        final String memKey = recursions + ":" + c1 + c2;
        final Long fromMem = memoized.get(memKey);
        if (fromMem != null) {
            return fromMem;
        }
        final Position p1 = getDirKeypadPos(c1);
        final Position p2 = getDirKeypadPos(c2);
        final long shortestLength = pathsToSequences(findDirKeypadPaths(p1, p2))
                .mapToLong(s -> recursions == 0 ? s.length() : calcShortestLengthForDirSequence(s, recursions))
                .min().orElseThrow();
        memoized.put(memKey, shortestLength);
        return shortestLength;
    }

    private List<String> getDirSequencesForNumSequence(final String numKeypadSequence) {
        final List<Position> positions = getNumKeypadPositionsForSequence(numKeypadSequence);
        List<String> paths = new ArrayList<>();
        paths.add("");
        for (int i = 0; i < positions.size() - 1; i++) {
            final Position from = positions.get(i);
            final Position to = positions.get(i + 1);
            paths = paths.stream().flatMap(path ->
                            pathsToSequences(findNumKeypadPaths(from, to)).map(sequence -> path + sequence))
                    .toList();
        }
        return paths;
    }

    private Stream<String> pathsToSequences(final Stream<String> paths) {
        return paths.map(path -> path + 'A');
    }

    private Stream<String> findNumKeypadPaths(final Position start, final Position target) {
        if (start.row() == 3 && target.col() == 0) {
            return Stream.of(up(start, target) + left(start, target));
        }
        if (target.row() == 3 && start.col() == 0) {
            return Stream.of(right(start, target) + down(start, target));
        }
        return findPaths(start, target);
    }

    private Stream<String> findDirKeypadPaths(final Position start, final Position target) {
        if (start.row() == 0 && target.col() == 0) {
            return Stream.of(down(start, target) + left(start, target));
        }
        if (target.row() == 0 && start.col() == 0) {
            return Stream.of(right(start, target) + up(start, target));
        }
        return findPaths(start, target);
    }

    private Stream<String> findPaths(final Position start, final Position target) {
        if (start.row() == target.row()) {
            return Stream.of(hor(start, target));
        }
        if (start.col() == target.col()) {
            return Stream.of(vert(start, target));
        }
        return Stream.of(
                hor(start, target) + vert(start, target),
                vert(start, target) + hor(start, target));
    }

    private String hor(final Position start, final Position target) {
        return start.col() == target.col() ? ""
                : (start.col() < target.col() ? right(start, target) : left(start, target));
    }

    private String vert(final Position start, final Position target) {
        return start.row() == target.row() ? ""
                : (start.row() < target.row() ? down(start, target) : up(start, target));
    }

    private String up(final Position start, final Position target) {
        return start.row() <= target.row() ? "" : "^".repeat(start.row() - target.row());
    }

    private String left(final Position start, final Position target) {
        return start.col() <= target.col() ? "" : "<".repeat(start.col() - target.col());
    }

    private String down(final Position start, final Position target) {
        return start.row() >= target.row() ? "" : "v".repeat(target.row() - start.row());
    }

    private String right(final Position start, final Position target) {
        return start.col() >= target.col() ? "" : ">".repeat(target.col() - start.col());
    }

    private static Position getNumKeypadPos(final char c) {
        return switch (c) {
            case '7' -> new Position(0, 0);
            case '8' -> new Position(0, 1);
            case '9' -> new Position(0, 2);
            case '4' -> new Position(1, 0);
            case '5' -> new Position(1, 1);
            case '6' -> new Position(1, 2);
            case '1' -> new Position(2, 0);
            case '2' -> new Position(2, 1);
            case '3' -> new Position(2, 2);
            case '0' -> new Position(3, 1);
            case 'A' -> new Position(3, 2);
            default -> throw new IllegalArgumentException();
        };
    }

    private static Position getDirKeypadPos(final char c) {
        return switch (c) {
            case '^' -> new Position(0, 1);
            case 'A' -> new Position(0, 2);
            case '<' -> new Position(1, 0);
            case 'v' -> new Position(1, 1);
            case '>' -> new Position(1, 2);
            default -> throw new IllegalArgumentException();
        };
    }

    private static List<Position> getNumKeypadPositionsForSequence(final String line) {
        return Stream.concat(Stream.of(getNumKeypadPos('A')), toCharStream(line).map(Puzzle21::getNumKeypadPos)).toList();
    }

    private long parseNumericPart(final String numKeypadSequence) {
        return Long.parseLong(numKeypadSequence.substring(0, numKeypadSequence.length() - 1));
    }
}
