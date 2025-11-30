package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;

import static java.lang.String.format;
import static java.util.stream.Collectors.joining;

@Log4j2
class Puzzle17 {

    private static final long INITIAL_A = 30553366L;
    private static final List<Integer> PROGRAM = List.of(2,4,1,1,7,5,4,7,1,4,0,3,5,5,3,0);

    private static final long EXAMPLE_INITIAL_A = 117440L;
    private static final List<Integer> EXAMPLE_PROGRAM = List.of(0,3,5,4,3,0);

    public static void main(final String... args) {
        final List<Integer> output1 = calcOutputOfProgram(INITIAL_A, PROGRAM);
        final String result1 = output1.stream().map(Object::toString).collect(joining(",", "[", "]"));
        System.out.println("output 1: " + result1 + "\n");

        final List<Integer> exampleOutput = calcOutputOfProgram(EXAMPLE_INITIAL_A, EXAMPLE_PROGRAM);
        System.out.println("example output: " + exampleOutput + "\n");

        final List<Integer> part2Program = PROGRAM;
        final long startMs = System.currentTimeMillis();
        final long lowestA = findLowestAForProgramOfLength(part2Program);
        final long durationMs = System.currentTimeMillis() - startMs;
        System.out.printf("found lowest A=%d in %d ms, running program again: %s%n", lowestA, durationMs, part2Program);
        final List<Integer> output2 = new Computer(lowestA, false, false).runProgram(part2Program);
        System.out.println("output 2: " + output2);
    }

    private static List<Integer> calcOutputOfProgram(final long initialA, final List<Integer> program) {
        System.out.printf("Initial A=%d, program: %s%n", initialA, program);
        return new Computer(initialA, true, false).runProgram(program);
    }

    private static long findLowestAForProgramOfLength(final List<Integer> program) {
        long a = 0;
        SequencedSet<String> abitsSet = new LinkedHashSet<>();
        abitsSet.add(Long.toBinaryString(a));
        final int maxLength = program.size();
        for (int length = 1; length <= maxLength; length++) {
            int index = program.size() - length;
            final List<Integer> expectedOutput = program.subList(index, program.size());
            boolean matches = false;
            final SequencedSet<String> newAbits = new LinkedHashSet<>();
            for (final String abits : abitsSet) {
                for (int add = 0; add < 8; add++) {
                    final String tryAbits = abits + toBinaryStringWithLeadingZeros(add);
                    a = Long.parseLong(tryAbits, 2);
                    final List<Integer> output = new Computer(a).runProgram(program);
                    if (output.size() == length && output.equals(expectedOutput)) {
                        matches = true;
                        newAbits.add(tryAbits);
                        // System.out.printf("Found A=%d (%s) for length %d%n", a, tryAbits, length);
                    }
                }
            }
            if (!matches) {
                throw new IllegalStateException();
            }
            abitsSet = newAbits;
        }
        final String firstAbits = abitsSet.getFirst();
        a = Long.parseLong(firstAbits, 2);
        return a;
    }

    private static String toBinaryStringWithLeadingZeros(int i) {
        final String bits = Integer.toBinaryString(i);
        final int zeros = 3 - bits.length();
        return "0".repeat(zeros) + bits;
    }

    static class Computer {
        private long a;
        private long b;
        private long c;
        private int pointer = 0;
        private final List<Integer> output = new ArrayList<>();
        private final boolean logging;
        private final boolean detailedLogging;

        public Computer(final long a) {
            this(a, false, false);
        }

        public Computer(final long a, final boolean logging, final boolean detailedLogging) {
            this.a = a;
            b = 0;
            c = 0;
            this.logging = logging;
            this.detailedLogging = detailedLogging;
        }

        List<Integer> runProgram(final List<Integer> program) {
            while (pointer < program.size()) {
                int opcode = program.get(pointer);
                int operand = program.get(pointer + 1);
                final boolean jumped = performInstruction(opcode, operand);
                if (!jumped) {
                    pointer += 2;
                }
            }
            return output;
        }

        private void log(final String format, final Object... args) {
            if (logging) {
                System.out.printf(format, args);
            }
        }

        private void debug(final String format, final Object... args) {
            if (detailedLogging) {
                System.out.printf(format, args);
            }
        }

        private boolean performInstruction(final int opcode, final int operand) {
            log("[%d,%d], pointer: %02d, A bits: %s, registers: %s%n", opcode, operand, pointer, Long.toBinaryString(a), registersToString());
            boolean jumped = false;
            switch (opcode) {
                case 0 -> adv(operand);
                case 1 -> bxl(operand);
                case 2 -> bst(operand);
                case 3 -> jumped = jnz(operand);
                case 4 -> bxc();
                case 5 -> out(operand);
                case 6 -> bdv(operand);
                case 7 -> cdv(operand);
                default -> throw new UnsupportedOperationException("Unsupported opcode: " + opcode);
            }
            return jumped;
        }

        private String registersToString() {
            return format("A=%d, B=%d, C=%d", a, b, c);
        }

        private void adv(final int operand) {
            a = dvRegister('a', operand);
        }

        private long dvRegister(final char registerName, int operand) {
            final long combo = combo(operand);
            final long powered = (long) Math.pow(2, combo);
            final long result = Math.floorDiv(a, powered);
            debug("%sdv(%d): Set register %s to %d (= A / (2^%s)), registers: %s%n", registerName, operand, Character.toUpperCase(registerName), result, comboChar(operand), registersToString());
            return result;
        }

        private void bxl(final int operand) {
            b = b ^ operand;
            debug("bxl(%d): Set register B to %d (= B xor %d), registers: %s%n", operand, b, operand, registersToString());
        }

        private void bst(final int operand) {
            final long combo = combo(operand);
            b = combo % 8;
            debug("bst(%d): Set register B to %d (= %s %% 8), registers: %s%n", operand, b, comboChar(operand), registersToString());
        }

        private boolean jnz(final int operand) {
            if (a == 0) {
                debug("jnz(%d): Didn't jump (A=0)%n", operand);
                return false;
            }
            pointer = operand;
            debug("jnz(%d): Jumped to pointer: %d%n", operand, pointer);
            return true;
        }

        private void bxc() {
            b = b ^ c;
            debug("bxc(): Set register B to %d (= B xor C), registers: %s%n", b, registersToString());
        }

        private void out(final int operand) {
            final long combo = combo(operand);
            final int out = (int) (combo % 8);
            output.add(out);
            debug("out(%d): Outputted: %d (= %s %% 8)%n", operand, out, comboChar(operand));
        }

        private void bdv(final int operand) {
            b = dvRegister('b', operand);
        }

        private void cdv(final int operand) {
            c = dvRegister('c', operand);
        }

        private char comboChar(final int operand) {
            if (operand >= 0 && operand <= 3) {
                return Character.forDigit(operand, 10);
            } else if (operand == 4) {
                return 'A';
            } else if (operand == 5) {
                return 'B';
            } else if (operand == 6) {
                return 'C';
            }
            throw new UnsupportedOperationException("Operand " + operand + " not supported (yet)!");
        }

        private long combo(final int operand) {
            if (operand >= 0 && operand <= 3) {
                return operand;
            } else if (operand == 4) {
                return a;
            } else if (operand == 5) {
                return b;
            } else if (operand == 6) {
                return c;
            }
            throw new UnsupportedOperationException("Operand " + operand + " not supported (yet)!");
        }
    }
}
