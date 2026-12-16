package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput;
import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.value.Keywords.ColorMatrixType;

import java.util.ArrayList;
import java.util.List;

/** Calculates each pixel's channels from all its channels. */
public final class SvgFeColorMatrix extends SvgElement<SvgFeColorMatrix>
        implements IFilterPrimitive<SvgFeColorMatrix>, IFilterInput<SvgFeColorMatrix>, IAttributeAnimatable<SvgFeColorMatrix> {

    public SvgFeColorMatrix() {
        super("feColorMatrix");
    }

    @Override
    SvgFeColorMatrix create() {
        return new SvgFeColorMatrix();
    }

    /** What the values mean. They are a matrix if not set. Null if not set. */
    public ColorMatrixType type() {
        return get(SvgAttributes.COLOR_MATRIX_TYPE);
    }

    /** What the values mean. They are a matrix if not set. */
    public SvgFeColorMatrix type(ColorMatrixType value) {
        return set(SvgAttributes.COLOR_MATRIX_TYPE, value);
    }

    /** The matrix of 20 numbers, row by row; or the one number that other types take. Null if not set. */
    public List<Double> values() {
        return get(SvgAttributes.COLOR_MATRIX_VALUES);
    }

    /** The matrix of 20 numbers, row by row; or the one number that other types take. */
    public SvgFeColorMatrix values(double... values) {
        List<Double> list = new ArrayList<>();
        for (double value : values) {
            list.add(value);
        }
        return set(SvgAttributes.COLOR_MATRIX_VALUES, list);
    }
}
