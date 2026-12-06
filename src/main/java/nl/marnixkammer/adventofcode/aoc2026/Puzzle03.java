package nl.marnixkammer.adventofcode.aoc2026;

import lombok.extern.log4j.Log4j2;
import nl.marnixkammer.adventofcode.util.Matrix;
import nl.marnixkammer.adventofcode.util.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

import static nl.marnixkammer.adventofcode.util.Util.readCharMatrix;
import static nl.marnixkammer.adventofcode.util.Util.readLines;

@Log4j2
class Puzzle03 {

    private Matrix<Character> forest;
    private List<List<Integer>> trees;

    static void main() {
        new Puzzle03().run();
    }

    private void run() {
        forest = readCharMatrix("aoc2026/puzzle03_input.txt");
        trees = readLines("aoc2026/puzzle03_input.txt", this::parseLine);
        log.trace("forest (size {}):\n{}", forest.size(), forest);
        log.debug("trees (size {}): {}", trees.size(), trees);
        final long start = System.currentTimeMillis();

        final var result1 = part1();
        log.info("part1: {}", result1);

        final var result2 = part2();
        log.info("part2: {}", result2);

        final long end = System.currentTimeMillis();
        log.info("Took {} ms.", (end - start));
    }

    private Object part1() {
        return calculateNumSquares(this::getOtherTreesOnSameRow);
    }

    private Object part2() {
        return calculateNumSquares(this::getOtherTreesInBottomRightQuadrant);
    }

    private int calculateNumSquares(final BiFunction<Position, List<Integer>, List<Position>> getOtherCandidateTrees) {
        int numSquares = 0;
        for (int row = 0; row < forest.getNumRows() - 1; row++) {
            final List<Integer> treesOnRow = trees.get(row);
            for (int i = 0; i < treesOnRow.size(); i++) {
                final int treeCol = treesOnRow.get(i);
                final Position tree = new Position(row, treeCol);
                final List<Integer> otherTreesOnRow = treesOnRow.subList(i + 1, treesOnRow.size());
                final List<Position> otherCandidateTrees = getOtherCandidateTrees.apply(tree, otherTreesOnRow);
                for (final Position otherTree : otherCandidateTrees) {
                    if (isSquare(tree, otherTree)) {
                        numSquares++;
                    }
                }
            }
        }
        return numSquares;
    }

    private boolean isSquare(final Position tree1, final Position tree2) {
        final int colDiff = tree2.col() - tree1.col();
        final int rowDiff = tree2.row() - tree1.row();
        final Position bottom = new Position(tree2.row() + colDiff, tree2.col() - rowDiff);
        final Position left = new Position(tree1.row() + colDiff, tree1.col() - rowDiff);
        return forest.exists(bottom) && forest.exists(left)
                && forest.get(bottom) == '#' && forest.get(left) == '#';
    }

    private List<Position> getOtherTreesOnSameRow(final Position tree, final List<Integer> otherTreesOnSameRow) {
        final List<Position> otherTrees = new ArrayList<>();
        for (final int col : otherTreesOnSameRow) {
            otherTrees.add(new Position(tree.row(), col));
        }
        return otherTrees;
    }

    private List<Position> getOtherTreesInBottomRightQuadrant(final Position tree, final List<Integer> otherTreesOnSameRow) {
        final List<Position> otherTrees = getOtherTreesOnSameRow(tree, otherTreesOnSameRow);
        for (int row = tree.row() + 1; row < forest.getNumRows(); row++) {
            final List<Integer> treesOnRow = trees.get(row);
            for (final int col : treesOnRow) {
                if (col > tree.col()) {
                    otherTrees.add(new Position(row, col));
                }
            }
        }
        return otherTrees;
    }

    private List<Integer> parseLine(final String line) {
        final List<Integer> indexesOfTrees = new ArrayList<>();
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '#') {
                indexesOfTrees.add(i);
            }
        }
        return indexesOfTrees;
    }
}
