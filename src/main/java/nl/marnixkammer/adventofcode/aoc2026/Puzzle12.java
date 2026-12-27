package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.algo.AStarSearch;
import nl.marnixkammer.adventofcode.algo.BfsSearch;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.function.BiFunction;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;
import static nl.marnixkammer.adventofcode.algo.AStarSearch.findShortestPathDijkstra;
import static nl.marnixkammer.adventofcode.util.Direction.*;
import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle12 {

    private Map<Character, Room> rooms;

    static void main() {
        new Puzzle12().run();
    }

    private void run() {
        final String file = readStringWithLineBreaks("aoc2026/puzzle12_input.txt");
        rooms = splitToStream(file, "\r?\n\r?\n\n?\n").map(Room::parse)
                        .collect(toMap(Room::id, identity(), (v, _) -> v, LinkedHashMap::new));
        log.debug("rooms size: {}", rooms.size());
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        // Precompute the shortest distances between all entrances in all mundane rooms
        final Map<Character, RoomDistances> mundaneRoomDistances = rooms.values().stream()
                .collect(toMap(Room::id, this::calculateMundaneRoomDistances));
        log.trace("mundaneRoomDistances for map T: {}", mundaneRoomDistances.get('T'));

        Map<Character, RoomDistances> recursiveRoomDistances = new LinkedHashMap<>(mundaneRoomDistances);
        for (int i = 1; i <= 9; i++) {
            final Map<Character, RoomDistances> roomDistances = recursiveRoomDistances;
            recursiveRoomDistances = rooms.values().stream()
                    .collect(toMap(Room::id, room -> calculateRecursiveRoomDistances(room, roomDistances)));
            log.trace("distances for map T after {} iterations: {}", i, recursiveRoomDistances.get('T'));
        }
        final RoomDistances finalDistances = recursiveRoomDistances.get('T');
        return finalDistances.distances.get(new RoomConnection(LEFT, RIGHT));
    }

    private RoomDistances calculateMundaneRoomDistances(final Room room) {
        return calculateRoomDistances(room, (src, dest) -> {
            final OptionalInt distance = BfsSearch.findShortestPathLengthBFS(room.mundaneMap(), src, dest);
            return distance.isPresent() ? distance.getAsInt() : Long.MAX_VALUE;
        });
    }

    private RoomDistances calculateRecursiveRoomDistances(final Room room, final Map<Character, RoomDistances> roomDistances) {
        final Map<PositionAndDir, Set<PositionAndDir>> graph = toGraph(room.recursiveMap(), roomDistances);
        return calculateRoomDistances(room, (src, dest) ->
                calculateRecursiveRoomDistance(room, graph, src, dest, roomDistances));
    }

    private RoomDistances calculateRoomDistances(final Room room, final BiFunction<Position, Position, Long> calcShortestPathLengthFunction) {
        final Map<RoomConnection, Long> distances = new HashMap<>();
        final int mapWidth = room.recursiveMap().getNumCols();
        final int halfWayIndex = mapWidth / 2;
        final int endIndex = mapWidth - 1;
        final Position up = new Position(0, halfWayIndex);
        final Position right = new Position(halfWayIndex, endIndex);
        final Position left = new Position(halfWayIndex, 0);
        final Position down = new Position(endIndex, halfWayIndex);
        addRoomDistanceIfPathKnown(UP, RIGHT, distances, calcShortestPathLengthFunction.apply(up, right));
        addRoomDistanceIfPathKnown(RIGHT, DOWN, distances, calcShortestPathLengthFunction.apply(right, down));
        addRoomDistanceIfPathKnown(DOWN, LEFT, distances, calcShortestPathLengthFunction.apply(down, left));
        addRoomDistanceIfPathKnown(LEFT, UP, distances, calcShortestPathLengthFunction.apply(left, up));
        addRoomDistanceIfPathKnown(UP, DOWN, distances, calcShortestPathLengthFunction.apply(up, down));
        addRoomDistanceIfPathKnown(LEFT, RIGHT, distances, calcShortestPathLengthFunction.apply(left, right));
        return new RoomDistances(distances);
    }

    private long calculateRecursiveRoomDistance(final Room room, final Map<PositionAndDir, Set<PositionAndDir>> graph, final Position src, final Position dest, final Map<Character, RoomDistances> roomDistances) {
        final int mapWidth = room.mundaneMap().getNumCols();
        final PositionAndDir startPosAndDir = new PositionAndDir(src, toDir(src, mapWidth));
        final PositionAndDir destPosAndDir = new PositionAndDir(dest, toDir(dest, mapWidth));
        return findShortestPathDijkstra(graph, startPosAndDir, destPosAndDir, (v1, v2) ->
                getEdgeDistance(v1, v2, room.recursiveMap(), roomDistances))
                .map(AStarSearch.ResultPathInfo::getDistance)
                .orElse(Long.MAX_VALUE);
    }

    private long getEdgeDistance(final PositionAndDir pos1, final PositionAndDir pos2, final Matrix<Character> map, final Map<Character, RoomDistances> roomDistances) {
        // From one position port to an adjacent connecting position port, distance cost is only 1
        final boolean samePos = pos1.pos.equals(pos2.pos);
        if (!samePos) {
            if (pos1.dir.invert() == pos2.dir) {
                return 1;
            } else {
                throw new IllegalStateException("Invalid edge: " + pos1 + " -> " + pos2);
            }
        }

        // Within a single position (internal map), look up the distance
        final char c = map.get(pos1.pos);
        final RoomDistances internalNodeDistances = roomDistances.get(c);
        final Direction dir1 = pos1.dir;
        final Direction dir2 = pos2.dir;
        final RoomConnection conn = new RoomConnection(dir1, dir2);
        final Long distance = internalNodeDistances.distances.get(conn);
        if (distance == null) {
            throw new IllegalStateException("No distance found for edge " + pos1 + " -> " + pos2);
        }
        return distance;
    }

    private Direction toDir(final Position pos, final int mapWidth) {
        if (pos.row() == 0) {
            return UP;
        } else if (pos.row() == mapWidth - 1) {
            return DOWN;
        } else if (pos.col() == 0) {
            return LEFT;
        } else if (pos.col() == mapWidth - 1) {
            return RIGHT;
        } else {
            throw new IllegalArgumentException("Invalid position: " + pos);
        }
    }

    private Map<PositionAndDir, Set<PositionAndDir>> toGraph(final Matrix<Character> map, final Map<Character, RoomDistances> internalNodeDistances) {
        final Map<PositionAndDir, Set<PositionAndDir>> graph = new HashMap<>();
        final Map<Position, Character> positions = map.toMap();
        positions.forEach((pos, c) -> {
            final RoomDistances cellDistances = internalNodeDistances.get(c);

            // Add all edges within this cell
            cellDistances.distances.forEach((conn, _) ->
                    graph.computeIfAbsent(new PositionAndDir(pos, conn.d1), _ -> new HashSet<>()).add(new PositionAndDir(pos, conn.d2)));

            // Add edges from this cell to adjacent cells (only if they are able to connect to each other)
            for (Direction dir : Direction.values()) {
                if (cellDistances.doesNotContainDirection(dir)) {
                    continue;
                }
                final Position adjacentPos = pos.move(dir);
                if (!map.exists(adjacentPos)) {
                    continue;
                }
                final Direction adjacentDir = dir.invert();
                final RoomDistances adjacentDistances = internalNodeDistances.get(map.get(adjacentPos));
                if (adjacentDistances.doesNotContainDirection(adjacentDir)) {
                    continue;
                }
                graph.computeIfAbsent(new PositionAndDir(pos, dir), _ -> new HashSet<>()).add(new PositionAndDir(adjacentPos, adjacentDir));
            }
        });
        return graph;
    }

    private void addRoomDistanceIfPathKnown(final Direction d1, final Direction d2, final Map<RoomConnection, Long> distances, final long distance) {
        if (distance > 0 && distance != Long.MAX_VALUE) {
            distances.put(new RoomConnection(d1, d2), distance);
            distances.put(new RoomConnection(d2, d1), distance);
        }
    }

    private record Room(char id, Matrix<Character> recursiveMap, Matrix<Character> mundaneMap) {

        static Room parse(final String linesStr) {
            final List<String> lines = splitToLinesStream(linesStr).toList();
            final String idLine = lines.getFirst();
            final char id = idLine.charAt(6);
            final int mapHeight = (lines.size() - 1) / 2;
            final List<String> recursiveMapLines = lines.subList(1, 1 + mapHeight);
            final List<String> mundaneMapLines = lines.subList(lines.size() - mapHeight, lines.size());
            final Matrix<Character> recursiveMap = readCharMatrixFromLines(recursiveMapLines);
            final Matrix<Character> mundaneMap = readCharMatrixFromLines(mundaneMapLines);
            return new Room(id, recursiveMap, mundaneMap);
        }
    }

    private record RoomDistances(Map<RoomConnection, Long> distances) {
        boolean doesNotContainDirection(final Direction dir) {
            return distances.keySet().stream().noneMatch(conn -> conn.d1 == dir || conn.d2 == dir);
        }
    }

    private record RoomConnection(Direction d1, Direction d2) {
    }

    private record PositionAndDir(Position pos, Direction dir) {
    }
}
