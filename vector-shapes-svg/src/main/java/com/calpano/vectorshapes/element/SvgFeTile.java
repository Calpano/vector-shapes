package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput;
import com.calpano.vectorshapes.trait.IFilterPrimitive;

/** Repeats the region of {@code in} as tiles. */
public final class SvgFeTile extends SvgElement<SvgFeTile>
        implements IFilterPrimitive<SvgFeTile>, IFilterInput<SvgFeTile>, IAttributeAnimatable<SvgFeTile> {

    public SvgFeTile() {
        super("feTile");
    }

    @Override
    SvgFeTile create() {
        return new SvgFeTile();
    }
}
