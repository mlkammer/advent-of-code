package nl.marnixkammer.adventofcode.util;

import lombok.Data;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toCollection;

@Data
public class Matrix<T> {

    private final List<List<T>> cells;
    private final int numRows;
    private final int numCols;

    protected Matrix() {
        this(emptyList());
    }

    public Matrix(final int numRows, final int numCols, final T emptyCell) {
        this((List<List<T>>) IntStream.range(0, numRows)
                .mapToObj(_ -> (List<T>) IntStream.range(0, numCols)
                        .mapToObj(_ -> emptyCell)
                        .collect(toCollection(ArrayList::new)))
                .collect(toCollection(ArrayList::new)));
    }

    public Matrix(final List<List<T>> cells) {
        this.cells = cells;
        numRows = cells.size();
        numCols = cells.getFirst().size();
    }

    protected Matrix(final Matrix<T> matrix) {
        this(matrix.cells);
    }

    public T get(final int row, final int col) {
        return get(new Position(row, col));
    }

    public T get(final Position position) {
        return cells.get(position.row()).get(position.col());
    }

    public boolean exists(final Position position) {
        return position.isWithinDimensions(numRows, numCols);
    }

    public boolean isOnEdge(final Position position) {
        if (!exists(position)) {
            return false;
        }
        return position.row() == 0 || position.col() == 0
                || position.row() == numRows - 1 || position.col() == numCols - 1;
    }

    public T set(final Position position, final T newCell) {
        return cells.get(position.row()).set(position.col(), newCell);
    }

    public Stream<T> stream() {
        return cells.stream().flatMap(List::stream);
    }

    public Stream<T> find(final Predicate<? super T> filter) {
        return stream().filter(filter);
    }

    public Optional<Position> findPosition(final Predicate<? super T> filter) {
        return findPositions((_, cell) -> filter.test(cell)).findFirst();
    }

    public Stream<Position> findPositions(final Predicate<? super T> filter) {
        return positions().stream().filter(pos -> filter.test(get(pos)));
    }

    public Stream<Position> findPositions(final BiPredicate<Position, ? super T> filter) {
        return positions().stream().filter(pos -> filter.test(pos, get(pos)));
    }

    public SequencedSet<Position> positions() {
        return toMap().sequencedKeySet();
    }

    public Stream<Position> corners() {
        return Stream.of(
                new Position(0, 0),
                new Position(0, numCols - 1),
                new Position(numRows - 1, numCols - 1),
                new Position(numRows - 1, 0));
    }

    public LinkedHashMap<Position, T> toMap() {
        final LinkedHashMap<Position, T> map = new LinkedHashMap<>();
        for (int r = 0; r < numRows; r++) {
            final List<T> row = cells.get(r);
            for (int c = 0; c < row.size(); c++) {
                map.put(new Position(r, c), row.get(c));
            }
        }
        return map;
    }

    public List<List<T>> getRows() {
        return cells;
    }

    public List<List<T>> getColumns() {
        return IntStream.range(0, numCols)
                .mapToObj(this::getColumn)
                .toList();
    }

    private List<T> getColumn(int col) {
        return IntStream.range(0, numRows)
                .mapToObj(row -> cells.get(row).get(col))
                .toList();
    }

    public void fillArea(final Position from, final Position to, final T cell) {
        int lowestRow = min(from.row(), to.row());
        int highestRow = max(from.row(), to.row());
        int lowestCol = min(from.col(), to.col());
        int highestCol = max(from.col(), to.col());
        for (int row = lowestRow; row <= highestRow; row++) {
            for (int col = lowestCol; col <= highestCol; col++) {
                set(new Position(row, col), cell);
            }
        }
    }

    public void flipHorizontally() {
        for (int r = 0; r < numRows; r++) {
            final List<T> row = cells.get(r);
            Collections.reverse(row);
        }
    }

    public void flipVertically() {
        Collections.reverse(cells);
    }

    public void rotateRight() {
        final List<List<T>> newCells = new ArrayList<>();
        for (int c = 0; c < numCols; c++) {
            final List<T> newRow = new ArrayList<>();
            for (int r = numRows - 1; r >= 0; r--) {
                newRow.add(cells.get(r).get(c));
            }
            newCells.add(newRow);
        }
        cells.clear();
        cells.addAll(newCells);
    }

    public Matrix<T> invert() {
        final Matrix<T> copy = new Matrix<>(numCols, numRows, null);
        for (int r = 0; r < numRows; r++) {
            final List<T> row = cells.get(r);
            for (int c = 0; c < row.size(); c++) {
                copy.set(new Position(c, r), row.get(c));
            }
        }
        return copy;
    }

    public Matrix<T> copy() {
        final Matrix<T> copy = new Matrix<>(numRows, numCols, null);
        for (int r = 0; r < numRows; r++) {
            final List<T> row = cells.get(r);
            for (int c = 0; c < row.size(); c++) {
                copy.set(new Position(r, c), row.get(c));
            }
        }
        return copy;
    }

    @Override
    public String toString() {
        return cells.stream()
                .map(row -> row.stream().map(Object::toString).collect(joining()))
                .collect(joining("\n"));
    }

    public String size() {
        return "(%dx%d)".formatted(numRows, numCols);
    }
}
