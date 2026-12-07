package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;

import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.lang.Integer.parseInt;
import static java.util.Comparator.comparing;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle08 {

    private List<Point3D> allPoints;

    static void main() {
        new Puzzle08().run();
    }

    private void run() {
        allPoints = readLines("aoc2025/puzzle08_input.txt", this::parseLine);
        log.info("input (size {}): {}", allPoints.size(), allPoints);
        long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        final List<Circuit> circuits = new ArrayList<>();
        final Map<Point3D, Circuit> circuitsByPoint = new HashMap<>();

        allPoints.forEach(point -> {
            final Circuit c = new Circuit(new HashSet<>(Set.of(point)));
            circuits.add(c);
            circuitsByPoint.put(point, c);
        });

        final List<Line3D> shortestLines = getAllLines().sorted(comparing(Line3D::squaredDistance)).limit(1000).toList();
        log.info("Shortest lines ({}): {}", shortestLines.size(), shortestLines);
        shortestLines.forEach(line -> {
            addToCircuit(circuits, circuitsByPoint, line);
            checkNumberOfPoints(circuits);
        });
        checkNumberOfPoints(circuits);
        return calcSizeProductOfThreeLargest(circuits);
    }

    private boolean addToCircuit(final List<Circuit> circuits, final Map<Point3D, Circuit> circuitsByPoint, final Line3D line) {
        final Circuit c1 = circuitsByPoint.get(line.a);
        final Circuit c2 = circuitsByPoint.get(line.b);
        if (c1 == c2) {
            return false;
        }

        final Circuit biggest = c1.points().size() >= c2.points().size() ? c1 : c2;
        final Circuit smallest = biggest == c1 ? c2 : c1;
        biggest.points.addAll(smallest.points);
        smallest.points.forEach(point -> circuitsByPoint.put(point, biggest));
        circuits.remove(smallest);
        return true;
    }

    private Stream<Line3D> getAllLines() {
        List<Point3D> pts = new ArrayList<>(allPoints);
        return IntStream.range(0, pts.size()).boxed()
                .flatMap(i ->
                        IntStream.range(i + 1, pts.size())
                                .mapToObj(j -> new Line3D(pts.get(i), pts.get(j)))
                );
    }

    private long calcSizeProductOfThreeLargest(final Collection<Circuit> circuits) {
        log.info("All found circuits ({}): {}", circuits.size(), circuits);
        final List<Circuit> sortedCircuits = new ArrayList<>(circuits);
        sortedCircuits.sort(comparing((Circuit c) -> c.points.size()).reversed());
        log.info("Sorted circuits ({}): {}", sortedCircuits.size(), sortedCircuits);
        long sizeProduct = 1;
        for (int i = 0; i < 3; i++) {
            final Circuit circuit = sortedCircuits.removeFirst();
            final int size = circuit.points.size();
            log.info("Size of circuit {}: {}, contents: {}", i, size, circuit);
            sizeProduct *= size;
        }
        return sizeProduct;
    }

    private void checkNumberOfPoints(Collection<Circuit> circuits) {
        long totalCircuitsSize = circuits.stream().mapToLong(c -> c.points.size()).sum();
        log.debug("Circuits: {}, total circuits size: {}", circuits.size(), totalCircuitsSize);
        if (totalCircuitsSize != allPoints.size()) {
            throw new IllegalStateException("Circuits total size %d != total points %d"
                    .formatted(totalCircuitsSize, allPoints.size()));
        }
    }

    private long part2() {
        final List<Circuit> circuits = new ArrayList<>();
        final Map<Point3D, Circuit> circuitsByPoint = new HashMap<>();

        allPoints.forEach(point -> {
            final Circuit c = new Circuit(new HashSet<>(Set.of(point)));
            circuits.add(c);
            circuitsByPoint.put(point, c);
        });

        final List<Line3D> linesByDistance = getAllLines()
                .sorted(comparing(Line3D::squaredDistance))
                .toList();

        for (Line3D line : linesByDistance) {
            final boolean merged = addToCircuit(circuits, circuitsByPoint, line);
            if (merged && circuits.size() == 1) {
                return (long) line.a.x * line.b.x;
            }
        }

        throw new IllegalStateException("Not all junction boxes could be connected");
    }

    private Point3D parseLine(final String line) {
        final String[] coords = line.split(",");
        return new Point3D(parseInt(coords[0]), parseInt(coords[1]), parseInt(coords[2]));
    }

    private record Circuit(Set<Point3D> points) {
    }

    private record Line3D(Point3D a, Point3D b) {

        public long squaredDistance() {
            return a.squaredDistanceTo(b);
        }

        @Override
        public String toString() {
            return "%s-%s".formatted(a, b);
        }

        @Override
        public boolean equals(final Object o) {
            if (!(o instanceof Line3D l)) return false;
            return (a.equals(l.a) && b.equals(l.b))
                    || (a.equals(l.b) && b.equals(l.a));
        }

        @Override
        public int hashCode() {
            return a.hashCode() ^ b.hashCode();
        }

        public Line3D reverse() {
            return new Line3D(b, a);
        }
    }

    private record Point3D(int x, int y, int z) {

        @Override
        public String toString() {
            return "%s,%s,%s".formatted(x, y, z);
        }

        public long squaredDistanceTo(final Point3D other) {
            final long dx = (long) other.x - this.x;
            final long dy = (long) other.y - this.y;
            final long dz = (long) other.z - this.z;
            return dx * dx + dy * dy + dz * dz;
        }
    }
}
