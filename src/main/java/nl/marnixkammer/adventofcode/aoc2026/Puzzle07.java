package nl.marnixkammer.adventofcode.aoc2026;

import com.microsoft.z3.Context;
import com.microsoft.z3.Expr;
import com.microsoft.z3.Model;
import com.microsoft.z3.RatNum;
import com.microsoft.z3.RealExpr;
import com.microsoft.z3.Solver;
import com.microsoft.z3.Status;
import lombok.Value;
import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.lang.Integer.parseInt;
import static java.util.Collections.emptySet;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle07 {

    private static final Pattern ID_AT_POS_PATTERN = Pattern.compile("^([A-Z]+) is at (\\d+),(\\d+)$");
    private static final Pattern ID_FROM_OTHER_ID_PATTERN = Pattern.compile("^([A-Z]+) is ([+-]\\d+),([+-]\\d+) from ([A-Z]+)$");
    private static final Pattern ID_BETWEEN_OTHER_IDS_PATTERN = Pattern.compile("^([A-Z]+) is between ([A-Z]+) and ([A-Z]+)$");

    private Map<String, Set<Instr>> instructionsById;

    static void main() {
        new Puzzle07().run();
    }

    private void run() {
        final List<Instr> input = readLines("aoc2026/puzzle07_input.txt", this::parseLine);
        log.debug("input (size {}): {}", input.size(), input);
        instructionsById = input.stream().collect(groupingBy(Instr::getId, toSet()));
        log.debug("instructionsById (size {}): {}", instructionsById.size(), instructionsById);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Position part1() {
        return findPosition("SHOVEL");
    }

    private Position part2() {
        try (final Context ctx = new Context()) {
            return findSolutionWithZ3(ctx, "X");
        }
    }

    private Position findPosition(final String startId) {
        // First pass: record all initial given positions in a separate map, and remove any instr for those IDs
        final Map<String, Set<Instr>> instructions = new HashMap<>();
        final Map<String, Position> found = new HashMap<>();
        instructionsById.forEach((id, instructionsForId) -> {
            instructionsForId.stream().filter(i -> i instanceof IdAtPos).map(i -> (IdAtPos) i).findFirst().ifPresent(i ->
                    found.put(id, i.getPos()));
            if (!found.containsKey(id)) {
                instructions.put(id, new HashSet<>(instructionsForId));
            }
        });

        // Second pass: also calculate the inverse of instructions and add them too
        final Map<String, Set<Instr>> inverseInstructions = new HashMap<>();
        instructions.forEach((_, instructionsForId) -> {
            instructionsForId.forEach(i -> {
                final Set<Instr> inverses = i.invert();
                inverses.forEach(inverse ->
                        inverseInstructions.computeIfAbsent(inverse.getId(), _ -> new HashSet<>()).add(inverse));
            });
        });
        inverseInstructions.forEach((id, inverses) ->
                instructions.computeIfAbsent(id, _ -> new HashSet<>()).addAll(inverses));

        // Every iteration, evaluate all instructions that can be evaluated now and remember which IDs we can explore next
        Set<String> foundIds = Set.copyOf(found.keySet());
        while (!found.containsKey(startId)) {
            final Set<String> newFoundIds = new HashSet<>();
            for (final String id : foundIds) {
                if (!instructions.containsKey(id)) {
                    continue;
                }
                final Set<Instr> instructionsForId = instructions.get(id);
                final Set<String> otherIds = instructionsForId.stream().flatMap(i -> i.getOtherIds().stream()).collect(toSet());
                for (final String otherId : otherIds) {
                    final Set<Instr> instrs = instructions.get(otherId);
                    if (instrs == null) {
                        continue;
                    }
                    for (final Instr instr : instrs) {
                        if (found.containsKey(instr.getId()) || !instr.canEvaluate(found)) {
                            continue;
                        }
                        final Position pos = instr.evaluate(found);
                        found.put(instr.getId(), pos);
                        newFoundIds.add(instr.getId());
                    }
                }
                instructions.remove(id);
            }
            foundIds = newFoundIds;
        }

        return found.get(startId);
    }

    private Position findSolutionWithZ3(final Context ctx, final String startId) {
        final Solver solver = ctx.mkSolver();
        final Map<String, PointVars> vars = new HashMap<>();
        final RealExpr two = ctx.mkReal(2);

        // Turn all instructions into equations for the Z3 solver
        for (final Instr instruction : instructionsById.values().stream().flatMap(Set::stream).toList()) {
            switch (instruction) {
                case IdAtPos idAtPos -> {
                    // Equations: IDr = row, IDc = col
                    final PointVars point = pointVars(ctx, vars, idAtPos.getId());
                    solver.add(ctx.mkEq(point.row(), ctx.mkReal(idAtPos.getPos().row())));
                    solver.add(ctx.mkEq(point.col(), ctx.mkReal(idAtPos.getPos().col())));
                }
                case IdFromOtherId idFromOtherId -> {
                    // Equations: ID1r = ID2r + drow, ID1c = ID2c + dcol
                    final PointVars point = pointVars(ctx, vars, idFromOtherId.getId());
                    final PointVars other = pointVars(ctx, vars, idFromOtherId.getOtherId());
                    solver.add(ctx.mkEq(point.row(), ctx.mkAdd(other.row(), ctx.mkReal(idFromOtherId.getDiff().row()))));
                    solver.add(ctx.mkEq(point.col(), ctx.mkAdd(other.col(), ctx.mkReal(idFromOtherId.getDiff().col()))));
                }
                case IdBetweenOtherIds idBetweenOtherIds -> {
                    // Equations: ID0r * 2 = ID1r + ID2r, ID0c * 2 = ID1c + ID2c
                    final PointVars point = pointVars(ctx, vars, idBetweenOtherIds.getId());
                    final PointVars other1 = pointVars(ctx, vars, idBetweenOtherIds.getOtherId1());
                    final PointVars other2 = pointVars(ctx, vars, idBetweenOtherIds.getOtherId2());
                    solver.add(ctx.mkEq(ctx.mkMul(point.row(), two), ctx.mkAdd(other1.row(), other2.row())));
                    solver.add(ctx.mkEq(ctx.mkMul(point.col(), two), ctx.mkAdd(other1.col(), other2.col())));
                }
                default -> throw new IllegalArgumentException("Unsupported instruction for Z3 solving: " + instruction);
            }
        }

        // Check whether the problem is satisfiable
        final Status status = solver.check();
        if (status != Status.SATISFIABLE) {
            throw new IllegalStateException("Problem not satisfiable even with Z3, status: " + status);
        }

        // Get the solved positions from the model and return the position for the requested ID
        final Model model = solver.getModel();
        final PointVars x = pointVars(ctx, vars, startId);
        return new Position(
                toInt(model.eval(x.row(), true)),
                toInt(model.eval(x.col(), true)));
    }

    private PointVars pointVars(final Context ctx, final Map<String, PointVars> vars, final String id) {
        return vars.computeIfAbsent(id, name -> new PointVars(
                ctx.mkRealConst(name + "_row"),
                ctx.mkRealConst(name + "_col")
        ));
    }

    private int toInt(final Expr<?> expr) {
        if (!(expr instanceof RatNum ratNum)) {
            throw new IllegalArgumentException("Expression is not a RatNum: " + expr);
        }
        return ratNum.getNumerator().getInt() / ratNum.getDenominator().getInt();
    }

    private record PointVars(RealExpr row, RealExpr col) {
    }

    private Instr parseLine(final String line) {
        final Matcher idAtPosMatcher = ID_AT_POS_PATTERN.matcher(line);
        if (idAtPosMatcher.matches()) {
            final String id = idAtPosMatcher.group(1);
            final int x = parseInt(idAtPosMatcher.group(2));
            final int y = parseInt(idAtPosMatcher.group(3));
            return IdAtPos.of(id, new Position(x, y));
        }

        final Matcher idFromOtherIdMatcher = ID_FROM_OTHER_ID_PATTERN.matcher(line);
        if (idFromOtherIdMatcher.matches()) {
            final String id = idFromOtherIdMatcher.group(1);
            final int dx = parseInt(idFromOtherIdMatcher.group(2));
            final int dy = parseInt(idFromOtherIdMatcher.group(3));
            final String otherId = idFromOtherIdMatcher.group(4);
            return IdFromOtherId.of(id, otherId, new Position(dx, dy));
        }

        final Matcher idBetweenOthersMatcher = ID_BETWEEN_OTHER_IDS_PATTERN.matcher(line);
        if (idBetweenOthersMatcher.matches()) {
            final String id = idBetweenOthersMatcher.group(1);
            final String otherId1 = idBetweenOthersMatcher.group(2);
            final String otherId2 = idBetweenOthersMatcher.group(3);
            return IdBetweenOtherIds.of(id, otherId1, otherId2);
        }

        throw new IllegalArgumentException("Unknown instruction line format: " + line);
    }

    interface Instr {
        String getId();
        Set<String> getOtherIds();
        boolean canEvaluate(final Map<String, Position> knownPositions);
        Position evaluate(final Map<String, Position> knownPositions);
        Set<Instr> invert();
    }

    @Value(staticConstructor = "of")
    static class IdAtPos implements Instr {
        String id;
        Position pos;

        @Override
        public String toString() {
            return id + " is at " + pos;
        }

        @Override
        public Set<String> getOtherIds() {
            return emptySet();
        }

        @Override
        public boolean canEvaluate(final Map<String, Position> knownPositions) {
            return true;
        }

        @Override
        public Position evaluate(final Map<String, Position> knownPositions) {
            return pos;
        }

        @Override
        public Set<Instr> invert() {
            throw new UnsupportedOperationException();
        }
    }

    @Value(staticConstructor = "of")
    static class IdFromOtherId implements Instr {
        String id;
        String otherId;
        Position diff;

        @Override
        public String toString() {
            return id + " is " + diff.toStringWithSignum() + " from " + otherId;
        }

        @Override
        public Set<String> getOtherIds() {
            return Set.of(otherId);
        }

        @Override
        public boolean canEvaluate(final Map<String, Position> knownPositions) {
            return knownPositions.containsKey(otherId);
        }

        @Override
        public Position evaluate(final Map<String, Position> knownPositions) {
            final Position otherPos = Optional.ofNullable(knownPositions.get(otherId)).orElseThrow(() ->
                    new IllegalArgumentException("Other id has no known position: " + otherId));
            return otherPos.add(diff);
        }

        public Set<Instr> invert() {
            return Set.of(IdFromOtherId.of(otherId, id, diff.negate()));
        }
    }

    @Value(staticConstructor = "of")
    static class IdBetweenOtherIds implements Instr {
        String id;
        String otherId1;
        String otherId2;

        @Override
        public String toString() {
            return id + " is between " + otherId1 + " and " + otherId2;
        }

        @Override
        public Set<String> getOtherIds() {
            return Set.of(otherId1, otherId2);
        }

        @Override
        public boolean canEvaluate(final Map<String, Position> knownPositions) {
            return knownPositions.containsKey(otherId1) && knownPositions.containsKey(otherId2);
        }

        @Override
        public Position evaluate(final Map<String, Position> knownPositions) {
            final Position otherPos1 = Optional.ofNullable(knownPositions.get(otherId1)).orElseThrow(() ->
                    new IllegalArgumentException("Other id has no known position: " + otherId1));
            final Position otherPos2 = Optional.ofNullable(knownPositions.get(otherId2)).orElseThrow(() ->
                    new IllegalArgumentException("Other id has no known position: " + otherId2));
            final Position diff = otherPos2.subtract(otherPos1);
            final Position halfDiff = new Position(diff.row() / 2, diff.col() / 2);
            return otherPos1.add(halfDiff);
        }

        @Override
        public Set<Instr> invert() {
            return Set.of(new IdTwiceAsFar(otherId1, otherId2, id), new IdTwiceAsFar(otherId2, otherId1, id));
        }
    }

    @Value(staticConstructor = "of")
    static class IdTwiceAsFar implements Instr {
        String id;
        String farthestId;
        String nearestId;

        @Override
        public String toString() {
            return id + " is twice as far from " + farthestId + " as from " + nearestId;
        }

        @Override
        public Set<String> getOtherIds() {
            return Set.of(farthestId, nearestId);
        }

        @Override
        public boolean canEvaluate(final Map<String, Position> knownPositions) {
            return knownPositions.containsKey(farthestId) && knownPositions.containsKey(nearestId);
        }

        @Override
        public Position evaluate(final Map<String, Position> knownPositions) {
            final Position farthestPos = Optional.ofNullable(knownPositions.get(farthestId)).orElseThrow(() ->
                    new IllegalArgumentException("Other id has no known position: " + farthestId));
            final Position nearestPos = Optional.ofNullable(knownPositions.get(nearestId)).orElseThrow(() ->
                    new IllegalArgumentException("Other id has no known position: " + nearestId));
            final Position diff = nearestPos.subtract(farthestPos);
            return nearestPos.add(diff);
        }

        @Override
        public Set<Instr> invert() {
            throw new UnsupportedOperationException();
        }
    }
}
