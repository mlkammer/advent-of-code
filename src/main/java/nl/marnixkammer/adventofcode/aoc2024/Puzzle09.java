package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static java.lang.Integer.parseInt;
import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.util.Util.readString;

@Log4j2
class Puzzle09 {

    private static final String input = readString("aoc2024/puzzle09_input.txt");

    public static void main(final String... args) {
        new Puzzle09().solve();
    }

    private void solve() {
        final List<Integer> blocks1 = calculateBlocks(input);
        log.trace("blocks: {}", blocks1);
        final long result1 = calc1(blocks1);
        log.info("result1: {}", result1);

        final List<Integer> blocks2 = calculateBlocks(input);
        final long result2 = calc2(blocks2);
        log.info("result2: {}", result2);
    }

    private long calc1(final List<Integer> blocks) {
        final List<Integer> compacted = compactBlocks(blocks);
        log.trace("compacted: {}", blocksToString(compacted));
        return calculateCheckSum(compacted);
    }

    private long calc2(final List<Integer> blocks) {
        final List<Integer> compacted = compactWholeBlocks(blocks);
        log.trace("compacted whole blocks: {}", blocksToString(compacted));
        return calculateCheckSum(compacted);
    }

    private List<Integer> compactWholeBlocks(final List<Integer> blocks) {
        int freeIndex = blocks.indexOf(null);
        int lastId = blocks.getLast();
        while (lastId > 0) {
            final int startingIndex = blocks.indexOf(lastId);
            final int length = blocks.lastIndexOf(lastId) + 1 - startingIndex;
            final int freeBlockIndex = findFreeBlockIndex(blocks, freeIndex, length);
            if (freeBlockIndex < startingIndex && freeBlockIndex < blocks.size()) {
                fillInBlock(blocks, freeBlockIndex, lastId, length);
                emptyBlock(blocks, startingIndex, length);
            }
            lastId--;
        }
        return blocks;
    }

    private void emptyBlock(final List<Integer> blocks, final int startingIndex, final int length) {
        fillInBlock(blocks, startingIndex, null, length);
    }

    private void fillInBlock(final List<Integer> blocks, final int startingIndex, final Integer id, final int length) {
        for (int i = startingIndex; i < startingIndex + length; i++) {
            blocks.set(i, id);
        }
    }

    private List<Integer> compactBlocks(final List<Integer> blocks) {
        int freeIndex = blocks.indexOf(null);
        while (freeIndex < blocks.size()) {
            final Integer lastId = blocks.removeLast();
            if (lastId != null) {
                blocks.set(freeIndex, lastId);
                freeIndex = findFreeIndex(blocks, freeIndex);
            }
        }
        return blocks;
    }

    private static long calculateCheckSum(final List<Integer> compacted) {
        return IntStream.range(0, compacted.size())
                .mapToLong(i -> compacted.get(i) != null ? (long) i * compacted.get(i) : 0L)
                .sum();
    }

    private int findFreeIndex(final List<Integer> blocks, final int freeIndex) {
        for (int i = freeIndex + 1; i < blocks.size(); i++) {
            if (blocks.get(i) == null) {
                return i;
            }
        }
        return blocks.size();
    }

    private int findFreeBlockIndex(final List<Integer> blocks, final int freeIndex, final int requiredLength) {
        int count = 0;
        for (int i = freeIndex; i < blocks.size(); i++) {
            if (blocks.get(i) == null) {
                count++;
                if (count >= requiredLength) {
                    return i + 1 - count;
                }
            } else {
                count = 0;
            }
        }
        return blocks.size();
    }

    private List<Integer> calculateBlocks(final String input) {
        final List<Integer> blocks = new ArrayList<>();
        boolean isBlock = true;
        for (int i = 0; i < input.length(); i++) {
            final int length = parseInt(input.charAt(i) + "");
            final Integer fileId = isBlock ? i / 2 : null;
            for (int j = 0; j < length; j++) {
                blocks.add(fileId);
            }
            isBlock = !isBlock;
        }
        return blocks;
    }

    private String blocksToString(final List<Integer> compacted) {
        return compacted.stream()
                .map(b -> b != null ? b + "" : ".")
                .collect(joining());
    }
}
