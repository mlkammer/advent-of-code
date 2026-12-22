package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.algo.MathUtil;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedSet;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.Collections.unmodifiableSequencedSet;
import static java.util.stream.Collectors.toMap;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle08 {

    private String instructions;
    private Map<String, SequencedSet<String>> graph;

    static void main() {
        new Puzzle08().run();
    }

    private void run() {
        final List<String> input = readLines("aoc2023/puzzle08_input.txt");
        log.trace("input (size {}): {}", input.size(), input);
        instructions = input.getFirst();
        graph = input.stream().skip(1).map(this::parseNode)
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue));
        log.debug("instructions (length {}): {}", instructions.length(), instructions);
        log.debug("graph (size {}): {}", graph.size(), graph);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        final String startNode = "AAA";
        final Predicate<String> goalMatchFunction = node -> node.equals("ZZZ");
        return calcNumStepsNeeded(startNode, goalMatchFunction);
    }

    private long part2() {
        final List<String> startNodes = graph.keySet().stream().filter(node -> node.endsWith("A")).toList();
        log.debug("startNodes (size {}): {}", startNodes.size(), startNodes);
        final Predicate<String> goalMatchFunction = node -> node.endsWith("Z");
        final int[] numSteps = startNodes.stream().mapToInt(start -> calcNumStepsNeeded(start, goalMatchFunction))
                .toArray();

        // Calculate the LCM (Least Common Multiple): minimum number that is divisible by all of these numSteps numbers
        // (because that is the minimum number of steps needed in total).
        return MathUtil.leastCommonMultiple(numSteps);
    }

    private int calcNumStepsNeeded(final String startNode, final Predicate<String> goalMatchFunction) {
        String current = startNode;
        int instructionIndex = 0;
        int numSteps = 0;
        while (numSteps == 0 || (numSteps > 0 && !goalMatchFunction.test(current))) {
            if (instructionIndex >= instructions.length()) {
                instructionIndex = 0;
            }
            final char instruction = instructions.charAt(instructionIndex++);
            final Function<SequencedSet<String>, String> instrFunction = instruction == 'L' ? SequencedSet::getFirst : SequencedSet::getLast;
            current = instrFunction.apply(graph.get(current));
            numSteps++;
        }
        log.debug("num steps needed for startNode {}: {}", startNode, numSteps);
        return numSteps;
    }

    private Map.Entry<String, SequencedSet<String>> parseNode(final String line) {
        final String from = line.substring(0, 3);
        final String to1 = line.substring(7, 10);
        final String to2 = line.substring(12, 15);
        final SequencedSet<String> to = new LinkedHashSet<>();
        to.add(to1);
        to.add(to2);
        return Map.entry(from, unmodifiableSequencedSet(to));
    }
}
