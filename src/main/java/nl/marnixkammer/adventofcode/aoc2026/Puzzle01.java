package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.Map.Entry.comparingByValue;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.summingInt;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle01 {

    private List<Integer> input;

    static void main() {
        new Puzzle01().run();
    }

    private void run() {
        input = readLines("aoc2026/puzzle01_input.txt", Integer::parseInt);
        log.debug("input (size {}): {}", input.size(), input);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        final List<Map.Entry<Integer, Integer>> list = getSortedFrequencyEntries();
        final int i1 = list.size() - 3;
        final int i2 = list.size() - 2;
        final int i3 = list.size() - 1;
        return list.get(i1).getKey() * list.get(i2).getKey() * list.get(i3).getKey();
    }

    private Object part2() {
        final List<Map.Entry<Integer, Integer>> list = getSortedFrequencyEntries();
        final int i2 = 1;
        final int i3 = 2;
        return list.getFirst().getKey() * list.get(i2).getKey() * list.get(i3).getKey();
    }

    private List<Map.Entry<Integer, Integer>> getSortedFrequencyEntries() {
        final Map<Integer, Integer> frequencyMap = input.stream()
                .collect(groupingBy(i -> i, summingInt(_ -> 1)));
        final List<Map.Entry<Integer, Integer>> list = new ArrayList<>(frequencyMap.entrySet());
        list.sort(comparingByValue());
        return list;
    }
}
