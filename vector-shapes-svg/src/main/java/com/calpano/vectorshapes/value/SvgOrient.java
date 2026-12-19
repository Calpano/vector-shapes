package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;

/** The direction of a marker: an angle in degrees, or a keyword, with which the angle means nothing. */
public record SvgOrient(double angle, String keyword) implements ISvgValue {

    /** Along the outline. */
    public static final SvgOrient AUTO = new SvgOrient(0, "auto");

    /** Along the outline, but at its start the other way round, so that one arrow head fits both ends. From SVG 2. */
    public static final SvgOrient AUTO_START_REVERSE = new SvgOrient(0, "auto-start-reverse");

    /**
     * Refuses numbers that SVG cannot express.
     *
     * @throws IllegalArgumentException for those
     */
    public SvgOrient {
        NumberFormat.check(angle);
    }

    /** Always this angle, whatever the outline does. */
    public static SvgOrient degrees(double angle) {
        return new SvgOrient(angle, null);
    }

    /**
     * Reads {@code auto}, {@code auto-start-reverse} or an angle in degrees.
     *
     * @throws IllegalArgumentException if it is none of these
     */
    public static SvgOrient parse(String text) throws IllegalArgumentException {
        String orient = text.trim();
        if (orient.equals(AUTO.keyword)) {
            return AUTO;
        }
        if (orient.equals(AUTO_START_REVERSE.keyword)) {
            return AUTO_START_REVERSE;
        }
        if (!SvgNumbers.isNumber(orient)) {
            throw new IllegalArgumentException("not an orient: " + text);
        }
        return degrees(Double.parseDouble(orient));
    }

    @Override
    public String toSvg(NumberFormat format) {
        return keyword == null ? format.format(angle) : keyword;
    }
}
