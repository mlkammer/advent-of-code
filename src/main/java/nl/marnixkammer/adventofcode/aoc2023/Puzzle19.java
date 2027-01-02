package nl.marnixkammer.adventofcode.aoc2023;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.algo.GraphUtil;
import nl.marnixkammer.adventofcode.util.CondOperator;
import nl.marnixkammer.adventofcode.util.LongRange;

import java.util.*;
import java.util.stream.Stream;

import static java.lang.Integer.parseInt;
import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.util.Objects.requireNonNull;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle19 {

    private Map<String, Workflow> workflows;
    private List<Part> parts;

    static void main() {
        new Puzzle19().run();
    }

    private void run() {
        final List<String> paragraphs = readParagraphs("aoc2023/puzzle19_input.txt");
        workflows = splitToLinesStream(paragraphs.getFirst()).map(Workflow::parse)
                .collect(toMap(Workflow::id, identity()));
        parts = splitToLinesStream(paragraphs.getLast()).map(Part::parse).toList();
        log.debug("workflows (size {}): {}", workflows.size(), workflows);
        log.debug("parts (size {}): {}", parts.size(), parts);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        final String startId = "in";
        return parts.stream().filter(p -> isPartAccepted(p, startId))
                .mapToLong(Part::getRating).sum();
    }

    private Object part2() {
        // Find out if it's a tree first. If not, then our implementation (based on that assumption) would not yield a correct answer.
        final Map<Workflow, Set<Workflow>> graph = new HashMap<>();
        for (final Workflow workflow : workflows.values()) {
            final Stream<String> connectedWorkflowIds = Stream.concat(
                    workflow.rules().stream().map(Rule::then),
                    Stream.of(workflow.otherwise())
            ).filter(this::isWorkflowId);
            final Set<Workflow> connectedWorkflows = connectedWorkflowIds.map(workflows::get).collect(toSet());
            graph.put(workflow, connectedWorkflows);
        }
        final Workflow root = GraphUtil.getTreeRoot(graph);
        log.debug("Workflow tree root: {}", root);

        // Constrain the initial (full) ranges one by one, down the tree of workflows
        final PartRanges initialRanges = PartRanges.INITIAL;
        final List<PartRanges> constrained = constrainWithWorkflow(root, initialRanges);

        // Sum up the number of possible combinations for each range
        return constrained.stream().mapToLong(PartRanges::numPossibleCombinations).sum();
    }

    private List<PartRanges> constrainWithWorkflow(final String workflowId, final PartRanges initialRanges) {
        if (!isWorkflowId(workflowId)) {
            throw new IllegalArgumentException("Invalid workflow id: " + workflowId);
        }
        return constrainWithWorkflow(workflows.get(workflowId), initialRanges);
    }

    private List<PartRanges> constrainWithWorkflow(final Workflow workflow, final PartRanges initialRanges) {
        final List<PartRanges> result = new ArrayList<>();
        PartRanges ranges = initialRanges;

        // Go through all rules one by one
        for (final Rule rule : workflow.rules()) {
            // Define a narrower range based on the rule condition, if anything remains
            final Optional<PartRanges> constrainedOpt = ranges.constrain(rule, false);
            if (constrainedOpt.isEmpty()) {
                continue;
            }
            final PartRanges constrained = constrainedOpt.get();

            // If the rule has a "then" workflow, constrain that workflow with the narrower range
            if (isWorkflowId(rule.then())) {
                result.addAll(constrainWithWorkflow(rule.then(), constrained));
            } else if ("A".equals(rule.then())) {
                // If the rule has an "A", then the current range would be accepted, so add it to the result
                result.add(constrained);
            }

            // What range remains for the other rules is an inversion of the rule constraint
            final Optional<PartRanges> invertedOpt = ranges.constrain(rule, true);
            if (invertedOpt.isEmpty()) {
                break;
            }
            ranges = invertedOpt.get();
        }

        // If the workflow has an "otherwise" workflow, constrain that workflow with the remaining range
        final String otherwise = workflow.otherwise();
        if (isWorkflowId(otherwise)) {
            result.addAll(constrainWithWorkflow(otherwise, ranges));
            return result;
        }

        // If the workflow is otherwise accepted, then add the remaining range
        if ("A".equals(otherwise)) {
            result.add(ranges);
            return result;
        }

        // The workflow is otherwise rejected, so don't add the remaining range
        return result;
    }

    private boolean isWorkflowId(final String workflowId) {
        if ("A".equals(workflowId) || "R".equals(workflowId)) {
            return false;
        }
        return workflows.containsKey(workflowId);
    }

    private boolean isPartAccepted(final Part part, final String workflowId) {
        final Workflow workflow = requireNonNull(workflows.get(workflowId));
        final String nextWorkflowId = workflow.rules.stream()
                .filter(r -> r.isApplicable(part)).findFirst()
                .map(Rule::then).orElse(workflow.otherwise);
        if (nextWorkflowId.equals("A")) {
            log.trace("part {} Accepted by {}", part, workflowId);
            return true;
        }
        if (nextWorkflowId.equals("R")) {
            log.trace("part {} Rejected by {}", part, workflowId);
            return false;
        }
        return isPartAccepted(part, nextWorkflowId);
    }

    private record Workflow(String id, List<Rule> rules, String otherwise) {

        static Workflow parse(final String line) {
            final String id = line.substring(0, line.indexOf('{'));
            final List<String> rulesStr = splitToList(line.substring(line.indexOf('{') + 1, line.indexOf('}')), ",");
            final List<Rule> rules = rulesStr.stream().limit(rulesStr.size() - 1).map(Rule::parse).toList();
            final String otherwise = rulesStr.getLast();
            return new Workflow(id, rules, otherwise);
        }

        @Override
        public String toString() {
            return id + "{" + rules + ", " + otherwise + "}";
        }
    }

    private record Rule(char category, CondOperator operator, int operand, String then) {

        static Rule parse(final String str) {
            final char category = str.charAt(0);
            final CondOperator operator = CondOperator.parse(str.substring(1, 2));
            final int operand = parseInt(str.substring(2, str.indexOf(':')));
            final String then = str.substring(str.indexOf(':') + 1);
            return new Rule(category, operator, operand, then);
        }

        public boolean isApplicable(final Part part) {
            final int value = part.getValue(category);
            return switch (operator) {
                case GT -> value > operand;
                case LT -> value < operand;
            };
        }

        public Optional<LongRange> constrain(final LongRange range, final boolean invert) {
            long newMin = range.min();
            long newMax = range.max();
            if (invert) {
                switch (operator) {
                    case GT -> newMax = min(range.max(), operand);
                    case LT -> newMin = max(range.min(), operand);
                }
            } else {
                switch (operator) {
                    case GT -> newMin = max(range.min(), operand + 1);
                    case LT -> newMax = min(range.max(), operand - 1);
                }
            }
            if (newMin <= newMax && newMin >= PartRanges.MIN && newMax <= PartRanges.MAX) {
                return Optional.of(LongRange.of(newMin, newMax));
            } else {
                return Optional.empty();
            }
        }

        @Override
        public String toString() {
            return Character.toString(category) + operator + operand + ":" + then;
        }
    }

    private record Part(int x, int m, int a, int s) {

        static Part parse(final String line) {
            final String[] parts = line.substring(1, line.indexOf('}')).split(",");
            int x = parseInt(parts[0].substring(2));
            int m = parseInt(parts[1].substring(2));
            int a = parseInt(parts[2].substring(2));
            int s = parseInt(parts[3].substring(2));
            return new Part(x, m, a, s);
        }

        int getValue(final char category) {
            return switch (category) {
                case 'x' -> x;
                case 'm' -> m;
                case 'a' -> a;
                case 's' -> s;
                default -> throw new IllegalArgumentException("Invalid category: " + category);
            };
        }

        int getRating() {
            return x + m + a + s;
        }

        @Override
        public String toString() {
            return "{x=%d,m=%d,a=%d,s=%d}".formatted(x, m, a, s);
        }
    }

    private record PartRanges(LongRange x, LongRange m, LongRange a, LongRange s) {

        private static final long MIN = 1;
        private static final long MAX = 4000;
        private static final LongRange MIN_MAX = LongRange.of(MIN, MAX);
        static final PartRanges INITIAL = new PartRanges(MIN_MAX, MIN_MAX, MIN_MAX, MIN_MAX);

        Optional<PartRanges> constrain(final Rule rule, final boolean invert) {
            final char c = rule.category;
            final LongRange rangeToConstrain = getRange(c);
            final Optional<LongRange> constrainedOptional = rule.constrain(rangeToConstrain, invert);
            if (constrainedOptional.isEmpty()) {
                return Optional.empty();
            }
            final LongRange constrained = constrainedOptional.get();
            final PartRanges newRanges = new PartRanges(
                    c == 'x' ? constrained : x,
                    c == 'm' ? constrained : m,
                    c == 'a' ? constrained : a,
                    c == 's' ? constrained : s);
            return Optional.of(newRanges);
        }

        long numPossibleCombinations() {
            return x.numValues() * m.numValues() * a.numValues() * s.numValues();
        }

        private LongRange getRange(char category) {
            return switch (category) {
                case 'x' -> x;
                case 'm' -> m;
                case 'a' -> a;
                case 's' -> s;
                default -> throw new IllegalArgumentException("Invalid category: " + category);
            };
        }
    }
}
