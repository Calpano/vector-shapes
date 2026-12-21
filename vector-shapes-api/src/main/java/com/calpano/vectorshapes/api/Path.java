package com.calpano.vectorshapes.api;

import com.calpano.vectorshapes.api.PathCommand.Type;

import java.util.ArrayList;
import java.util.List;

/**
 * An outline, with all that the path data of SVG can say; {@link #simplified} gives it in fewer kinds of commands.
 * Mutable. {@code ...To} takes absolute coordinates, {@code ...By} relative ones.
 */
public final class Path {

    private final List<PathCommand> commands = new ArrayList<>();

    /**
     * Reads path data as SVG writes it, like {@code M0 0h8v4z}. Empty text gives an empty path.
     *
     * @throws IllegalArgumentException if it is malformed, does not start with a move, or has a number that SVG cannot
     *                                  express
     */
    public static Path of(String text) throws IllegalArgumentException {
        Path result = new Path();
        new PathParser(text).readInto(result.commands);
        return result;
    }

    /** The commands themselves, to be changed at will. The first must be a move. */
    public List<PathCommand> commands() {
        return commands;
    }

    private Path add(Type type, boolean relative, double... arguments) {
        List<Double> list = new ArrayList<>();
        for (double argument : arguments) {
            list.add(argument);
        }
        commands.add(new PathCommand(type, relative, list));
        return this;
    }

    public Path moveTo(double x, double y) {
        return add(Type.MOVE, false, x, y);
    }

    public Path moveBy(double dx, double dy) {
        return add(Type.MOVE, true, dx, dy);
    }

    public Path lineTo(double x, double y) {
        return add(Type.LINE, false, x, y);
    }

    public Path lineBy(double dx, double dy) {
        return add(Type.LINE, true, dx, dy);
    }

    public Path horizontalTo(double x) {
        return add(Type.HORIZONTAL, false, x);
    }

    public Path horizontalBy(double dx) {
        return add(Type.HORIZONTAL, true, dx);
    }

    public Path verticalTo(double y) {
        return add(Type.VERTICAL, false, y);
    }

    public Path verticalBy(double dy) {
        return add(Type.VERTICAL, true, dy);
    }

    /** A cubic Bézier curve by its two control points and its end. */
    public Path cubicTo(double x1, double y1, double x2, double y2, double x, double y) {
        return add(Type.CUBIC, false, x1, y1, x2, y2, x, y);
    }

    /** A cubic Bézier curve by its two control points and its end. */
    public Path cubicBy(double dx1, double dy1, double dx2, double dy2, double dx, double dy) {
        return add(Type.CUBIC, true, dx1, dy1, dx2, dy2, dx, dy);
    }

    /** A cubic Bézier curve whose first control point mirrors the previous curve's second. */
    public Path smoothCubicTo(double x2, double y2, double x, double y) {
        return add(Type.SMOOTH_CUBIC, false, x2, y2, x, y);
    }

    /** A cubic Bézier curve whose first control point mirrors the previous curve's second. */
    public Path smoothCubicBy(double dx2, double dy2, double dx, double dy) {
        return add(Type.SMOOTH_CUBIC, true, dx2, dy2, dx, dy);
    }

    /** A quadratic Bézier curve by its control point and its end. */
    public Path quadraticTo(double x1, double y1, double x, double y) {
        return add(Type.QUADRATIC, false, x1, y1, x, y);
    }

    /** A quadratic Bézier curve by its control point and its end. */
    public Path quadraticBy(double dx1, double dy1, double dx, double dy) {
        return add(Type.QUADRATIC, true, dx1, dy1, dx, dy);
    }

    /** A quadratic Bézier curve whose control point mirrors the previous curve's. */
    public Path smoothQuadraticTo(double x, double y) {
        return add(Type.SMOOTH_QUADRATIC, false, x, y);
    }

    /** A quadratic Bézier curve whose control point mirrors the previous curve's. */
    public Path smoothQuadraticBy(double dx, double dy) {
        return add(Type.SMOOTH_QUADRATIC, true, dx, dy);
    }

    /**
     * An arc of an ellipse. Of the four arcs that fit between the current point and the end, the flags choose one.
     * Too small radii are scaled up.
     *
     * @param rx       the horizontal radius, before the rotation
     * @param ry       the vertical radius, before the rotation
     * @param rotation the rotation of the ellipse, in degrees
     * @param largeArc whether to take an arc of more than 180 degrees
     * @param sweep    whether to draw clockwise
     * @param x        the end
     * @param y        the end
     */
    public Path arcTo(double rx, double ry, double rotation, boolean largeArc, boolean sweep, double x, double y) {
        return add(Type.ARC, false, rx, ry, rotation, largeArc ? 1 : 0, sweep ? 1 : 0, x, y);
    }

    /** An arc like {@link #arcTo}, to an end relative to the current point. */
    public Path arcBy(double rx, double ry, double rotation, boolean largeArc, boolean sweep, double dx, double dy) {
        return add(Type.ARC, true, rx, ry, rotation, largeArc ? 1 : 0, sweep ? 1 : 0, dx, dy);
    }

    /** Draws a line back to the last move. */
    public Path close() {
        return add(Type.CLOSE, false);
    }

    /** An independent copy. */
    public Path copy() {
        Path copy = new Path();
        copy.commands.addAll(commands);
        return copy;
    }

    /**
     * The same outline for who draws it without SVG: a new path of absolute moves, lines, cubic and quadratic curves and
     * closes only. Arcs become cubic curves, which are off by less than a thousandth of the radius.
     *
     * @throws IllegalArgumentException if it does not start with a move
     */
    public Path simplified() throws IllegalArgumentException {
        return new PathSimplifier().simplified(this);
    }

    /**
     * A new path with every point moved by the matrix, as {@code transform} in SVG would draw it; this one is unchanged.
     * The commands keep their kinds and stay relative or absolute. Relative ones take only the matrix's linear part,
     * except a relative move at the start, which counts from the origin. Horizontal and vertical lines become lines if
     * the matrix rotates or skews. Arcs get the radii and rotation of their ellipse after the matrix, and the opposite
     * sweep if it mirrors.
     *
     * @throws IllegalArgumentException if a new number is one that SVG cannot express
     */
    public Path transformed(Affine affine) throws IllegalArgumentException {
        return new PathTransform(affine).of(this);
    }

    /**
     * Adds the commands of another path, such as the next glyph of a line of text, and returns this one. If the other
     * starts with a relative move, it is added as an absolute one, as it counted from the origin there.
     */
    public Path append(Path other) {
        List<PathCommand> added = new ArrayList<>(other.commands);
        if (!added.isEmpty() && added.get(0).type() == Type.MOVE && added.get(0).relative()) {
            added.set(0, new PathCommand(Type.MOVE, false, added.get(0).arguments()));
        }
        commands.addAll(added);
        return this;
    }

    /** How {@link #bounds(Affine, Curves, Arcs)} counts Bézier curves. */
    public enum Curves {
        /** Up to the points the curve reaches: its ends and where it turns back. */
        EXACT,
        /** Up to all control points, which hold the curve and may reach beyond it. */
        CONTROL_POINTS
    }

    /** How {@link #bounds(Affine, Curves, Arcs)} counts arcs. */
    public enum Arcs {
        /** Up to the points the arc reaches. */
        EXACT,
        /** Up to its ends only, as PlantUML counts them. */
        END_POINTS
    }

    /** The box of the outline, exactly. */
    public Bounds bounds() {
        return bounds(Affine.IDENTITY, Curves.EXACT, Arcs.EXACT);
    }

    /**
     * The box of the outline after the matrix: exact, as the curves are found after it, or up to the control points or
     * the ends of arcs if asked. Empty if the path is empty or does not start with a move.
     */
    public Bounds bounds(Affine affine, Curves curves, Arcs arcs) {
        return new PathBounds(affine, curves, arcs).of(this);
    }

    /** As SVG writes it, like {@code M0 0 h8 v4 Z}; {@link #of} reads it. */
    public String toText(NumberFormat format) {
        StringBuilder b = new StringBuilder();
        for (PathCommand command : commands) {
            if (b.length() > 0) {
                b.append(' ');
            }
            b.append(command.toText(format));
        }
        return b.toString();
    }

    /** {@link #toText} with the usual number of decimals. */
    @Override
    public String toString() {
        return toText(NumberFormat.DEFAULT);
    }
}
