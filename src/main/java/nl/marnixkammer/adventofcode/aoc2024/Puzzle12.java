package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.ToLongFunction;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Direction.*;
import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;

@Log4j2
class Puzzle12 {

    private static final Matrix<Character> map = readCharMatrix("aoc2024/puzzle12_input.txt");

    public static void main(final String... args) {
        final Map<Character, Set<Set<Position>>> regionsByChar = divideIntoRegions(map.positions());
        // System.out.println("regionsByChar: " + regionsByChar);
        final long result1 = calc1(regionsByChar);
        System.out.println("result1: " + result1);
        final long result2 = calc2(regionsByChar);
        System.out.println("result2: " + result2);
    }

    private static Map<Character, Set<Set<Position>>> divideIntoRegions(final Set<Position> positions) {
        final Set<Position> toBeDivided = new HashSet<>(positions);
        final Map<Character, Set<Set<Position>>> regionsByChar = new HashMap<>();
        for (final Position position : map.positions()) {
            final char plant = map.get(position);
            if (!toBeDivided.contains(position)) {
                continue;
            }
            toBeDivided.remove(position);
            final Set<Position> region = new HashSet<>();
            region.add(position);
            final Set<Position> frontier = new HashSet<>(createNewFrontier(plant, position, toBeDivided));
            while (!frontier.isEmpty()) {
                final Position frontierPosition = frontier.stream().findFirst().get();
                frontier.remove(frontierPosition);
                toBeDivided.remove(frontierPosition);
                region.add(frontierPosition);
                expandFrontier(frontier, plant, frontierPosition, toBeDivided);
            }
            regionsByChar.computeIfAbsent(plant, p1 -> new HashSet<>()).add(region);
        }
        return regionsByChar;
    }

    private static void expandFrontier(final Set<Position> frontier, final char plant, final Position position, final Set<Position> available) {
        frontier.addAll(createNewFrontier(plant, position, available));
    }

    private static Set<Position> createNewFrontier(final char plant, final Position position, final Set<Position> available) {
        return Stream.of(Direction.values())
                .map(position::move)
                .filter(available::contains)
                .filter(frontierPosition -> map.get(frontierPosition) == plant)
                .collect(toSet());
    }

    private static long calc1(final Map<Character, Set<Set<Position>>> regionsByChar) {
        return regionsByChar.entrySet().stream()
                .mapToLong(entry -> calculateTotalPrice(entry.getKey(), entry.getValue(), Puzzle12::calculatePerimeter))
                .sum();
    }

    private static long calc2(final Map<Character, Set<Set<Position>>> regionsByChar) {
        return regionsByChar.entrySet().stream()
                .mapToLong(entry -> calculateTotalPrice(entry.getKey(), entry.getValue(), Puzzle12::calculateSides))
                .sum();
    }

    private static long calculateTotalPrice(final char plant, final Set<Set<Position>> regions, final ToLongFunction<Position> func) {
        return regions.stream()
                .mapToLong(region -> calculatePrice(plant, region, func))
                .sum();
    }

    private static long calculatePrice(final char plant, final Set<Position> region, final ToLongFunction<Position> func) {
        final int area = region.size();
        final long perimeter = calculatePerimeter(region, func);
        final long price = area * perimeter;
        // System.out.println("Plant " + plant + ", area: " + area + ", perimeter/sides: " + perimeter + ", price: " + price);
        return price;
    }

    private static long calculatePerimeter(final Set<Position> region, final ToLongFunction<Position> func) {
        return region.stream()
                .mapToLong(func)
                .sum();
    }

    private static long calculateSides(final Position position) {
        long perimeter = calculatePerimeter(position);
        if (perimeter == 0) {
            return 0;
        }
        final char plant = map.get(position);
        final Position left = position.move(LEFT);
        if (isPerimeter(position, UP) && isPerimeter(plant, left, UP)) {
            perimeter--;
        }
        if (isPerimeter(position, DOWN) && isPerimeter(plant, left, DOWN)) {
            perimeter--;
        }
        final Position above = position.move(UP);
        if (isPerimeter(position, LEFT) && isPerimeter(plant, above, LEFT)) {
            perimeter--;
        }
        if (isPerimeter(position, RIGHT) && isPerimeter(plant, above, RIGHT)) {
            perimeter--;
        }
        return perimeter;
    }

    private static long calculatePerimeter(final Position position) {
        return Stream.of(Direction.values())
                .filter(direction -> isPerimeter(position, direction))
                .count();
    }

    private static boolean isPerimeter(final Position position, final Direction direction) {
        return isPerimeter(map.get(position), position, direction);
    }

    private static boolean isPerimeter(final char plant, final Position position, final Direction direction) {
        if (!map.exists(position) || map.get(position) != plant) {
            return false;
        }
        final Position newPos = position.move(direction);
        return !map.exists(newPos) || map.get(newPos) != plant;
    }
}
