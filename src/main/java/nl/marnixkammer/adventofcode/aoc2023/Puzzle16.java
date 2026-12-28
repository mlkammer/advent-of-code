package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.util.function.Function.identity;
import static nl.marnixkammer.adventofcode.util.Direction.*;
import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;

@Log4j2
class Puzzle16 {

    private Matrix<Character> layout;

    static void main() {
        new Puzzle16().run();
    }

    private void run() {
        layout = readCharMatrix("aoc2023/puzzle16_input.txt");
        log.debug("layout size: {}", layout.size());
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        final BeamPos start = new BeamPos(new Position(0, -1), RIGHT);
        return calculateNumEnergizedTiles(start);
    }

    private long part2() {
        return getAllPossibleStartingBeamPositions()
                .mapToLong(this::calculateNumEnergizedTiles)
                .max().orElseThrow();
    }

    private Stream<BeamPos> getAllPossibleStartingBeamPositions() {
        final Stream<BeamPos> fromNorth = IntStream.range(0, layout.getNumCols()).mapToObj(col ->
                new BeamPos(new Position(-1, col), DOWN));
        final Stream<BeamPos> fromEast = IntStream.range(0, layout.getNumRows()).mapToObj(row ->
                new BeamPos(new Position(row, layout.getNumCols()), LEFT));
        final Stream<BeamPos> fromSouth = IntStream.range(0, layout.getNumCols()).mapToObj(col ->
                new BeamPos(new Position(layout.getNumRows(), col), UP));
        final Stream<BeamPos> fromWest = IntStream.range(0, layout.getNumRows()).mapToObj(row ->
                new BeamPos(new Position(row, -1), RIGHT));
        return Stream.of(fromNorth, fromEast, fromSouth, fromWest).flatMap(identity());
    }

    private long calculateNumEnergizedTiles(final BeamPos start) {
        // Keep a list of beam heads, starting with only 1 beam
        final Matrix<Set<Direction>> beams = new Matrix<>(layout.getNumRows(), layout.getNumCols(), null);
        final SequencedSet<BeamPos> beamHeads = new LinkedHashSet<>();
        beamHeads.add(start);

        // Keep sending beams further if they did not already energize tiles, until no more beam heads are active anymore
        while (!beamHeads.isEmpty()) {
            final BeamPos current = beamHeads.removeFirst();
            final Position nextPos = current.position.move(current.direction);
            if (!layout.exists(nextPos)) {
                continue;
            }
            final Set<Direction> beamsAtPos = beams.get(nextPos);
            if (beamsAtPos == null) {
                beams.set(nextPos, EnumSet.of(current.direction));
                determineNewBeamsGoingInto(current.direction, nextPos).forEach(beamHeads::add);
            } else {
                if (beamsAtPos.add(current.direction)) {
                    determineNewBeamsGoingInto(current.direction, nextPos).forEach(beamHeads::add);
                }
            }
        }

        // Count the number of tiles that are energized by at least one beam
        return beams.findPositions(Objects::nonNull).count();
    }

    private Stream<BeamPos> determineNewBeamsGoingInto(final Direction direction, final Position intoPos) {
        final char intoChar = layout.get(intoPos);
        final Stream<Direction> newDirections = switch (direction) {
            case RIGHT -> determineNewDirectionsRightInto(intoChar);
            case DOWN -> determineNewDirectionsDownInto(intoChar);
            case LEFT -> determineNewDirectionsLeftInto(intoChar);
            case UP -> determineNewDirectionsUpInto(intoChar);
        };
        return newDirections.map(newDirection -> new BeamPos(intoPos, newDirection));
    }

    private Stream<Direction> determineNewDirectionsRightInto(final char intoChar) {
        return switch (intoChar) {
            case '|' -> Stream.of(UP, DOWN);
            case '/' -> Stream.of(UP);
            case '\\' -> Stream.of(DOWN);
            default -> Stream.of(RIGHT);
        };
    }

    private Stream<Direction> determineNewDirectionsDownInto(final char intoChar) {
        return switch (intoChar) {
            case '-' -> Stream.of(LEFT, RIGHT);
            case '/' -> Stream.of(LEFT);
            case '\\' -> Stream.of(RIGHT);
            default -> Stream.of(DOWN);
        };
    }

    private Stream<Direction> determineNewDirectionsLeftInto(final char intoChar) {
        return switch (intoChar) {
            case '|' -> Stream.of(UP, DOWN);
            case '/' -> Stream.of(DOWN);
            case '\\' -> Stream.of(UP);
            default -> Stream.of(LEFT);
        };
    }

    private Stream<Direction> determineNewDirectionsUpInto(final char intoChar) {
        return switch (intoChar) {
            case '-' -> Stream.of(LEFT, RIGHT);
            case '/' -> Stream.of(RIGHT);
            case '\\' -> Stream.of(LEFT);
            default -> Stream.of(UP);
        };
    }

    private record BeamPos(Position position, Direction direction) {
    }
}
