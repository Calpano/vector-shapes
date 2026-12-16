package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.ILinking;

/** The path an {@code animateMotion} moves along, by reference. */
public final class SvgMpath extends SvgElement<SvgMpath>
        implements ILinking<SvgMpath>, IDescribed<SvgMpath> {

    public SvgMpath() {
        super("mpath");
    }

    @Override
    SvgMpath create() {
        return new SvgMpath();
    }
}
