package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static java.lang.Integer.parseInt;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;
import static nl.marnixkammer.adventofcode.util.Util.readString;
import static nl.marnixkammer.adventofcode.util.Util.splitToList;

@Log4j2
class Puzzle15 {

    private List<String> input;

    static void main() {
        new Puzzle15().run();
    }

    private void run() {
        input = splitToList(readString("aoc2023/puzzle15_input.txt"), ",");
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
        return input.stream().mapToLong(this::hash).sum();
    }

    private Object part2() {
        // Memoize box numbers by label for easier reuse later
        final Map<String, Integer> boxNrsByLabel = input.stream().map(this::label).distinct()
                .collect(toMap(identity(), this::hash));
        log.debug("boxNrsByLabel (size {}): {}", boxNrsByLabel.size(), boxNrsByLabel);

        // Initialize 256 empty boxes
        final List<Box> boxes = IntStream.range(0, 256).mapToObj(i -> new Box(i, new LinkedHashMap<>())).toList();

        // Do the specified algorithm
        for (final String step : input) {
            final String label = label(step);
            if (step.endsWith("-")) {
                boxes.get(boxNrsByLabel.get(label)).removeLens(label);
            } else {
                final int focalLength = parseInt(step.substring(step.indexOf('=') + 1));
                boxes.get(boxNrsByLabel.get(label)).addOrReplaceLens(label, focalLength);
            }
        }

        // Sum up the focusing power of all boxes
        return boxes.stream().mapToLong(Box::calculateFocusingPower).sum();
    }

    private String label(final String step) {
        final int minusIndex = step.indexOf('-');
        final int endIndex = minusIndex > 0 ? minusIndex : step.indexOf('=');
        return endIndex > 0 ? step.substring(0, endIndex) : step;
    }

    private int hash(final String s) {
        int hash = 0;
        for (char c : s.toCharArray()) {
            hash = (17 * (hash + c) % 256);
        }
        log.trace("hash({}) = {}", s, hash);
        return hash;
    }

    private record Box(int index, LinkedHashMap<String, Integer> lenses) {

        void removeLens(final String label) {
            lenses.remove(label);
        }

        void addOrReplaceLens(final String label, final int hash) {
            lenses.put(label, hash);
        }

        long calculateFocusingPower() {
            final int boxNr = index + 1;
            int focusingPower = 0;
            int slotNr = 1;
            for (final String label : lenses.keySet()) {
                final int focalLength = lenses.get(label);
                focusingPower += boxNr * slotNr * focalLength;
                slotNr++;
            }
            return focusingPower;
        }
    }
}
