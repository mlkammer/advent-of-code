package nl.marnixkammer.adventofcode.algo;

import lombok.experimental.UtilityClass;
import lombok.extern.log4j.Log4j2;

import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Log4j2
@UtilityClass
public class LinearProgramming {

    private static final Logger LOG = Logger.getLogger(LinearProgramming.class.getName());

    public static OptimizationResult optimizeWithSimplexSolver(
            final ObjectiveFunction objectiveFunction,
            final List<LinearConstraint> constraints) {

        int numVariables = objectiveFunction.coefficients().length;
        int numConstraints = constraints.size();

        // Convert constraints to Fractions
        Fraction[][] A = new Fraction[numConstraints][numVariables];
        Fraction[] b = new Fraction[numConstraints];
        for (int i = 0; i < numConstraints; i++) {
            A[i] = constraints.get(i).toFractionArray();
            b[i] = constraints.get(i).getRightHandSide();
        }

        Fraction[] c = objectiveFunction.toFractionArray();

        // Two-phase simplex
        Fraction[] solution = twoPhaseSimplex(A, b, c, objectiveFunction.goalType());

        // Convert solution to integers
        int[] intSolution = new int[solution.length];
        for (int i = 0; i < solution.length; i++) {
            intSolution[i] = solution[i].intValue();
        }

        int objectiveValue = 0;
        for (int i = 0; i < solution.length; i++) {
            objectiveValue += intSolution[i] * objectiveFunction.coefficients()[i];
        }

        return new OptimizationResult(intSolution, objectiveValue);
    }

    private static Fraction[] twoPhaseSimplex(Fraction[][] A, Fraction[] b, Fraction[] c, GoalType goalType) {
        int m = A.length;
        int n = c.length;

        // Phase 1: add artificial variables
        Fraction[][] tableau = new Fraction[m + 1][n + m + 1];
        int[] basic = new int[m];
        for (int i = 0; i < m; i++) {
            System.arraycopy(A[i], 0, tableau[i], 0, n);
            for (int j = 0; j < m; j++) {
                tableau[i][n + j] = (i == j) ? Fraction.ONE : Fraction.ZERO; // artificial vars
            }
            tableau[i][n + m] = b[i];
            basic[i] = n + i;
        }

        // Objective for phase 1: minimize sum of artificial variables
        for (int j = n; j < n + m; j++) tableau[m][j] = Fraction.ONE;
        tableau[m][n + m] = Fraction.ZERO;

        System.out.println("--- Phase 1 Initial Tableau ---");
        printTableau(tableau);

        // Phase 1 Simplex
        simplex(tableau, basic);

        // Check feasibility
        if (!tableau[m][n + m].equals(Fraction.ZERO)) {
            throw new IllegalStateException("Problem infeasible");
        }

        // Remove artificial variables for phase 2
        Fraction[][] tableau2 = new Fraction[m + 1][n + 1];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                tableau2[i][j] = tableau[i][j];
            }
            tableau2[i][n] = tableau[i][n + m]; // RHS
        }

        // Phase 2 objective
        for (int j = 0; j < n; j++) {
            tableau2[m][j] = goalType == GoalType.MINIMIZE ? c[j].negate() : c[j];
        }
        tableau2[m][n] = Fraction.ZERO;

        // Update basic vars to only original ones
        for (int i = 0; i < m; i++) if (basic[i] >= n) basic[i] = -1;

        System.out.println("--- Phase 2 Initial Tableau ---");
        printTableau(tableau2);

        simplex(tableau2, basic);

        Fraction[] x = new Fraction[n];
        Arrays.fill(x, Fraction.ZERO);
        for (int i = 0; i < m; i++) {
            if (basic[i] >= 0 && basic[i] < n) x[basic[i]] = tableau2[i][n];
        }

        return x;
    }

    private static void simplex(Fraction[][] tableau, int[] basic) {
        int m = tableau.length - 1;
        int n = tableau[0].length - 1;

        int iter = 0;
        while (true) {
            System.out.println("Iteration " + iter++);
            printTableau(tableau);

            int pivotCol = -1;
            Fraction mostNegative = Fraction.ZERO;
            for (int j = 0; j < n; j++) {
                if (tableau[m][j].compareTo(mostNegative) < 0) {
                    mostNegative = tableau[m][j];
                    pivotCol = j;
                }
            }
            if (pivotCol == -1) break; // optimal

            int pivotRow = -1;
            Fraction minRatio = null;
            for (int i = 0; i < m; i++) {
                if (tableau[i][pivotCol].compareTo(Fraction.ZERO) > 0) {
                    Fraction ratio = tableau[i][n].divide(tableau[i][pivotCol]);
                    if (pivotRow == -1 || ratio.compareTo(minRatio) < 0) {
                        minRatio = ratio;
                        pivotRow = i;
                    }
                }
            }
            if (pivotRow == -1) throw new IllegalStateException("Problem unbounded");

            pivot(tableau, pivotRow, pivotCol);
            basic[pivotRow] = pivotCol;
        }
    }

    private static void pivot(Fraction[][] tableau, int pivotRow, int pivotCol) {
        int m = tableau.length;
        int n = tableau[0].length;

        Fraction pivotVal = tableau[pivotRow][pivotCol];
        for (int j = 0; j < n; j++) tableau[pivotRow][j] = tableau[pivotRow][j].divide(pivotVal);

        for (int i = 0; i < m; i++) {
            if (i == pivotRow) continue;
            Fraction factor = tableau[i][pivotCol];
            for (int j = 0; j < n; j++) {
                tableau[i][j] = tableau[i][j].subtract(factor.multiply(tableau[pivotRow][j]));
            }
        }
    }

    private static void printTableau(Fraction[][] tableau) {
        for (Fraction[] row : tableau) {
            for (Fraction val : row) System.out.print(val + "\t");
            System.out.println();
        }
        System.out.println("---");
    }

    // ---------------- Fraction class ----------------
    public static class Fraction implements Comparable<Fraction> {
        public static final Fraction ZERO = new Fraction(0);
        public static final Fraction ONE = new Fraction(1);
        private final long num;
        private final long den;

        public Fraction(long num) {
            this(num, 1);
        }

        public Fraction(long num, long den) {
            if (den == 0) throw new ArithmeticException("Division by zero");
            long g = gcd(num, den);
            this.num = den < 0 ? -num / g : num / g;
            this.den = den < 0 ? -den / g : den / g;
        }

        public Fraction add(Fraction o) {
            return new Fraction(this.num * o.den + o.num * this.den, this.den * o.den);
        }

        public Fraction subtract(Fraction o) {
            return new Fraction(this.num * o.den - o.num * this.den, this.den * o.den);
        }

        public Fraction multiply(Fraction o) {
            return new Fraction(this.num * o.num, this.den * o.den);
        }

        public Fraction divide(Fraction o) {
            return new Fraction(this.num * o.den, this.den * o.num);
        }

        public Fraction negate() {
            return new Fraction(-num, den);
        }

        public int intValue() {
            return (int) (num / den);
        }

        public int compareTo(Fraction o) {
            return Long.compare(this.num * o.den, this.den * o.num);
        }

        public boolean equals(Object o) {
            if (!(o instanceof Fraction)) return false;
            Fraction f = (Fraction) o;
            return this.num == f.num && this.den == f.den;
        }

        public String toString() {
            return den == 1 ? Long.toString(num) : num + "/" + den;
        }

        private static long gcd(long a, long b) {
            return b == 0 ? a : gcd(b, a % b);
        }
    }

    /* ===== DATA TYPES ===== */

    public record ObjectiveFunction(int[] coefficients, GoalType goalType) {

        // Converts int[] to Fraction[] for the solver
        public Fraction[] toFractionArray() {
            Fraction[] result = new Fraction[coefficients.length];
            for (int i = 0; i < coefficients.length; i++) {
                result[i] = new Fraction(coefficients[i]);
            }
            return result;
        }

        @Override
        public String toString() {
            return goalType + " " + toTermsString(coefficients);
        }
    }

    public enum GoalType {
        MAXIMIZE,
        MINIMIZE;

        @Override
        public String toString() {
            return name().toLowerCase();
        }
    }

    public record LinearConstraint(int[] coefficients, Relationship relationship, int value) {

        // Converts int[] to Fraction[] for the solver
        public Fraction[] toFractionArray() {
            Fraction[] result = new Fraction[coefficients.length];
            for (int i = 0; i < coefficients.length; i++) {
                result[i] = new Fraction(coefficients[i]);
            }
            return result;
        }

        // Gets the right-hand side as a Fraction
        public Fraction getRightHandSide() {
            return new Fraction(value);
        }

        @Override
        public String toString() {
            return toTermsString(coefficients) + " " + relationship + " " + value;
        }
    }

    public enum Relationship {
        EQ,
        LEQ,
        GEQ;

        @Override
        public String toString() {
            return switch (this) {
                case EQ -> "=";
                case LEQ -> "<=";
                case GEQ -> ">=";
            };
        }
    }

    public record OptimizationResult(int[] coefficients, int objectiveFunctionValue) {
        @Override
        public String toString() {
            return toTermsString(coefficients) + " = " + objectiveFunctionValue;
        }
    }

    private static String toTermsString(final int[] coefficients) {
        return IntStream.range(0, coefficients.length)
                .mapToObj(i -> coefficients[i] + "x" + (i + 1))
                .collect(Collectors.joining(" + "));
    }
}
