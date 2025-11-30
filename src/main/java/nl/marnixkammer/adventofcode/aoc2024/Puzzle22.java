package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.lang.Math.floorDiv;
import static java.util.Objects.hash;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle22 {

    private static final List<Long> input = readLines("aoc2024/puzzle22_input.txt", Long::parseLong);
    private static final int maxIterations = 2000;

    public static void main(final String... args) {
        log.info("input (size {}): {}", input.size(), input);
        final Puzzle22 puzzle = new Puzzle22();

        final long result1 = puzzle.calc1();
        log.info("result1: {}", result1);

        final long result2 = puzzle.calc2();
        log.info("result2: {}", result2);
    }

    private long calc1() {
        return input.stream().mapToLong(initial -> calcSecret(initial, maxIterations)).sum();
    }

    private long calcSecret(final long secret, final int numIterations) {
        return numIterations == 0 ? secret : calcSecret(calcNextSecret(secret), numIterations - 1);
    }

    private long calc2() {
        return calcPriceSums().values().stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    private Map<Integer, Integer> calcPriceSums() {
        final Map<Integer, Integer> priceSums = new ConcurrentHashMap<>();
        input.stream().parallel().forEach(initial -> calcPrices(initial)
                .forEach((hash, price) -> priceSums.merge(hash, (int) price, Integer::sum)));
        return priceSums;
    }

    private Map<Integer, Byte> calcPrices(final long initialSecret) {
        final Map<Integer, Byte> prices = new HashMap<>();
        final byte[] changes = new byte[maxIterations];
        byte previousPrice = 0;
        long secret = initialSecret;
        for (int i = 0; i < maxIterations; i++) {
            final byte price = (byte) (secret % 10);
            changes[i] = (byte) (price - previousPrice);
            previousPrice = price;
            if (i >= 3) {
                int hash = hash(changes[i - 3], changes[i - 2], changes[i - 1], changes[i]);
                if (!prices.containsKey(hash)) {
                    prices.put(hash, price);
                }
            }
            secret = calcNextSecret(secret);
        }
        return prices;
    }

    private long calcNextSecret(final long secret) {
        long result = secret;
        result = prune(mix(result * 64, result));
        result = prune(mix(floorDiv(result, 32), result));
        result = prune(mix(result * 2048, result));
        return result;
    }

    private long prune(final long number) {
        return number % 16777216;
    }

    private long mix(final long n1, final long n2) {
        return n1 ^ n2;
    }
}
