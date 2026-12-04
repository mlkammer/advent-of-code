package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;

import static nl.marnixkammer.adventofcode.util.Util.readString;

@Log4j2
class Puzzle02 {

    private static String waypoints = "roygbv";
    private String input;

    static void main() {
        new Puzzle02().run();
    }

    private void run() {
        input = readString("aoc2026/puzzle02_input.txt");
        log.debug("input (size {}): {}", input.length(), input);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        return calcTotalDistance(input);
    }

    private Object part2() {
        final List<Character> remainingProgram = new ArrayList<>(input.chars().mapToObj(c -> (char) c).toList());
        final List<Character> optimizedProgram = new ArrayList<>();
        char currentWaypoint = waypoints.charAt(0);
        while (!remainingProgram.isEmpty()) {
            final int i = pickIndexWithLongestDistance(currentWaypoint, remainingProgram);
            final char c = remainingProgram.remove(i);
            optimizedProgram.add(c);
            currentWaypoint = c;
        }
        final String optimizedProgramString = optimizedProgram.stream().map(Object::toString).reduce("", String::concat);
        return calcTotalDistance(optimizedProgramString);
    }

    private static int pickIndexWithLongestDistance(final char currentWaypoint, final List<Character> remainingProgram) {
        int longestDistance = 0;
        int index = 0;
        for (int i = 0; i < remainingProgram.size(); i++) {
            final int distance = calcDistance(currentWaypoint, remainingProgram.get(i));
            if (distance > longestDistance) {
                longestDistance = distance;
                index = i;
            }
            if (longestDistance >= 6) {
                return index;
            }
        }
        return index;
    }

    private static int calcTotalDistance(final String program) {
        int totalDistance = 0;
        char currentWaypoint = waypoints.charAt(0);
        for (char c : program.toCharArray()) {
            final int distance = calcDistance(currentWaypoint, c);
            totalDistance += distance;
            currentWaypoint = c;
        }
        return totalDistance;
    }

    private static int calcDistance(final char from, final char to) {
        final int i1 = waypoints.indexOf(from);
        final int i2 = waypoints.indexOf(to);
        return i2 - i1 + (i2 <= i1 ? waypoints.length() : 0);
    }
}
