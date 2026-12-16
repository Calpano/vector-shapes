package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

/** A number with a unit. SVG Tiny 1.2 has units only on the {@code svg} element's width and height. */
public record SvgLength(double value, Unit unit) implements ISvgValue {

    /** The units of SVG Tiny 1.2; {@link #USER} writes none. */
    public enum Unit implements IKeyword {
        USER(""), PX("px"), IN("in"), CM("cm"), MM("mm"), PT("pt"), PC("pc"), PERCENT("%");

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

    @Override
    public String toSvg(SvgNumberFormat format) {
        return format.format(value) + unit.keyword();
    }
}
