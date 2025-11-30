package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static java.util.Comparator.comparing;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.util.Util.readUndirectedGraph;

@Log4j2
class Puzzle23 {

    private static Map<String, Set<String>> map;

    public static void main(final String... args) {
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
        final Set<String> largestClique = findAllCliques().stream().max(comparing(Set::size)).orElseThrow();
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

    private Set<Set<String>> findAllCliques() {
        return findCliques(new HashSet<>(), new HashSet<>(map.keySet()), new HashSet<>());
    }

    private Set<Set<String>> findCliques(final Set<String> r, final Set<String> p, final Set<String> x) {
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
            newP.retainAll(map.get(v));
            final Set<String> newX = new HashSet<>(x);
            newX.retainAll(map.get(v));
            cliques.addAll(findCliques(newR, newP, newX));
            p.remove(v);
            x.add(v);
        }
        return cliques;
    }
}
