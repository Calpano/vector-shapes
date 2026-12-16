package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput;
import com.calpano.vectorshapes.trait.IFilterPrimitive;

/** Shifts the image. */
public final class SvgFeOffset extends SvgElement<SvgFeOffset>
        implements IFilterPrimitive<SvgFeOffset>, IFilterInput<SvgFeOffset>, IAttributeAnimatable<SvgFeOffset> {

    public SvgFeOffset() {
        super("feOffset");
    }

    @Override
    SvgFeOffset create() {
        return new SvgFeOffset();
    }

    /** The shift to the right. 0 if not set. */
    public double dx() {
        return number(SvgAttributes.DX, 0);
    }

    /** The shift to the right. */
    public SvgFeOffset dx(double value) {
        return set(SvgAttributes.DX, value);
    }

    /** The shift down. 0 if not set. */
    public double dy() {
        return number(SvgAttributes.DY, 0);
    }

    /** The shift down. */
    public SvgFeOffset dy(double value) {
        return set(SvgAttributes.DY, value);
    }
}
