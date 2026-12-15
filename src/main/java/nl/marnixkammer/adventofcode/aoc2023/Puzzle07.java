package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;

import java.util.*;
import java.util.function.Function;
import java.util.stream.IntStream;

import static java.lang.Integer.parseInt;
import static java.util.Comparator.comparing;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static nl.marnixkammer.adventofcode.util.Util.readLines;
import static nl.marnixkammer.adventofcode.util.Util.toCharStream;

@Log4j2
class Puzzle07 {

    private static final List<Character> CARD_ORDER = toCharStream("23456789TJQKA").toList();
    private static final List<Character> CARD_ORDER_WITH_JOKERS = toCharStream("J23456789TQKA").toList();
    private static final Comparator<Character> CARD_COMPARATOR = comparing(CARD_ORDER::indexOf);
    private static final Comparator<Character> CARD_COMPARATOR_WITH_JOKERS = comparing(CARD_ORDER_WITH_JOKERS::indexOf);

    private List<Hand> input;

    static void main() {
        new Puzzle07().run();
    }

    private void run() {
        input = readLines("aoc2023/puzzle07_input.txt", Hand::parse);
        log.debug("input (size {}): {}", input.size(), input);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        List<Hand> sortedHands = input.stream().sorted().toList();
        log.trace("sortedHands (size {}): {}", sortedHands.size(), sortedHands);
        return IntStream.range(0, sortedHands.size())
                .mapToLong(i -> (i + 1L) * sortedHands.get(i).bid())
                .sum();
    }

    private Object part2() {
        List<Hand> sortedHands = input.stream().sorted(comparatorWithJokers()).toList();
        log.trace("sortedHandsWithJokers (size {}): {}", sortedHands.size(), sortedHands);
        return IntStream.range(0, sortedHands.size())
                .mapToLong(i -> (i + 1L) * sortedHands.get(i).bid())
                .sum();
    }

    private static int compareHands(final Hand hand1, final Hand hand2, final Function<Hand, HandType> getType, final Comparator<Character> cardComparator) {
        final HandType type1 = getType.apply(hand1);
        final HandType type2 = getType.apply(hand2);
        if (type1 != type2) {
            return type1.compareTo(type2);
        }
        for (int i = 0; i < hand1.cards.length(); i++) {
            final char c1 = hand1.cards.charAt(i);
            final char c2 = hand2.cards.charAt(i);
            if (c1 != c2) {
                return cardComparator.compare(c1, c2);
            }
        }
        return 0;
    }

    static Comparator<Hand> comparatorWithJokers() {
        return (h1, h2) -> compareHands(h1, h2, Hand::typeWithJokers, CARD_COMPARATOR_WITH_JOKERS);
    }

    private record Hand(String cards, HandType type, HandType typeWithJokers, int bid) implements Comparable<Hand> {
        static Hand parse(final String hand) {
            final String[] parts = hand.split(" ");
            final String cards = parts[0];
            final int bid = parseInt(parts[1]);
            return new Hand(cards, HandType.determine(cards), HandType.determineWithJokers(cards), bid);
        }

        @Override
        public int compareTo(final Hand other) {
            final Function<Hand, HandType> getType = hand -> hand.type;
            return compareHands(this, other, getType, CARD_COMPARATOR);
        }
    }

    private enum HandType implements Comparable<HandType> {
        HIGH_CARD, ONE_PAIR, TWO_PAIR, THREE_OF_A_KIND, FULL_HOUSE, FOUR_OF_A_KIND, FIVE_OF_A_KIND;

        static HandType determine(final String cards) {
            final Map<Character, Long> counts = toCharStream(cards)
                    .collect(groupingBy(identity(), counting()));
            return determine(counts);
        }

        public static HandType determineWithJokers(final String cards) {
            final SortedMap<Character, Long> counts = toCharStream(cards)
                    .collect(groupingBy(identity(), () -> new TreeMap<>(CARD_COMPARATOR), counting()));
            final Long numJokers = counts.remove('J');
            if (numJokers == null || numJokers == 0) {
                return determine(counts);
            }
            if (numJokers == 5) {
                return FIVE_OF_A_KIND;
            }
            final char mostOccurringCard = counts.keySet().stream().max(comparing(counts::get)).orElseThrow();
            final long newCardCount = counts.get(mostOccurringCard) + numJokers;
            counts.put(mostOccurringCard, newCardCount);
            return determine(counts);
        }

        private static HandType determine(final Map<Character, Long> counts) {
            final int numSets = counts.size();
            if (numSets == 1) {
                return FIVE_OF_A_KIND;
            } else if (numSets == 2) {
                if (counts.values().stream().anyMatch(count -> count == 4 || count == 1)) {
                    return FOUR_OF_A_KIND;
                } else {
                    return FULL_HOUSE;
                }
            } else if (numSets == 3) {
                if (counts.values().stream().anyMatch(count -> count == 3)) {
                    return THREE_OF_A_KIND;
                } else {
                    return TWO_PAIR;
                }
            } else if (numSets == 4) {
                return ONE_PAIR;
            } else {
                return HIGH_CARD;
            }
        }
    }
}
