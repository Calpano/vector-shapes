package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

/** What {@code fill} and {@code stroke} take: {@link #NONE}, an {@link IColor} or an {@link SvgPaintReference}. */
public interface IPaint extends ISvgValue {

    /** Paints nothing. */
    IPaint NONE = Keyword.NONE;

    /**
     * Reads {@code none}, {@code url(#id)} with an optional fallback, or what {@link IColor#of} reads.
     *
     * @throws IllegalArgumentException if it is none of these
     */
    static IPaint of(String text) throws IllegalArgumentException {
        String paint = text.trim();
        if (paint.equals("none")) {
            return NONE;
        }
        if (paint.startsWith("url(")) {
            int end = paint.indexOf(')');
            if (end < 0) {
                throw new IllegalArgumentException("not a paint: " + text);
            }
            String iri = paint.substring(4, end).trim();
            String fallback = paint.substring(end + 1).trim();
            return new SvgPaintReference(iri, fallback.isEmpty() ? null : fallbackOf(fallback));
        }
        return IColor.of(paint);
    }

    private static IPaint fallbackOf(String text) {
        return text.equals("none") ? NONE : IColor.of(text);
    }

    /** Paints that are keywords and not colors. */
    enum Keyword implements IPaint {
        NONE;

        @Override
        public String toSvg(SvgNumberFormat format) {
            return "none";
        }
    }
}
