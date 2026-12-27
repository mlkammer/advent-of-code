package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;

import java.util.Comparator;
import java.util.List;

import static java.lang.Long.parseLong;
import static java.lang.Math.max;
import static nl.marnixkammer.adventofcode.util.Util.readParagraphsStream;
import static nl.marnixkammer.adventofcode.util.Util.splitToLinesStream;

@Log4j2
class Puzzle05 {

    private List<Range> ranges;
    private List<Long> ingredients;

    static void main() {
        new Puzzle05().run();
    }

    private void run() {
        final List<String> paragraphs = readParagraphsStream("aoc2025/puzzle05_input.txt").toList();
        ranges = splitToLinesStream(paragraphs.getFirst()).map(Range::parse).sorted().toList();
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
        for (final Range range : ranges) {
            if (highest >= range.end) {
                continue;
            }
            final long start = max(highest, range.start);
            numFresh += (range.end - start) + (highest < range.start ? 1 : 0);
            highest = range.end;
        }
        return numFresh;
    }

    private record Range(long start, long end) implements Comparable<Range> {

        private static final Comparator<Range> COMPARATOR = Comparator
                .comparing(Range::start)
                .thenComparing(Range::end);

        public static Range parse(final String line) {
            final String[] parts = line.split("-");
            return new Range(parseLong(parts[0]), parseLong(parts[1]));
        }

        @Override
        public String toString() {
            return start + "-" + end;
        }

        public boolean contains(final long n) {
            return start <= n && n <= end;
        }

        @Override
        public int compareTo(final Range other) {
            return COMPARATOR.compare(this, other);
        }
    }
}
