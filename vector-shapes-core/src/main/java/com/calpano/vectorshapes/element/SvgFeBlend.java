package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput2;
import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.value.Keywords.BlendMode;

/** Mixes two images, with {@code in} on top. */
public final class SvgFeBlend extends SvgElement<SvgFeBlend>
        implements IFilterPrimitive<SvgFeBlend>, IFilterInput2<SvgFeBlend>, IAttributeAnimatable<SvgFeBlend> {

    public SvgFeBlend() {
        super("feBlend");
    }

    @Override
    SvgFeBlend create() {
        return new SvgFeBlend();
    }

    /** How to mix them. Normal if not set. Null if not set. */
    public BlendMode mode() {
        return get(SvgAttributes.MODE);
    }

    /** How to mix them. Normal if not set. */
    public SvgFeBlend mode(BlendMode value) {
        return set(SvgAttributes.MODE, value);
    }
}
