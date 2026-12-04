package nl.marnixkammer.adventofcode.algo;

import lombok.experimental.UtilityClass;
import lombok.extern.log4j.Log4j2;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Log4j2
@UtilityClass
public class LinearProgrammingWorkingForExample {

    public static OptimizationResult optimizeWithSimplexSolver(
            final ObjectiveFunction objectiveFunction,
            final List<LinearConstraint> constraints) {

        Objects.requireNonNull(objectiveFunction, "objectiveFunction");
        Objects.requireNonNull(constraints, "constraints");
        System.out.println("Goal: " + objectiveFunction + ", under constraints: " + constraints);

        final int numOriginalVars = objectiveFunction.coefficients().length;

        // Count auxiliary variables
        int slackCount = 0;
        int surplusCount = 0;
        int artificialCount = 0;
        for (LinearConstraint c : constraints) {
            switch (c.relationship()) {
                case LEQ -> slackCount++;
                case GEQ -> {
                    surplusCount++;
                    artificialCount++;
                }
                case EQ -> artificialCount++;
            }
        }

        int totalVars = numOriginalVars + slackCount + surplusCount + artificialCount;
        int rows = constraints.size();
        int cols = totalVars + 1; // RHS

        Fraction[][] tableau = new Fraction[rows + 1][cols];
        for (int r = 0; r <= rows; r++) {
            for (int c = 0; c < cols; c++) tableau[r][c] = Fraction.ZERO;
        }

        // Variable names for debugging
        String[] varNames = new String[totalVars];
        Arrays.fill(varNames, "");

        for (int j = 0; j < numOriginalVars; j++) varNames[j] = "x" + (j + 1);

        final int surplusIndex = numOriginalVars + slackCount;
        final int artificialIndex = numOriginalVars + slackCount + surplusCount;

        int slackUsed = 0, surplusUsed = 0, artificialUsed = 0;
        int[] basis = new int[rows];
        Arrays.fill(basis, -1);

        // Fill constraints
        for (int r = 0; r < rows; r++) {
            LinearConstraint c = constraints.get(r);
            int[] coeffs = c.coefficients();
            for (int j = 0; j < numOriginalVars; j++) tableau[r][j] = Fraction.of(coeffs[j]);

            switch (c.relationship()) {
                case LEQ -> {
                    int col = numOriginalVars + slackUsed;
                    tableau[r][col] = Fraction.ONE;
                    varNames[col] = "s" + (slackUsed + 1);
                    basis[r] = col;
                    slackUsed++;
                }
                case GEQ -> {
                    int colSur = surplusIndex + surplusUsed;
                    int colArt = artificialIndex + artificialUsed;
                    tableau[r][colSur] = Fraction.of(-1);
                    varNames[colSur] = "sur" + (surplusUsed + 1);
                    surplusUsed++;

                    tableau[r][colArt] = Fraction.ONE;
                    varNames[colArt] = "a" + (artificialUsed + 1);
                    basis[r] = colArt;
                    artificialUsed++;
                }
                case EQ -> {
                    int colArt = artificialIndex + artificialUsed;
                    tableau[r][colArt] = Fraction.ONE;
                    varNames[colArt] = "a" + (artificialUsed + 1);
                    basis[r] = colArt;
                    artificialUsed++;
                }
            }
            tableau[r][cols - 1] = Fraction.of(c.value());
        }

        // Phase 1: minimize sum of artificial variables
        if (artificialCount > 0) {
            Fraction[] phase1Obj = new Fraction[cols];
            Arrays.fill(phase1Obj, Fraction.ZERO);
            for (int i = 0; i < artificialCount; i++) phase1Obj[artificialIndex + i] = Fraction.ONE;

            // Convert to canonical
            Fraction[] objRow = Arrays.copyOf(phase1Obj, cols);
            for (int r = 0; r < rows; r++) {
                int bcol = basis[r];
                if (bcol >= artificialIndex && bcol < artificialIndex + artificialCount) {
                    for (int c = 0; c < cols; c++)
                        objRow[c] = objRow[c].subtract(tableau[r][c]);
                }
            }
            System.arraycopy(objRow, 0, tableau[rows], 0, cols);

            System.out.println("\n--- Phase 1 Initial Tableau ---");
            printTableau(tableau, basis, varNames);

            boolean ok = simplexOptimizeTableau(tableau, rows, cols, basis, false, varNames);
            if (!ok) throw new IllegalStateException("Phase 1 infeasible.");

            Fraction phase1Value = tableau[rows][cols - 1];
            if (!phase1Value.isZero()) throw new IllegalStateException("LP infeasible (Phase 1 > 0).");

            // Remove artificial variables for Phase 2
            int newTotalVars = totalVars - artificialCount;
            int newCols = newTotalVars + 1;
            Fraction[][] newTableau = new Fraction[rows + 1][newCols];
            String[] newVarNames = new String[newTotalVars];
            Arrays.fill(newVarNames, "");

            // Copy columns
            int nc;
            for (int r = 0; r < rows; r++) {
                nc = 0;
                for (int c = 0; c < totalVars; c++) {
                    if (c >= artificialIndex && c < artificialIndex + artificialCount) continue;
                    newTableau[r][nc++] = tableau[r][c];
                }
                newTableau[r][newCols - 1] = tableau[r][cols - 1];
            }
            System.arraycopy(varNames, 0, newVarNames, 0, artificialIndex);
            System.arraycopy(varNames, artificialIndex + artificialCount, newVarNames, artificialIndex, totalVars - (artificialIndex + artificialCount));

            // Update basis
            for (int r = 0; r < rows; r++) {
                int bcol = basis[r];
                if (bcol >= artificialIndex && bcol < artificialIndex + artificialCount) basis[r] = -1;
                else if (bcol > (artificialIndex + artificialCount - 1)) basis[r] -= artificialCount;
            }

            tableau = newTableau; totalVars = newTotalVars; cols = newCols; varNames = newVarNames;
        }

        // Phase 2: real objective
        Fraction[] objCoeffs = new Fraction[cols];
        Arrays.fill(objCoeffs, Fraction.ZERO);
        for (int j = 0; j < numOriginalVars; j++) objCoeffs[j] = Fraction.of(objectiveFunction.coefficients()[j]).negate();

        System.arraycopy(objCoeffs, 0, tableau[rows], 0, cols - 1);
        tableau[rows][cols - 1] = Fraction.ZERO;

        // Make canonical
        for (int r = 0; r < rows; r++) {
            int bcol = basis[r];
            if (bcol >= 0 && bcol < cols - 1) {
                Fraction coef = tableau[rows][bcol];
                if (!coef.isZero()) {
                    for (int c = 0; c < cols; c++) tableau[rows][c] = tableau[rows][c].subtract(coef.multiply(tableau[r][c]));
                }
            }
        }

        System.out.println("\n--- Phase 2 Initial Tableau ---");
        printTableau(tableau, basis, varNames);

        boolean ok = simplexOptimizeTableau(tableau, rows, cols, basis, true, varNames);
        if (!ok) throw new IllegalStateException("Phase 2 unbounded.");

        int[] solution = new int[numOriginalVars];
        for (int r = 0; r < rows; r++) {
            int bcol = basis[r];
            if (bcol >= 0 && bcol < numOriginalVars) solution[bcol] = tableau[r][cols - 1].toRoundedInt();
        }

        int objValue = 0;
        for (int j = 0; j < numOriginalVars; j++) objValue += objectiveFunction.coefficients()[j] * solution[j];

        OptimizationResult result = new OptimizationResult(solution, objValue);
        System.out.println("\nOptimization Result: " + result);
        return result;
    }

    private static boolean simplexOptimizeTableau(Fraction[][] tableau, int rows, int cols, int[] basis, boolean maximize, String[] varNames) {
        int maxIter = 1000;
        for (int iter = 0; iter < maxIter; iter++) {
            int entering = -1;
            Fraction best = Fraction.ZERO;
            for (int j = 0; j < cols - 1; j++) {
                Fraction coef = tableau[rows][j];
                if (maximize && coef.compareTo(Fraction.ZERO) > 0) entering = j;
                else if (!maximize && coef.compareTo(Fraction.ZERO) < 0) entering = j;
            }
            if (entering == -1) return true;

            int leaving = -1;
            Fraction minRatio = null;
            for (int r = 0; r < rows; r++) {
                Fraction a = tableau[r][entering];
                if (a.compareTo(Fraction.ZERO) > 0) {
                    Fraction ratio = tableau[r][cols - 1].divide(a);
                    if (leaving == -1 || ratio.compareTo(minRatio) < 0) { leaving = r; minRatio = ratio; }
                }
            }
            if (leaving == -1) return false;

            pivot(tableau, rows, cols, leaving, entering);
            basis[leaving] = entering;

            System.out.println("\nIteration " + iter + " Pivot: row " + leaving + ", col " + entering);
            printTableau(tableau, basis, varNames);
        }
        throw new IllegalStateException("Simplex exceeded max iterations");
    }

    private static void pivot(Fraction[][] tableau, int rows, int cols, int pivotRow, int pivotCol) {
        Fraction pivotVal = tableau[pivotRow][pivotCol];
        for (int c = 0; c < cols; c++) tableau[pivotRow][c] = tableau[pivotRow][c].divide(pivotVal);
        for (int r = 0; r <= rows; r++) {
            if (r == pivotRow) continue;
            Fraction f = tableau[r][pivotCol];
            for (int c = 0; c < cols; c++) tableau[r][c] = tableau[r][c].subtract(f.multiply(tableau[pivotRow][c]));
        }
    }

    private static void printTableau(Fraction[][] tableau, int[] basis, String[] varNames) {
        for (int r = 0; r < tableau.length; r++) {
            if (r == tableau.length - 1) System.out.print("Obj | ");
            else System.out.print("B" + (basis[r] >= 0 ? varNames[basis[r]] : "-") + " | ");
            for (Fraction f : tableau[r]) System.out.print(f + "\t");
            System.out.println();
        }
    }

    /* ===== DATA TYPES ===== */

    public record ObjectiveFunction(int[] coefficients, GoalType goalType) {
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

    /**
     * ====================== Fraction class ======================
     */
    private static final class Fraction implements Comparable<Fraction> {
        final BigInteger num, den;
        static final Fraction ZERO = new Fraction(BigInteger.ZERO, BigInteger.ONE);
        static final Fraction ONE = new Fraction(BigInteger.ONE, BigInteger.ONE);

        private Fraction(BigInteger num, BigInteger den) {
            if (den.signum() == 0) throw new ArithmeticException("Denominator zero");
            if (den.signum() < 0) {
                num = num.negate();
                den = den.negate();
            }
            BigInteger g = num.gcd(den);
            this.num = num.divide(g);
            this.den = den.divide(g);
        }

        static Fraction of(long v) {
            return new Fraction(BigInteger.valueOf(v), BigInteger.ONE);
        }

        Fraction subtract(Fraction o) {
            return new Fraction(num.multiply(o.den).subtract(o.num.multiply(den)), den.multiply(o.den));
        }

        Fraction multiply(Fraction o) {
            return new Fraction(num.multiply(o.num), den.multiply(o.den));
        }

        Fraction divide(Fraction o) {
            return new Fraction(num.multiply(o.den), den.multiply(o.num));
        }

        Fraction negate() {
            return new Fraction(num.negate(), den);
        }

        boolean isZero() {
            return num.equals(BigInteger.ZERO);
        }

        @Override
        public int compareTo(Fraction o) {
            return num.multiply(o.den).compareTo(o.num.multiply(den));
        }

        @Override
        public String toString() {
            if (den.equals(BigInteger.ONE)) {
                return num.toString();
            } else if (num.signum() == 0) {
                return "0";
            } else {
                return num + "/" + den;
            }
        }

        int toRoundedInt() {
            BigInteger[] divrem = num.divideAndRemainder(den);
            BigInteger q = divrem[0], r = divrem[1].abs();
            if (r.multiply(BigInteger.valueOf(2)).compareTo(den) >= 0)
                q = num.signum() >= 0 ? q.add(BigInteger.ONE) : q.subtract(BigInteger.ONE);
            return q.intValue();
        }
    }

    private static String toTermsString(final int[] coefficients) {
        return IntStream.range(0, coefficients.length)
                .mapToObj(i -> coefficients[i] + "x" + (i + 1))
                .collect(Collectors.joining(" + "));
    }
}
