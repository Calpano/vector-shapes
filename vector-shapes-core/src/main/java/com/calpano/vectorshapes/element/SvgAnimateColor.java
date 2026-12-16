package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IAnimatesAttribute;
import com.calpano.vectorshapes.trait.IAnimation;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IScripted;

/** Changes a color over time. */
public final class SvgAnimateColor extends SvgElement<SvgAnimateColor>
        implements IAnimation<SvgAnimateColor>, IAnimatesAttribute<SvgAnimateColor>, IDescribed<SvgAnimateColor>, IScripted<SvgAnimateColor> {

    public SvgAnimateColor() {
        super("animateColor");
    }

    @Override
    SvgAnimateColor create() {
        return new SvgAnimateColor();
    }
}
