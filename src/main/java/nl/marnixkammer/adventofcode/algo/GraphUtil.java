package nl.marnixkammer.adventofcode.algo;

import lombok.experimental.UtilityClass;
import lombok.extern.log4j.Log4j2;

import java.util.*;

import static java.util.Comparator.comparing;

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
        log.trace("number of paths from {}->{}: {}", src, dest, numPaths);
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
        log.trace("topological sort (length {}): {}", topologicalSort.size(), topologicalSort);
        return topologicalSort;
    }

    public static Set<String> findLargestClique(final Map<String, Set<String>> undirectedGraph) {
        return findAllCliques(undirectedGraph).stream().max(comparing(Set::size)).orElseThrow();
    }

    public static Set<Set<String>> findAllCliques(final Map<String, Set<String>> undirectedGraph) {
        return findCliques(undirectedGraph, new HashSet<>(), new HashSet<>(undirectedGraph.keySet()), new HashSet<>());
    }

    private static Set<Set<String>> findCliques(final Map<String, Set<String>> undirectedGraph, final Set<String> r, final Set<String> p, final Set<String> x) {
        // Note: Bron-Kerbosch algorithm
        final Set<Set<String> > cliques = new HashSet<>();
        if (p.isEmpty() && x.isEmpty()) {
            cliques.add(r);
        }
        while (!p.isEmpty()) {
            final String v = p.iterator().next();
            final Set<String> newR = new HashSet<>(r);
            newR.add(v);
            final Set<String> newP = new HashSet<>(p);
            newP.retainAll(undirectedGraph.get(v));
            final Set<String> newX = new HashSet<>(x);
            newX.retainAll(undirectedGraph.get(v));
            cliques.addAll(findCliques(undirectedGraph, newR, newP, newX));
            p.remove(v);
            x.add(v);
        }
        return cliques;
    }

    static <V> List<V> buildPath(final V start, final V destination, final Map<V, V> predecessors) {
        final SequencedSet<V> path = new LinkedHashSet<>();
        path.add(destination);
        V current = destination;
        while (!current.equals(start)) {
            final V predecessor = predecessors.get(current);
            if (predecessor == null) {
                throw new IllegalStateException("Node has no predecessor: " + current);
            }
            current = predecessor;
            path.addFirst(current);
        }
        return List.copyOf(path);
    }
}
