package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

import java.util.List;

/** One command of path data, absolute or relative. */
public record SvgPathCommand(Type type, boolean relative, List<Double> arguments) {

    /** All commands of SVG. SVG Tiny 1.2 has them too, except {@link #ARC}. */
    public enum Type {
        MOVE("M", 2),
        LINE("L", 2),
        HORIZONTAL("H", 1),
        VERTICAL("V", 1),
        CUBIC("C", 6),
        SMOOTH_CUBIC("S", 4),
        QUADRATIC("Q", 4),
        SMOOTH_QUADRATIC("T", 2),
        /** Two radii, rotation, the flags for a large arc and a positive sweep as 0 or 1, and the end. */
        ARC("A", 7),
        CLOSE("Z", 0);

        private final String letter;
        private final int argumentCount;

        Type(String letter, int argumentCount) {
            this.letter = letter;
            this.argumentCount = argumentCount;
        }

        /** The letter of the absolute form. */
        public String letter() {
            return letter;
        }

        public int argumentCount() {
            return argumentCount;
        }
    }

    /**
     * Copies the arguments.
     *
     * @throws IllegalArgumentException if their number does not fit the type, SVG cannot express one, or a flag is
     *                                  neither 0 nor 1
     */
    public SvgPathCommand {
        if (arguments.size() != type.argumentCount()) {
            throw new IllegalArgumentException(
                    type.letter() + " takes " + type.argumentCount() + " numbers, not " + arguments.size());
        }
        for (double argument : arguments) {
            SvgNumberFormat.check(argument);
        }
        if (type == Type.ARC && !(isFlag(arguments.get(3)) && isFlag(arguments.get(4)))) {
            throw new IllegalArgumentException("the flags of an arc must be 0 or 1");
        }
        arguments = List.copyOf(arguments);
    }

    private static boolean isFlag(double argument) {
        return argument == 0 || argument == 1;
    }

    /** Like {@code M10 20}. */
    public String toSvg(SvgNumberFormat format) {
        String letter = relative ? type.letter().toLowerCase() : type.letter();
        return letter + format.format(arguments, " ");
    }
}
