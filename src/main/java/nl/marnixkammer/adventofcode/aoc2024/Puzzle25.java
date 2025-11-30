package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.stream.IntStream;

import static nl.marnixkammer.adventofcode.util.Util.readParagraphsStream;
import static nl.marnixkammer.adventofcode.util.Util.splitToList;

@Log4j2
class Puzzle25 {

    private static final String resource = "aoc2024/puzzle25_input.txt";
    private static final List<int[]> locks = parseParagraphs(resource, "#");
    private static final List<int[]> keys = parseParagraphs(resource, ".");

    public static void main(final String... args) {
        log.info("locks (size {}): {}", locks.size(), locks);
        log.info("keys (size {}): {}", keys.size(), keys);
        final Puzzle25 puzzle = new Puzzle25();

        final long result = puzzle.getNumFittingKeyLockPairs();
        log.info("result1: {}", result);
    }

    private long getNumFittingKeyLockPairs() {
        return locks.stream()
                .mapToLong(lock -> keys.stream().filter(key -> fitTogether(lock, key)).count())
                .sum();
    }

    private boolean fitTogether(final int[] lock, final int[] key) {
        return IntStream.range(0, lock.length).allMatch(i -> lock[i] + key[i] <= 7);
    }

    private static List<int[]> parseParagraphs(final String resource, final String startingWith) {
        return readParagraphsStream(resource).filter(paragraph -> paragraph.startsWith(startingWith))
                .map(lines -> parseNumbers(splitToList(lines, "\n")))
                .toList();
    }

    private static int[] parseNumbers(final List<String> lines) {
        return IntStream.range(0, 5).map(i -> parseColumn(lines, i)).toArray();
    }

    private static int parseColumn(final List<String> lines, final int columnIndex) {
        return (int) lines.stream().filter(line -> line.charAt(columnIndex) == '#').count();
    }
}
