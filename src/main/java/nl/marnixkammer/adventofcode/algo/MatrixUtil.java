package nl.marnixkammer.adventofcode.algo;

import lombok.experimental.UtilityClass;
import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.LinkedHashSet;
import java.util.SequencedSet;
import java.util.Set;
import java.util.stream.Stream;

import static nl.marnixkammer.adventofcode.util.Direction.*;

@Log4j2
@UtilityClass
public class MatrixUtil {

    public static void floodFill(final Matrix<Character> grid, final Set<Position> initialCells, final char empty, final char filler) {
        final SequencedSet<Position> toVisit = new LinkedHashSet<>(initialCells);
        while (!toVisit.isEmpty()) {
            final Position pos = toVisit.removeFirst();
            grid.set(pos, filler);
            Stream.of(pos.move(UP), pos.move(RIGHT), pos.move(DOWN), pos.move(LEFT))
                    .filter(p -> grid.exists(p) && grid.get(p) == empty)
                    .forEach(toVisit::addLast);
        }
    }
}
