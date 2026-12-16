package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IAnimatable;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IPaintServer;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.IScripted;

/** A color that others refer to, set by {@code solid-color} and {@code solid-opacity}. */
public final class SvgSolidColor extends SvgElement<SvgSolidColor>
        implements IProperties<SvgSolidColor>, IPaintServer<SvgSolidColor>, IDescribed<SvgSolidColor>, IScripted<SvgSolidColor>, IAnimatable<SvgSolidColor> {

    public SvgSolidColor() {
        super("solidColor");
    }

    @Override
    SvgSolidColor create() {
        return new SvgSolidColor();
    }
}
