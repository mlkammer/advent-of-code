package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import static java.util.Collections.unmodifiableSet;
import static java.util.stream.Collectors.toMap;
import static nl.marnixkammer.adventofcode.algo.BfsSearch.findAllPathsBFS;
import static nl.marnixkammer.adventofcode.algo.GraphUtil.countAllPathsInDAG;
import static nl.marnixkammer.adventofcode.util.Util.readLinesStream;
import static nl.marnixkammer.adventofcode.util.Util.splitToList;

@Log4j2
class Puzzle11 {

    private Map<String, Set<String>> directedGraph;

    static void main() {
        new Puzzle11().run();
    }

    private void run() {
        directedGraph = readLinesStream("aoc2025/puzzle11_input.txt", this::parseVertexWithEdges)
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue));
        log.debug("input (size {}): {}", directedGraph.size(), directedGraph);
        final long start = System.currentTimeMillis();

        final long result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return findAllPathsBFS(directedGraph, "you", "out").size();
    }

    private long part2() {
        long numPaths = 0;
        numPaths += countAllPathsInDAG(directedGraph, "svr", "dac")
                * countAllPathsInDAG(directedGraph, "dac", "fft")
                * countAllPathsInDAG(directedGraph, "fft", "out");
        numPaths += countAllPathsInDAG(directedGraph, "svr", "fft")
                * countAllPathsInDAG(directedGraph, "fft", "dac")
                * countAllPathsInDAG(directedGraph, "dac", "out");
        return numPaths;
    }

    private Map.Entry<String, Set<String>> parseVertexWithEdges(final String line) {
        final String[] parts = line.split(":");
        final String key = parts[0].trim();
        final Set<String> values = unmodifiableSet(new LinkedHashSet<>(splitToList(parts[1].trim(), " ")));
        return Map.entry(key, values);
    }
}
