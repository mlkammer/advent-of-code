package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.stream.IntStream;

import static java.lang.Long.parseLong;
import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.util.Util.readLines;
import static nl.marnixkammer.adventofcode.util.Util.splitToStream;

@Log4j2
class Puzzle06 {

    private List<Integer> times;
    private List<Integer> distances;

    static void main() {
        new Puzzle06().run();
    }

    private void run() {
        final List<String> input = readLines("aoc2023/puzzle06_input.txt");
        times = splitToStream(input.get(0).substring(9), " ").map(Integer::parseInt).toList();
        distances = splitToStream(input.get(1).substring(9), " ").map(Integer::parseInt).toList();
        log.debug("times (size {}): {}", times.size(), times);
        log.debug("distances (size {}): {}", distances.size(), distances);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        return IntStream.range(0, times.size())
                .mapToLong(i -> calcNumWaysToBeatRecord(times.get(i), distances.get(i)))
                .reduce(1, (n1, n2) -> n1 * n2);
    }

    private Object part2() {
        final long totalTime = parseLong(times.stream().map(String::valueOf).collect(joining()));
        final long recordDistance = parseLong(distances.stream().map(String::valueOf).collect(joining()));
        return calcNumWaysToBeatRecord(totalTime, recordDistance);
    }

    private long calcNumWaysToBeatRecord(final long totalTime, final long recordDistance) {
        long numWays = 0;
        for (long pressTime = 1; pressTime < totalTime; pressTime++) {
            final long travelTime = totalTime - pressTime;
            final long distance = pressTime * travelTime;
            if (distance > recordDistance) {
                numWays++;
            } else if (numWays > 0) {
                break;
            }
        }
        log.debug("TotalTime: {}, RecordDistance: {}, num ways to beat record: {}", totalTime, recordDistance, numWays);
        return numWays;
    }
}
