package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.ILinking;
import com.calpano.vectorshapes.trait.IScripted;

/** Removes an element at some time, to save memory. */
public final class SvgDiscard extends SvgElement<SvgDiscard>
        implements IConditional<SvgDiscard>, ILinking<SvgDiscard>, IDescribed<SvgDiscard>, IScripted<SvgDiscard> {

    public SvgDiscard() {
        super("discard");
    }

    @Override
    SvgDiscard create() {
        return new SvgDiscard();
    }

    /** When to remove it. Null if not set. */
    public String begin() {
        return get(SvgAttributes.BEGIN);
    }

    /** When to remove it. */
    public SvgDiscard begin(String value) {
        return set(SvgAttributes.BEGIN, value);
    }
}
