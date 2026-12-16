package com.calpano.vectorshapes.write;

/** Writes numbers the same way on the JVM and in JavaScript, whose own {@code Double.toString} differ. */
public final class SvgNumberFormat {

    /** Six decimals; SVG Tiny 1.2 asks for at least four. */
    public static final SvgNumberFormat DEFAULT = new SvgNumberFormat(6);

    private static final double LIMIT = 1e18;

    private final int decimals;
    private final long scale;

    private SvgNumberFormat(int decimals) {
        this.decimals = decimals;
        long power = 1;
        for (int i = 0; i < decimals; i++) {
            power *= 10;
        }
        this.scale = power;
    }

    /**
     * Rounds to this many decimals, without trailing zeros.
     *
     * @throws IllegalArgumentException unless decimals is 0 to 9
     */
    public static SvgNumberFormat decimals(int decimals) throws IllegalArgumentException {
        if (decimals < 0 || decimals > 9) {
            throw new IllegalArgumentException("decimals must be 0 to 9, not " + decimals);
        }
        return new SvgNumberFormat(decimals);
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
        long whole = (long) absolute;
        long fraction = Math.round((absolute - whole) * scale);
        if (fraction >= scale) {
            whole++;
            fraction -= scale;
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
