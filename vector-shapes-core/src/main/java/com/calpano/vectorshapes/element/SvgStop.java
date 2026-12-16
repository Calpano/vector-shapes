package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IProperties;

/** One color of a gradient, set by {@code stop-color} and {@code stop-opacity}. */
public final class SvgStop extends SvgElement<SvgStop>
        implements IProperties<SvgStop>, IDescribed<SvgStop>, IAnimatable<SvgStop> {

    public SvgStop() {
        super("stop");
    }

    @Override
    SvgStop create() {
        return new SvgStop();
    }

    /** Where in the gradient it is, 0 to 1. 0 if not set. */
    public double offset() {
        return number(SvgAttributes.OFFSET, 0);
    }

    /** Where in the gradient it is, 0 to 1. */
    public SvgStop offset(double value) {
        return set(SvgAttributes.OFFSET, value);
    }
}
