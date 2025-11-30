package nl.marnixkammer.adventofcode.aoc2024;

import lombok.extern.log4j.Log4j2;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static java.util.Collections.unmodifiableList;
import static nl.marnixkammer.adventofcode.util.Util.readLines;
import static nl.marnixkammer.adventofcode.util.Util.reverseString;

@Log4j2
class Puzzle04 {

    private static final List<String> rows = readLines("aoc2024/puzzle04_input.txt", String::toUpperCase);

    private static final String WORD = "XMAS";
    private static final String MAS = "MAS";
    private static final List<List<String>> XMAS_COMBINATIONS = createXMasCombinations();

    public static void main(final String... args) {
        log.info("result1: {}", countXmasWordOccurrences());
        log.info("result2: {}", countCrossMasOccurrences());
    }

    private static long countXmasWordOccurrences() {
        return Stream.of(rows, columns(), diagonalsSlashed(), diagonalsBackslashed())
                .flatMap(List::stream)
                .mapToLong(row -> countWords(row) + countWords(reverseString(row)))
                .sum();
    }

    private static int countWords(final String row) {
        return (row.length() - row.replace(WORD, "").length()) / WORD.length();
    }

    private static long countCrossMasOccurrences() {
        final int numCols = rows.getFirst().length();
        int count = 0;
        for (int r = 0; r + MAS.length() <= rows.size(); r++) {
            for (int c = 0; c + MAS.length() <= numCols; c++) {
                if (containsCrossMasAt(r, c)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static boolean containsCrossMasAt(final int r, final int c) {
        final List<String> subMatrix = List.of(row(r, 0, c), row(r, 1, c), row(r, 2, c));
        return XMAS_COMBINATIONS.stream().anyMatch(subMatrix::equals);
    }

    private static String row(final int r, final int i, final int c) {
        final String row = rows.get(r + i).substring(c, c + MAS.length());
        if (i % 2 == 0) {
            return new String(new char[]{row.charAt(0), '.', row.charAt(2)});
        } else {
            return new String(new char[]{'.', row.charAt(1), '.'});
        }
    }

    private static List<List<String>> createXMasCombinations() {
        return List.of(
                List.of("M.S", ".A.", "M.S"),
                List.of("M.M", ".A.", "S.S"),
                List.of("S.M", ".A.", "S.M"),
                List.of("S.S", ".A.", "M.M"));
    }

    private static List<String> columns() {
        final int numColumns = rows.getFirst().length();
        final List<String> columns = new ArrayList<>();
        for (int c = 0; c < numColumns; c++) {
            final StringBuilder col = new StringBuilder();
            for (final String row : rows) {
                col.append(row.charAt(c));
            }
            columns.add(col.toString());
        }
        return unmodifiableList(columns);
    }

    private static List<String> diagonalsSlashed() {
        final int numColumns = rows.getFirst().length();
        final List<String> diagonalsSlashed = new ArrayList<>();
        int r = 0;
        int c = 0;
        while (r < rows.size()) {
            final StringBuilder diag = new StringBuilder();
            for (int i = 0; r - i >= 0; i++) {
                diag.append(rows.get(r - i).charAt(c + i));
            }
            diagonalsSlashed.add(diag.toString());
            r++;
        }
        while (c < numColumns) {
            final StringBuilder diag = new StringBuilder();
            for (int i = 1; c + i < numColumns; i++) {
                diag.append(rows.get(r - i).charAt(c + i));
            }
            diagonalsSlashed.add(diag.toString());
            c++;
        }
        return diagonalsSlashed.stream()
                .filter(diag -> diag.length() >= WORD.length())
                .toList();
    }

    private static List<String> diagonalsBackslashed() {
        final int numColumns = rows.getFirst().length();
        final List<String> diagonalsBackslashed = new ArrayList<>();
        int r = rows.size() - 1;
        int c = 0;
        while (r >= 0) {
            final StringBuilder diag = new StringBuilder();
            for (int i = 0; r + i < rows.size(); i++) {
                diag.append(rows.get(r + i).charAt(c + i));
            }
            diagonalsBackslashed.add(diag.toString());
            r--;
        }
        while (c < numColumns) {
            final StringBuilder diag = new StringBuilder();
            for (int i = 1; c + i < numColumns; i++) {
                diag.append(rows.get(r + i).charAt(c + i));
            }
            diagonalsBackslashed.add(diag.toString());
            c++;
        }
        return diagonalsBackslashed.stream()
                .filter(diag -> diag.length() >= WORD.length())
                .toList();
    }
}
