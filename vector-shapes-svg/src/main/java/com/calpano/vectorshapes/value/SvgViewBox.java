package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;

/** The rectangle in user space that is fitted into the viewport. */
public record SvgViewBox(double minX, double minY, double width, double height) implements ISvgValue {

    /**
     * Refuses numbers that SVG cannot express.
     *
     * @throws IllegalArgumentException for those
     */
    public SvgViewBox {
        NumberFormat.check(minX);
        NumberFormat.check(minY);
        NumberFormat.check(width);
        NumberFormat.check(height);
    }

    @Override
    public String toSvg(NumberFormat format) {
        return format.format(minX) + " " + format.format(minY) + " " + format.format(width) + " " + format.format(height);
    }
}
