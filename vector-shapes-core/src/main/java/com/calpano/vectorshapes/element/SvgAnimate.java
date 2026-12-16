package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IAnimatesAttribute;
import com.calpano.vectorshapes.trait.IAnimation;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IScripted;

/** Changes an attribute or property over time. */
public final class SvgAnimate extends SvgElement<SvgAnimate>
        implements IAnimation<SvgAnimate>, IAnimatesAttribute<SvgAnimate>, IDescribed<SvgAnimate>, IScripted<SvgAnimate> {

    public SvgAnimate() {
        super("animate");
    }

    @Override
    SvgAnimate create() {
        return new SvgAnimate();
    }
}
