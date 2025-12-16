package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import static java.lang.Integer.parseInt;
import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.util.Util.readParagraphs;
import static nl.marnixkammer.adventofcode.util.Util.splitToList;

@Log4j2
class Puzzle12 {

    private List<Shape> shapes;
    private List<Region> regions;

    static void main() {
        new Puzzle12().run();
    }

    private void run() {
        final List<String> paragraphs = readParagraphs("aoc2025/puzzle12_input.txt");
        final List<String> shapesParagraphs = paragraphs.subList(0, paragraphs.size() - 1);
        final List<String> regionLines = splitToList(paragraphs.getLast(), "\n");
        shapes = shapesParagraphs.stream().map(Shape::parse).toList();
        regions = regionLines.stream().map(Region::parse).toList();
        log.debug("shapes (size {}): {}", shapes.size(), shapes);
        log.debug("regions (size {}): {}", regions.size(), regions);
        final long start = System.currentTimeMillis();

        final long result1 = part1();
        log.info("part1: {}", result1);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return regions.stream().filter(this::fitsAllShapes).count();
    }

    private boolean fitsAllShapes(final Region region) {
        final int area = region.width * region.height;
        final int minimumRequiredArea = IntStream.range(0, shapes.size())
                .map(shapeId -> region.numShapes[shapeId] * 9)
                .sum();
        return area >= minimumRequiredArea;
    }

    record Shape(int id, List<Position> points) {
        static Shape parse(final String linesString) {
            final List<String> lines = splitToList(linesString, "\n");
            final String idLine = lines.getFirst();
            final List<String> positionLines = lines.subList(1, lines.size());
            final int id = parseInt(idLine.substring(0, idLine.indexOf(':')));
            final List<Position> points = new ArrayList<>();
            for (int row = 0; row < positionLines.size(); row++) {
                final String line = positionLines.get(row);
                for (int col = 0; col < line.length(); col++) {
                    final char c = line.charAt(col);
                    if (c == '#') {
                        points.add(new Position(row, col));
                    }
                }
            }
            return new Shape(id, points);
        }

        @Override
        public String toString() {
            return id + ": " + points;
        }
    }

    record Region(int width, int height, int[] numShapes) {
        static Region parse(final String line) {
            final List<String> parts = splitToList(line, " ");
            final String part0 = parts.getFirst().substring(0, parts.getFirst().indexOf(':'));
            final int width = parseInt(part0.substring(0, part0.indexOf('x')));
            final int height = parseInt(part0.substring(part0.indexOf('x') + 1));
            final int[] numShapes = parts.subList(1, parts.size()).stream().mapToInt(Integer::parseInt).toArray();
            return new Region(width, height, numShapes);
        }

        @Override
        public String toString() {
            final String numShapesStr = Arrays.stream(numShapes).mapToObj(String::valueOf).collect(joining(" "));
            return width + "x" + height + ": " + numShapesStr;
        }
    }
}
