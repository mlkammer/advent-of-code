package nl.marnixkammer.adventofcode.aoc2025;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.Iterator;
import java.util.Set;

import static java.util.stream.Collectors.toSet;
import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;

@Log4j2
class Puzzle04 {

    private Matrix<Character> input;

    static void main() {
        new Puzzle04().run();
    }

    private void run() {
        input = readCharMatrix("aoc2025/puzzle04_input.txt");
        log.trace("input: {}", input);
        final long start = System.currentTimeMillis();

        final long result1 = part1();
        log.info("part1: {}", result1);

        final long result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private long part1() {
        return input.findPositions((_, c) -> c == '@')
                .mapToInt(pos -> isAccessible(pos) ? 1 : 0)
                .sum();
    }

    private boolean isAccessible(final Position pos) {
        int paperCount = 0;
        for (int row = pos.row() - 1; row <= pos.row() + 1; row++) {
            for (int col = pos.col() - 1; col <= pos.col() + 1; col++) {
                final Position toCheck = new Position(row, col);
                if (input.exists(toCheck) && !toCheck.equals(pos) && input.get(toCheck) == '@') {
                    paperCount++;
                }
                if (paperCount >= 4) {
                    return false;
                }
            }
        }
        return true;
    }

    private long part2() {
        final Set<Position> papers = getPapers();
        final long initialPaperCount = papers.size();
        long removed;
        do {
            removed = removePapers(papers);
        } while (removed > 0);
        final long finalPaperCount = getPapers().size();
        return initialPaperCount - finalPaperCount;
    }

    private Set<Position> getPapers() {
        return input.findPositions((_, c) -> c == '@').collect(toSet());
    }

    private long removePapers(final Set<Position> papers) {
        long removed = 0;
        final Iterator<Position> iter = papers.iterator();
        while (iter.hasNext()) {
            final Position pos = iter.next();
            if (isAccessible(pos)) {
                iter.remove();
                input.set(pos, '.');
                removed++;
            }
        }
        return removed;
    }
}
