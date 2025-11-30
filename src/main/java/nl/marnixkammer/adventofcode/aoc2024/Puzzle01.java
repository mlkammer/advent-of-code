package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.lang.Math.*;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle01 {

    public static void main(final String... args) {
        final List<int[]> numberLists = readLines("aoc2024/puzzle01_input.txt", Puzzle01::parseNumbers);
        final int[] numbers1 = numberLists.stream().mapToInt(numbers -> numbers[0]).sorted().toArray();
        final int[] numbers2 = numberLists.stream().mapToInt(numbers -> numbers[1]).sorted().toArray();

        log.info("Diff sum: {}", calcDiffSum(numbers1, numbers2));
        log.info("Similarity score: {}", calcSimilarityScore(numbers1, numbers2));
    }

    private static long calcDiffSum(final int[] numbers1, final int[] numbers2) {
        long diffSum = 0;
        for (int i = 0; i < numbers1.length; i++) {
            diffSum += abs(numbers1[i] - numbers2[i]);
        }
        return diffSum;
    }

    private static long calcSimilarityScore(int[] numbers1, int[] numbers2) {
        final Map<Integer, Long> occurrencesInRightList = IntStream.of(numbers2).boxed()
                .collect(groupingBy(i -> i, counting()));
        return IntStream.of(numbers1)
                .mapToLong(number1 -> number1 * occurrencesInRightList.computeIfAbsent(number1, i -> 0L))
                .sum();
    }

    private static int[] parseNumbers(final String line) {
        return Stream.of(line.split("   ")).mapToInt(Integer::parseInt).toArray();
    }
}
