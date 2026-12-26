package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle12 {

    private List<String> records;
    private List<List<Integer>> damagedGroupSizes;

    static void main() {
        new Puzzle12().run();
    }

    private void run() {
        final List<String> input = readLines("aoc2023/puzzle12_input.txt");
        records = input.stream().map(line -> line.substring(0, line.indexOf(' '))).toList();
        damagedGroupSizes = input.stream().map(line -> parseSizes(line.substring(line.indexOf(' ') + 1))).toList();
        log.debug("records (size {}): {}", records.size(), records);
        log.debug("damagedGroupSizes (size {}): {}", damagedGroupSizes.size(), damagedGroupSizes);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return sumOfPossibleArrangements();
    }

    private Object part2() {
        final int numUnfoldCopies = 5;
        records = records.stream().map(record -> unfoldRecord(record, numUnfoldCopies)).toList();
        damagedGroupSizes = damagedGroupSizes.stream().map(list -> copyListNTimes(list, numUnfoldCopies)).toList();
        return sumOfPossibleArrangements();
    }

    private long sumOfPossibleArrangements() {
        return IntStream.range(0, records.size())
                .mapToLong(i -> countPossibleArrangements(records.get(i), damagedGroupSizes.get(i)))
                .sum();
    }

    private long countPossibleArrangements(final String record, final List<Integer> damagedGroups) {
        final long numArrangements = countPossibleArrangements(record, 0, damagedGroups, 0, new HashMap<>());
        log.trace("Num possible arrangements for record {}, damagedGroups {}: {}", record, damagedGroups, numArrangements);
        return numArrangements;
    }

    private long countPossibleArrangements(final String record, final int recordIndex, final List<Integer> damagedGroups,
                                           final int damagedGroupIndex, final Map<ArrangementState, Long> memo) {
        // If it was already computed+memoized for this state, return it
        final ArrangementState state = new ArrangementState(recordIndex, damagedGroupIndex);
        final Long cached = memo.get(state);
        if (cached != null) {
            return cached;
        }

        final long numArrangements;
        if (damagedGroupIndex == damagedGroups.size()) {
            // If we've reached the end of the damaged groups, we've found a valid arrangement
            numArrangements = record.indexOf('#', recordIndex) < 0 ? 1 : 0;
        } else if (recordIndex >= record.length()) {
            // If we've reached the end of the record, no more arrangements are possible
            numArrangements = 0;
        } else {
            // Otherwise, continue searching for arrangements
            numArrangements = calculatePossibleArrangements(record, recordIndex, damagedGroups, damagedGroupIndex, memo);
        }

        // Memoize the computed number of arrangements for later reuse
        memo.put(state, numArrangements);
        return numArrangements;
    }

    private long calculatePossibleArrangements(final String record, final int recordIndex, final List<Integer> damagedGroups,
                                               final int damagedGroupIndex, final Map<ArrangementState, Long> memo) {
        final long numArrangements;
        long numArrangementsSkippingCurrent = 0;
        if (record.charAt(recordIndex) != '#') {
            numArrangementsSkippingCurrent = countPossibleArrangements(
                    record, recordIndex + 1, damagedGroups, damagedGroupIndex, memo);
        }

        final int groupSize = damagedGroups.get(damagedGroupIndex);
        final int groupEndIndex = recordIndex + groupSize;
        long numArrangementsPlacingCurrent = 0;
        if (groupEndIndex <= record.length()
                && record.substring(recordIndex, groupEndIndex).indexOf('.') < 0
                && (groupEndIndex == record.length() || record.charAt(groupEndIndex) != '#')) {
            final int nextRecordIndex = groupEndIndex < record.length()
                    ? groupEndIndex + 1
                    : groupEndIndex;
            numArrangementsPlacingCurrent = countPossibleArrangements(
                    record, nextRecordIndex, damagedGroups, damagedGroupIndex + 1, memo);
        }

        numArrangements = numArrangementsSkippingCurrent + numArrangementsPlacingCurrent;
        return numArrangements;
    }

    private List<Integer> parseSizes(final String line) {
        return Util.splitToStream(line, ",").map(Integer::parseInt).toList();
    }

    private String unfoldRecord(final String record, final int numTimes) {
        return IntStream.range(0, numTimes).mapToObj(_ -> record).collect(joining("?"));
    }

    private static List<Integer> copyListNTimes(final List<Integer> list, final int numTimes) {
        return IntStream.range(0, numTimes).mapToObj(i -> list).flatMap(List::stream).toList();
    }

    private record ArrangementState(int recordIndex, int damagedGroupIndex) {
    }
}
