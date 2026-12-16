package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput;
import com.calpano.vectorshapes.trait.IFilterPrimitive;

import java.util.List;

/** Blurs. */
public final class SvgFeGaussianBlur extends SvgElement<SvgFeGaussianBlur>
        implements IFilterPrimitive<SvgFeGaussianBlur>, IFilterInput<SvgFeGaussianBlur>, IAttributeAnimatable<SvgFeGaussianBlur> {

    public SvgFeGaussianBlur() {
        super("feGaussianBlur");
    }

    @Override
    SvgFeGaussianBlur create() {
        return new SvgFeGaussianBlur();
    }

    /** How far to blur; about a third of the visible reach. One number, or one for x and one for y. Null if not set. */
    public List<Double> stdDeviation() {
        return get(SvgAttributes.STD_DEVIATION);
    }

    /** How far to blur; about a third of the visible reach. The same for x and y. */
    public SvgFeGaussianBlur stdDeviation(double value) {
        return set(SvgAttributes.STD_DEVIATION, List.of(value));
    }

    /** How far to blur; about a third of the visible reach. */
    public SvgFeGaussianBlur stdDeviation(double x, double y) {
        return set(SvgAttributes.STD_DEVIATION, List.of(x, y));
    }
}
