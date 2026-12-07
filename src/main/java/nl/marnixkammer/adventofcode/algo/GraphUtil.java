package nl.marnixkammer.adventofcode.algo;

import lombok.experimental.UtilityClass;
import lombok.extern.log4j.Log4j2;

import java.util.*;

@Log4j2
@UtilityClass
public class GraphUtil {

    public static <T> long countAllPathsInDAG(final Map<T, Set<T>> graph, final T src, final T dest) {
        // Build topological sort first
        final List<T> topo = getTopologicalSortForDAG(graph);

        // Traverse nodes in reverse topological order
        final Map<T, Long> dp = new HashMap<>();
        dp.put(dest, 1L);
        for (int i = topo.size() - 1; i >= 0; i--) {
            final T node = topo.get(i);
            long count = 0;
            for (final T adj : graph.getOrDefault(node, Set.of())) {
                count += dp.getOrDefault(adj, 0L);
            }
            dp.putIfAbsent(node, count);
        }
        final long numPaths = dp.getOrDefault(src, 0L);
        log.debug("number of paths from {}->{}: {}", src, dest, numPaths);
        return numPaths;
    }

    public static <T> List<T> getTopologicalSortForDAG(final Map<T, Set<T>> graph) {
        // 1. Build inDegreeByNode map
        final Map<T, Integer> inDegreeByNode = new HashMap<>();
        for (T node : graph.keySet()) {
            inDegreeByNode.putIfAbsent(node, 0);
            for (T adj : graph.get(node)) {
                inDegreeByNode.put(adj, inDegreeByNode.getOrDefault(adj, 0) + 1);
            }
        }

        // 2. Kahn's algorithm for topological sort: start with all source nodes in the queue
        final Queue<T> queue = new LinkedList<>();
        for (final Map.Entry<T, Integer> e : inDegreeByNode.entrySet()) {
            if (e.getValue() == 0) {
                queue.add(e.getKey());
            }
        }

        // Explore all nodes in the queue one by one, adding nodes to the queue once all edges towards them are visited
        final List<T> topologicalSort = new ArrayList<>();
        while (!queue.isEmpty()) {
            final T node = queue.poll();
            topologicalSort.add(node);
            for (final T adj : graph.getOrDefault(node, Set.of())) {
                inDegreeByNode.put(adj, inDegreeByNode.get(adj) - 1);
                if (inDegreeByNode.get(adj) == 0) {
                    queue.add(adj);
                }
            }
        }
        log.debug("topological sort (length {}): {}", topologicalSort.size(), topologicalSort);
        return topologicalSort;
    }

    public static <T> List<T> findShortestPathBFS(final Map<T, Set<T>> graph, final T src, final T dest) {
        final Queue<List<T>> queue = new LinkedList<>();
        final List<T> initial = new ArrayList<>();
        initial.add(src);
        queue.add(initial);
        while (!queue.isEmpty()) {
            final List<T> path = queue.poll();
            final T current = path.getLast();
            if (current.equals(dest)) {
                log.debug("shortest path from {}->{} (length {}): {}", src, dest, path.size(), path);
                return path;
            }
            exploreAdjacentNodes(graph, current, path, queue);
        }
        throw new IllegalStateException("No path found from %s to %s".formatted(src, dest));
    }

    public static <T> List<List<T>> findAllPathsBFS(final Map<T, Set<T>> graph, final T src, final T dest) {
        final List<List<T>> allPaths = new ArrayList<>();
        final Queue<List<T>> queue = new LinkedList<>();
        final List<T> initial = new ArrayList<>();
        initial.add(src);
        queue.add(initial);
        while (!queue.isEmpty()) {
            final List<T> path = queue.poll();
            final T current = path.getLast();
            if (current.equals(dest)) {
                allPaths.add(path);
                continue; // No need to expand further
            }
            exploreAdjacentNodes(graph, current, path, queue);
        }
        log.debug("all {} paths from {}->{}: {}", allPaths.size(), src, dest, allPaths);
        return allPaths;
    }

    private static <T> void exploreAdjacentNodes(final Map<T, Set<T>> graph, final T current, final List<T> path, final Queue<List<T>> queue) {
        // If there are no outgoing edges, there's nothing to explore further for this vertex
        final Set<T> adjacentVertices = graph.get(current);
        if (adjacentVertices == null) {
            return;
        }

        // Explore all adjacent vertices
        for (final T adjacent : adjacentVertices) {
            if (!path.contains(adjacent)) { // path-local cycle check
                final List<T> newPath = new ArrayList<>(path);
                newPath.add(adjacent);
                queue.add(newPath);
            }
        }
    }
}
