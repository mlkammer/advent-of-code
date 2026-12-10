package nl.marnixkammer.adventofcode.algo;

import lombok.experimental.UtilityClass;
import lombok.extern.log4j.Log4j2;

import java.util.*;

import static nl.marnixkammer.adventofcode.algo.GraphUtil.buildPath;

@Log4j2
@UtilityClass
public class BfsSearch {

    public static <T> List<T> findShortestPathBFS(final Map<T, Set<T>> graph, final T src, final T dest) {
        if (src.equals(dest)) {
            return List.of(src);
        }

        final Queue<T> queue = new LinkedList<>();
        final Set<T> visited = new HashSet<>();
        final Map<T, T> predecessors = new HashMap<>();
        queue.add(src);
        visited.add(src);

        while (!queue.isEmpty()) {
            final T current = queue.remove();
            for (final T adjacent : graph.getOrDefault(current, Set.of())) {
                if (visited.contains(adjacent)) {
                    continue;
                }

                visited.add(adjacent);
                predecessors.put(adjacent, current);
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
