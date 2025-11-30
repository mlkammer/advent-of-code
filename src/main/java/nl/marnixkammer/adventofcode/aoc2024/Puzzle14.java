package nl.marnixkammer.adventofcode.aoc2024;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.List;
import java.util.Set;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle14 {

    private static final List<Robot> robots = readLines("aoc2024/puzzle14_input.txt", Puzzle14::parseLine);
    private static final int width = 101; //11;
    private static final int height = 103; //7;

    public static void main(final String... args) {
        System.out.println("robots: " + robots);
        final long result1 = calc1();
        System.out.println("result1: " + result1);
        calc2();
    }

    private static void calc2() {
        int i = 100;
        while (true) {
            robots.forEach(Puzzle14::moveRobot);
            i++;
            if (linedUpAsChristmasTree()) {
                printRobots();
                System.out.printf("Reached christmas tree after %d iterations!%n", i);
                break;
            }
        }
    }

    private static boolean linedUpAsChristmasTree() {
        final Set<Position> positions = robots.stream().map(Robot::getPos).collect(toSet());
        return robots.size() == positions.size();
    }

    private static long calc1() {
        // printRobots();
        for (int i = 0; i < 100; i++) {
            robots.forEach(Puzzle14::moveRobot);
            // System.out.println("Robots after " + (i + 1) + " iterations:");
            // printRobots();
        }
        System.out.println("robots after moving: " + robots);
        final int maxY = height;
        final int maxX = width;
        final int halfY = (maxY + 1) / 2;
        final int halfX = (maxX + 1) / 2;
        final int topLeft = calcNumRobotsWithin(0, halfY - 1, 0, halfX - 1);
        final int topRight = calcNumRobotsWithin(0, halfY - 1, halfX, maxX);
        final int bottomLeft = calcNumRobotsWithin(halfY, maxY, 0, halfX - 1);
        final int bottomRight = calcNumRobotsWithin(halfY, maxY, halfX, maxX);
        System.out.println("topLeft: " + topLeft);
        System.out.println("topRight: " + topRight);
        System.out.println("bottomLeft: " + bottomLeft);
        System.out.println("bottomRight: " + bottomRight);
        return LongStream.of(topLeft, topRight, bottomLeft, bottomRight)
                .reduce((n1, n2) -> n1 * n2)
                .orElse(0L);
    }

    private static void printRobots() {
        final StringBuilder s = new StringBuilder();
        for (int x = 0; x < height; x++) {
            for (int y = 0; y < width; y++) {
                int count = (int) findWithPos(new Position(y, x)).count();
                s.append(count > 0 ? count + "" : ".");
            }
            s.append('\n');
        }
        System.out.println(s);
    }

    private static Stream<Robot> findWithPos(final Position pos) {
        return robots.stream().filter(robot -> robot.pos.equals(pos));
    }

    private static int calcNumRobotsWithin(int minY, int maxY, int minX, int maxX) {
        final List<Robot> r = robots.stream()
                .filter(robot -> robot.pos.isWithinDimensions(minX, maxX, minY, maxY))
                .toList();
        return r.size();
    }

    private static void moveRobot(final Robot robot) {
        robot.pos = robot.pos.add(robot.velocity);
        if (robot.pos.isWithinDimensions(width, height)) {
            return;
        }
        final int y = robot.pos.row() < 0 ? width + robot.pos.row()
                : (robot.pos.row() >= width ? robot.pos.row() - width : robot.pos.row());
        final int x = robot.pos.col() < 0 ? height + robot.pos.col()
                : (robot.pos.col() >= height ? robot.pos.col() - height : robot.pos.col());
        robot.pos = new Position(y, x);
    }

    private static Robot parseLine(final String line) {
        final Position startingPos = Position.parse(line.substring(2, line.indexOf("v=") - 1));
        final Position velocity = Position.parse(line.substring(line.indexOf("v=") + 2));
        return new Robot(startingPos, velocity, startingPos);
    }

    @Data
    @AllArgsConstructor
    private static class Robot {
        private final Position startingPos;
        private final Position velocity;
        private Position pos;
    }
}
