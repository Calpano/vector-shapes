package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.ICharacterContent;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IMediaProperties;

/** A description of the parent element, not painted. */
public final class SvgDesc extends SvgElement<SvgDesc>
        implements IConditional<SvgDesc>, IMediaProperties<SvgDesc>, ICharacterContent<SvgDesc> {

    public SvgDesc() {
        super("desc");
    }

    @Override
    SvgDesc create() {
        return new SvgDesc();
    }
}
