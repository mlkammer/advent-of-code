package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.algo.GraphUtil.findLargestClique;
import static nl.marnixkammer.adventofcode.util.Util.readUndirectedGraph;

@Log4j2
class Puzzle23 {

    private static Map<String, Set<String>> map;

    static void main() {
        // Convert lines into an undirected graph first, with edges in the map twice (from and to vertex as key).
        map = readUndirectedGraph("aoc2024/puzzle23_input.txt", "-", identity());
        log.info("map (size {}): {}", map.size(), map);
        final Puzzle23 puzzle = new Puzzle23();

        final long result1 = puzzle.calc1();
        log.info("result1: {}", result1);

        final String result2 = puzzle.calc2();
        log.info("result2: {}", result2);
    }

    private long calc1() {
        return findCliquesOfSize3().stream()
                .filter(set -> set.stream().anyMatch(c -> c.startsWith("t")))
                .count();
    }

    private String calc2() {
        final Map<String, Set<String>> undirectedGraph = map;
        final Set<String> largestClique = findLargestClique(undirectedGraph);
        return largestClique.stream().sorted().collect(joining(","));
    }

    private Set<Set<String>> findCliquesOfSize3() {
        final Set<Set<String>> cliques = new HashSet<>();
        for (final String c1 : map.keySet()) {
            for (final String c2 : map.get(c1)) {
                for (final String c3 : map.get(c2)) {
                    if (map.get(c3).contains(c1)) {
                        cliques.add(Set.of(c1, c2, c3));
                    }
                }
            }
        }
        return cliques;
    }
}
