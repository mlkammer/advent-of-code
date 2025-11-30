package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle11 {

    private static final Map<StoneBlinks, Long> memoizedCounts = new HashMap<>();

    public static void main(final String... args) {
        final List<Long> stones = readLines("aoc2024/puzzle11_input.txt", Puzzle11::parseLine).getFirst();
        System.out.println("stones: " + stones);
        final List<Long> blinked = calc1(stones, 25);
        // System.out.println("stones after blinking: " + blinked);
        System.out.println("result1: " + blinked.size());
        long start = System.currentTimeMillis();
        final long result2 = calc2(stones, 75);
        long end = System.currentTimeMillis();
        System.out.println("result2: " + result2);
        System.out.println("Took " + (end - start) + "ms.");
    }

    private static List<Long> calc1(final List<Long> stones, final int numBlinks) {
        final AtomicReference<List<Long>> stonesHolder = new AtomicReference<>(stones);
        IntStream.range(0, numBlinks).forEach(i -> stonesHolder.set(blink(i, stonesHolder.get())));
        return stonesHolder.get();
    }

    private static long calc2(final List<Long> stones, final int numBlinks) {
        return stones.stream().mapToLong(stone -> blinkStoneCount(stone, numBlinks)).sum();
    }

    private static long blinkStoneCount(final long stone, final int remainingBlinks) {
        if (remainingBlinks == 0) {
            return 1L;
        }
        final StoneBlinks key = new StoneBlinks(stone, remainingBlinks);
        final Long memoizedCount = memoizedCounts.get(key);
        if (memoizedCount != null) {
            return memoizedCount;
        }
        final Stream<Long> blinkStones = blinkStone(stone);
        final long count;
        if (remainingBlinks == 1) {
            count = blinkStones.count();
        } else {
            count = blinkStones.mapToLong(newStone -> blinkStoneCount(newStone, remainingBlinks - 1)).sum();
        }
        memoizedCounts.put(key, count);
        return count;
    }

    private static Stream<Long> blinkStone(final long stone) {
        int length;
        if (stone == 0) {
            return Stream.of(1L);
        } else if ((length = ((int) Math.log10(stone) + 1)) % 2 == 0) {
            final long modulus = (long) Math.pow(10, (double) length / 2);
            final long stone2 = stone % modulus;
            final long stone1 = (stone - stone2) / modulus;
            return Stream.of(stone1, stone2);
        } else {
            return Stream.of(stone * 2024L);
        }
    }

    private static List<Long> blink(final int iteration, final List<Long> stones) {
        final List<Long> newStones = new ArrayList<>(stones.size());
        for (long stone : stones) {
            newStones.addAll(blinkStone(stone).toList());
        }
        // System.out.println("blinked " + iteration + " times...");
        return newStones;
    }

    private static List<Long> parseLine(final String line) {
        return Stream.of(line.split(" ")).map(Long::parseLong).toList();
    }

    record StoneBlinks(long stone, int numBlinks) {}
}
