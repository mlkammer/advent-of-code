package nl.marnixkammer.adventofcode.algo;

import lombok.experimental.UtilityClass;
import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.algo.GraphUtil.buildPath;

@Log4j2
@UtilityClass
public class BfsSearch {

    public static OptionalInt findShortestPathLengthBFS(final Matrix<Character> map, final Position src, final Position dest) {
        final int distance = calculateAllDistancesTo(map, dest).get(src);
        return distance < Integer.MAX_VALUE ? OptionalInt.of(distance) : OptionalInt.empty();
    }

    public static Map<Position, Integer> calculateAllDistancesTo(final Matrix<Character> map, final Position dest) {
        // Initial distances to all non-walls: max value, except the destination position (which has distance 0)
        final Map<Position, Integer> distances = new HashMap<>();
        map.findPositions(cell -> cell != '#').forEach(pos -> distances.put(pos, Integer.MAX_VALUE));
        distances.put(dest, 0);

        // Using BFS to visit everything, starting at the destination and updating distances as we go
        final SequencedSet<Position> unvisited = new LinkedHashSet<>();
        final Set<Position> visited = new HashSet<>();
        unvisited.add(dest);
        while (!unvisited.isEmpty()) {
            final Position current = unvisited.removeFirst();
            final int currentDistance = distances.get(current);
            for (final Direction direction : Direction.values()) {
                final Position next = current.move(direction);
                if (visited.contains(next)) {
                    continue;
                }
                final int nextDistance = currentDistance + 1;
                if (map.exists(next) && map.get(next) != '#') {
                    distances.computeIfPresent(next, (_, dist) -> Math.min(dist, nextDistance));
                    unvisited.add(next);
                }
            }
            visited.add(current);
        }
        return distances;
    }

    public static List<Position> findShortestPathBFS(final Matrix<Character> map, final Position src, final Position dest) {
        final Function<Position, Set<Position>> getNeighbors = pos -> Arrays.stream(Direction.values())
                .map(pos::move)
                .filter(next -> map.exists(next) && map.get(next) != '#')
                .collect(toSet());
        final Map<Position, Set<Position>> graph = map.findPositions(cell -> cell != '#')
                .collect(toMap(pos -> pos, getNeighbors));
        return findShortestPathBFS(graph, src, dest);
    }

    public static <T> List<T> findShortestPathBFS(final Map<T, Set<T>> graph, final T src, final T dest) {
        if (src.equals(dest)) {
            return List.of(src);
        }

        final Queue<T> queue = new LinkedList<>();
        final Set<T> visited = new HashSet<>();
        final Map<T, Set<T>> predecessors = new HashMap<>();
        queue.add(src);
        visited.add(src);

        while (!queue.isEmpty()) {
            final T current = queue.remove();
            for (final T adjacent : graph.getOrDefault(current, Set.of())) {
                if (visited.contains(adjacent)) {
                    continue;
                }

                visited.add(adjacent);
                predecessors.computeIfAbsent(adjacent, _ -> new HashSet<>()).add(current);
                if (adjacent.equals(dest)) {
                    final List<T> path = buildPath(src, dest, predecessors);
                    log.trace("shortest path from {}->{} (length {}): {}", src, dest, path.size(), path);
                    return path;
                }
                queue.add(adjacent);
            }
        }
        throw new IllegalStateException("No path found from %s to %s".formatted(src, dest));
    }

    public static <T> List<List<T>> findAllPathsBFS(final Map<T, Set<T>> graph, final T src, final T dest) {
        final List<List<T>> allPaths = new ArrayList<>();
        final Queue<PathState<T>> queue = new LinkedList<>();
        final List<T> initialPath = new ArrayList<>();
        initialPath.add(src);
        queue.add(new PathState<>(src, initialPath, Set.of(src)));

        while (!queue.isEmpty()) {
            final PathState<T> state = queue.remove();
            if (state.current().equals(dest)) {
                allPaths.add(List.copyOf(state.path()));
                continue;
            }

            for (final T adjacent : graph.getOrDefault(state.current(), Set.of())) {
                if (state.visited().contains(adjacent)) { // Cycles are checked per path, not globally
                    continue;
                }

                final List<T> newPath = new ArrayList<>(state.path());
                newPath.add(adjacent);
                final Set<T> newVisited = new HashSet<>(state.visited());
                newVisited.add(adjacent);
                queue.add(new PathState<>(adjacent, newPath, newVisited));
            }
        }
        log.trace("all {} paths from {}->{}: {}", allPaths.size(), src, dest, allPaths);
        return allPaths;
    }

    private record PathState<T>(T current, List<T> path, Set<T> visited) {
    }
}
