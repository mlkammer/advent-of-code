package nl.marnixkammer.adventofcode.aoc2025;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.*;

import static java.lang.String.join;
import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle10 {

    private List<Machine> machines;

    static void main() {
        new Puzzle10().run();
    }

    private void run() {
        machines = readLines("aoc2025/puzzle10_input.txt", Machine::parse);
        log.debug("machines (size {}): {}", machines.size(), machines);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        // Apparently too low: 18721
        // Apparently incorrect: 18768
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        return machines.stream().mapToInt(this::calcMinimumButtonPressesForLightsGoal).sum();
    }

    private int calcMinimumButtonPressesForLightsGoal(final Machine machine) {
        final List<MachineLightsState> states = new LinkedList<>();
        final Set<LightsState> memoized = new HashSet<>();
        states.add(MachineLightsState.initial(machine));
        while (!states.isEmpty()) {
            final MachineLightsState state = states.removeFirst();
            log.trace("state: {}", state);
            for (final Button button : machine.buttons) {
                final MachineLightsState newState = state.press(button);
                if (newState.isGoalState()) {
                    log.debug("Found goal state for machine in {} presses: {}", newState.numButtonPresses, machine);
                    return newState.numButtonPresses;
                } else if (!memoized.contains(newState.lights)) {
                    states.add(newState);
                    memoized.add(newState.lights);
                }
            }
        }
        throw new NoSuchElementException();
    }
    private Object part2() {
        return machines.stream().mapToInt(this::calcMinimumButtonPressesForJoltagesGoal).sum();
    }

    private int calcMinimumButtonPressesForJoltagesGoal(final Machine machine) {
        final int numCounters = machine.joltagesGoalState.joltages().length;
        final int numButtons = machine.buttons.size();
        final double[][] matrix = new double[numCounters][numButtons + 1];

        for (int counter = 0; counter < numCounters; counter++) {
            for (int button = 0; button < numButtons; button++) {
                matrix[counter][button] = machine.buttons.get(button).indices.contains(counter) ? 1 : 0;
            }
            matrix[counter][numButtons] = machine.joltagesGoalState.joltages()[counter];
        }

        final ReducedLinearSystem reducedLinearSystem = reduce(matrix, numButtons);
        final int[] maximumPressesByButton = maximumPressesByButton(machine);
        final int[] pressesPerButton = new int[numButtons];
        final int result = findMinimumIntegerSolution(
                machine,
                reducedLinearSystem,
                maximumPressesByButton,
                pressesPerButton,
                0
        );

        if (result == Integer.MAX_VALUE) {
            throw new NoSuchElementException("Could not find joltage solution for machine: " + machine);
        }

        log.debug("Found goal state for machine in {} presses: {}", result, machine);
        return result;
    }

    private ReducedLinearSystem reduce(final double[][] matrix, final int numVariables) {
        final int numRows = matrix.length;
        final int[] pivotRowByColumn = new int[numVariables];
        Arrays.fill(pivotRowByColumn, -1);

        int row = 0;
        for (int column = 0; column < numVariables && row < numRows; column++) {
            int pivotRow = row;
            while (pivotRow < numRows && Math.abs(matrix[pivotRow][column]) < 0.000000001) {
                pivotRow++;
            }

            if (pivotRow == numRows) {
                continue;
            }

            final double[] temp = matrix[row];
            matrix[row] = matrix[pivotRow];
            matrix[pivotRow] = temp;

            final double pivot = matrix[row][column];
            for (int c = column; c <= numVariables; c++) {
                matrix[row][c] /= pivot;
            }

            for (int r = 0; r < numRows; r++) {
                if (r == row) {
                    continue;
                }

                final double factor = matrix[r][column];
                if (Math.abs(factor) < 0.000000001) {
                    continue;
                }

                for (int c = column; c <= numVariables; c++) {
                    matrix[r][c] -= factor * matrix[row][c];
                }
            }

            pivotRowByColumn[column] = row;
            row++;
        }

        final List<Integer> freeColumns = new ArrayList<>();
        for (int column = 0; column < numVariables; column++) {
            if (pivotRowByColumn[column] == -1) {
                freeColumns.add(column);
            }
        }

        return new ReducedLinearSystem(matrix, pivotRowByColumn, freeColumns);
    }

    private int[] maximumPressesByButton(final Machine machine) {
        final int[] maximumPressesByButton = new int[machine.buttons.size()];

        for (int buttonIndex = 0; buttonIndex < machine.buttons.size(); buttonIndex++) {
            final Button button = machine.buttons.get(buttonIndex);
            int maximumPresses = Integer.MAX_VALUE;

            for (final int counterIndex : button.indices) {
                maximumPresses = Math.min(maximumPresses, machine.joltagesGoalState.joltages()[counterIndex]);
            }

            maximumPressesByButton[buttonIndex] = maximumPresses;
        }

        return maximumPressesByButton;
    }

    private int findMinimumIntegerSolution(final Machine machine, final ReducedLinearSystem reducedLinearSystem,
                                           final int[] maximumPressesByButton, final int[] pressesPerButton, final int freeVariableIndex) {
        if (freeVariableIndex == reducedLinearSystem.freeColumns.size()) {
            return calculatePivotVariablesAndValidate(machine, reducedLinearSystem, pressesPerButton);
        }

        final int buttonIndex = reducedLinearSystem.freeColumns.get(freeVariableIndex);
        int minimumPresses = Integer.MAX_VALUE;

        for (int presses = 0; presses <= maximumPressesByButton[buttonIndex]; presses++) {
            pressesPerButton[buttonIndex] = presses;

            final int candidate = findMinimumIntegerSolution(
                    machine,
                    reducedLinearSystem,
                    maximumPressesByButton,
                    pressesPerButton,
                    freeVariableIndex + 1
            );

            minimumPresses = Math.min(minimumPresses, candidate);
        }

        pressesPerButton[buttonIndex] = 0;
        return minimumPresses;
    }

    private int calculatePivotVariablesAndValidate(final Machine machine, final ReducedLinearSystem reducedLinearSystem, final int[] pressesPerButton) {
        final int numButtons = machine.buttons.size();

        for (int buttonIndex = 0; buttonIndex < numButtons; buttonIndex++) {
            final int pivotRow = reducedLinearSystem.pivotRowByColumn[buttonIndex];
            if (pivotRow == -1) {
                continue;
            }

            double value = reducedLinearSystem.matrix[pivotRow][numButtons];
            for (final int freeColumn : reducedLinearSystem.freeColumns) {
                value -= reducedLinearSystem.matrix[pivotRow][freeColumn] * pressesPerButton[freeColumn];
            }

            final int roundedValue = (int) Math.round(value);
            if (roundedValue < 0 || Math.abs(value - roundedValue) > 0.000000001) {
                return Integer.MAX_VALUE;
            }

            pressesPerButton[buttonIndex] = roundedValue;
        }

        final MachineJoltagesState state = calculateJoltageState(machine, pressesPerButton);
        if (!state.isGoalState) {
            return Integer.MAX_VALUE;
        }

        return Arrays.stream(pressesPerButton).sum();
    }

    private record ReducedLinearSystem(double[][] matrix, int[] pivotRowByColumn, List<Integer> freeColumns) {
    }

    private MachineJoltagesState calculateJoltageState(final Machine machine, final int[] pressesPerButton) {
        MachineJoltagesState state = MachineJoltagesState.initial(machine);
        for (int b = 0; b < pressesPerButton.length; b++) {
            final int numPresses =  pressesPerButton[b];
            final Button button = machine.buttons.get(b);
            for (int p = 0; p < numPresses; p++) {
                state = state.press(button);
            }
        }
        return state;
    }

    @Getter
    @RequiredArgsConstructor
    static class Machine {
        private final LightsState lightsGoalState;
        private final List<Button> buttons;
        private final JoltagesState joltagesGoalState;

        static Machine parse(final String line) {
            final String[] parts = line.split(" ");
            final LightsState lightsGoalState = LightsState.parse(parts[0]);
            final List<Button> buttons = Arrays.stream(parts).skip(1).limit(parts.length - 2)
                    .map(Button::parse).toList();
            final JoltagesState joltagesGoalState = JoltagesState.parse(parts[parts.length - 1]);
            return new Machine(lightsGoalState, buttons, joltagesGoalState);
        }

        int size() {
            return lightsGoalState.lights.length;
        }

        @Override
        public String toString() {
            final String buttonsStr = buttons.stream().map(Button::toString).collect(joining(" "));
            return join(" ", lightsGoalState.toString(), buttonsStr, joltagesGoalState.toString());
        }
    }

    private record MachineJoltagesState(Machine machine, int numButtonPresses, JoltagesState joltages,
                                        boolean isGoalState) {
        MachineJoltagesState(Machine machine, int numButtonPresses, JoltagesState joltages) {
            this(machine, numButtonPresses, joltages, joltages.equals(machine.joltagesGoalState));
        }

        static MachineJoltagesState initial(final Machine machine) {
            return new MachineJoltagesState(machine, 0, JoltagesState.empty(machine.size()));
        }

        MachineJoltagesState press(Button button) {
            return new MachineJoltagesState(machine, numButtonPresses + 1, joltages.press(button));
        }

        @Override
        public String toString() {
            return "(%d: %s)".formatted(numButtonPresses, joltages);
        }

        public boolean isValid() {
            return joltages.isValidForGoal(machine.joltagesGoalState);
        }
    }

    private record MachineLightsState(Machine machine, int numButtonPresses, LightsState lights) {

        static MachineLightsState initial(final Machine machine) {
            return new MachineLightsState(machine, 0, LightsState.empty(machine.size()));
        }

        MachineLightsState press(Button button) {
            return new MachineLightsState(machine, numButtonPresses + 1, lights.press(button));
        }

        boolean isGoalState() {
            return lights.equals(machine.lightsGoalState);
        }

        @Override
        public String toString() {
            return "(%d: %s)".formatted(numButtonPresses, lights);
        }
    }

    private record JoltagesState(int[] joltages) {

        static JoltagesState empty(final int length) {
            return new JoltagesState(new int[length]);
        }

        public static JoltagesState parse(String part) {
            final int[] state = splitToStream(part.substring(1, part.length() - 1), ",")
                    .mapToInt(Integer::parseInt).toArray();
            return new JoltagesState(state);
        }

        JoltagesState press(Button button) {
            final int[] modifiedJoltages = Arrays.copyOf(joltages, joltages.length);
            for (final int index : button.indices) {
                modifiedJoltages[index] = joltages[index] + 1;
            }
            return new JoltagesState(modifiedJoltages);
        }

        boolean isValidForGoal(final JoltagesState goal) {
            for (int i = 0; i < joltages.length; i++) {
                if (joltages[i] > goal.joltages[i]) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public String toString() {
            return Arrays.stream(joltages).mapToObj(String::valueOf)
                    .collect(joining(",", "{", "}"));
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            final JoltagesState other = (JoltagesState) o;
            return Arrays.equals(joltages, other.joltages);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(joltages);
        }
    }

    private record LightsState(boolean[] lights) {

        static LightsState empty(final int length) {
            return new LightsState(new boolean[length]);
        }

        static LightsState parse(final String part) {
            final boolean[] state = new boolean[part.length() - 2];
            for (int i = 1; i < part.length() - 1; i++) {
                state[i - 1] = (part.charAt(i) == '#');
            }
            return new LightsState(state);
        }

        LightsState press(Button button) {
            final boolean[] modifiedLights = Arrays.copyOf(lights, lights.length);
            for (final int index : button.indices) {
                modifiedLights[index] = !lights[index];
            }
            return new LightsState(modifiedLights);
        }

        @Override
        public String toString() {
            return toStream(lights).map(s -> s ? "#" : ".")
                    .collect(joining("", "[", "]"));
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            final LightsState other = (LightsState) o;
            return Arrays.equals(lights, other.lights);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(lights);
        }
    }

    private record Button(List<Integer> indices) {

        static Button parse(final String part) {
            return new Button(splitToStream(part.substring(1, part.length() - 1), ",")
                    .map(Integer::parseInt).toList());
        }

        @Override
        public String toString() {
            return indices.stream().map(String::valueOf).collect(joining(",", "(", ")"));
        }
    }
}
