package nl.marnixkammer.adventofcode.aoc2024;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.SneakyThrows;
import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Direction;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.List;
import java.util.stream.Stream;

import static nl.marnixkammer.adventofcode.aoc2024.Puzzle15.Cell.*;
import static nl.marnixkammer.adventofcode.util.Direction.*;
import static nl.marnixkammer.adventofcode.util.Util.*;

@Log4j2
class Puzzle15 {

    private static final String MAP = "aoc2024/puzzle15_map.txt";
    private static final String DIRECTIONS = "aoc2024/puzzle15_directions.txt";

    public static void main(final String... args) {
        final List<Direction> directions = parseDirections(readString(DIRECTIONS));
        // System.out.println("directions: " + directions);

        final Matrix<CellPos> map1 = parseMap(MAP);
        System.out.printf("map1 initial:%n%s%n", map1);
        final long result1 = calc1(map1, directions);
        System.out.printf("map1 final:%n%s%n", map1);
        System.out.println("result1: " + result1);

        final Matrix<CellPos> map2 = parseMapAsWide(MAP);
        System.out.printf("map2 initial:%n%s%n", map2);
        final long result2 = calc2(map2, directions);
        System.out.printf("map2 final:%n%s%n", map2);
        System.out.println("result2: " + result2);
    }

    @SneakyThrows
    private static long calc2(final Matrix<CellPos> map, final List<Direction> directions) {
        CellPos robot = map.find(cell1 -> cell1.content == ROBOT).findFirst().orElseThrow();
        for (int i = 0; i < directions.size(); i++) {
            final Direction direction = directions.get(i);
            robot = moveRobotOnWideMap(map, robot, direction);
            // System.out.printf("After iteration %d, moved robot in direction %s:%n", (i + 1), direction.name());
            // System.out.println(map);
        };
        return map.find(cell -> cell.content == OBJECT_LEFTHALF)
                .mapToLong(Puzzle15::toCoordinateSum)
                .sum();
    }

    private static CellPos moveRobotOnWideMap(final Matrix<CellPos> map, final CellPos robot, final Direction direction) {
        final Position newPos = robot.pos.move(direction);
        final CellPos newCell = map.get(newPos);
        if (newCell.content == WALL) {
            return robot;
        }
        final boolean freeSpace = newCell.content == EMPTY
                || (canMoveObject(map, newCell, direction) && moveObject(map, newCell, direction));
        if (!freeSpace) {
            return robot;
        }
        robot.setContent(EMPTY);
        newCell.setContent(ROBOT);
        return newCell;
    }

    private static boolean moveObject(final Matrix<CellPos> map, final CellPos current, final Direction direction) {
        final Position position = current.pos;
        final Position targetPos = position.move(direction);
        if (current.content == WALL) {
            return false;
        }
        if (current.content == OBJECT) {
            throw new IllegalArgumentException("should not have single objects in this scenario!");
        }
        final List<CellPos> targetPositions;
        if (direction == LEFT || direction == RIGHT) {
            final Position position1 = targetPos.move(direction);
            targetPositions = List.of(map.get(position1));
        } else {
            final Direction secondCellDir = current.content == OBJECT_LEFTHALF ? RIGHT : LEFT;
            final Position position1 = targetPos.move(secondCellDir);
            targetPositions = List.of(map.get(targetPos),
                    map.get(position1));
        }
        if (targetPositions.stream().anyMatch(targetCell -> targetCell.content == WALL)) {
            return false;
        }
        final boolean allEmpty = targetPositions.stream().allMatch(targetCell ->
                targetCell.content == EMPTY || moveObject(map, targetCell, direction));
        if (!allEmpty) {
            return false;
        }
        if (direction == LEFT || direction == RIGHT) {
            final CellPos nearest = map.get(targetPos);
            final Position position1 = targetPos.move(direction);
            final CellPos furthest = map.get(position1);
            furthest.setContent(nearest.content);
            nearest.setContent(current.content);
            current.setContent(EMPTY);
            return true;
        }
        final Direction secondCellDir = current.content == OBJECT_LEFTHALF ? RIGHT : LEFT;
        final Position position1 = position.move(secondCellDir);
        final CellPos secondCurrent = map.get(position1);
        final CellPos firstTarget = targetPositions.get(0);
        final CellPos secondTarget = targetPositions.get(1);
        firstTarget.setContent(current.content);
        secondTarget.setContent(secondCurrent.content);
        current.setContent(EMPTY);
        secondCurrent.setContent(EMPTY);
        return true;
    }

    private static boolean canMoveObject(final Matrix<CellPos> map, final CellPos current, final Direction direction) {
        final Position targetPos = current.pos.move(direction);
        final Stream<CellPos> targetPositions;
        if (direction == LEFT || direction == RIGHT) {
            final Position position = targetPos.move(direction);
            targetPositions = Stream.of(map.get(position));
        } else {
            final Direction secondCellDir = current.content == OBJECT_LEFTHALF ? RIGHT : LEFT;
            final Position position = targetPos.move(secondCellDir);
            targetPositions = Stream.of(map.get(targetPos),
                    map.get(position));
        }
        return targetPositions.allMatch(targetCell -> targetCell.content != WALL
                && (targetCell.content == EMPTY || canMoveObject(map, targetCell, direction)));
    }

    private static long calc1(final Matrix<CellPos> map, final List<Direction> directions) {
        CellPos robot = map.find(cell1 -> cell1.content == ROBOT).findFirst().orElseThrow();
        for (int i = 0; i < directions.size(); i++) {
            final Direction direction = directions.get(i);
            robot = moveRobot(map, robot, direction);
            // System.out.printf("After iteration %d, moved robot in direction %s:%n", i, direction.name());
            // System.out.println(map);
        };
        return map.find(cell -> cell.content == OBJECT)
                .mapToLong(Puzzle15::toCoordinateSum)
                .sum();
    }

    private static CellPos moveRobot(final Matrix<CellPos> map, final CellPos robot, final Direction direction) {
        final Position newPos = robot.pos.move(direction);
        final CellPos newCell = map.get(newPos);
        if (newCell.content == WALL) {
            return robot;
        }
        if (newCell.content == EMPTY) {
            robot.setContent(EMPTY);
            newCell.setContent(ROBOT);
            return newCell;
        }
        final CellPos firstNonObject = findFirstNonObject(map, newPos.move(direction), direction);
        if (firstNonObject.content == WALL) {
            return robot;
        }
        if (firstNonObject.content == EMPTY) {
            firstNonObject.setContent(OBJECT);
            robot.setContent(EMPTY);
            newCell.setContent(ROBOT);
            return newCell;
        }
        throw new IllegalArgumentException("should never reach here!");
    }

    private static CellPos findFirstNonObject(final Matrix<CellPos> map, final Position position, final Direction direction) {
        final CellPos cell = map.get(position);
        if (cell.content != OBJECT && cell.content != OBJECT_LEFTHALF && cell.content != OBJECT_RIGHTHALF) {
            return cell;
        }
        return findFirstNonObject(map, position.move(direction), direction);
    }

    private static long toCoordinateSum(final CellPos cellPos) {
        return 100L * cellPos.pos.row() + cellPos.pos.col();
    }

    private static Matrix<CellPos> parseMapAsWide(final String resource) {
        final Matrix<CellPos> map = parseMap(resource);
        final List<List<CellPos>> splitCells = map.getCells().stream()
                .map(cells -> cells.stream().flatMap(Puzzle15::splitCell).toList())
                .toList();
        return new Matrix<>(splitCells);
    }

    private static Matrix<CellPos> parseMap(final String resource) {
        return readMatrix(resource, (position, c) -> new CellPos(position, parseCell(c)));
    }

    private static Stream<CellPos> splitCell(final CellPos cell) {
        final Position leftPos = new Position(cell.pos.row(), cell.pos.col() * 2);
        final Position rightPos = leftPos.move(RIGHT);
        final Cell left = cell.content == OBJECT ? OBJECT_LEFTHALF : cell.content;
        final Cell right = left == OBJECT_LEFTHALF ? OBJECT_RIGHTHALF : (left == ROBOT ? EMPTY : left);
        return Stream.of(new CellPos(leftPos, left), new CellPos(rightPos, right));
    }

    @Data
    @AllArgsConstructor
    private static class CellPos {
        final Position pos;
        Cell content;

        @Override
        public String toString() {
            return content.toString();
        }
    }

    enum Cell {
        WALL, OBJECT, ROBOT, EMPTY, OBJECT_LEFTHALF, OBJECT_RIGHTHALF;

        @Override
        public String toString() {
            return switch (this) {
                case WALL -> "#";
                case OBJECT -> "O";
                case ROBOT -> "@";
                case EMPTY -> ".";
                case OBJECT_LEFTHALF -> "[";
                case OBJECT_RIGHTHALF -> "]";
            };
        }
    }

    private static Cell parseCell(final char c) {
        return switch (c) {
            case '#' -> WALL;
            case '.' -> EMPTY;
            case 'O' -> OBJECT;
            case '@' -> ROBOT;
            case '[' -> OBJECT_LEFTHALF;
            case ']' -> OBJECT_RIGHTHALF;
            default -> throw new IllegalArgumentException("unknown cell: " + c);
        };
    }

    private static List<Direction> parseDirections(final String line) {
        return toCharStream(line).map(Puzzle15::parseDirection).toList();
    }

    private static Direction parseDirection(final char c) {
        return switch (c) {
            case '<' -> LEFT;
            case '>' -> RIGHT;
            case '^' -> UP;
            case 'v' -> DOWN;
            default -> throw new IllegalArgumentException("unknown direction: " + c);
        };
    }
}
