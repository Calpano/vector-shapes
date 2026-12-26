package com.calpano.vectorshapes.api;

import java.util.ArrayList;
import java.util.List;

/**
 * A list of steps, such as a rotation; the last one is applied to the shape first, as in SVG. Unlike an {@link Affine}, it
 * remembers how it was made, so that something that turns can be mixed with something that is turned further. Immutable:
 * methods that add a step give a new one, as in {@code Transform.NONE.translate(10, 0).rotate(45)}.
 */
public record Transform(List<Step> steps) {

    /** Changes nothing. */
    public static final Transform NONE = new Transform(List.of());

    /** The kinds of steps. */
    public enum Type {
        /** a, b, c, d, e, f as in {@link Affine}. */
        MATRIX("matrix", 6, 6),
        /** x, and y or else 0. */
        TRANSLATE("translate", 1, 2),
        /** In x, and in y or else the same. */
        SCALE("scale", 1, 2),
        /** Degrees, clockwise as y grows downwards; and x and y of the center or else the origin. */
        ROTATE("rotate", 1, 3),
        /** Degrees. */
        SKEW_X("skewX", 1, 1),
        /** Degrees. */
        SKEW_Y("skewY", 1, 1);

        private final String function;
        private final int least;
        private final int most;

        Type(String function, int least, int most) {
            this.function = function;
            this.least = least;
            this.most = most;
        }

        /** The name in SVG and CSS. */
        public String function() {
            return function;
        }
    }

    /** One step. */
    public record Step(Type type, List<Double> arguments) {

        /**
         * Copies the arguments.
         *
         * @throws IllegalArgumentException if their number does not fit the type, or {@link NumberFormat#check} refuses one
         */
        public Step {
            int count = arguments.size();
            if (count < type.least || count > type.most || type == Type.ROTATE && count == 2) {
                throw new IllegalArgumentException(type.function + " with " + count + " arguments");
            }
            for (double argument : arguments) {
                NumberFormat.check(argument);
            }
            arguments = List.copyOf(arguments);
        }

        public Affine affine() {
            List<Double> a = arguments;
            switch (type) {
                case MATRIX:
                    return new Affine(a.get(0), a.get(1), a.get(2), a.get(3), a.get(4), a.get(5));
                case TRANSLATE:
                    return Affine.translate(a.get(0), a.size() > 1 ? a.get(1) : 0);
                case SCALE:
                    return Affine.scale(a.get(0), a.size() > 1 ? a.get(1) : a.get(0));
                case ROTATE:
                    Affine turn = Affine.rotate(a.get(0));
                    return a.size() == 1 ? turn
                            : Affine.translate(a.get(1), a.get(2)).times(turn).times(Affine.translate(-a.get(1), -a.get(2)));
                case SKEW_X:
                    return Affine.skewX(a.get(0));
                default:
                    return Affine.skewY(a.get(0));
            }
        }
    }

    public Transform {
        steps = List.copyOf(steps);
    }

    /** If there are no steps. */
    public boolean isNone() {
        return steps.isEmpty();
    }

    /** First the other, then this one: the steps of both. */
    public Transform times(Transform other) {
        if (isNone() || other.isNone()) {
            return isNone() ? other : this;
        }
        List<Step> all = new ArrayList<>(steps);
        all.addAll(other.steps);
        return new Transform(all);
    }

    private Transform with(Type type, Double... arguments) {
        List<Step> all = new ArrayList<>(steps);
        all.add(new Step(type, List.of(arguments)));
        return new Transform(all);
    }

    /** As {@link Affine}. */
    public Transform matrix(double a, double b, double c, double d, double e, double f) {
        return with(Type.MATRIX, a, b, c, d, e, f);
    }

    public Transform translate(double x, double y) {
        return with(Type.TRANSLATE, x, y);
    }

    public Transform scale(double factor) {
        return with(Type.SCALE, factor);
    }

    public Transform scale(double x, double y) {
        return with(Type.SCALE, x, y);
    }

    /** Clockwise around the origin, in degrees. */
    public Transform rotate(double degrees) {
        return with(Type.ROTATE, degrees);
    }

    /** Clockwise around a center, in degrees. */
    public Transform rotate(double degrees, double cx, double cy) {
        return with(Type.ROTATE, degrees, cx, cy);
    }

    public Transform skewX(double degrees) {
        return with(Type.SKEW_X, degrees);
    }

    public Transform skewY(double degrees) {
        return with(Type.SKEW_Y, degrees);
    }

    /** All steps as one matrix. */
    public Affine affine() {
        Affine affine = Affine.IDENTITY;
        for (Step step : steps) {
            affine = affine.times(step.affine());
        }
        return affine;
    }

    /**
     * Something between this and the other. If both have the same kinds of steps, it is mixed step by step, so that
     * rotations stay rotations, and go the short way; else as matrices.
     *
     * @param t how much of the other there is, from 0 to 1
     */
    public Transform mix(Transform other, double t) {
        if (t == 0 || equals(other)) {
            return this;
        }
        if (t == 1) {
            return other;
        }
        List<Step> a = joinTranslations(steps);
        List<Step> b = joinTranslations(other.steps);
        if (a.isEmpty() && isTranslation(b)) {
            a.add(new Step(Type.TRANSLATE, List.of(0.0, 0.0)));
        } else if (b.isEmpty() && isTranslation(a)) {
            b.add(new Step(Type.TRANSLATE, List.of(0.0, 0.0)));
        }
        if (!isSameKind(a, b)) {
            Affine m = affine();
            Affine n = other.affine();
            return NONE.matrix(mix(m.a(), n.a(), t), mix(m.b(), n.b(), t), mix(m.c(), n.c(), t), mix(m.d(), n.d(), t),
                    mix(m.e(), n.e(), t), mix(m.f(), n.f(), t));
        }
        List<Step> mixed = new ArrayList<>();
        for (int i = 0; i < a.size(); i++) {
            Step from = a.get(i);
            Step to = b.get(i);
            List<Double> arguments = new ArrayList<>();
            for (int j = 0; j < from.arguments.size(); j++) {
                double start = from.arguments.get(j);
                double way = to.arguments.get(j) - start;
                arguments.add(start + t * (from.type == Type.ROTATE && j == 0 ? shortestTurn(way) : way));
            }
            mixed.add(new Step(from.type, arguments));
        }
        return new Transform(mixed);
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static boolean isTranslation(List<Step> steps) {
        return steps.size() == 1 && steps.get(0).type == Type.TRANSLATE;
    }

    private static boolean isSameKind(List<Step> a, List<Step> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            if (a.get(i).type != b.get(i).type || a.get(i).arguments.size() != b.get(i).arguments.size()) {
                return false;
            }
        }
        return true;
    }

    /** The same angle, from -180 to 180. */
    private static double shortestTurn(double degrees) {
        return degrees - 360 * Math.floor((degrees + 180) / 360);
    }

    /** With one translation, by x and y, in place of several in a row. */
    private static List<Step> joinTranslations(List<Step> steps) {
        List<Step> result = new ArrayList<>();
        for (Step step : steps) {
            int last = result.size() - 1;
            if (step.type != Type.TRANSLATE) {
                result.add(step);
                continue;
            }
            double x = step.arguments.get(0);
            double y = step.arguments.size() > 1 ? step.arguments.get(1) : 0;
            if (last >= 0 && result.get(last).type == Type.TRANSLATE) {
                x += result.get(last).arguments.get(0);
                y += result.get(last).arguments.get(1);
                result.remove(last);
            }
            result.add(new Step(Type.TRANSLATE, List.of(x, y)));
        }
        return result;
    }

    /** Like {@code translate(10,0) rotate(45)}, the same in Java and JavaScript; or {@code none}. */
    @Override
    public String toString() {
        if (isNone()) {
            return "none";
        }
        NumberFormat format = NumberFormat.DEFAULT.factors();
        StringBuilder b = new StringBuilder();
        for (Step step : steps) {
            b.append(b.length() > 0 ? " " : "").append(step.type.function).append('(');
            for (int i = 0; i < step.arguments.size(); i++) {
                b.append(i > 0 ? "," : "").append(format.format(step.arguments.get(i)));
            }
            b.append(')');
        }
        return b.toString();
    }
}
