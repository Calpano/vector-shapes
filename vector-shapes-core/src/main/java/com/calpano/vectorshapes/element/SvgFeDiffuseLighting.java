package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.ILighting;

/** Lights a matte surface. */
public final class SvgFeDiffuseLighting extends SvgElement<SvgFeDiffuseLighting>
        implements ILighting<SvgFeDiffuseLighting> {

    public SvgFeDiffuseLighting() {
        super("feDiffuseLighting");
    }

    @Override
    SvgFeDiffuseLighting create() {
        return new SvgFeDiffuseLighting();
    }

    /** How much light comes back. 1 if not set. */
    public double diffuseConstant() {
        return number(SvgAttributes.DIFFUSE_CONSTANT, 1);
    }

    /** How much light comes back. */
    public SvgFeDiffuseLighting diffuseConstant(double value) {
        return set(SvgAttributes.DIFFUSE_CONSTANT, value);
    }
}
