package nl.marnixkammer.adventofcode.algo;

import lombok.experimental.UtilityClass;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.IntStream;

@Log4j2
@UtilityClass
public class MathUtil {

    public static long gcd(final long a, final long b) {
        long aRem = a;
        long bRem = b;
        while (bRem != 0) {
            long remainder = aRem % bRem;
            aRem = bRem;
            bRem = remainder;
        }
        return aRem;
    }

    public static long sum(final int... numbers) {
        return Arrays.stream(numbers).mapToLong(n -> n).sum();
    }

    public static long sum(final long... numbers) {
        return Arrays.stream(numbers).sum();
    }

    public static long product(final Collection<Long> numbers) {
        return numbers.stream().mapToLong(n -> n).reduce(1, (a, b) -> a * b);
    }

    public static long product(final long... numbers) {
        return Arrays.stream(numbers).reduce(1, (a, b) -> a * b);
    }

    public static long product(final int... numbers) {
        return Arrays.stream(numbers).mapToLong(n -> n).reduce(1, (a, b) -> a * b);
    }

    public static boolean isPrime(final int n) {
        // Optimized brute force method, runs in O(sqrt(n) / 6) time
        if (n < 2) {
            return false;
        } else if (n <= 3) {
            return true;
        } else if (n % 2 == 0 || n % 3 == 0) {
            return false;
        }
        final long sqrtN = (long) Math.sqrt(n) + 1;
        for (long i = 5; i <= sqrtN; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) {
                return false;
            }
        }
        return true;
    }

    public static int[] primeNumbersUpTo(final int n) {
        // Sieve of Eratosthenes method, runs in O(n log n) time
        boolean[] prime = new boolean[n + 1];
        Arrays.fill(prime, true);
        for (int p = 2; p * p <= n; p++) {
            if (prime[p]) {
                for (int i = p * 2; i <= n; i += p) {
                    prime[i] = false;
                }
            }
        }
        return IntStream.rangeClosed(2, n)
                .filter(i -> prime[i])
                .toArray();
    }

    public static long leastCommonMultiple(final int... numbers) {
        // Using GCD-based accumulation
        long lcm = 1;
        for (final int number : numbers) {
            final int value = Math.abs(number);
            if (value == 0) {
                return 0;
            }
            final long divisor = gcd(lcm, value);
            lcm = Math.multiplyExact(lcm / divisor, value);
        }
        return lcm;
    }
}
