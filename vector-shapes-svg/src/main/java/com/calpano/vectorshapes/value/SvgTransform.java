package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.Affine;
import com.calpano.vectorshapes.api.NumberFormat;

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
                NumberFormat.check(argument);
            }
            arguments = List.copyOf(arguments);
        }
    }

    private static final String REF = "ref";
    /** The functions that {@link #parse} reads, with how many arguments each may have. */
    private static final String[] FUNCTIONS = {"matrix", "6", "translate", "12", "scale", "12", "rotate", "13", "skewX", "1",
            "skewY", "1"};

    private final List<Step> steps = new ArrayList<>();

    /**
     * Reads a list of transformations: {@code matrix}, {@code translate}, {@code scale}, {@code rotate}, {@code skewX}
     * and {@code skewY}, apart by white space or commas.
     *
     * @throws IllegalArgumentException if it is no such list, or empty
     */
    public static SvgTransform parse(String text) throws IllegalArgumentException {
        String t = text.trim();
        SvgTransform result = new SvgTransform();
        int at = 0;
        while (at < t.length()) {
            while (at < t.length() && (SvgNumbers.isSpace(t.charAt(at)) || t.charAt(at) == ',')) {
                at++;
            }
            int name = at;
            while (at < t.length() && Character.isLetter(t.charAt(at)) && t.charAt(at) < 128) {
                at++;
            }
            String function = t.substring(name, at);
            while (at < t.length() && SvgNumbers.isSpace(t.charAt(at))) {
                at++;
            }
            int close = at < t.length() && t.charAt(at) == '(' ? t.indexOf(')', at) : -1;
            if (function.isEmpty() || close < 0 || t.substring(at + 1, close).indexOf('(') >= 0) {
                throw new IllegalArgumentException("not a transform: " + text);
            }
            List<Double> arguments = SvgNumbers.numbers(t.substring(at + 1, close));
            if (!allows(function, arguments.size())) {
                throw new IllegalArgumentException("not a transform: " + text);
            }
            result.steps.add(new Step(function, arguments));
            at = close + 1;
            while (at < t.length() && SvgNumbers.isSpace(t.charAt(at))) {
                at++;
            }
        }
        if (result.steps.isEmpty()) {
            throw new IllegalArgumentException("not a transform: " + text);
        }
        return result;
    }

    private static boolean allows(String function, int count) {
        for (int i = 0; i < FUNCTIONS.length; i += 2) {
            if (FUNCTIONS[i].equals(function)) {
                return FUNCTIONS[i + 1].indexOf((char) ('0' + count)) >= 0 && count < 10;
            }
        }
        return false;
    }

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

    /** Whether the argument is a factor or an angle, and no distance. */
    private static boolean isFactor(String function, int index) {
        switch (function) {
            case "translate":
            case REF:
                return false;
            case "matrix":
                return index < 4;
            case "rotate":
                return index == 0;
            default:
                return true;
        }
    }

    /**
     * All steps as one matrix, the first applied last, as SVG does. {@code ref(svg)}, which depends on the viewport, counts
     * as no change.
     */
    public Affine affine() {
        Affine affine = Affine.IDENTITY;
        for (Step step : steps) {
            List<Double> a = step.arguments();
            Affine next;
            switch (step.function()) {
                case "matrix":
                    next = new Affine(a.get(0), a.get(1), a.get(2), a.get(3), a.get(4), a.get(5));
                    break;
                case "translate":
                    next = Affine.translate(a.get(0), a.size() > 1 ? a.get(1) : 0);
                    break;
                case "scale":
                    next = Affine.scale(a.get(0), a.size() > 1 ? a.get(1) : a.get(0));
                    break;
                case "rotate":
                    next = Affine.rotate(a.get(0));
                    if (a.size() == 3) {
                        next = Affine.translate(a.get(1), a.get(2)).times(next).times(Affine.translate(-a.get(1), -a.get(2)));
                    }
                    break;
                case "skewX":
                    next = Affine.skewX(a.get(0));
                    break;
                case "skewY":
                    next = Affine.skewY(a.get(0));
                    break;
                default:
                    next = Affine.IDENTITY;
            }
            affine = affine.times(next);
        }
        return affine;
    }

    @Override
    public SvgTransform copy() {
        SvgTransform copy = new SvgTransform();
        copy.steps.addAll(steps);
        return copy;
    }

    @Override
    public String toSvg(NumberFormat format) {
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
            for (int i = 0; i < step.arguments().size(); i++) {
                NumberFormat exact = isFactor(step.function(), i) ? format.factors() : format;
                b.append(i > 0 ? "," : "").append(exact.format(step.arguments().get(i)));
            }
            b.append(')');
        }
        return b.toString();
    }
}
