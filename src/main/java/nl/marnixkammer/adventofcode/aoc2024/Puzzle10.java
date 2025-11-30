package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static nl.marnixkammer.adventofcode.util.Util.readIntMatrix;

@Log4j2
class Puzzle10 {
    private static final Matrix<Integer> HEIGHT_MAP = readIntMatrix("aoc2024/puzzle10_input.txt");

    public static void main(final String... args) {
        System.out.println("heightMap: " + HEIGHT_MAP);
        final Puzzle10 puzzle = new Puzzle10();
        final long result1 = puzzle.calc1();
        System.out.println("result1: " + result1);
        final long result2 = puzzle.calc2();
        System.out.println("result2: " + result2);
    }

    private long calc1() {
        final List<Position> trailheads = trailheads();
        System.out.println("trailheads: " + trailheads);
        return trailheads.stream()
                .mapToLong(trailhead -> getReachableTops(-1, trailhead).distinct().count())
                .sum();
    }

    private long calc2() {
        final List<Position> trailheads = trailheads();
        System.out.println("trailheads: " + trailheads);
        return trailheads.stream()
                .mapToLong(trailhead -> {
                    final long rating = countPathsToTops(-1, trailhead);
                    System.out.println("trailhead: " + trailhead + ", rating: " + rating);
                    return rating;
                })
                .sum();
    }

    private Stream<Position> getReachableTops(final int previousValue, final Position cell) {
        if (!HEIGHT_MAP.exists(cell)) {
            return Stream.empty();
        }
        final int value = HEIGHT_MAP.get(cell);
        if (value != previousValue + 1) {
            return Stream.empty();
        }
        if (value == 9) {
            return Stream.of(cell);
        }
        return Stream.of(Direction.values())
                .flatMap(dir -> getReachableTops(value, cell.move(dir)));
    }

    private long countPathsToTops(final int previousValue, final Position cell) {
        if (!HEIGHT_MAP.exists(cell)) {
            return 0;
        }
        final int value = HEIGHT_MAP.get(cell);
        if (value != previousValue + 1) {
            return 0;
        }
        if (value == 9) {
            return 1;
        }
        return Stream.of(Direction.values())
                .mapToLong(dir -> countPathsToTops(value, cell.move(dir)))
                .sum();
    }

    private List<Position> trailheads() {
        final List<Position> trailheads = new ArrayList<>();
        HEIGHT_MAP.toMap().forEach((position, value) -> {
            if (value == 0) {
                trailheads.add(position);
            }
        });
        return trailheads;
    }
}
