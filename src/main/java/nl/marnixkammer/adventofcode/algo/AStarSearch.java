package nl.marnixkammer.adventofcode.algo;

import lombok.AllArgsConstructor;
import lombok.Value;
import lombok.extern.log4j.Log4j2;

import java.util.*;
import java.util.function.*;
import java.util.stream.Stream;

import static java.util.Comparator.comparingLong;
import static nl.marnixkammer.adventofcode.algo.GraphUtil.buildAllPaths;
import static nl.marnixkammer.adventofcode.algo.GraphUtil.buildPath;

@Value
@AllArgsConstructor
@Log4j2
public class AStarSearch<V> {

    Function<V, Stream<V>> getNeighborsFunction;
    ToLongBiFunction<V, V> distanceFunction;
    ToLongFunction<V> heuristicFunction;

    public AStarSearch(final Function<V, Stream<V>> getNeighborsFunction, final ToLongFunction<V> heuristicFunction) {
        this(getNeighborsFunction, (_, _) -> 1, heuristicFunction);
    }

    public static <T> Optional<ResultPathInfo<T>> findShortestPathAStar(final Map<T, Set<T>> graph, final T start, final T destination, final ToLongBiFunction<T, T> distanceFunction, final ToLongFunction<T> heuristicFunction) {
        final Function<T, Stream<T>> getNeighborsFunction = node -> graph.containsKey(node) ? graph.get(node).stream() : Stream.empty();
        return new AStarSearch<>(getNeighborsFunction, distanceFunction, heuristicFunction)
                .findShortestPath(start, destination);
    }

    /**
     * Special case where no heuristic function is used (always 0), therefore prioritizing only by known distance so
     * far. This is effectively Dijkstra's shortest path algorithm.
     */
    public static <T> Optional<ResultPathInfo<T>> findShortestPathDijkstra(final Map<T, Set<T>> graph, final T start, final T destination, final ToLongBiFunction<T, T> distanceFunction) {
        return findShortestPathAStar(graph, start, destination, distanceFunction, _ -> 0);
    }

    public OptionalLong findShortestDistance(final V start, final V destination) {
        final Optional<ResultPathInfo<V>> path = findShortestPath(start, destination);
        return path.map(vResultPathInfo -> OptionalLong.of(vResultPathInfo.getDistance()))
                .orElseGet(OptionalLong::empty);
    }

    public Optional<ResultPathInfo<V>> findShortestPath(final V start, final V destination) {
        return findShortestPath(start, destination::equals);
    }

    public Optional<ResultPathInfo<V>> findShortestPath(final V start, final Predicate<V> isDestination) {
        final PriorityQueue<State<V>> unvisited = new PriorityQueue<>(comparingLong(State::cost));
        final Map<V, Long> distances = new HashMap<>();
        unvisited.add(new State<>(start, 0L, heuristicFunction.applyAsLong(start)));
        distances.put(start, 0L);
        final Map<V, Set<V>> predecessors = new HashMap<>();

        while (!unvisited.isEmpty()) {
            final State<V> state = unvisited.remove();
            final V current = state.value();
            final long distance = distances.get(current);
            if (distance != state.distance()) {
                continue;
            }

            if (isDestination.test(current)) {
                log.trace("Found shortest path length : {}", distance);
                return Optional.of(new ResultPathInfo<>(distance, current,
                        () -> buildPath(start, current, predecessors),
                        () -> buildAllPaths(start, current, predecessors)));
            }

            getNeighborsFunction.apply(current).forEach(next -> {
                if (next.equals(current)) {
                    return;
                }
                final long nextDistance = distance + distanceFunction.applyAsLong(current, next);
                final long existingDistance = distances.getOrDefault(next, Long.MAX_VALUE);
                if (nextDistance < existingDistance) {
                    final long heuristicValue = heuristicFunction.applyAsLong(next);
                    distances.put(next, nextDistance);
                    unvisited.add(new State<>(next, nextDistance, heuristicValue));
                    predecessors.put(next, new HashSet<>(Set.of(current)));
                } else if (nextDistance == existingDistance) {
                    predecessors.computeIfAbsent(next, _ -> new HashSet<>()).add(current);
                }
            });
        }
        return Optional.empty();
    }

    @Value
    public static class ResultPathInfo<V> {
        long distance;
        V destination;
        Supplier<List<V>> path;
        Supplier<List<List<V>>> allPaths;
    }

    private record State<V>(V value, long distance, long heuristic) {
        long cost() {
            return distance + heuristic;
        }
    }
}
