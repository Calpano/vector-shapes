package com.calpano.vectorshapes.api;

/**
 * A matrix as SVG's {@code matrix(a, b, c, d, e, f)}: a point goes to {@code (a x + c y + e, b x + d y + f)}.
 *
 * @param a the factor of x in the new x
 * @param b the factor of x in the new y
 * @param c the factor of y in the new x
 * @param d the factor of y in the new y
 * @param e the shift in x
 * @param f the shift in y
 */
public record Affine(double a, double b, double c, double d, double e, double f) {

    /** Changes nothing. */
    public static final Affine IDENTITY = new Affine(1, 0, 0, 1, 0, 0);

    public static Affine translate(double x, double y) {
        return new Affine(1, 0, 0, 1, x, y);
    }

    public static Affine scale(double x, double y) {
        return new Affine(x, 0, 0, y, 0, 0);
    }

    /** Clockwise, as y grows downwards, by degrees. */
    public static Affine rotate(double degrees) {
        double r = Math.toRadians(degrees);
        return new Affine(Math.cos(r), Math.sin(r), -Math.sin(r), Math.cos(r), 0, 0);
    }

    public static Affine skewX(double degrees) {
        return new Affine(1, 0, Math.tan(Math.toRadians(degrees)), 1, 0, 0);
    }

    public static Affine skewY(double degrees) {
        return new Affine(1, Math.tan(Math.toRadians(degrees)), 0, 1, 0, 0);
    }

    /** First the other, then this one: as {@code transform="this other"} in SVG. */
    public Affine times(Affine o) {
        return new Affine(a * o.a + c * o.b, b * o.a + d * o.b, a * o.c + c * o.d, b * o.c + d * o.d,
                a * o.e + c * o.f + e, b * o.e + d * o.f + f);
    }

    /** The new x of a point. */
    public double x(double x, double y) {
        return a * x + c * y + e;
    }

    /** The new y of a point. */
    public double y(double x, double y) {
        return b * x + d * y + f;
    }

    /** How much it scales an area, as a length: the root of the determinant's size. */
    public double scale() {
        return Math.sqrt(Math.abs(a * d - b * c));
    }
}
