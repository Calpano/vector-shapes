package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

/** The rectangle in user space that is fitted into the viewport. */
public record SvgViewBox(double minX, double minY, double width, double height) implements ISvgValue {

    /**
     * Refuses numbers that SVG cannot express.
     *
     * @throws IllegalArgumentException for those
     */
    public SvgViewBox {
        SvgNumberFormat.check(minX);
        SvgNumberFormat.check(minY);
        SvgNumberFormat.check(width);
        SvgNumberFormat.check(height);
    }

    @Override
    public String toSvg(SvgNumberFormat format) {
        return format.format(minX) + " " + format.format(minY) + " " + format.format(width) + " " + format.format(height);
    }
}
