package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput;
import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.value.Keywords.EdgeMode;

import java.util.ArrayList;
import java.util.List;

/** Calculates each pixel from its neighbors: to sharpen, emboss or find edges. */
public final class SvgFeConvolveMatrix extends SvgElement<SvgFeConvolveMatrix>
        implements IFilterPrimitive<SvgFeConvolveMatrix>, IFilterInput<SvgFeConvolveMatrix>, IAttributeAnimatable<SvgFeConvolveMatrix> {

    public SvgFeConvolveMatrix() {
        super("feConvolveMatrix");
    }

    @Override
    SvgFeConvolveMatrix create() {
        return new SvgFeConvolveMatrix();
    }

    /** The size of the matrix. 3 if not set. One number, or one for x and one for y. Null if not set. */
    public List<Double> order() {
        return get(SvgAttributes.ORDER);
    }

    /** The size of the matrix. 3 if not set. The same for x and y. */
    public SvgFeConvolveMatrix order(int value) {
        return set(SvgAttributes.ORDER, List.of((double) value));
    }

    /** The size of the matrix. 3 if not set. */
    public SvgFeConvolveMatrix order(int x, int y) {
        return set(SvgAttributes.ORDER, List.of((double) x, (double) y));
    }

    /** The matrix, row by row, required. Null if not set. */
    public List<Double> kernelMatrix() {
        return get(SvgAttributes.KERNEL_MATRIX);
    }

    /** The matrix, row by row, required. */
    public SvgFeConvolveMatrix kernelMatrix(double... values) {
        List<Double> list = new ArrayList<>();
        for (double value : values) {
            list.add(value);
        }
        return set(SvgAttributes.KERNEL_MATRIX, list);
    }

    /** What the sum is divided by. Without it, the sum of the matrix counts, or 1 if that is 0. Null if not set. */
    public Double divisor() {
        return get(SvgAttributes.DIVISOR);
    }

    /** What the sum is divided by. Without it, the sum of the matrix counts, or 1 if that is 0. */
    public SvgFeConvolveMatrix divisor(double value) {
        return set(SvgAttributes.DIVISOR, value);
    }

    /** What is added to the result. 0 if not set. */
    public double bias() {
        return number(SvgAttributes.BIAS, 0);
    }

    /** What is added to the result. */
    public SvgFeConvolveMatrix bias(double value) {
        return set(SvgAttributes.BIAS, value);
    }

    /** What counts beyond the edges. The nearest pixel if not set. Null if not set. */
    public EdgeMode edgeMode() {
        return get(SvgAttributes.EDGE_MODE);
    }

    /** What counts beyond the edges. The nearest pixel if not set. */
    public SvgFeConvolveMatrix edgeMode(EdgeMode value) {
        return set(SvgAttributes.EDGE_MODE, value);
    }

    /** The size of a pixel to calculate with, in the filter's units. One number, or one for x and one for y. Null if not set. */
    public List<Double> kernelUnitLength() {
        return get(SvgAttributes.KERNEL_UNIT_LENGTH);
    }

    /** The size of a pixel to calculate with, in the filter's units. The same for x and y. */
    public SvgFeConvolveMatrix kernelUnitLength(double value) {
        return set(SvgAttributes.KERNEL_UNIT_LENGTH, List.of(value));
    }

    /** The size of a pixel to calculate with, in the filter's units. */
    public SvgFeConvolveMatrix kernelUnitLength(double x, double y) {
        return set(SvgAttributes.KERNEL_UNIT_LENGTH, List.of(x, y));
    }

    /** Whether alpha stays as it is. Null if not set. */
    public Boolean preserveAlpha() {
        return get(SvgAttributes.PRESERVE_ALPHA);
    }

    /** Whether alpha stays as it is. */
    public SvgFeConvolveMatrix preserveAlpha(boolean value) {
        return set(SvgAttributes.PRESERVE_ALPHA, value);
    }

    /** The column of the matrix that is the pixel itself, from 0. Without it, the middle one counts. Null if not set. */
    public Integer targetX() {
        Double value = get(SvgAttributes.TARGET_X);
        return value == null ? null : value.intValue();
    }

    /** The column of the matrix that is the pixel itself, from 0. Without it, the middle one counts. */
    public SvgFeConvolveMatrix targetX(int value) {
        return set(SvgAttributes.TARGET_X, (double) value);
    }

    /** The row of the matrix that is the pixel itself, from 0. Without it, the middle one counts. Null if not set. */
    public Integer targetY() {
        Double value = get(SvgAttributes.TARGET_Y);
        return value == null ? null : value.intValue();
    }

    /** The row of the matrix that is the pixel itself, from 0. Without it, the middle one counts. */
    public SvgFeConvolveMatrix targetY(int value) {
        return set(SvgAttributes.TARGET_Y, (double) value);
    }
}
