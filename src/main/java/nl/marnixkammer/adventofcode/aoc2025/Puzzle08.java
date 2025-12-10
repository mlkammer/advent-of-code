package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;

import java.util.*;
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
        /*
        input.forEach(box -> {
            final Circuit c = new Circuit(new HashSet<>(Set.of(box)));
            circuits.add(c);
            circuitsByPoint.put(box, c);
        });
        */
        final Set<Point3D> unconnectedPoints = new HashSet<>(allPoints);

        final List<Line3D> shortestLines = getAllLines().sorted(comparing(Line3D::distance)).limit(1000).toList();
        log.info("Shortest lines ({}): {}", shortestLines.size(), shortestLines);
        shortestLines.forEach(line -> {
            addToCircuit(circuits, circuitsByPoint, line, unconnectedPoints);
            checkNumberOfPoints(circuits, unconnectedPoints);
        });
        checkNumberOfPoints(circuits, unconnectedPoints);
        return calcSizeProductOfThreeLargest(circuits);
    }

    private void addToCircuit(final List<Circuit> circuits, final Map<Point3D, Circuit> circuitsByPoint, final Line3D line,
                              final Set<Point3D> unconnectedPoints) {
        final Circuit c1 = circuitsByPoint.get(line.a);
        final Circuit c2 = circuitsByPoint.get(line.b);
        if (c1 != null && c1 == c2) {
            return;
        }
        if (c1 == null && c2 == null) {
            final Circuit newCircuit = new Circuit(new HashSet<>());
            newCircuit.points().add(line.a);
            newCircuit.points().add(line.b);
            circuitsByPoint.put(line.a, newCircuit);
            circuitsByPoint.put(line.b, newCircuit);
            circuits.add(newCircuit);
            unconnectedPoints.remove(line.a);
            unconnectedPoints.remove(line.b);
        } else if (c1 == null) {
            c2.points().add(line.a);
            circuitsByPoint.put(line.a, c2);
            unconnectedPoints.remove(line.a);
        } else if (c2 == null) {
            c1.points().add(line.b);
            circuitsByPoint.put(line.b, c1);
            unconnectedPoints.remove(line.b);
        } else {
            final Circuit biggest = c1.points().size() >= c2.points().size() ? c1 : c2;
            final Circuit smallest = biggest == c1 ? c2 : c1;
            biggest.points.addAll(smallest.points);
            smallest.points.forEach(point -> circuitsByPoint.put(point, biggest));
            circuits.remove(smallest);
            // smallest.points.clear(); // TODO this shouldn't even be necessary, as it will no longer be used
        }
    }

    private Stream<Line3D> getAllLines() {
        return allPoints.stream().flatMap(a ->
                allPoints.stream().filter(b -> b != a).map(b -> new Line3D(a, b)))
                .distinct();
    }

    private long calcSizeProductOfThreeLargest(final Collection<Circuit> circuits) {
        log.info("All found circuits ({}): {}", circuits.size(), circuits);
        final List<Circuit> sortedCircuits = new ArrayList<>(circuits);
        sortedCircuits.sort(comparing((Circuit c) -> c.points.size()).reversed());
        log.info("Sorted circuits ({}): {}",  sortedCircuits.size(), sortedCircuits);
        long sizeProduct = 1;
        for (int i = 0; i < 3; i++) {
            final Circuit circuit = sortedCircuits.removeFirst();
            final int size = circuit.points.size();
            log.info("Size of circuit {}: {}, contents: {}", i, size, circuit);
            sizeProduct *= size;
        }
        return sizeProduct;
    }

    private void checkNumberOfPoints(Collection<Circuit> circuits, Set<Point3D> unconnectedPoints) {
        long totalCircuitsSize = circuits.stream().mapToLong(c -> c.points.size()).sum();
        log.debug("Circuits: {}, total circuits size: {}, unconnected points: {}", circuits.size(), totalCircuitsSize, unconnectedPoints.size());
        if (totalCircuitsSize + unconnectedPoints.size() != allPoints.size()) {
            throw new IllegalStateException("Circuits total size %d + unconnected points %d != total points %d"
                    .formatted(totalCircuitsSize, unconnectedPoints.size(), allPoints.size()));
        }
    }

    private Object part2() {
        // TODO
        return 0L;
    }

    private Point3D parseLine(final String line) {
        final String[] coords = line.split(",");
        return new Point3D(parseInt(coords[0]), parseInt(coords[1]), parseInt(coords[2]));
    }

    private record Circuit(Set<Point3D> points) {
    }

    private record Line3D(Point3D a, Point3D b) {

        public double distance() {
            return a.distanceTo(b);
        }

        @Override
        public String toString() {
            return "%s-%s".formatted(a, b);
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            final Line3D that = (Line3D) o;
            return isExactlyEqualTo(that) || isExactlyEqualTo(that.reverse());
        }

        private boolean isExactlyEqualTo(Line3D that) {
            return a.equals(that.a) && b.equals(that.b);
        }

        @Override
        public int hashCode() {
            return a.hashCode() * b.hashCode();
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

        public double distanceTo(final Point3D other) {
            final int dx = other.x - this.x;
            final int dy = other.y - this.y;
            final int dz = other.z - this.z;
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
    }
}
