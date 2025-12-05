package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.stream.LongStream;

import static java.lang.Long.parseLong;
import static nl.marnixkammer.adventofcode.util.Util.readString;
import static nl.marnixkammer.adventofcode.util.Util.splitToStream;

@Log4j2
class Puzzle02 {

    private List<IdPair> input;

    static void main() {
        new Puzzle02().run();
    }

    private void run() {
        String text = readString("aoc2025/puzzle02_input.txt");
        input = splitToStream(text, ",").map(this::parseIdPair).toList();
        log.trace("input (size {}): {}", input.size(), input);
        final long start = System.currentTimeMillis();

        final long result1 = part1();
        log.info("part1: {}", result1);

        final long result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return input.stream().flatMapToLong(this::getInvalidIds).sum();
    }

    private LongStream getInvalidIds(IdPair idPair) {
        return LongStream.range(idPair.start, idPair.end + 1)
                .filter(this::isInvalidId);
    }

    private boolean isInvalidId(long id) {
        String s = String.valueOf(id);
        int halfWay = s.length() / 2;
        String firstPart = s.substring(0, halfWay);
        String secondPart = s.substring(halfWay);
        return firstPart.equals(secondPart);
    }

    private long part2() {
        return input.stream().flatMapToLong(this::getInvalidIdsNTimes).sum();
    }

    private LongStream getInvalidIdsNTimes(IdPair idPair) {
        return LongStream.range(idPair.start, idPair.end + 1)
                .filter(this::isInvalidIdNTimes);
    }

    private boolean isInvalidIdNTimes(long id) {
        String s = String.valueOf(id);
        for (int start = 1; start <= s.length() / 2; start++) {
            String firstPart = s.substring(0, start);
            int times = s.length() / start;
            String copied = firstPart.repeat(times);
            if (s.equals(copied)) {
                return true;
            }
        }
        return false;
    }

    private IdPair parseIdPair(final String line) {
        long start = parseLong(line.substring(0, line.indexOf('-')));
        long end = parseLong(line.substring(line.indexOf('-') + 1));
        return new IdPair(start, end);
    }

    record IdPair(long start, long end) {
    }
}
