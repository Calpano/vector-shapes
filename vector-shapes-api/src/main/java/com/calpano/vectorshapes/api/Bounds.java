package com.calpano.vectorshapes.api;

/**
 * An upright rectangle that holds a drawing: from left to right and from top to bottom, with y growing downwards, as in
 * SVG. {@link #EMPTY} holds nothing; adding a point to it gives the box of that point.
 *
 * @param left   the least x
 * @param top    the least y
 * @param right  the greatest x
 * @param bottom the greatest y
 */
public record Bounds(double left, double top, double right, double bottom) {

    /** Holds nothing: left and top are infinite, right and bottom negatively so. */
    public static final Bounds EMPTY = new Bounds(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);

    /** The box of a rectangle at x and y. */
    public static Bounds of(double x, double y, double width, double height) {
        return new Bounds(Math.min(x, x + width), Math.min(y, y + height), Math.max(x, x + width), Math.max(y, y + height));
    }

    /** If it holds nothing, not even a point. */
    public boolean isEmpty() {
        return left > right || top > bottom;
    }

    /** From left to right; 0 if empty. */
    public double width() {
        return isEmpty() ? 0 : right - left;
    }

    /** From top to bottom; 0 if empty. */
    public double height() {
        return isEmpty() ? 0 : bottom - top;
    }

    /** This box, grown to hold the point. */
    public Bounds with(double x, double y) {
        return new Bounds(Math.min(left, x), Math.min(top, y), Math.max(right, x), Math.max(bottom, y));
    }

    /** The box that holds both. */
    public Bounds union(Bounds other) {
        if (other.isEmpty()) {
            return this;
        }
        return isEmpty() ? other : new Bounds(Math.min(left, other.left), Math.min(top, other.top),
                Math.max(right, other.right), Math.max(bottom, other.bottom));
    }

    /** Wider by the distance on each side; empty stays empty. */
    public Bounds grown(double distance) {
        return isEmpty() ? this : new Bounds(left - distance, top - distance, right + distance, bottom + distance);
    }

    /** The box of its four corners after the matrix. */
    public Bounds transformed(Affine affine) {
        if (isEmpty()) {
            return this;
        }
        return EMPTY.with(affine.x(left, top), affine.y(left, top)).with(affine.x(right, top), affine.y(right, top))
                .with(affine.x(left, bottom), affine.y(left, bottom)).with(affine.x(right, bottom), affine.y(right, bottom));
    }

    /** Like {@code Bounds[left=0, top=0, right=10, bottom=5]}, the same in Java and JavaScript; or {@code Bounds[empty]}. */
    @Override
    public String toString() {
        if (isEmpty()) {
            return "Bounds[empty]";
        }
        NumberFormat f = NumberFormat.DEFAULT;
        return "Bounds[left=" + f.format(left) + ", top=" + f.format(top) + ", right=" + f.format(right) + ", bottom="
                + f.format(bottom) + "]";
    }
}
