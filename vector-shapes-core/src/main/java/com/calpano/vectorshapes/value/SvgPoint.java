package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

/** A position in user space. */
public record SvgPoint(double x, double y) {

    /**
     * Refuses numbers that SVG cannot express.
     *
     * @throws IllegalArgumentException for those
     */
    public SvgPoint {
        SvgNumberFormat.check(x);
        SvgNumberFormat.check(y);
    }
}
