package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;

import java.util.EnumMap;
import java.util.List;
import java.util.stream.Stream;

import static java.lang.Integer.parseInt;
import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.aoc2023.Puzzle02.Color.*;
import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle02 {

    private List<Game> games;

    static void main() {
        new Puzzle02().run();
    }

    private void run() {
        games = readLines("aoc2023/puzzle02_input.txt", Game::parse);
        log.debug("input (size {}): {}", games.size(), games);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        final EnumMap<Color, Integer> bagContents = new EnumMap<>(Color.class);
        bagContents.put(RED, 12);
        bagContents.put(GREEN, 13);
        bagContents.put(BLUE, 14);

        return games.stream()
                .filter(game -> isGamePossibleWithBagContents(game, bagContents))
                .mapToInt(Game::id)
                .sum();
    }

    private boolean isGamePossibleWithBagContents(final Game game, final EnumMap<Color, Integer> bagContents) {
        return game.grabbedSets.stream().allMatch(set -> isGrabbedSetPossibleWithBagContents(set, bagContents));
    }

    private boolean isGrabbedSetPossibleWithBagContents(final GrabbedSet set, final EnumMap<Color, Integer> bagContents) {
        return set.numCubesByColor.entrySet().stream().allMatch(entry -> bagContents.get(entry.getKey()) >= entry.getValue());
    }

    private Object part2() {
        return games.stream()
                .mapToLong(this::calculateGamePower)
                .sum();
    }

    private long calculateGamePower(final Game game) {
        return getMaxCount(RED, game) * getMaxCount(GREEN, game) * getMaxCount(BLUE, game);
    }

    private long getMaxCount(final Color color, final Game game) {
        return game.grabbedSets.stream()
                .mapToInt(set -> set.numCubesByColor.getOrDefault(color, 0))
                .max()
                .orElse(0);
    }

    private record Game(int id, List<GrabbedSet> grabbedSets) {

        static Game parse(final String gameStr) {
            final int id = parseInt(gameStr.substring(gameStr.indexOf("Game ") + 5, gameStr.indexOf(":")));
            final String grabbedSetsStr = gameStr.substring(gameStr.indexOf(":") + 1);
            final List<GrabbedSet> grabbedSets = splitToStream(grabbedSetsStr, "; ")
                    .map(GrabbedSet::parse)
                    .toList();
            return new Game(id, grabbedSets);
        }

        @Override
        public String toString() {
            final String grabbedSetsStr = grabbedSets.stream()
                    .map(GrabbedSet::toString)
                    .collect(joining("; "));
            return id + ": " + grabbedSetsStr;
        }
    }

    private record GrabbedSet(EnumMap<Color, Integer> numCubesByColor) {

        static GrabbedSet parse(final String grabbedSetStr) {
            final EnumMap<Color, Integer> numCubesByColor = new EnumMap<>(Color.class);
            splitToList(grabbedSetStr, ", ").forEach(numCubesStr -> {
                final List<String> numCubesList = splitToList(numCubesStr, " ");
                final int numCubes = parseInt(numCubesList.getFirst());
                final Color color = Color.parse(numCubesList.getLast());
                numCubesByColor.merge(color, numCubes, Integer::sum);
            });
            return new GrabbedSet(numCubesByColor);
        }

        @Override
        public String toString() {
            return numCubesByColor.entrySet().stream()
                    .map(entry -> entry.getValue() + " " + entry.getKey())
                    .collect(joining(", "));
        }
    }

    enum Color {
        RED, GREEN, BLUE;

        static Color parse(final String colorStr) {
            return Stream.of(values())
                    .filter(color -> color.name().equalsIgnoreCase(colorStr))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("invalid color: " + colorStr));
        }

        public String toString() {
            return name().toLowerCase();
        }
    }
}
