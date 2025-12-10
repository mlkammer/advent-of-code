package nl.marnixkammer.adventofcode.aoc2025;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.*;

import static java.lang.Integer.parseInt;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle09 {

    private List<String> input;

    static void main() {
        new Puzzle09().run();
    }

    private void run() {
        input = readLines("aoc2025/puzzle09_input.txt");
        final MovieTheater theater = MovieTheater.parse(input);
        final long start = System.currentTimeMillis();

        final long result1 = theater.largestRectangleArea();
        log.info("part1: {}", result1);

        final long result2 = theater.largestValidRectangleArea();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    @RequiredArgsConstructor
    static final class MovieTheater {

        private final int numPoints;
        private final int[] xcoords;
        private final int[] ycoords;
        private RectilinearPolygon polygon;

        static MovieTheater parse(List<String> lines) {
            int numPoints = lines.size();
            int[] xcoords = new int[numPoints];
            int[] ycoords = new int[numPoints];
            for (int i = 0; i < numPoints; i++) {
                var parts = lines.get(i).split(",");
                xcoords[i] = parseInt(parts[0].trim());
                ycoords[i] = parseInt(parts[1].trim());
            }
            return new MovieTheater(numPoints, xcoords, ycoords);
        }

        long largestRectangleArea() {
            int n = xcoords.length;
            long maxArea = 0;

            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    long area = computeArea(i, j);
                    if (area > maxArea) {
                        maxArea = area;
                    }
                }
            }

            return maxArea;
        }

        long largestValidRectangleArea() {
            polygon = new RectilinearPolygon(xcoords, ycoords);

            int n = xcoords.length;
            long maxArea = 0;

            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    long area = computeValidArea(i, j);
                    if (area > maxArea) {
                        maxArea = area;
                    }
                }
            }

            return maxArea;
        }

        private long computeValidArea(int i, int j) {
            int x1 = xcoords[i];
            int y1 = ycoords[i];
            int x2 = xcoords[j];
            int y2 = ycoords[j];

            if (x1 == x2 || y1 == y2) {
                return 0;
            }

            if (!polygon.containsPoint(x1, y2) || !polygon.containsPoint(x2, y1)) {
                return 0;
            }

            int minX = Math.min(x1, x2);
            int maxX = Math.max(x1, x2);
            int minY = Math.min(y1, y2);
            int maxY = Math.max(y1, y2);

            if (!polygon.containsRectangle(minX, maxX, minY, maxY)) {
                return 0;
            }

            return computeArea(i, j);
        }

        private long computeArea(int i, int j) {
            long width = Math.abs(xcoords[j] - xcoords[i]) + 1L;
            long height = Math.abs(ycoords[j] - ycoords[i]) + 1L;
            return width * height;
        }
    }

    /**
     * Represents a rectilinear (axis-aligned) polygon and provides efficient
     * point-in-polygon and rectangle containment tests.
     */
    static final class RectilinearPolygon {

        private final NavigableMap<Integer, List<RectilinearPolygon.Range>> verticalEdgesByX = new TreeMap<>();
        private final NavigableMap<Integer, List<RectilinearPolygon.Range>> horizontalEdgesByY = new TreeMap<>();
        private final Map<Long, Boolean> containsPointCache = new HashMap<>();

        RectilinearPolygon(int[] xcoords, int[] ycoords) {
            int n = xcoords.length;
            for (int i = 0; i < n; i++) {
                int next = (i + 1) % n;
                addEdge(xcoords[i], ycoords[i], xcoords[next], ycoords[next]);
            }
        }

        private void addEdge(int x1, int y1, int x2, int y2) {
            if (x1 == x2) {
                verticalEdgesByX.computeIfAbsent(x1, _ -> new ArrayList<>())
                        .add(RectilinearPolygon.Range.of(y1, y2));
            } else {
                horizontalEdgesByY.computeIfAbsent(y1, _ -> new ArrayList<>())
                        .add(RectilinearPolygon.Range.of(x1, x2));
            }
        }

        boolean containsPoint(int x, int y) {
            long key = ((long) x << 32) | (y & 0xFFFFFFFFL);
            return containsPointCache.computeIfAbsent(key, _ -> computeContainsPoint(x, y));
        }

        private boolean computeContainsPoint(int x, int y) {
            return isOnEdge(x, y) || hasOddCrossingsToRight(x, y);
        }

        private boolean isOnEdge(int x, int y) {
            return pointInRangeList(horizontalEdgesByY.get(y), x)
                    || pointInRangeList(verticalEdgesByX.get(x), y);
        }

        private boolean pointInRangeList(List<RectilinearPolygon.Range> ranges, int value) {
            if (ranges == null) {
                return false;
            }
            for (var range : ranges) {
                if (range.contains(value)) {
                    return true;
                }
            }
            return false;
        }

        private boolean hasOddCrossingsToRight(int x, int y) {
            int crossings = 0;
            for (var entry : verticalEdgesByX.tailMap(x, false).entrySet()) {
                for (var edge : entry.getValue()) {
                    if (y > edge.min && y <= edge.max) {
                        crossings++;
                    }
                }
            }
            return (crossings & 1) == 1;
        }

        boolean containsRectangle(int minX, int maxX, int minY, int maxY) {
            return hasEdgeCrossingInterior(verticalEdgesByX, minX, maxX, minY, maxY)
                    && hasEdgeCrossingInterior(horizontalEdgesByY, minY, maxY, minX, maxX);
        }

        private boolean hasEdgeCrossingInterior(
                NavigableMap<Integer, List<RectilinearPolygon.Range>> edgeMap,
                int keyMin, int keyMax, int rangeMin, int rangeMax) {
            for (List<RectilinearPolygon.Range> edges : edgeMap.subMap(keyMin, false, keyMax, false).values()) {
                for (RectilinearPolygon.Range edge : edges) {
                    if (edge.overlaps(rangeMin, rangeMax)) {
                        return false;
                    }
                }
            }
            return true;
        }

        private record Range(int min, int max) {
            static RectilinearPolygon.Range of(int a, int b) {
                return new RectilinearPolygon.Range(Math.min(a, b), Math.max(a, b));
            }

            boolean contains(int value) {
                return value >= min && value <= max;
            }

            boolean overlaps(int otherMin, int otherMax) {
                return min < otherMax && max > otherMin;
            }
        }
    }
}
