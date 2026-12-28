package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;

import static nl.marnixkammer.adventofcode.util.Direction.*;
import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;

@Log4j2
class Puzzle14 {

    private Matrix<Character> input;

    static void main() {
        new Puzzle14().run();
    }

    private void run() {
        input = readCharMatrix("aoc2023/puzzle14_input.txt");
        log.debug("input size: {}", input.size());
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        tiltInDirection(UP);
        log.trace("After moving rocks north:\n{}", input);
        return calculateTotalLoad();
    }

    private long part2() {
        final long numIterations = 1_000_000_000;
        final SequencedMap<Integer, Long> totalLoadByHash = new LinkedHashMap<>();
        long i = 1;
        for (; i <= numIterations; i++) {
            tiltCycleInAllDirections();
            final long totalLoad = calculateTotalLoad();
            final int hash = input.hashCode();
            if (totalLoadByHash.containsKey(hash)) {
                log.debug("Found cycle after {} iterations", i);
                return calculateTotalLoadAfterFinalIteration(hash, totalLoadByHash, numIterations);
            } else {
                totalLoadByHash.put(hash, totalLoad);
                log.trace("Tilted {} times ({} %), total load {}, hash {}:\n{}", i, (100 * i / numIterations), totalLoad, hash, input);
            }
        }
        return calculateTotalLoad();
    }

    private long calculateTotalLoadAfterFinalIteration(final int h, final SequencedMap<Integer, Long> totalLoadByHash, final long numIterations) {
        // Calculate the number of iterations that came before the cycle: the number of entries before key H --> P (example: 2)
        final List<Integer> hashes = List.copyOf(totalLoadByHash.sequencedKeySet());
        final int p = hashes.indexOf(h);

        // Calculate cycle length: the number of entries in the map from the H key until the last --> iterations - P = C (example: 7)
        final int c = hashes.size() - p;

        // Calculate remaining iterations to do: R = numIterations - P - C (example: 1_000_000_000 - 2 - 7 = 999_999_991)
        final long r = numIterations - p - c;

        // Index of key k where we'd end up after the final iteration: P + (R % C) - 1 (example: 2 + 4 - 1 = 5)
        final int k = p + (int) (r % c) - 1;

        // Look up the value for that key --> the total load after final iteration
        final long finalLoad = totalLoadByHash.get(hashes.get(k));
        log.debug("P = {}, C = {}, R = {}, K = {}, final load: {}", p, c, r, k, finalLoad);
        return finalLoad;
    }

    private void tiltCycleInAllDirections() {
        tiltInDirection(UP);
        tiltInDirection(LEFT);
        tiltInDirection(DOWN);
        tiltInDirection(RIGHT);
    }

    private void tiltInDirection(final Direction direction) {
        // Move all rocks as far into the given direction as possible, until no rock can be moved anymore
        final SequencedSet<Position> rocksToVisit = new LinkedHashSet<>(input.findPositions(c -> c == 'O').toList());
        while (!rocksToVisit.isEmpty()) {
            moveAndAddRocksToRevisit(rocksToVisit.removeFirst(), direction, rocksToVisit);
        }
    }

    private void moveAndAddRocksToRevisit(final Position rock, final Direction direction, final SequencedSet<Position> rocks) {
        final Position newPos = rock.move(direction);
        if (!input.exists(newPos) || input.get(newPos) != '.') {
            return;
        }
        input.set(newPos, 'O');
        input.set(rock, '.');
        rocks.addLast(newPos);
        final Position affectedPos = rock.move(direction.invert());
        if (input.exists(affectedPos) && input.get(affectedPos) == 'O') {
            rocks.addLast(affectedPos);
        }
    }

    private long calculateTotalLoad() {
        return input.findPositions(c -> c == 'O')
                .mapToLong(position -> input.getNumRows() - position.row())
                .sum();
    }
}
