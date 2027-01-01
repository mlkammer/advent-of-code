package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.algo.AStarSearch;
import nl.marnixkammer.adventofcode.algo.BfsSearch;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle10 {

    private List<List<Matrix<Character>>> regions;

    static void main() {
        new Puzzle10().run();
    }

    private void run() {
        regions = readParagraphsStream("aoc2026/puzzle10_input.txt").map(this::parseParagraph).toList();
        log.debug("regions (size {})", regions.size());
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return regions.stream().mapToLong(this::calculateRegionCosts)
                .reduce(1, (c1, c2) -> c1 * c2);
    }

    private long part2() {
        return regions.stream().mapToLong(this::calculateRegionCostsUsingBroadcastMode)
                .reduce(1, (c1, c2) -> c1 * c2);
    }

    private int calculateRegionCosts(final List<Matrix<Character>> region) {
        final int sum = region.stream().mapToInt(this::calculateNumNeededMoves).sum();
        log.debug("Region costs: {}", sum);
        return sum;
    }

    private int calculateNumNeededMoves(final Matrix<Character> map) {
        final Position start = map.findPosition(cell -> cell == '@').orElseThrow();
        final Position destination = map.findPosition(cell -> cell == 'S').orElseThrow();
        final int distance = BfsSearch.findShortestPathLengthBFS(map, start, destination).orElseThrow();
        log.trace("distance from precomputed BFS: {}", distance);
        return distance;
    }

    private long calculateRegionCostsUsingBroadcastMode(final List<Matrix<Character>> region) {
        final List<Position> starts = region.stream().map(map -> map.findPosition(cell -> cell == '@').orElseThrow()).toList();
        final List<Position> destinations = region.stream().map(map -> map.findPosition(cell -> cell == 'S').orElseThrow()).toList();

        // Precompute distance matrix per map using BFS
        final List<Map<Position, Integer>> destinationDistances = IntStream.range(0, region.size())
                .mapToObj(i -> BfsSearch.calculateAllDistancesTo(region.get(i), destinations.get(i)))
                .toList();

        // Initialize an A* search algorithm, specifying how to find neighbors and how to calculate heuristic function
        final AStarSearch<List<Position>> search = new AStarSearch<>(
                positions -> generateNextPositions(positions, region),
                positions -> estimateRemainingDistance(positions, destinationDistances));
        return search.findShortestDistance(starts, destinations).orElseThrow();
    }

    private int estimateRemainingDistance(final List<Position> positions, final List<Map<Position, Integer>> destinationDistances) {
        int result = 0;
        for (int i = 0; i < positions.size(); i++) {
            final Integer distance = destinationDistances.get(i).get(positions.get(i));
            if (distance == null) {
                return Integer.MAX_VALUE;
            }
            result = Math.max(result, distance);
        }
        return result;
    }

    private Stream<List<Position>> generateNextPositions(final List<Position> positions, final List<Matrix<Character>> region) {
        return Stream.of(Direction.values())
                .map(direction -> move(positions, direction, region));
    }

    private List<Position> move(final List<Position> positions, final Direction direction, final List<Matrix<Character>> region) {
        final List<Position> moved = new ArrayList<>();
        boolean movedAny = false;
        for (int i = 0; i < positions.size(); i++) {
            final Matrix<Character> map = region.get(i);
            final Position pos = positions.get(i);
            final Position next = pos.move(direction);
            if (map.exists(next) && map.get(next) != '#') {
                moved.add(next);
                movedAny = true;
            } else {
                moved.add(pos);
            }
        }
        return movedAny ? moved : positions;
    }

    private List<Matrix<Character>> parseParagraph(final String paragraph) {
        final List<String> lines = splitToLinesStream(paragraph).toList();
        final String robotLine = lines.get(1);
        final int[] robotPositions = IntStream.range(0, robotLine.length()).filter(i -> robotLine.charAt(i) == '@').toArray();

        final List<Matrix<Character>> maps = new ArrayList<>();
        for (int i = 0; i < robotPositions.length; i++) {
            final int robotPosition = robotPositions[i];
            final int width = (i + 1 < robotPositions.length ? robotPositions[i + 1] : robotLine.length()) - robotPosition + 1;
            final List<String> mapLines = new ArrayList<>();
            for (final String line : lines) {
                mapLines.add(line.substring(robotPosition - 1, robotPosition + width - 1));
            }
            maps.add(readCharMatrixFromLines(mapLines));
        }
        return maps;
    }
}
