package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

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
        SvgNumberFormat.check(value);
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

    /** The length in user units, an inch being 96 of them; null for units that depend on the font or the viewport. */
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
    public String toSvg(SvgNumberFormat format) {
        return format.format(value) + unit.keyword();
    }
}
