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

    /**
     * Reads four numbers, apart by white space, a comma or both, as the {@code viewBox} attribute has them.
     *
     * @throws IllegalArgumentException if there are not four numbers
     */
    public static SvgViewBox parse(String text) throws IllegalArgumentException {
        String[] parts = SvgNumbers.split(text);
        if (parts.length != 4) {
            throw new IllegalArgumentException("not a viewBox: " + text);
        }
        double[] n = new double[4];
        for (int i = 0; i < 4; i++) {
            if (!SvgNumbers.isNumber(parts[i])) {
                throw new IllegalArgumentException("not a viewBox: " + text);
            }
            n[i] = Double.parseDouble(parts[i]);
        }
        return new SvgViewBox(n[0], n[1], n[2], n[3]);
    }

    @Override
    public String toSvg(NumberFormat format) {
        return format.format(minX) + " " + format.format(minY) + " " + format.format(width) + " " + format.format(height);
    }
}
