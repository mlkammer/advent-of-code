package nl.marnixkammer.adventofcode.aoc2025;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.algo.LinearProgramming;

import java.util.*;
import java.util.stream.IntStream;

import static java.lang.String.join;
import static java.util.stream.Collectors.joining;
import static nl.marnixkammer.adventofcode.algo.LinearProgramming.optimizeWithSimplexSolver;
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
                    log.info("Found goal state for machine in {} presses: {}", newState.numButtonPresses, machine);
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
        // Optimization objective function: minimize the total number of button presses, where each button press is 1
        // Example: {1, 1, 1, 1, 1} in case of 5 buttons
        final int[] objectiveCoefficients = new int[machine.buttons.size()];
        Arrays.fill(objectiveCoefficients, 1);
        final LinearProgramming.ObjectiveFunction objectiveFunction = new LinearProgramming.ObjectiveFunction(objectiveCoefficients, LinearProgramming.GoalType.MINIMIZE);

        // Constraints: the buttons which include a joltage index have a coefficient of 1, and those should lead up to
        // the required joltage number for that joltage index.
        final List<LinearProgramming.LinearConstraint> linearConstraints = IntStream.range(0, machine.joltagesGoalState.joltages().length)
                .mapToObj(i -> {
                    // Example: {1, 1, 0, 0, 1} for a button if that button consists of joltage indexes 1, 2 and 4
                    final int[] buttonCoefficients = machine.buttons.stream()
                            .mapToInt(b -> b.indices.contains(i) ? 1 : 0)
                            .toArray();
                    final int joltageGoal = machine.joltagesGoalState.joltages()[i];
                    return new LinearProgramming.LinearConstraint(buttonCoefficients, LinearProgramming.Relationship.EQ, joltageGoal);
                }).toList();

        // Execute the solver
        final LinearProgramming.OptimizationResult optimizationResult = optimizeWithSimplexSolver(objectiveFunction, linearConstraints);
        final int[] pressesPerButton = optimizationResult.coefficients();
        final int numButtonPresses = optimizationResult.objectiveFunctionValue();
        log.info("Found goal state for machine in {} presses {}: {}", numButtonPresses, pressesPerButton, machine);
        final MachineJoltagesState state = calculateJoltageState(machine, pressesPerButton);
        if (state.isGoalState) {
            return numButtonPresses;
        } else {
            throw new IllegalStateException("Executed %s button presses for machine, but led to state %s instead of goal: %s"
                    .formatted(Arrays.toString(pressesPerButton), state.joltages, machine));
        }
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
