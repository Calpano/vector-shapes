package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;

import java.util.ArrayList;
import java.util.List;

/** The corners of a polygon or polyline. Mutable. */
public final class SvgPoints implements ISvgValue {

    private final List<SvgPoint> points = new ArrayList<>();

    /**
     * From alternating x and y.
     *
     * @throws IllegalArgumentException if there is an x without a y
     */
    public static SvgPoints of(double... coordinates) throws IllegalArgumentException {
        if (coordinates.length % 2 != 0) {
            throw new IllegalArgumentException("an x without a y: " + coordinates.length + " coordinates");
        }
        SvgPoints result = new SvgPoints();
        for (int i = 0; i < coordinates.length; i += 2) {
            result.add(coordinates[i], coordinates[i + 1]);
        }
        return result;
    }

    /**
     * Reads the {@code points} attribute.
     *
     * @throws IllegalArgumentException if it is no list of pairs of numbers
     */
    public static SvgPoints parse(String text) throws IllegalArgumentException {
        List<Double> numbers = SvgNumbers.numbers(text);
        double[] coordinates = new double[numbers.size()];
        for (int i = 0; i < coordinates.length; i++) {
            coordinates[i] = numbers.get(i);
        }
        return of(coordinates);
    }

    /** Appends a point. */
    public SvgPoints add(double x, double y) {
        points.add(new SvgPoint(x, y));
        return this;
    }

    /** The points themselves, to be changed at will. */
    public List<SvgPoint> list() {
        return points;
    }

    @Override
    public SvgPoints copy() {
        SvgPoints copy = new SvgPoints();
        copy.points.addAll(points);
        return copy;
    }

    @Override
    public String toSvg(NumberFormat format) {
        StringBuilder b = new StringBuilder();
        for (SvgPoint point : points) {
            if (b.length() > 0) {
                b.append(' ');
            }
            b.append(format.format(point.x())).append(',').append(format.format(point.y()));
        }
        return b.toString();
    }
}
