package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.LinkedList;
import java.util.List;

import static java.lang.Integer.parseInt;
import static java.lang.Math.abs;
import static nl.marnixkammer.adventofcode.util.Direction.*;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle18 {

    private List<Instr> input;

    static void main() {
        new Puzzle18().run();
    }

    private void run() {
        input = readLines("aoc2023/puzzle18_input.txt", Instr::parse);
        log.debug("input (size {}): {}", input.size(), input);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return calculateAreaSize(determineDugCorners(input));
    }

    private long part2() {
        final List<Instr> altInstructions = input.stream().map(Instr::getAlternative).toList();
        return calculateAreaSize(determineDugCorners(altInstructions));
    }

    private static long calculateAreaSize(final List<Position> corners) {
        // Shoelace Pick's Theorem for closed-loop polygons
        long twiceSignedArea = 0;
        long boundary = 0;
        for (int i = 0; i < corners.size(); i++) {
            final Position current = corners.get(i);
            final Position next = corners.get((i + 1) % corners.size());
            twiceSignedArea += (long) current.col() * next.row() - (long) next.col() * current.row();
            boundary += current.getDistanceTo(next);
        }
        return (abs(twiceSignedArea) + boundary) / 2 + 1;
    }

    private static List<Position> determineDugCorners(final List<Instr> instructions) {
        // All dug corners, setting the first one to (0, 0)
        final List<Position> dugCorners = new LinkedList<>();
        Position current = new Position(0, 0);
        dugCorners.add(current);
        for (final Instr instr : instructions) {
            final Position next = current.move(instr.dir, instr.steps);
            dugCorners.add(next);
            current = next;
        }

        // Normalize all positions so that no negative positions exist anymore
        final int minRow = dugCorners.stream().mapToInt(Position::row).min().orElseThrow();
        final int minCol = dugCorners.stream().mapToInt(Position::col).min().orElseThrow();
        final Position offset = new Position(-minRow, -minCol);
        final List<Position> normalizedDugCorners = dugCorners.stream().map(dugCorner -> dugCorner.add(offset)).distinct().toList();
        log.trace("dug corners: {}", dugCorners.size());
        return normalizedDugCorners;
    }

    private record Instr(Direction dir, int steps, String color) {

        static Instr parse(final String line) {
            final String[] parts = line.split(" ");
            final Direction dir = parseDir(parts[0]);
            final int steps = parseInt(parts[1]);
            final String color = parts[2].substring(2, parts[2].length() - 1);
            return new Instr(dir, steps, color);
        }

        Instr getAlternative() {
            final Direction dir = parseAltDir(color.charAt(5));
            final String stepsHex = color.substring(0, 5);
            final int steps = parseInt(stepsHex, 16);
            return new Instr(dir, steps, null);
        }

        private static Direction parseDir(final String dir) {
            return switch (dir) {
                case "U" -> UP;
                case "R" -> RIGHT;
                case "D" -> DOWN;
                case "L" -> LEFT;
                default -> throw new IllegalArgumentException("Invalid direction: " + dir);
            };
        }

        private static Direction parseAltDir(final char c) {
            return switch (c) {
                case '0' -> RIGHT;
                case '1' -> DOWN;
                case '2' -> LEFT;
                case '3' -> UP;
                default -> throw new IllegalArgumentException("Invalid direction char: " + c);
            };
        }

        @Override
        public String toString() {
            return dir + " " + steps + (color != null ? " (" + getAlternative() + ")" : "");
        }
    }
}
