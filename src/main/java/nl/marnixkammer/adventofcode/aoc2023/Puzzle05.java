package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.OptionalLong;
import java.util.stream.LongStream;

import static java.util.stream.Collectors.joining;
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
        log.debug("input (size {}): {}", input.size(), input);
        seeds = splitToStream(input.getFirst().substring("seeds: ".length())).map(Long::parseLong).toList();
        seedToSoilMap = RangeMaps.parse("seed-to-soil map:", input.get(1));
        soilToFertilizerMap = RangeMaps.parse("soil-to-fertilizer map:", input.get(2));
        fertilizerToWaterMap = RangeMaps.parse("fertilizer-to-water map:", input.get(3));
        waterToLightMap = RangeMaps.parse("water-to-light map:", input.get(4));
        lightToTemperatureMap = RangeMaps.parse("light-to-temperature map:", input.get(5));
        temperatureToHumidityMap = RangeMaps.parse("temperature-to-humidity map:", input.get(6));
        humidityToLocationMap = RangeMaps.parse("humidity-to-location map:", input.get(7));
        allMaps = List.of(seedToSoilMap, soilToFertilizerMap, fertilizerToWaterMap, waterToLightMap, lightToTemperatureMap, temperatureToHumidityMap, humidityToLocationMap);
        log.debug("seeds (size {}): {}, allMaps size: {}", seeds.size(), seeds, allMaps.size());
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
            log.debug("seed: {}, numValues: {}, lowest: {}, overallLowest: {}", seed, numValues, lowest, overallLowest);
        }
        return overallLowest;
    }

    private long findLowestResult(final long seed, final long numValues) {
        // TODO
        return 0L;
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
            return new RangeMaps(title, splitToLines(remaining).map(RangeMap::parse).toList());
        }

        public long map(final long input) {
            return maps.stream().map(map -> map.map(input))
                    .filter(OptionalLong::isPresent)
                    .findFirst().orElse(OptionalLong.empty())
                    .orElse(input);
        }

        @Override
        public String toString() {
            return title + "\n" + maps.stream().map(RangeMap::toString).collect(joining("\n"));
        }
    }

    private record RangeMap(long destinationRangeStart, long sourceRangeStart, long rangeLength) {

        static RangeMap parse(final String line) {
            final String[] parts = line.split(" ");
            final long destinationRangeStart = Long.parseLong(parts[0]);
            final long sourceRangeStart = Long.parseLong(parts[1]);
            final long rangeLength = Long.parseLong(parts[2]);
            return new RangeMap(destinationRangeStart, sourceRangeStart, rangeLength);
        }

        public LongStream mapRange(final long start, final long numValues) {
            // TODO divide into two ranges probably? Then do a similar thing on a higher level
            return null;
        }

        public OptionalLong map(final long input) {
            if (input >= sourceRangeStart && input < sourceRangeStart + rangeLength) {
                final long offset = input - sourceRangeStart;
                return OptionalLong.of(destinationRangeStart + offset);
            } else {
                return OptionalLong.empty();
            }
        }

        @Override
        public String toString() {
            return destinationRangeStart + " " + sourceRangeStart + " " + rangeLength;
        }
    }
}
