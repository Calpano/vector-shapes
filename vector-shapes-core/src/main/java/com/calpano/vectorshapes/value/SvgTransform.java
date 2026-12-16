package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

import java.util.ArrayList;
import java.util.List;

/** A list of transformations; the last one is applied to the shape first. Mutable. Without steps it is {@code none}. */
public final class SvgTransform implements ISvgValue {

    /** One transformation, like {@code rotate(45)}. */
    public record Step(String function, List<Double> arguments) {

        /**
         * Copies the arguments.
         *
         * @throws IllegalArgumentException if SVG cannot express one
         */
        public Step {
            for (double argument : arguments) {
                SvgNumberFormat.check(argument);
            }
            arguments = List.copyOf(arguments);
        }
    }

    private static final String REF = "ref";

    private final List<Step> steps = new ArrayList<>();

    /** The steps themselves, to be changed at will. */
    public List<Step> steps() {
        return steps;
    }

    private SvgTransform add(String function, double... arguments) {
        List<Double> list = new ArrayList<>();
        for (double argument : arguments) {
            list.add(argument);
        }
        steps.add(new Step(function, list));
        return this;
    }

    /** x' = ax + cy + e, y' = bx + dy + f. */
    public SvgTransform matrix(double a, double b, double c, double d, double e, double f) {
        return add("matrix", a, b, c, d, e, f);
    }

    public SvgTransform translate(double x, double y) {
        return add("translate", x, y);
    }

    public SvgTransform scale(double factor) {
        return add("scale", factor);
    }

    public SvgTransform scale(double x, double y) {
        return add("scale", x, y);
    }

    /** Clockwise around the origin, in degrees. */
    public SvgTransform rotate(double degrees) {
        return add("rotate", degrees);
    }

    /** Clockwise around a center, in degrees. */
    public SvgTransform rotate(double degrees, double cx, double cy) {
        return add("rotate", degrees, cx, cy);
    }

    public SvgTransform skewX(double degrees) {
        return add("skewX", degrees);
    }

    public SvgTransform skewY(double degrees) {
        return add("skewY", degrees);
    }

    /** {@code ref(svg)}: keeps size and place on screen while the user zooms. Must be the only step. */
    public SvgTransform refSvg() {
        return add(REF);
    }

    /** {@code ref(svg, x, y)}: like {@link #refSvg()}, at a position. Must be the only step. */
    public SvgTransform refSvg(double x, double y) {
        return add(REF, x, y);
    }

    @Override
    public SvgTransform copy() {
        SvgTransform copy = new SvgTransform();
        copy.steps.addAll(steps);
        return copy;
    }

    @Override
    public String toSvg(SvgNumberFormat format) {
        if (steps.isEmpty()) {
            return "none";
        }
        StringBuilder b = new StringBuilder();
        for (Step step : steps) {
            if (b.length() > 0) {
                b.append(' ');
            }
            b.append(step.function()).append('(');
            if (step.function().equals(REF)) {
                b.append(step.arguments().isEmpty() ? "svg" : "svg,");
            }
            b.append(format.format(step.arguments(), ",")).append(')');
        }
        return b.toString();
    }
}
