package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.lang.Integer.parseInt;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle13 {

    public static void main(final String... args) {
        final List<Machine> machines = parseMachines("aoc2024/puzzle13_input.txt");
        System.out.println("machines1: " + machines);
        final long result1 = calc(machines, 0);
        System.out.println("result1: " + result1);
        final long result2 = calc(machines, 10_000_000_000_000L);
        System.out.println("result2: " + result2);
    }

    private static long calc(final List<Machine> machines, final long prizeAddition) {
        long sum = 0L;
        final int numMachines = machines.size();
        for (int i = 0; i < numMachines; i++) {
            final Machine machine = machines.get(i);
            final long tokens = calcTokensNeeded(i, machine, prizeAddition);
            sum += tokens;
        }
        return sum;
    }

    private static long calcTokensNeeded(final int i, final Machine machine, final long prizeAddition) {
        return calcNumPresses(i, machine, prizeAddition)
                .map(numPresses -> (3 * numPresses.a) + numPresses.b)
                .orElse(0L);
    }

    private static Optional<Presses> calcNumPresses(final int i, final Machine machine, final long prizeAddition) {
        final int aX = machine.buttonA.x();
        final int aY = machine.buttonA.y();
        final int bX = machine.buttonB.x();
        final int bY = machine.buttonB.y();
        final long pX = prizeAddition + machine.prize.x();
        final long pY = prizeAddition + machine.prize.y();
        final double numBMaybe = (((double) pY / aY) - ((double) pX / aX)) / (((double) bY / aY) - ((double) bX / aX));
        final long numB = Math.round(numBMaybe);
        if (Math.abs(numBMaybe - numB) > 1e-3) {
            System.out.println("Machine " + (i + 1) + ": cannot win");
            return Optional.empty();
        }
        final long x = numB * bX;
        final long y = numB * bY;
        final long dX = pX - x;
        final long dY = pY - y;
        if (dX % aX == 0 && dY % aY == 0 && (dX / aX == dY / aY)) {
            final long numA = dX / aX;
            System.out.println("Machine " + (i + 1) + ": " + numA + " times A, " + numB + " times B");
            return Optional.of(new Presses(numA, numB));
        }
        System.out.println("Machine " + (i + 1) + ": cannot win");
        return Optional.empty();
    }

    private static List<Machine> parseMachines(final String resource) {
        final List<String> lines = readLines(resource);
        final List<Machine> machines = new ArrayList<>();
        for (int line = 0; line < lines.size(); line += 3) {
            final Button buttonA = parseButton(lines.get(line));
            final Button buttonB = parseButton(lines.get(line + 1));
            final Prize prize = parsePrize(lines.get(line + 2));
            machines.add(new Machine(buttonA, buttonB, prize));
        }
        return machines;
    }

    private static Button parseButton(final String line) {
        final int x = parseInt(line.substring(line.indexOf("X+") + 2, line.indexOf("Y+") - 2));
        final int y = parseInt(line.substring(line.indexOf("Y+") + 2));
        return new Button(x, y);
    }

    private static Prize parsePrize(final String line) {
        final long x = parseInt(line.substring(line.indexOf("X=") + 2, line.indexOf("Y=") - 2));
        final long y = parseInt(line.substring(line.indexOf("Y=") + 2));
        return new Prize(x, y);
    }

    record Machine(Button buttonA, Button buttonB, Prize prize) {
    }

    record Button(int x, int y) {
    }

    record Prize(long x, long y) {
    }

    record Presses(long a, long b) {
    }
}
