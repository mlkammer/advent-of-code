package nl.marnixkammer.adventofcode.aoc2024;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BinaryOperator;
import java.util.stream.Stream;

import static java.lang.String.join;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;
import static nl.marnixkammer.adventofcode.aoc2024.Puzzle24.Operator.*;
import static nl.marnixkammer.adventofcode.util.Util.readLinesStream;

@Log4j2
class Puzzle24 {

    private static final Map<String, Boolean> inputs = readLinesStream("aoc2024/puzzle24_input.txt", Puzzle24::parseInputLine)
            .collect(toMap(Map.Entry::getKey, Map.Entry::getValue));
    private static final Map<String, Boolean> memoized = new HashMap<>();
    private static final Map<String, Operation> gates = readLinesStream("aoc2024/puzzle24_gates.txt", Puzzle24::parseGate)
            .collect(toMap(Operation::out, identity()));

    public static void main(final String... args) {
        log.info("inputs (size {}): {}", inputs.size(), inputs);
        log.info("gates (size {}): {}", gates.size(), gates.values());
        final Puzzle24 puzzle = new Puzzle24();

        final long x = puzzle.calcInputNumber('x');
        final long y = puzzle.calcInputNumber('y');
        final long z = puzzle.calcOutputNumber('z');
        log.info("result1: z={} (= x + y = {} + {})", z, x, y);

        final List<String> faultyGateKeys = puzzle.findFaultyGateKeys().sorted().toList();
        log.info("result2: {}", join(",", faultyGateKeys));
    }

    private Stream<String> findFaultyGateKeys() {
        return gates.values().stream()
                .filter(this::isFaultyGate)
                .map(gate -> gate.out);
    }

    private boolean isFaultyGate(final Operation c) {
        // 1. If there is output to a z-wire, the operator should always be XOR (unless it is the final bit).
        if (c.out.startsWith("z") && !c.out.equals("z45") && c.op != XOR) {
            return true;
        }
        // 2. If the output is not a z-wire and the inputs are not x and y, the operator shouldn't be XOR.
        final boolean inputsAreXandY = (c.in1.startsWith("x") || c.in1.startsWith("y"))
                && (c.in2.startsWith("x") || c.in2.startsWith("y"));
        if (!c.out.startsWith("z") && !inputsAreXandY && c.op == XOR) {
            return true;
        }
        // 3. If inputs are x and y (but not the first bit) and op is XOR, output should be the input of another XOR.
        final boolean isFirstBit = c.in1.endsWith("00") || c.in2.endsWith("00");
        if (inputsAreXandY && !isFirstBit && c.op == XOR && isNotInputOf(XOR, c.out)) {
            return true;
        }
        // 4. If inputs are x and y (but not the first bit) and op is AND, output should be the input of an OR.
        return (inputsAreXandY && !isFirstBit && c.op == AND && isNotInputOf(OR, c.out));
    }

    private boolean isNotInputOf(final Operator operator, final String key) {
        return gates.values().stream().noneMatch(gate ->
                gate.op == operator && (gate.in1.equals(key) || gate.in2.equals(key)));
    }

    private long calcInputNumber(final char prefix) {
        return calcNumber(inputs.keySet(), prefix);
    }

    private long calcOutputNumber(final char prefix) {
        return calcNumber(gates.keySet(), prefix);
    }

    private long calcNumber(final Set<String> keys, final char prefix) {
        final List<Boolean> bits = keys.stream()
                .filter(key -> key.charAt(0) == prefix)
                .sorted()
                .map(key1 -> calcValue(key1, gates))
                .toList().reversed();
        return bitsToNumber(bits);
    }

    private long bitsToNumber(final List<Boolean> bits) {
        final StringBuilder s = new StringBuilder();
        bits.forEach(bit -> s.append(bit ? '1' : '0'));
        return Long.parseLong(s.toString(), 2);
    }

    private boolean calcValue(final String key, final Map<String, Operation> operations) {
        if (memoized.containsKey(key)) {
            return memoized.get(key);
        } else if (inputs.containsKey(key)) {
            return inputs.get(key);
        }
        final Operation operation = operations.get(key);
        if (operation == null) {
            memoized.put(key, false);
            return false;
        }
        final boolean value = operation.op.apply(calcValue(operation.in1, operations), calcValue(operation.in2, operations));
        memoized.put(key, value);
        return value;
    }

    record Operation(String in1, String in2, Operator op, String out) {
        @Override
        public String toString() {
            return in1 + " " + op + " " + in2 + " -> " + out;
        }
    }

    @AllArgsConstructor
    enum Operator implements BinaryOperator<Boolean> {
        AND(Boolean::logicalAnd),
        OR(Boolean::logicalOr),
        XOR(Boolean::logicalXor);

        private final BinaryOperator<Boolean> operator;

        @Override
        public Boolean apply(final Boolean in1, final Boolean in2) {
            return operator.apply(in1, in2);
        }
    }

    private static Operation parseGate(final String line) {
        final String operation = line.substring(0, line.indexOf("->")).trim();
        final String in1 = operation.substring(0, operation.indexOf(" "));
        final String in2 = operation.substring(operation.lastIndexOf(" ") + 1);
        final Operator op = Operator.valueOf(operation.substring(operation.indexOf(" ") + 1, operation.lastIndexOf(" ")));
        final String out = line.substring(line.indexOf("->") + 2).trim();
        return new Operation(in1, in2, op, out);
    }

    private static Map.Entry<String, Boolean> parseInputLine(final String line) {
        final String key = line.substring(0, line.indexOf(':'));
        final String value = line.substring(line.indexOf(':') + 2);
        return Map.entry(key, "1".equals(value));
    }
}
