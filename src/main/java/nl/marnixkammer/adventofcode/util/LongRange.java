package nl.marnixkammer.adventofcode.util;

import java.util.Collection;
import java.util.LinkedList;
import java.util.SequencedCollection;

public record LongRange(long min, long max) implements Comparable<LongRange> {

    public LongRange {
        if (min > max) {
            throw new IllegalArgumentException("invalid range: " + min + ".." + max);
        }
    }

    public static LongRange of(final long bound1Incl, final long bound2Incl) {
        return bound1Incl < bound2Incl ? new LongRange(bound1Incl, bound2Incl) : new LongRange(bound2Incl, bound1Incl);
    }

    public static SequencedCollection<LongRange> mergeOverlappingRanges(final Collection<LongRange> ranges) {
        final SequencedCollection<LongRange> mergedRanges = new LinkedList<>();
        ranges.stream().sorted().distinct()
                .forEach(range -> addAndMergeRange(range, mergedRanges));
        return mergedRanges;
    }

    public static void addAndMergeRange(final LongRange range, final SequencedCollection<LongRange> mergedRanges) {
        if (mergedRanges.isEmpty()) {
            mergedRanges.add(range);
            return;
        }
        final LongRange lastRange = mergedRanges.getLast();
        if (lastRange.overlapsWith(range)) {
            mergedRanges.removeLast();
            mergedRanges.add(lastRange.merge(range));
        } else {
            mergedRanges.add(range);
        }
    }

    public LongRange merge(final LongRange other) {
        if (!overlapsWith(other)) {
            throw new IllegalArgumentException("Cannot merge ranges " + this + " and " + other + ", they don't overlap");
        }
        long newMin = Math.min(min, other.min);
        if (newMin == Long.MIN_VALUE) {
            newMin = Math.max(min, other.min);
        }
        long newMax = Math.max(max, other.max);
        if (newMax == Long.MAX_VALUE) {
            newMax = Math.min(max, other.max);
        }
        return new LongRange(newMin, newMax);
    }

    public boolean overlapsWith(final LongRange other) {
        final LongRange r1 = compareTo(other) < 0 ? this : other;
        final LongRange r2 = (r1 == this) ? other : this;
        return r1.min <= r2.max && r1.max + 1 >= r2.min;
    }

    public boolean overlapsWith(final long otherMin, final long otherMax) {
        return min < otherMax && max > otherMin;
    }

    public boolean contains(final long n) {
        return min <= n && n <= max;
    }

    public long numValues() {
        return max - min + 1;
    }

    @Override
    public String toString() {
        return min == max ? min + "" : min + ".." + max;
    }

    @Override
    public int compareTo(final LongRange other) {
        if (min != other.min) {
            return Long.compare(min, other.min);
        } else {
            return Long.compare(max, other.max);
        }
    }
}