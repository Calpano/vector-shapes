package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;

/** An {@link SvgColor}, an {@link SvgVariable}, or {@link #CURRENT_COLOR}. */
public interface IColor extends IPaint {

    /** The value of the {@code color} property. */
    IColor CURRENT_COLOR = Keyword.CURRENT_COLOR;

    /**
     * Reads {@code currentColor}, {@code var(--name)} with an optional fallback, or what {@link SvgColor#of} reads.
     *
     * @throws IllegalArgumentException if it is none of these
     */
    static IColor of(String text) throws IllegalArgumentException {
        String color = text.trim();
        if (color.equals("currentColor")) {
            return CURRENT_COLOR;
        }
        return SvgVariable.isVariable(color) ? SvgVariable.parse(color) : SvgColor.of(color);
    }

    /** Colors that are keywords and have no components. */
    enum Keyword implements IColor {
        CURRENT_COLOR;

        @Override
        public String toSvg(NumberFormat format) {
            return "currentColor";
        }
    }
}
