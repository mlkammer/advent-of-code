package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle19 {

    private static final List<String> patterns = splitToStream(readString("aoc2024/puzzle19_patterns.txt"), ", ").toList();
    private static final List<String> designs = readLines("aoc2024/puzzle19_designs.txt");
    private static final Map<String, Long> memoized = new HashMap<>(1_000_000);

    public static void main(final String... args) {
        log.info("patterns: {}", patterns);
        log.info("designs: {}", designs);
        final Puzzle19 puzzle = new Puzzle19();

        final long result1 = designs.stream().filter(design -> puzzle.numWaysToMake(design) > 0).count();
        log.info("result1: {}", result1);

        final long result2 = designs.stream().mapToLong(puzzle::numWaysToMake).sum();
        log.info("result2: {}", result2);
    }

    private long numWaysToMake(final String design) {
        if (design.isEmpty())
            return 1;
        if (memoized.containsKey(design))
            return memoized.get(design);
        final long numWays = patterns.stream()
                .filter(p -> p.length() <= design.length() && design.startsWith(p))
                .map(p -> design.substring(p.length()))
                .mapToLong(this::numWaysToMake).sum();
        memoized.put(design, numWays);
        return numWays;
    }
}
