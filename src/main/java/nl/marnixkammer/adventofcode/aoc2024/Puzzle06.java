package nl.marnixkammer.adventofcode.aoc2024;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.*;

import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.aoc2024.Puzzle06.State.*;
import static nl.marnixkammer.adventofcode.util.Util.readMatrix;

@Log4j2
class Puzzle06 {

    public static void main(final String... args) {
        final Lab lab = parseLab();
        final Puzzle06 puzzle = new Puzzle06();

        final long result1 = puzzle.calcNumVisitedPositions(lab);
        log.info("result1: {}", result1);
        final long result2 = puzzle.calcNumObstaclesCausingLoop();
        log.info("result2: {}", result2);
    }

    private static Lab parseLab() {
        return new Lab(readMatrix("aoc2024/puzzle06_input.txt", State::of));
    }

    private long calcNumVisitedPositions(final Lab lab) {
        final int count = moveGuardUntilOutOfBounds(lab);
        log.trace("Num moves made: {}", count);
        return lab.count(VISITED);
    }

    private long calcNumObstaclesCausingLoop() {
        final Lab initialLab = parseLab();
        moveGuardUntilOutOfBounds(initialLab);
        final List<Position> positions = initialLab.findPositions((pos, state) -> state == VISITED).toList();
        int placedObstacles = 0;
        for (final Position position : positions) {
            final Lab lab = parseLab();
            if (guardRunsIntoLoopWithObstacle(position, lab)) {
                placedObstacles++;
            }
        }
        return placedObstacles;
    }

    private boolean guardRunsIntoLoopWithObstacle(final Position position, final Lab lab) {
        if (lab.get(position) != EMPTY) {
            return false;
        }
        lab.set(position, OBSTACLE);
        log.trace("Extra obstacle placed in: {}", position);
        try {
            final int count = moveGuardUntilOutOfBounds(lab);
            log.trace("Num moves made: {}", count);
            return false;
        } catch (GuardInLoopException e) {
            log.trace("Guard ran into loop!");
            return true;
        }
    }

    private int moveGuardUntilOutOfBounds(final Lab lab) {
        int count = 0;
        final Map<Position, Set<Direction>> encounteredObstacles = new HashMap<>();
        while (moveGuard(lab, encounteredObstacles)) {
            count++;
            if (count > 10_000L) {
                throw new RuntimeException("Endless loop!");
            }
        }
        return count;
    }

    private boolean moveGuard(final Lab lab, final Map<Position, Set<Direction>> encounteredObstacles) {
        final Position oldPosition = lab.getGuardPosition();
        final Direction oldDirection = lab.getGuardDirection();
        Position tryPosition = oldPosition.move(oldDirection);
        if (!lab.exists(tryPosition)) {
            lab.set(oldPosition, VISITED);
            return false;
        }
        Direction newDirection = oldDirection;
        int numTurns = 0;
        while (lab.get(tryPosition) == OBSTACLE) {
            newDirection = newDirection.turnRight();
            tryPosition = oldPosition.move(newDirection);
            numTurns++;
            if (numTurns > 5) {
                throw new RuntimeException("turn loop!");
            }
        }
        final Position newPosition = oldPosition.move(newDirection);
        if (newDirection != oldDirection) {
            final Position triedPosition = oldPosition.move(oldDirection);
            if (encounteredObstacles.containsKey(triedPosition) && encounteredObstacles.get(triedPosition).contains(oldDirection)) {
                throw new GuardInLoopException();
            }
            if (!encounteredObstacles.containsKey(triedPosition)) {
                encounteredObstacles.put(triedPosition, new HashSet<>());
            }
            encounteredObstacles.get(triedPosition).add(oldDirection);
        }

        lab.set(oldPosition, VISITED);
        lab.set(newPosition, GUARD);
        lab.setGuardPosition(newPosition);
        lab.setGuardDirection(newDirection);
        return true;
    }

    static class GuardInLoopException extends RuntimeException {
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    private static class Lab extends Matrix<State> {
        private final Set<Position> obstacles;
        private final Position initialGuardPosition;
        private final Direction initialGuardDirection;

        private Position guardPosition;
        private Direction guardDirection;

        public Lab(final Matrix<State> states) {
            super(states);
            guardDirection = Direction.UP;
            final SequencedSet<Position> positions = states.positions();
            obstacles = positions.stream().filter(pos -> states.get(pos) == OBSTACLE).collect(toSet());
            guardPosition = positions.stream().filter(pos -> states.get(pos) == GUARD).findFirst().orElseThrow();
            initialGuardPosition = guardPosition;
            initialGuardDirection = guardDirection;
        }

        public long count(final State stateToCount) {
            return find(state -> state == stateToCount).count();
        }
    }

    enum State {
        EMPTY, OBSTACLE, VISITED, GUARD;

        public static State of(final char c) {
            return switch (c) {
                case '.' -> EMPTY;
                case '#' -> OBSTACLE;
                case '^' -> GUARD;
                default -> throw new IllegalArgumentException("Unknown state: " + c);
            };
        }

        @Override
        public String toString() {
            return switch (this) {
                case EMPTY -> ".";
                case OBSTACLE -> "#";
                case VISITED -> "X";
                case GUARD -> "^";
            };
        }
    }
}
