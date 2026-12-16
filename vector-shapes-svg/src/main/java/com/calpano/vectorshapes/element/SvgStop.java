package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.value.SvgLength;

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
        SvgLength offset = length(SvgAttributes.OFFSET);
        return offset == null ? 0 : offset.unit() == SvgLength.Unit.PERCENT ? offset.value() / 100 : offset.value();
    }

    /** Where in the gradient it is, 0 to 1. */
    public SvgStop offset(double value) {
        return set(SvgAttributes.OFFSET, value);
    }

    /** Where in the gradient it is, as a percentage. */
    public SvgStop offset(SvgLength value) {
        return length(SvgAttributes.OFFSET, value);
    }
}
