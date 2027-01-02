package nl.marnixkammer.adventofcode.aoc2023;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toUnmodifiableMap;
import static nl.marnixkammer.adventofcode.aoc2023.Puzzle20.Pulse.HIGH;
import static nl.marnixkammer.adventofcode.aoc2023.Puzzle20.Pulse.LOW;
import static nl.marnixkammer.adventofcode.util.Util.readLinesStream;
import static nl.marnixkammer.adventofcode.util.Util.splitToList;

@Log4j2
class Puzzle20 {

    private static final String BROADCASTER = "broadcaster";

    private Map<String, ? extends Module> modules;

    static void main() {
        new Puzzle20().run();
    }

    private void run() {
        modules = readLinesStream("aoc2023/puzzle20_input.txt", this::parseLine)
                .collect(toUnmodifiableMap(Module::getId, m -> m));
        addInputModuleIdsToConjunctionModules();
        log.debug("modules (size {}): {}", modules.size(), modules.values());
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        final List<SentPulse> sentPulses = pushButtonNTimes(1_000);
        log.trace("sentPulses (size {}): {}", sentPulses.size(), sentPulses);
        final long numHighPulses = sentPulses.stream().filter(p -> p.pulse() == HIGH).count();
        final long numLowPulses = sentPulses.stream().filter(p -> p.pulse() == LOW).count();
        return numHighPulses * numLowPulses;
    }

    private Object part2() {
        modules.values().forEach(Module::reset);
        return countButtonPressesNeededUntil(sentPulse ->
                sentPulse.pulse() == LOW && "rx".equals(sentPulse.toId()));
    }

    private List<SentPulse> pushButtonNTimes(final long numTimes) {
        final List<SentPulse> pulses = new ArrayList<>();
        for (long i = 0; i < numTimes; i++) {
            pushButton(_ -> false, pulses::add);
        }
        return pulses;
    }

    private long countButtonPressesNeededUntil(final Predicate<SentPulse> until) {
        long numPresses = 0;
        AtomicReference<SentPulse> lastSentPulse = new AtomicReference<>();
        for (long i = 0; i < Long.MAX_VALUE; i++) {
            pushButton(until, lastSentPulse::set);
            numPresses++;
            if (until.test(lastSentPulse.get())) {
                break;
            }
            if (numPresses % 1_000_000 == 0) {
                log.debug("numPresses: {}", numPresses);
            }
        }
        return numPresses;
    }

    private void pushButton(final Predicate<SentPulse> until, final Consumer<SentPulse> afterSentPulse) {
        // Send an initial LOW pulse to the button and then broadcast it.
        afterSentPulse.accept(new SentPulse("button", LOW, BROADCASTER));
        final List<SentPulse> pulses = modules.get(BROADCASTER).broadcast(LOW);

        // Then process each pulse, producing yet more pulses to process afterwards, until nothing is left to process.
        final List<SentPulse> toProcess = new ArrayList<>(pulses);
        while (!toProcess.isEmpty()) {
            final SentPulse pulse = toProcess.removeFirst();
            afterSentPulse.accept(pulse);
            if (until.test(pulse)) {
                return;
            }
            final Module module = modules.get(pulse.toId());
            if (module != null) {
                toProcess.addAll(module.sendPulse(pulse));
            }
        }
    }

    private Module parseLine(final String line) {
        final String id = line.substring(0, line.indexOf(' '));
        final List<String> outputIds = splitToList(line.substring(line.indexOf("->") + 3), ", ");
        return switch (id.charAt(0)) {
            case '%' -> new FlipFlopModule(id.substring(1), outputIds);
            case '&' -> new ConjunctionModule(id.substring(1), outputIds);
            case 'b' -> new BroadcastModule(id, outputIds);
            default -> throw new IllegalArgumentException("Unknown module type: " + id);
        };
    }

    private void addInputModuleIdsToConjunctionModules() {
        // For each conjunction module, see which input module IDs there are and set their initial input state to low pulse.
        final Map<String, Set<String>> inputIdsByModuleId = new HashMap<>();
        modules.forEach((moduleId, module) -> module.getOutputIds().forEach(outputId ->
                inputIdsByModuleId.computeIfAbsent(outputId, _ -> new HashSet<>()).add(moduleId)));
        modules.values().stream()
                .filter(module -> module instanceof ConjunctionModule)
                .map(ConjunctionModule.class::cast)
                .forEach(module ->
                        inputIdsByModuleId.get(module.getId()).forEach(inputId ->
                                module.lastInputs.put(inputId, LOW)));
    }

    @Data
    @RequiredArgsConstructor
    private static abstract sealed class Module permits BroadcastModule, FlipFlopModule, ConjunctionModule {
        final String id;
        final List<String> outputIds;

        @Override
        public String toString() {
            return id + " -> " + String.join(", ", outputIds);
        }

        void reset() {
            // No state to reset by default
        }

        abstract List<SentPulse> sendPulse(final SentPulse inputPulse);

        final List<SentPulse> broadcast(final Pulse outputPulse) {
            return outputIds.stream()
                    .map(outputId -> new SentPulse(id, outputPulse, outputId))
                    .toList();
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    private static final class BroadcastModule extends Module {
        public BroadcastModule(final String id, final List<String> outputs) {
            super(id, outputs);
        }

        @Override
        public String toString() {
            return super.toString();
        }

        @Override
        List<SentPulse> sendPulse(final SentPulse inputPulse) {
            return broadcast(inputPulse.pulse());
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    private static final class FlipFlopModule extends Module {
        boolean state = false;

        public FlipFlopModule(final String id, final List<String> outputs) {
            super(id, outputs);
        }

        @Override
        void reset() {
            state = false;
        }

        @Override
        List<SentPulse> sendPulse(final SentPulse inputPulse) {
            if (inputPulse.pulse() == HIGH) {
                return emptyList();
            }
            final Pulse outputPulse = state ? LOW : HIGH;
            state = !state;
            return broadcast(outputPulse);
        }

        @Override
        public String toString() {
            return "%" + super.toString();
        }
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    private static final class ConjunctionModule extends Module {
        Map<String, Pulse> lastInputs = new HashMap<>();
        boolean isAllHighInputs = false;

        public ConjunctionModule(final String id, final List<String> outputs) {
            super(id, outputs);
        }

        @Override
        void reset() {
            lastInputs.keySet().forEach(k -> lastInputs.put(k, LOW));
            isAllHighInputs = false;
        }

        @Override
        List<SentPulse> sendPulse(final SentPulse inputPulse) {
            lastInputs.put(inputPulse.fromId(), inputPulse.pulse());
            isAllHighInputs = inputPulse.pulse() != LOW && lastInputs.values().stream().allMatch(HIGH::equals);
            final Pulse outputPulse = isAllHighInputs ? LOW : HIGH;
            return broadcast(outputPulse);
        }

        @Override
        public String toString() {
            return "&" + super.toString();
        }
    }

    private record SentPulse(String fromId, Pulse pulse, String toId) {
        @Override
        public String toString() {
            return fromId + " -" + pulse + "-> " + toId;
        }
    }

    enum Pulse {
        HIGH, LOW;
    }
}
