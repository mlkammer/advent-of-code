package nl.marnixkammer.adventofcode.util;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

import java.math.BigInteger;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.lang.Integer.parseInt;
import static java.util.Collections.unmodifiableMap;
import static java.util.Objects.requireNonNull;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.*;

@UtilityClass
public class Util {

    public static String reverseString(final String s) {
        return new StringBuilder(s).reverse().toString();
    }

    public static <T> List<T> readLines(final String resource, final Function<String, T> lineParseFunction) {
        return readLinesStream(resource, lineParseFunction).toList();
    }

    public static List<String> readLines(final String resource) {
        return readLinesStream(resource).toList();
    }

    public static int[] toDigits(final String string) {
        return toDigitStream(string).toArray();
    }

    public static IntStream toDigitStream(final String string) {
        return toCharStream(string).mapToInt(c -> c - '0');
    }

    public static Stream<Character> toCharStream(final String string) {
        final List<Character> chars = new ArrayList<>();
        final char[] charArray = string.toCharArray();
        for (char c : charArray) {
            chars.add(c);
        }
        return chars.stream();
    }

    public static List<String> splitToList(final String string) {
        return splitToStream(string).toList();
    }

    public static List<String> splitToList(final String string, final String delimiterRegex) {
        return splitToStream(string, delimiterRegex).toList();
    }

    public static List<String> splitToLines(final String multiline) {
        return splitToLinesStream(multiline).toList();
    }

    public static Stream<String> splitToLinesStream(final String multiline) {
        return splitToStream(multiline, "\r?\n");
    }

    public static Stream<String> splitToStream(final String string) {
        return splitToStream(string, " ");
    }

    public static Stream<String> splitToStream(final String string, final String delimiterRegex) {
        return Stream.of(string.split(delimiterRegex)).filter(s -> !s.isBlank());
    }

    public BigInteger concatNumbers(final int[] digits) {
        return new BigInteger(Arrays.stream(digits).mapToObj(d -> d + "").collect(joining()));
    }

    public static <T> Stream<T> readLinesStream(final String resource, final Function<String, T> lineParseFunction) {
        return readLinesStream(resource).map(lineParseFunction);
    }

    @SneakyThrows
    public static Stream<String> readLinesStream(final String resource) {
        final URL resourceUrl = requireNonNull(Util.class.getClassLoader().getResource(resource));
        return Files.readAllLines(Paths.get(resourceUrl.toURI())).stream()
                .filter(line -> !line.isBlank());
    }

    public static List<String> readParagraphs(final String resource) {
        return readParagraphsStream(resource).toList();
    }

    public static Stream<String> readParagraphsStream(final String resource) {
        return splitToStream(readStringWithLineBreaks(resource), "\r?\n\r?\n");
    }

    public static String readString(final String resource) {
        return readStringWithLineBreaks(resource).replaceAll("\\r?\\n", "").trim();
    }

    @SneakyThrows
    public static String readStringWithLineBreaks(final String resource) {
        final URL resourceUrl = requireNonNull(Util.class.getClassLoader().getResource(resource));
        return Files.readString(Paths.get(resourceUrl.toURI())).trim();
    }

    public static Matrix<Integer> readIntMatrix(final String resource) {
        return readMatrix(resource, c -> parseInt("" + c));
    }

    public static Matrix<Character> readCharMatrix(final String resource) {
        return readMatrix(resource, identity());
    }

    public static Matrix<Character> readCharMatrixFromLines(final List<String> lines) {
        return readMatrixFromLines(lines, identity());
    }

    public static <T> Matrix<T> readMatrix(final String resource, final BiFunction<Position, Character, T> cellParser) {
        return readMatrixFromLines(readLines(resource), cellParser);
    }

    public static <T> Matrix<T> readMatrixFromLines(final List<String> lines, final BiFunction<Position, Character, T> cellParser) {
        final List<List<T>> cells = new ArrayList<>();
        for (int row = 0; row < lines.size(); row++) {
            cells.add(readList(lines.get(row), row, cellParser));
        }
        return new Matrix<>(cells);
    }

    public static <T> Matrix<T> readMatrix(final String resource, final Function<Character, T> cellParseFunction) {
        return readMatrix(resource, (_, cell) -> cellParseFunction.apply(cell));
    }

    public static <T> Matrix<T> readMatrixFromLines(final List<String> lines, final Function<Character, T> cellParseFunction) {
        return readMatrixFromLines(lines, (_, cell) -> cellParseFunction.apply(cell));
    }

    public static Matrix<String> readMatrixSpaceSeparated(final String resource) {
        final List<String> lines = readLines(resource);
        final List<List<String>> cells = new ArrayList<>();
        for (final String line : lines) {
            cells.add(splitToList(line, " "));
        }
        return new Matrix<>(cells);
    }

    private static <T> List<T> readList(final String line, final int row, final BiFunction<Position, Character, T> cellParser) {
        final char[] chars = line.toCharArray();
        final List<T> cells = new ArrayList<>();
        for (int col = 0; col < line.length(); col++) {
            final Position position = new Position(row, col);
            cells.add(cellParser.apply(position, chars[col]));
        }
        return cells;
    }

    public static <T> Map<T, Set<T>> readDirectedGraph(final String resource, final String edgeSeparator, final Function<String, T> vertexParseFunction) {
        return readLinesStream(resource).collect(groupingBy(line -> vertexParseFunction.apply(line.substring(0, line.indexOf(edgeSeparator))),
                mapping(line -> vertexParseFunction.apply(line.substring(line.indexOf(edgeSeparator) + edgeSeparator.length())), toSet())));
    }

    public static <T> Map<T, Set<T>> readUndirectedGraph(final String resource, final String edgeSeparator, final Function<String, T> vertexParseFunction) {
        final Map<T, Set<T>> directedGraph = readDirectedGraph(resource, edgeSeparator, vertexParseFunction);
        return changeDirectedToUndirectedGraph(directedGraph);
    }

    public static <T> Map<T, Set<T>> changeDirectedToUndirectedGraph(final Map<T, Set<T>> directedGraph) {
        final Map<T, Set<T>> undirectedGraph = new HashMap<>(Map.copyOf(directedGraph));
        directedGraph.forEach((v1, v2s) -> v2s.forEach(v2 -> undirectedGraph.computeIfAbsent(v2, k -> new HashSet<>()).add(v1)));
        return unmodifiableMap(undirectedGraph);
    }

    public static Stream<Boolean> toStream(final boolean[] flags) {
        final List<Boolean> list = new ArrayList<>();
        for (final boolean flag : flags) {
            list.add(flag);
        }
        return list.stream();
    }

    public static <T> Set<Map.Entry<T, T>> findAllPairs(final Set<T> elements) {
        final List<T> list = elements.stream().toList();
        final Set<Map.Entry<T, T>> pairs = new LinkedHashSet<>();
        for (int i = 0; i < list.size(); i++) {
            final T element1 = list.get(i);
            for (int j = i + 1; j < list.size(); j++) {
                final T element2 = list.get(j);
                pairs.add(Map.entry(element1, element2));
            }
        }
        return pairs;
    }
}
