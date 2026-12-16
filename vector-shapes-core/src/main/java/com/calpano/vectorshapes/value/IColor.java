package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

/** An {@link SvgColor}, or {@link #CURRENT_COLOR}. */
public interface IColor extends IPaint {

    /** The value of the {@code color} property. */
    IColor CURRENT_COLOR = Keyword.CURRENT_COLOR;

    /**
     * Reads {@code currentColor}, or what {@link SvgColor#of} reads.
     *
     * @throws IllegalArgumentException if it is neither
     */
    static IColor of(String text) throws IllegalArgumentException {
        return text.trim().equals("currentColor") ? CURRENT_COLOR : SvgColor.of(text);
    }

    /** Colors that are keywords and have no components. */
    enum Keyword implements IColor {
        CURRENT_COLOR;

        @Override
        public String toSvg(SvgNumberFormat format) {
            return "currentColor";
        }
    }
}
