package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IConditional;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IFocusable;
import com.calpano.vectorshapes.trait.IEffects;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.trait.ITextAreaContent;
import com.calpano.vectorshapes.trait.ITextLayout;

/** A part of a text with properties of its own. */
public final class SvgTspan extends SvgElement<SvgTspan>
        implements IConditional<SvgTspan>, IFocusable<SvgTspan>, IProperties<SvgTspan>, IEffects<SvgTspan>, ITextAreaContent<SvgTspan>, ITextLayout<SvgTspan>, IDescribed<SvgTspan>, IScripted<SvgTspan>, IAnimatable<SvgTspan> {

    public SvgTspan() {
        super("tspan");
    }

    @Override
    SvgTspan create() {
        return new SvgTspan();
    }
}
