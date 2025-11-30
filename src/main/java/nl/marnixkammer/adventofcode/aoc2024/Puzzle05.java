package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static nl.marnixkammer.adventofcode.util.Util.readDirectedGraph;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle05 {

    public static void main(final String... args) {
        final Map<Integer, Set<Integer>> ordering = readDirectedGraph("aoc2024/puzzle05_ordering.txt", "|", Integer::parseInt);
        final List<List<Integer>> updates = readLines("aoc2024/puzzle05_updates.txt", Puzzle05::parseUpdate);

        final long result1 = calc1(updates, ordering);
        log.info("result1: {}", result1);
        final long result2 = calc2(updates, ordering);
        log.info("result2: {}", result2);
    }

    private static long calc1(final List<List<Integer>> updates, final Map<Integer, Set<Integer>> ordering) {
        return updates.stream()
                .filter(update -> isValid(update, ordering))
                .mapToLong(Puzzle05::getMiddleNumber)
                .sum();
    }

    private static long calc2(final List<List<Integer>> updates, final Map<Integer, Set<Integer>> ordering) {
        return updates.stream()
                .filter(update1 -> !isValid(update1, ordering))
                .mapToLong(update -> getMiddleNumber(sort(update, ordering)))
                .sum();
    }

    private static List<Integer> sort(final List<Integer> update, final Map<Integer, Set<Integer>> ordering) {
        final List<Integer> ordered = new ArrayList<>(update);
        ordered.sort((nr1, nr2) -> compare(nr1, nr2, ordering));
        return ordered;
    }

    private static int compare(final int nr1, final int nr2, final Map<Integer, Set<Integer>> ordering) {
        if (ordering.containsKey(nr1) && ordering.get(nr1).contains(nr2)) {
            return -1;
        } else if (ordering.containsKey(nr2) && ordering.get(nr2).contains(nr1)) {
            return 1;
        }
        return 0;
    }

    private static boolean isValid(final List<Integer> update, final Map<Integer, Set<Integer>> ordering) {
        for (int i = 1; i < update.size(); i++) {
            final int nr = update.get(i);
            if (!ordering.containsKey(nr)) {
                continue;
            }
            final Set<Integer> mustBeAfter = ordering.get(nr);
            for (int j = 0; j < i; j++) {
                if (mustBeAfter.contains(update.get(j))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static long getMiddleNumber(final List<Integer> update) {
        return update.get((update.size() - 1) / 2);
    }

    private static List<Integer> parseUpdate(final String line) {
        return Stream.of(line.split(",")).map(Integer::parseInt).toList();
    }
}
