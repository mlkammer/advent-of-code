package nl.marnixkammer.adventofcode.algo;

import lombok.AllArgsConstructor;
import lombok.Value;
import lombok.extern.log4j.Log4j2;

import java.util.*;
import java.util.function.Function;
import java.util.function.ToIntBiFunction;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

import static java.util.Comparator.comparingInt;
import static nl.marnixkammer.adventofcode.algo.GraphUtil.buildPath;

@Value
@AllArgsConstructor
@Log4j2
public class AStarSearch<V> {

    Function<V, Stream<V>> getNeighborsFunction;
    ToIntBiFunction<V, V> distanceFunction;
    ToIntFunction<V> heuristicFunction;

    /**
     * Special case where no heuristic function is used (always 0), therefore prioritizing only by known distance so
     * far. This is effectively Dijkstra's shortest path algorithm.
     */
    AStarSearch(final Function<V, Stream<V>> getNeighborsFunction, final ToIntBiFunction<V, V> distanceFunction) {
        this(getNeighborsFunction, distanceFunction, _ -> 0);
    }

    public AStarSearch(final Function<V, Stream<V>> getNeighborsFunction, final ToIntFunction<V> heuristicFunction) {
        this(getNeighborsFunction, (_, _) -> 1, heuristicFunction);
    }

    public static <T> AStarSearch.ResultPath<T> findShortestPathDijkstra(final Map<T, Set<T>> graph, final T start, final T destination,
                                                                         final ToIntBiFunction<T, T> distanceFunction) {
        final AStarSearch<T> search = new AStarSearch<T>(node -> graph.get(node).stream(), distanceFunction);
        return search.findShortestPath(start, destination);
    }

    public int findShortestDistance(final V start, final V destination) {
        return findShortestPath(start, destination).distance();
    }

    public ResultPath<V> findShortestPath(final V start, final V destination) {
        // Starting state: only the start value, with distance 0 and optimistic remaining distance estimation
        final PriorityQueue<State<V>> unvisited = new PriorityQueue<>(comparingInt(State::cost));
        final Map<V, Integer> distances = new HashMap<>();
        unvisited.add(new State<>(start, 0, heuristicFunction.applyAsInt(start)));
        distances.put(start, 0);
        final Map<V, V> predecessors = new HashMap<>();

        // Find shortest path using A* search
        while (!unvisited.isEmpty()) {
            final State<V> state = unvisited.remove();
            final V current = state.value();
            final int distance = distances.get(current);
            if (distance != state.distance()) {
                continue;
            }

            // If current matches the destination, goal reached!
            if (current.equals(destination)) {
                final List<V> shortestPath = buildPath(start, destination, predecessors);
                log.trace("Found path of length {}: {}", distance, shortestPath);
                return new ResultPath<>(distance, shortestPath);
            }

            // Generate neighbors
            getNeighborsFunction.apply(current).forEach(next -> {
                if (next.equals(current)) {
                    return;
                }
                // Update neighbor distance if it's better now, and then add the neighbor to the unvisited list
                final int nextDistance = distance + distanceFunction.applyAsInt(current, next);
                if (nextDistance < distances.getOrDefault(next, Integer.MAX_VALUE)) {
                    final int heuristicValue = heuristicFunction.applyAsInt(next);
                    distances.put(next, nextDistance);
                    unvisited.add(new State<>(next, nextDistance, heuristicValue));
                    predecessors.put(next, current);
                }
            });
        }
        throw new IllegalStateException("No path found");
    }

    public record ResultPath<V>(int distance, List<V> path) {
    }

    private record State<V>(V value, int distance, int heuristic) {
        int cost() {
            return distance + heuristic;
        }
    }
}
