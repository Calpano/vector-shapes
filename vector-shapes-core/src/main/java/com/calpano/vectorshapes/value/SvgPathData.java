package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.value.SvgPathCommand.Type;
import com.calpano.vectorshapes.write.SvgNumberFormat;

import java.util.ArrayList;
import java.util.List;

/** An outline. Mutable. {@code ...To} takes absolute coordinates, {@code ...By} relative ones. */
public final class SvgPathData implements ISvgValue {

    private final List<SvgPathCommand> commands = new ArrayList<>();

    /**
     * Reads path data as SVG writes it, like {@code M0 0h8v4z}. Empty text gives an empty path.
     *
     * @throws IllegalArgumentException if it is malformed, does not start with a move, or has a number that SVG cannot
     *                                  express
     */
    public static SvgPathData of(String text) throws IllegalArgumentException {
        SvgPathData result = new SvgPathData();
        new SvgPathParser(text).readInto(result.commands);
        return result;
    }

    /** The commands themselves, to be changed at will. The first must be a move. */
    public List<SvgPathCommand> commands() {
        return commands;
    }

    private SvgPathData add(Type type, boolean relative, double... arguments) {
        List<Double> list = new ArrayList<>();
        for (double argument : arguments) {
            list.add(argument);
        }
        commands.add(new SvgPathCommand(type, relative, list));
        return this;
    }

    public SvgPathData moveTo(double x, double y) {
        return add(Type.MOVE, false, x, y);
    }

    public SvgPathData moveBy(double dx, double dy) {
        return add(Type.MOVE, true, dx, dy);
    }

    public SvgPathData lineTo(double x, double y) {
        return add(Type.LINE, false, x, y);
    }

    public SvgPathData lineBy(double dx, double dy) {
        return add(Type.LINE, true, dx, dy);
    }

    public SvgPathData horizontalTo(double x) {
        return add(Type.HORIZONTAL, false, x);
    }

    public SvgPathData horizontalBy(double dx) {
        return add(Type.HORIZONTAL, true, dx);
    }

    public SvgPathData verticalTo(double y) {
        return add(Type.VERTICAL, false, y);
    }

    public SvgPathData verticalBy(double dy) {
        return add(Type.VERTICAL, true, dy);
    }

    /** A cubic Bézier curve by its two control points and its end. */
    public SvgPathData cubicTo(double x1, double y1, double x2, double y2, double x, double y) {
        return add(Type.CUBIC, false, x1, y1, x2, y2, x, y);
    }

    /** A cubic Bézier curve by its two control points and its end. */
    public SvgPathData cubicBy(double dx1, double dy1, double dx2, double dy2, double dx, double dy) {
        return add(Type.CUBIC, true, dx1, dy1, dx2, dy2, dx, dy);
    }

    /** A cubic Bézier curve whose first control point mirrors the previous curve's second. */
    public SvgPathData smoothCubicTo(double x2, double y2, double x, double y) {
        return add(Type.SMOOTH_CUBIC, false, x2, y2, x, y);
    }

    /** A cubic Bézier curve whose first control point mirrors the previous curve's second. */
    public SvgPathData smoothCubicBy(double dx2, double dy2, double dx, double dy) {
        return add(Type.SMOOTH_CUBIC, true, dx2, dy2, dx, dy);
    }

    /** A quadratic Bézier curve by its control point and its end. */
    public SvgPathData quadraticTo(double x1, double y1, double x, double y) {
        return add(Type.QUADRATIC, false, x1, y1, x, y);
    }

    /** A quadratic Bézier curve by its control point and its end. */
    public SvgPathData quadraticBy(double dx1, double dy1, double dx, double dy) {
        return add(Type.QUADRATIC, true, dx1, dy1, dx, dy);
    }

    /** A quadratic Bézier curve whose control point mirrors the previous curve's. */
    public SvgPathData smoothQuadraticTo(double x, double y) {
        return add(Type.SMOOTH_QUADRATIC, false, x, y);
    }

    /** A quadratic Bézier curve whose control point mirrors the previous curve's. */
    public SvgPathData smoothQuadraticBy(double dx, double dy) {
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
    public SvgPathData arcTo(double rx, double ry, double rotation, boolean largeArc, boolean sweep, double x, double y) {
        return add(Type.ARC, false, rx, ry, rotation, largeArc ? 1 : 0, sweep ? 1 : 0, x, y);
    }

    /** An arc like {@link #arcTo}, to an end relative to the current point. */
    public SvgPathData arcBy(double rx, double ry, double rotation, boolean largeArc, boolean sweep, double dx, double dy) {
        return add(Type.ARC, true, rx, ry, rotation, largeArc ? 1 : 0, sweep ? 1 : 0, dx, dy);
    }

    /** Draws a line back to the last move. */
    public SvgPathData close() {
        return add(Type.CLOSE, false);
    }

    @Override
    public SvgPathData copy() {
        SvgPathData copy = new SvgPathData();
        copy.commands.addAll(commands);
        return copy;
    }

    @Override
    public String toSvg(SvgNumberFormat format) {
        StringBuilder b = new StringBuilder();
        for (SvgPathCommand command : commands) {
            if (b.length() > 0) {
                b.append(' ');
            }
            b.append(command.toSvg(format));
        }
        return b.toString();
    }
}
