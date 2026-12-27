package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.LongRange;

import java.util.*;

import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.util.LongRange.mergeOverlappingRanges;
import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle05 {

    private List<String> input;
    private List<Long> seeds;
    private RangeMaps seedToSoilMap;
    private RangeMaps soilToFertilizerMap;
    private RangeMaps fertilizerToWaterMap;
    private RangeMaps waterToLightMap;
    private RangeMaps lightToTemperatureMap;
    private RangeMaps temperatureToHumidityMap;
    private RangeMaps humidityToLocationMap;
    private List<RangeMaps> allMaps;

    static void main() {
        new Puzzle05().run();
    }

    private void run() {
        input = readParagraphs("aoc2023/puzzle05_input.txt");
        log.debug("input (size {})", input.size());
        seeds = splitToStream(input.getFirst().substring("seeds: ".length())).map(Long::parseLong).toList();
        seedToSoilMap = RangeMaps.parse("seed-to-soil map:", input.get(1));
        soilToFertilizerMap = RangeMaps.parse("soil-to-fertilizer map:", input.get(2));
        fertilizerToWaterMap = RangeMaps.parse("fertilizer-to-water map:", input.get(3));
        waterToLightMap = RangeMaps.parse("water-to-light map:", input.get(4));
        lightToTemperatureMap = RangeMaps.parse("light-to-temperature map:", input.get(5));
        temperatureToHumidityMap = RangeMaps.parse("temperature-to-humidity map:", input.get(6));
        humidityToLocationMap = RangeMaps.parse("humidity-to-location map:", input.get(7));
        allMaps = List.of(seedToSoilMap, soilToFertilizerMap, fertilizerToWaterMap, waterToLightMap, lightToTemperatureMap, temperatureToHumidityMap, humidityToLocationMap);
        log.debug("maps size: {}, seeds (size {}): {}", allMaps.size(), seeds.size(), seeds);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return seeds.stream().mapToLong(this::mapSeed).min().orElseThrow();
    }

    private Object part2() {
        long overallLowest = Long.MAX_VALUE;
        for (int i = 0; i < seeds.size(); i += 2) {
            final long seed = seeds.get(i);
            final long numValues = seeds.get(i + 1);
            final long lowest = findLowestResult(seed, numValues);
            if (lowest < overallLowest) {
                overallLowest = lowest;
            }
            log.trace("Input seed: {}, numValues: {}, lowest: {}, overall lowest so far: {}", seed, numValues, lowest, overallLowest);
        }
        return overallLowest;
    }

    private long findLowestResult(final long seed, final long numValues) {
        final LongRange initialRange = LongRange.of(seed, seed + numValues - 1);
        log.trace("Finding lowest result for seed: {}, numValues: {}, range: {}", seed, numValues, initialRange);
        SequencedCollection<LongRange> ranges = new LinkedHashSet<>();
        ranges.add(initialRange);
        for (final RangeMaps map : allMaps) {
            ranges = map.mapRanges(ranges);
        }
        return ranges.getFirst().min();
    }

    private long mapSeed(final long seed) {
        long result = seed;
        for (final RangeMaps map : allMaps) {
            result = map.map(result);
        }
        return result;
    }

    private record RangeMaps(String title, List<RangeMap> maps) {
        static RangeMaps parse(final String title, final String paragraph) {
            final String remaining = paragraph.substring(title.length()).trim();
            return new RangeMaps(title, splitToLinesStream(remaining).map(RangeMap::parse).sorted().toList());
        }

        public long map(final long input) {
            return maps.stream().map(map -> map.map(input))
                    .filter(OptionalLong::isPresent)
                    .findFirst().orElse(OptionalLong.empty())
                    .orElse(input);
        }

        public SequencedCollection<LongRange> mapRanges(final SequencedCollection<LongRange> initialRanges) {
            final Collection<LongRange> ranges = new LinkedList<>();
            for (final LongRange range : initialRanges) {
                ranges.addAll(mapRange(range));
            }
            return mergeOverlappingRanges(ranges);
        }

        private SequencedCollection<LongRange> mapRange(final LongRange range) {
            LongRange remainingRange = range;
            final SequencedCollection<LongRange> outputRanges = new LinkedList<>();
            for (final RangeMap map : maps) {
                final LongRange mapped = map.mapRange(remainingRange);
                if (mapped != null) {
                    outputRanges.add(mapped);
                }
                remainingRange = map.getUnmappedRange(remainingRange);
                if (remainingRange == null) {
                    break;
                }
            }
            if (remainingRange != null) {
                outputRanges.add(remainingRange);
            }
            log.trace("Returning output ranges for input range {}: {}", range, outputRanges);
            return outputRanges;
        }

        @Override
        public String toString() {
            return title + "\n" + maps.stream().map(RangeMap::toString).collect(joining("\n"));
        }
    }

    private record RangeMap(long destinationRangeStart, long sourceRangeStart, long rangeLength) implements Comparable<RangeMap> {

        static RangeMap parse(final String line) {
            final String[] parts = line.split(" ");
            final long destinationRangeStart = Long.parseLong(parts[0]);
            final long sourceRangeStart = Long.parseLong(parts[1]);
            final long rangeLength = Long.parseLong(parts[2]);
            return new RangeMap(destinationRangeStart, sourceRangeStart, rangeLength);
        }

        public LongRange getUnmappedRange(final LongRange range) {
            // Fully outside the mapping range, so everything is unmapped
            if (range.max() < sourceRangeStart || range.min() >= sourceRangeStart + rangeLength) {
                return range;
            }
            // Fully inside the mapping range, so nothing is unmapped
            if (range.min() >= sourceRangeStart && range.max() < sourceRangeStart + rangeLength) {
                return null;
            }
            // Partially left of the mapping range, so return only the (left) unmapped range
            if (range.min() < sourceRangeStart) {
                return LongRange.of(range.min(), sourceRangeStart - 1);
            }
            // Partially right of the mapping range, so return only the (right) unmapped range
            return LongRange.of(sourceRangeStart + rangeLength, range.max());
        }

        public LongRange mapRange(final LongRange range) {
            // Fully outside the mapping range, so cannot map anything
            if (range.max() < sourceRangeStart || range.min() >= sourceRangeStart + rangeLength) {
                return null;
            }
            // Fully inside the mapping range, so have to map both bounds
            if (range.min() >= sourceRangeStart && range.max() < sourceRangeStart + rangeLength) {
                return LongRange.of(mapValue(range.min()), mapValue(range.max()));
            }
            // Partially left of the mapping range, so return only the (right) mapped range
            if (range.min() < sourceRangeStart) {
                return LongRange.of(destinationRangeStart, mapValue(range.max()));
            }
            // Partially right of the mapping range, so return only the (left) mapped range
            return LongRange.of(mapValue(range.min()), destinationRangeStart + rangeLength - 1);
        }

        public OptionalLong map(final long input) {
            if (input >= sourceRangeStart && input < sourceRangeStart + rangeLength) {
                return OptionalLong.of(mapValue(input));
            } else {
                return OptionalLong.empty();
            }
        }

        private long mapValue(long input) {
            final long offset = input - sourceRangeStart;
            return destinationRangeStart + offset;
        }

        @Override
        public String toString() {
            return destinationRangeStart + " " + sourceRangeStart + " " + rangeLength;
        }

        @Override
        public int compareTo(final RangeMap other) {
            return Long.compare(sourceRangeStart, other.sourceRangeStart);
        }
    }
}
