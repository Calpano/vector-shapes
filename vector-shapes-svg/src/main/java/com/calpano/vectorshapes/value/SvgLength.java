package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;

/** A number with a unit. SVG Tiny 1.2 has units only on the {@code svg} element's width and height, and no {@code em} and {@code ex}. */
public record SvgLength(double value, Unit unit) implements ISvgValue {

    /** {@link #USER} writes none. Font-relative are {@link #EM} and {@link #EX}. */
    public enum Unit implements IKeyword {
        USER(""), PX("px"), IN("in"), CM("cm"), MM("mm"), PT("pt"), PC("pc"), EM("em"), EX("ex"), PERCENT("%");

        private final String keyword;

        Unit(String keyword) {
            this.keyword = keyword;
        }

        @Override
        public String keyword() {
            return keyword;
        }
    }

    /**
     * Refuses numbers that SVG cannot express.
     *
     * @throws IllegalArgumentException for those
     */
    public SvgLength {
        NumberFormat.check(value);
    }

    public static SvgLength user(double value) {
        return new SvgLength(value, Unit.USER);
    }

    public static SvgLength px(double value) {
        return new SvgLength(value, Unit.PX);
    }

    public static SvgLength mm(double value) {
        return new SvgLength(value, Unit.MM);
    }

    public static SvgLength cm(double value) {
        return new SvgLength(value, Unit.CM);
    }

    public static SvgLength percent(double value) {
        return new SvgLength(value, Unit.PERCENT);
    }

    public static SvgLength pt(double value) {
        return new SvgLength(value, Unit.PT);
    }

    public static SvgLength em(double value) {
        return new SvgLength(value, Unit.EM);
    }

    public static SvgLength ex(double value) {
        return new SvgLength(value, Unit.EX);
    }

    /** Inches, 96 user units each. */
    public static SvgLength in(double value) {
        return new SvgLength(value, Unit.IN);
    }

    /** Picas, 16 user units each. */
    public static SvgLength pc(double value) {
        return new SvgLength(value, Unit.PC);
    }

    /**
     * Reads a number with one of the units, or none, as {@link #toSvg} writes it, such as {@code 12.5mm}. White space
     * around it is allowed, and units are case-sensitive, as in SVG.
     *
     * @throws IllegalArgumentException if it is no such length
     */
    public static SvgLength parse(String text) throws IllegalArgumentException {
        String length = SvgNumbers.trim(text);
        Unit found = Unit.USER;
        for (Unit unit : Unit.values()) {
            if (!unit.keyword().isEmpty() && length.endsWith(unit.keyword())) {
                found = unit;
            }
        }
        String number = length.substring(0, length.length() - found.keyword().length());
        if (!SvgNumbers.isNumber(number)) {
            throw new IllegalArgumentException("not a length: " + text);
        }
        return new SvgLength(Double.parseDouble(number), found);
    }

    /**
     * The length in CSS user units, as SVG viewers draw it: 96 per inch, so {@code 72pt} is 96. Null for units that
     * depend on the font or the viewport. Not what every program does with a unit: Graphviz, for one, takes the number
     * of an image's width and height as pixels whatever their unit; {@link #value} is that number.
     */
    public Double userUnits() {
        switch (unit) {
            case USER:
            case PX:
                return value;
            case IN:
                return value * 96;
            case CM:
                return value * 96 / 2.54;
            case MM:
                return value * 96 / 25.4;
            case PT:
                return value * 96 / 72;
            case PC:
                return value * 16;
            default:
                return null;
        }
    }

    @Override
    public String toSvg(NumberFormat format) {
        return format.format(value) + unit.keyword();
    }
}
