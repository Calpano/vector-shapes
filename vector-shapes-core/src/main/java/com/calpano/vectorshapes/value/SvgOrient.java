package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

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
        SvgNumberFormat.check(angle);
    }

    /** Always this angle, whatever the outline does. */
    public static SvgOrient degrees(double angle) {
        return new SvgOrient(angle, null);
    }

    @Override
    public String toSvg(SvgNumberFormat format) {
        return keyword == null ? format.format(angle) : keyword;
    }
}
