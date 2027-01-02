package nl.marnixkammer.adventofcode.algo;

import lombok.experimental.UtilityClass;
import lombok.extern.log4j.Log4j2;

import java.util.*;

import static java.util.Collections.emptySet;
import static java.util.Collections.unmodifiableList;
import static java.util.Comparator.comparing;

@Log4j2
@UtilityClass
public class GraphUtil {

    /**
     * Determines whether the given directed graph contains a cycle (including self-loops).
     * Uses an iterative DFS to avoid stack overflows on large graphs.
     */
    public static <T> boolean hasCycle(final Map<T, Set<T>> graph) {
        final Set<T> finished = new HashSet<>();
        final Set<T> onPath = new HashSet<>();

        for (final T start : graph.keySet()) {
            if (finished.contains(start)) {
                continue;
            }
            final Deque<Map.Entry<T, Iterator<T>>> stack = new ArrayDeque<>();
            stack.push(Map.entry(start, graph.getOrDefault(start, Set.of()).iterator()));
            onPath.add(start);

            while (!stack.isEmpty()) {
                final Map.Entry<T, Iterator<T>> top = stack.peek();
                final Iterator<T> neighbors = top.getValue();
                if (neighbors.hasNext()) {
                    final T adj = neighbors.next();
                    if (onPath.contains(adj)) {
                        // Back edge to a node on the current DFS path: cycle found
                        return true;
                    }
                    if (!finished.contains(adj)) {
                        onPath.add(adj);
                        stack.push(Map.entry(adj, graph.getOrDefault(adj, Set.of()).iterator()));
                    }
                } else {
                    stack.pop();
                    onPath.remove(top.getKey());
                    finished.add(top.getKey());
                }
            }
        }
        return false;
    }

    public static <T> boolean isTree(final Map<T, Set<T>> graph) {
        try {
            getTreeRoot(graph);
            return true;
        } catch (final IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Determines whether the given directed graph is a rooted tree: exactly one root (in-degree 0),
     * every other node has in-degree 1, and all nodes are reachable from the root.
     * These conditions together imply the graph is acyclic. An empty graph is not considered a tree.
     * Then returns the tree root if this graph was actually a tree, otherwise throws an IllegalArgumentException.
     */
    public static <T> T getTreeRoot(final Map<T, Set<T>> graph) {
        if (graph.isEmpty()) {
            throw new IllegalArgumentException("Graph is empty");
        }

        // 1. Compute in-degrees for all nodes (including nodes that only appear as neighbors)
        final Map<T, Integer> inDegreeByNode = calculateInDegreeByNode(graph);

        // 2. Exactly one root, all other nodes have exactly one parent
        T root = null;
        for (final Map.Entry<T, Integer> e : inDegreeByNode.entrySet()) {
            final int inDegree = e.getValue();
            if (inDegree == 0) {
                if (root != null) {
                    throw new IllegalArgumentException("Graph is not a tree: multiple roots, at least: " + root + ", " + e.getKey());
                }
                root = e.getKey();
            } else if (inDegree > 1) {
                throw new IllegalArgumentException("Graph is not a tree: node has multiple (" + inDegree + ") parents: " + e.getKey());
            }
        }
        if (root == null) {
            throw new IllegalArgumentException("Graph is not a tree: no root found, so there must be a cycle");
        }

        // 3. All nodes must be reachable from the root
        final Set<T> visited = new HashSet<>();
        final Deque<T> queue = new ArrayDeque<>();
        queue.add(root);
        visited.add(root);
        while (!queue.isEmpty()) {
            final T node = queue.poll();
            for (final T adj : graph.getOrDefault(node, emptySet())) {
                if (visited.add(adj)) {
                    queue.add(adj);
                }
            }
        }

        if (visited.size() != inDegreeByNode.size()) {
            throw new IllegalArgumentException("Graph is not a tree: not all nodes reachable from root");
        }
        return root;
    }

    public static <T> long countAllPathsInDAG(final Map<T, Set<T>> graph, final T src, final T dest) {
        // Build topological sort first
        final List<T> topo = getTopologicalSortForDAG(graph);

        // Traverse nodes in reverse topological order
        final Map<T, Long> dp = new HashMap<>();
        dp.put(dest, 1L);
        for (int i = topo.size() - 1; i >= 0; i--) {
            final T node = topo.get(i);
            long count = 0;
            for (final T adj : graph.getOrDefault(node, emptySet())) {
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
        final Map<T, Integer> inDegreeByNode = calculateInDegreeByNode(graph);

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
            for (final T adj : graph.getOrDefault(node, emptySet())) {
                inDegreeByNode.put(adj, inDegreeByNode.get(adj) - 1);
                if (inDegreeByNode.get(adj) == 0) {
                    queue.add(adj);
                }
            }
        }
        if (topologicalSort.size() != inDegreeByNode.size()) {
            throw new IllegalStateException("Graph contains a cycle");
        }
        log.trace("topological sort (length {}): {}", topologicalSort.size(), topologicalSort);
        return topologicalSort;
    }

    private static <T> Map<T, Integer> calculateInDegreeByNode(final Map<T, Set<T>> graph) {
        final Map<T, Integer> inDegreeByNode = new HashMap<>();
        for (T node : graph.keySet()) {
            inDegreeByNode.putIfAbsent(node, 0);
            for (T adj : graph.get(node)) {
                inDegreeByNode.put(adj, inDegreeByNode.getOrDefault(adj, 0) + 1);
            }
        }
        return inDegreeByNode;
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

    static <V> List<V> buildPath(final V start, final V destination, final Map<V, Set<V>> predecessors) {
        final SequencedSet<V> path = new LinkedHashSet<>();
        path.add(destination);
        V current = destination;
        while (!current.equals(start)) {
            final Set<V> preds = predecessors.get(current);
            if (preds == null || preds.isEmpty()) {
                throw new IllegalStateException("Node has no predecessor: " + current);
            }
            current = preds.iterator().next();
            path.addFirst(current);
        }
        return List.copyOf(path);
    }

    static <V> List<List<V>> buildAllPaths(final V start, final V destination, final Map<V, Set<V>> predecessors) {
        if (destination.equals(start)) {
            return List.of(List.of(start));
        }
        final Set<V> preds = predecessors.get(destination);
        if (preds == null || preds.isEmpty()) {
            return List.of();
        }
        final List<List<V>> result = new ArrayList<>();
        for (final V pred : preds) {
            for (final List<V> path : buildAllPaths(start, pred, predecessors)) {
                final List<V> extended = new ArrayList<>(path);
                extended.add(destination);
                result.add(unmodifiableList(extended));
            }
        }
        return unmodifiableList(result);
    }
}
