package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import static java.lang.Integer.parseInt;
import static java.util.stream.Collectors.*;
import static nl.marnixkammer.adventofcode.util.Util.readLines;
import static nl.marnixkammer.adventofcode.util.Util.splitToStream;

@Log4j2
class Puzzle04 {

    private List<Card> cards;

    static void main() {
        new Puzzle04().run();
    }

    private void run() {
        cards = readLines("aoc2023/puzzle04_input.txt", Card::parse);
        log.debug("cards (size {}): {}", cards.size(), cards);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return cards.stream().mapToLong(this::calculateScore).sum();
    }

    private long part2() {
        final Map<Integer, Integer> numWinningNumbersByCardId = new LinkedHashMap<>();
        cards.forEach(card -> numWinningNumbersByCardId.put(card.id, getNumWinningReceivedNumbers(card)));
        final Map<Integer, Integer> numCardsById = cards.stream().collect(toMap(Card::id, _ -> 1));
        numWinningNumbersByCardId.forEach((cardId, numWinningNumbers) -> {
            final int numCards = numCardsById.get(cardId);
            IntStream.range(cardId + 1, cardId + 1 + numWinningNumbers)
                    .forEach(nextCardId -> numCardsById.merge(nextCardId, numCards, Integer::sum));
        });
        log.debug("numCardsById: {}", numCardsById);
        return numCardsById.values().stream().mapToLong(i -> i).sum();
    }

    private long calculateScore(final Card card) {
        final int numWinningReceivedNumbers = getNumWinningReceivedNumbers(card);
        return numWinningReceivedNumbers == 0 ? 0 : (long) Math.pow(2, numWinningReceivedNumbers - 1);
    }

    private static int getNumWinningReceivedNumbers(final Card card) {
        return (int) card.receivedNumbers().stream().filter(card.winningNumbers()::contains).count();
    }

    private record Card(int id, Set<Integer> winningNumbers, List<Integer> receivedNumbers) {

        static Card parse(final String line) {
            final int id = parseInt(line.substring(4, line.indexOf(":")).trim());
            final String winningNumbersStr = line.substring(line.indexOf(":") + 1, line.indexOf("|") - 1);
            final String receivedNumbersStr = line.substring(line.indexOf("|") + 2);
            final Set<Integer> winningNumbers = splitToStream(winningNumbersStr).map(Integer::parseInt).collect(toSet());
            final List<Integer> receivedNumbers = splitToStream(receivedNumbersStr).map(Integer::parseInt).toList();
            return new Card(id, winningNumbers, receivedNumbers);
        }

        @Override
        public String toString() {
            final String winningNumbersStr = winningNumbers.stream().map(String::valueOf).collect(joining(" "));
            final String receivedNumbersStr = receivedNumbers.stream().map(String::valueOf).collect(joining(" "));
            return "Card " + id + ": " + winningNumbersStr + " | " + receivedNumbersStr;
        }
    }
}
