package com.calpano.vectorshapes.api;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Writes numbers as SVG has them, and the same way on the JVM and in JavaScript, whose own {@code Double.toString} differ.
 * All formats leave out trailing zeros, never use an exponent and never write negative zero. They differ in rounding:
 * <ul>
 * <li>{@link #DEFAULT} and {@link #decimals}: the fraction is rounded on its own, half up, after subtracting the
 * integer part, which is exact.</li>
 * <li>{@link #roundedAsWhole}: {@code Math.round(|x| * 10^n)}, half up after a multiplication that may itself round.</li>
 * <li>{@link #likePrintf}: the exact binary value, half to even, as C's {@code printf("%.nf")}.</li>
 * </ul>
 * The three differ for values that look like a tie in decimal: 2.675, which is 2.67499999... in binary, gives 2.67, 2.68
 * and 2.67; 1.115 gives 1.12, 1.12 and 1.11.
 */
public final class NumberFormat {

    /**
     * Six decimals, and for numbers below 0.1 as many more as six significant digits need, up to twelve decimals.
     * {@link #factors} have nine instead of six.
     */
    public static final NumberFormat DEFAULT = new NumberFormat(6, 12);

    private static final NumberFormat DEFAULT_FACTORS = new NumberFormat(9, 12);

    private static final double LIMIT = 1e18;

    private final int minDecimals;
    private final int maxDecimals;

    private final Rounding rounding;

    /** How the last decimal is found. */
    private enum Rounding {
        FRACTION, WHOLE, EXACT
    }

    private NumberFormat(int minDecimals, int maxDecimals) {
        this(minDecimals, maxDecimals, Rounding.FRACTION);
    }

    private NumberFormat(int minDecimals, int maxDecimals, Rounding rounding) {
        this.minDecimals = minDecimals;
        this.maxDecimals = maxDecimals;
        this.rounding = rounding;
    }

    /**
     * Like {@link #decimals}, but rounds as {@code Math.round(|x| * 10^decimals)}: half up, after a multiplication
     * that may round itself. This is how PlantUML writes numbers, and Java code that formats the same way.
     *
     * @throws IllegalArgumentException unless decimals is 0 to 9
     */
    public static NumberFormat roundedAsWhole(int decimals) throws IllegalArgumentException {
        return new NumberFormat(checkDecimals(decimals), decimals, Rounding.WHOLE);
    }

    /**
     * As C's {@code printf("%.nf")} in glibc and macOS, without trailing zeros: the exact value of the double, rounded
     * half to even. A true tie such as 0.125 goes to the even digit, 0.12; 2.675, which is just below its tie in
     * binary, goes down to 2.67. This is how Graphviz writes coordinates.
     *
     * @throws IllegalArgumentException unless decimals is 0 to 9
     */
    public static NumberFormat likePrintf(int decimals) throws IllegalArgumentException {
        return new NumberFormat(checkDecimals(decimals), decimals, Rounding.EXACT);
    }

    private static int checkDecimals(int decimals) throws IllegalArgumentException {
        if (decimals < 0 || decimals > 9) {
            throw new IllegalArgumentException("decimals must be 0 to 9, not " + decimals);
        }
        return decimals;
    }

    /**
     * Rounds to this many decimals, without trailing zeros. The fraction is rounded half up on its own, see the
     * class comment; use {@link #likePrintf} to match C.
     *
     * @throws IllegalArgumentException unless decimals is 0 to 9
     */
    public static NumberFormat decimals(int decimals) throws IllegalArgumentException {
        return new NumberFormat(checkDecimals(decimals), decimals);
    }

    /** The format for scale factors and angles, whose errors grow with the coordinates. More exact only for the default. */
    public NumberFormat factors() {
        return this == DEFAULT ? DEFAULT_FACTORS : this;
    }

    /**
     * Returns the number if SVG can express it.
     *
     * @throws IllegalArgumentException if it is NaN, infinite or 1e18 and beyond
     */
    public static double check(double number) throws IllegalArgumentException {
        if (!(Math.abs(number) < LIMIT)) {
            throw new IllegalArgumentException("not a number SVG can express: " + number);
        }
        return number;
    }

    /**
     * Never uses an exponent, and never writes negative zero.
     *
     * @throws IllegalArgumentException if {@link #check} refuses the number
     */
    public String format(double number) throws IllegalArgumentException {
        double absolute = Math.abs(check(number));
        int decimals = minDecimals;
        long scale = 1;
        for (int i = 0; i < decimals; i++) {
            scale *= 10;
        }
        long enough = scale / 10;
        while (decimals < maxDecimals && absolute * scale < enough) {
            decimals++;
            scale *= 10;
        }
        long whole;
        long fraction;
        if (rounding == Rounding.EXACT) {
            long all = new BigDecimal(absolute).setScale(decimals, RoundingMode.HALF_EVEN).unscaledValue().longValue();
            whole = all / scale;
            fraction = all % scale;
        } else if (rounding == Rounding.WHOLE) {
            long all = Math.round(absolute * scale);
            whole = all / scale;
            fraction = all % scale;
        } else {
            whole = (long) absolute;
            fraction = Math.round((absolute - whole) * scale);
            if (fraction >= scale) {
                whole++;
                fraction -= scale;
            }
        }
        if (whole == 0 && fraction == 0) {
            return "0";
        }
        StringBuilder b = new StringBuilder();
        if (number < 0) {
            b.append('-');
        }
        b.append(whole);
        if (fraction > 0) {
            String digits = String.valueOf(fraction);
            b.append('.');
            for (int i = digits.length(); i < decimals; i++) {
                b.append('0');
            }
            int end = digits.length();
            while (digits.charAt(end - 1) == '0') {
                end--;
            }
            b.append(digits, 0, end);
        }
        return b.toString();
    }

    /** Formats each number, with the separator between them. */
    public String format(Iterable<Double> numbers, String separator) {
        StringBuilder b = new StringBuilder();
        for (double number : numbers) {
            if (b.length() > 0) {
                b.append(separator);
            }
            b.append(format(number));
        }
        return b.toString();
    }
}
