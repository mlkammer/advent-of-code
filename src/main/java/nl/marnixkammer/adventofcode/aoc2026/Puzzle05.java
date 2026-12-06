package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;

import java.math.BigInteger;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Stream;

import static java.lang.Integer.parseInt;
import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.aoc2026.Puzzle05.IButton.createButton;
import static nl.marnixkammer.adventofcode.util.Util.readString;
import static nl.marnixkammer.adventofcode.util.Util.splitToStream;

@Log4j2
class Puzzle05 {

    private List<IButton> buttons;

    static void main() {
        new Puzzle05().run();
    }

    private void run() {
        buttons = splitToStream(readString("aoc2026/puzzle05_input.txt")).map(this::parseButton).toList();
        log.debug("input (size {}): {}", buttons.size(), buttons);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        final Map<BigInteger, List<IButton>> sequenceByResult = new HashMap<>();
        for (int presses = 1; presses <= 3; presses++) {
            calculateAllSequences(presses)
                    .forEach(sequence -> sequenceByResult.computeIfAbsent(calculateSequenceResult(sequence), k -> sequence));
        }
        sequenceByResult.forEach((result, sequence) -> {
            log.debug("Result {}: {}", result, sequence.stream().map(IButton::toString).collect(joining()));
        });
        return sequenceByResult.keySet().stream().mapToLong(BigInteger::longValue).sum();
    }

    private Object part2() {
        final Set<BigInteger> reachableNumbers = new HashSet<>();
        final SequencedSet<BigInteger> inputsToExplore = new LinkedHashSet<>();
        inputsToExplore.add(BigInteger.ZERO);
        while (!inputsToExplore.isEmpty()) {
            final BigInteger input = inputsToExplore.removeFirst();
            if (reachableNumbers.contains(input)) {
                continue;
            }
            reachableNumbers.add(input);
            calculateOutputsLimitedToFourDigits(input).forEach(inputsToExplore::add);
        }
        return reachableNumbers.stream().mapToLong(BigInteger::longValue).sum();
    }

    private Stream<BigInteger> calculateOutputsLimitedToFourDigits(final BigInteger input) {
        final boolean isZero = input.equals(BigInteger.ZERO);
        return buttons.stream()
                .filter(button -> !isZero || button.canChangeZero())
                .map(button -> button.apply(input))
                .filter(output -> output.toString().length() <= 4);
    }

    private BigInteger calculateSequenceResult(final List<IButton> sequence) {
        BigInteger result = BigInteger.ZERO;
        for (final IButton button : sequence) {
            if (!button.canChangeZero() && result.equals(BigInteger.ZERO)) {
                continue;
            }
            result = button.apply(result);
        }
        return result;
    }

    private Stream<List<IButton>> calculateAllSequences(int presses) {
        return calculateAllSequencesStartingWith(emptyList(), presses);
    }

    private Stream<List<IButton>> calculateAllSequencesStartingWith(final List<IButton> sequence, int remainingPresses) {
        return buttons.stream().flatMap(button -> {
            final List<IButton> extendedSequence = Stream.concat(sequence.stream(), Stream.of(button)).toList();
            if (remainingPresses == 1) {
                return Stream.of(extendedSequence);
            }
            return calculateAllSequencesStartingWith(extendedSequence, remainingPresses - 1);
        });
    }

    private IButton parseButton(final String buttonStr) {
        if (!buttonStr.startsWith("[") || !buttonStr.endsWith("]")) {
            throw new IllegalArgumentException("Invalid button string: " + buttonStr);
        }
        final String operation = buttonStr.substring(1, buttonStr.length() - 1);
        if (operation.startsWith("*")) {
            return createMultiplyButton(parseInt(operation.substring(1)));
        } else if (operation.startsWith("/")) {
            return createDivideButton(parseInt(operation.substring(1)));
        } else if (operation.contains("->")) {
            return createReplaceButton(parseInt(operation.substring(0, 1)), parseInt(operation.substring(3, 4)));
        } else if (operation.equals("oct")) {
            return createOctalButton();
        } else if (operation.equals("bksp")) {
            return createBackspaceButton();
        } else if (Character.isDigit(operation.charAt(0))) {
            return createAppendButton(parseInt(operation));
        }
        throw new IllegalArgumentException("Unknown button operation: " + operation);
    }

    static IButton createAppendButton(final int value) {
        return createButton(true,
                input -> input.multiply(BigInteger.TEN).add(BigInteger.valueOf(value)),
                String.valueOf(value));
    }

    static IButton createMultiplyButton(final int value) {
        return createButton(false,
                input -> input.multiply(BigInteger.valueOf(value)),
                "*" + value);
    }

    static IButton createDivideButton(final int value) {
        return createButton(false,
                input -> input.divide(BigInteger.valueOf(value)),
                "/" + value);
    }

    static IButton createReplaceButton(final int originalDigit, final int changedDigit) {
        return createButton(true,
                input -> new BigInteger(input.toString()
                .replace(Character.forDigit(originalDigit, 10), Character.forDigit(changedDigit, 10))),
                originalDigit + "->" + changedDigit);
    }

    static IButton createOctalButton() {
        return createButton(false,
                input -> new BigInteger(Long.toOctalString(input.longValue())),
                "oct");
    }

    static IButton createBackspaceButton() {
        return createButton(false,
                input -> input.divide(BigInteger.TEN),
                "bksp");
    }

    interface IButton {
        boolean canChangeZero();
        BigInteger apply(BigInteger input);
        String toDisplayString();

        static IButton createButton(final boolean canChangeZero, final Function<BigInteger, BigInteger> function, final String str) {
            return new IButton() {
                @Override
                public boolean canChangeZero() {
                    return canChangeZero;
                }

                @Override
                public BigInteger apply(final BigInteger input) {
                    return function.apply(input);
                }

                @Override
                public String toDisplayString() {
                    return "[" + str + "]";
                }

                @Override
                public String toString() {
                    return toDisplayString();
                }
            };
        }
    }
}
