package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.LongRange;

import java.util.List;

import static java.lang.Long.parseLong;
import static java.lang.Math.max;
import static nl.marnixkammer.adventofcode.util.Util.readParagraphsStream;
import static nl.marnixkammer.adventofcode.util.Util.splitToLinesStream;

@Log4j2
class Puzzle05 {

    private List<LongRange> ranges;
    private List<Long> ingredients;

    static void main() {
        new Puzzle05().run();
    }

    private void run() {
        final List<String> paragraphs = readParagraphsStream("aoc2025/puzzle05_input.txt").toList();
        ranges = splitToLinesStream(paragraphs.getFirst()).map(this::parseRange).sorted().toList();
        ingredients = splitToLinesStream(paragraphs.get(1)).map(Long::parseLong).toList();
        log.debug("ranges (size {}): {}", ranges.size(), ranges);
        log.debug("ingredients (size {}): {}", ingredients.size(), ingredients);
        final long start = System.currentTimeMillis();

        final long result1 = part1();
        log.info("part1: {}", result1);

        final long result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return ingredients.stream().filter(this::isFresh).count();
    }

    private boolean isFresh(final long ingredient) {
        return ranges.stream().anyMatch(range -> range.contains(ingredient));
    }

    private long part2() {
        long numFresh = 0;
        long highest = 0;
        for (final LongRange range : ranges) {
            if (highest >= range.max()) {
                continue;
            }
            final long start = max(highest, range.min());
            numFresh += (range.max() - start) + (highest < range.min() ? 1 : 0);
            highest = range.max();
        }
        return numFresh;
    }

    private LongRange parseRange(final String line) {
        final String[] parts = line.split("-");
        return LongRange.of(parseLong(parts[0]), parseLong(parts[1]));
    }
}
