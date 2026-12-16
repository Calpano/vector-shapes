package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.ILightPosition;

/** Light from a point, like a bulb. */
public final class SvgFePointLight extends SvgElement<SvgFePointLight>
        implements ILightPosition<SvgFePointLight>, IAttributeAnimatable<SvgFePointLight> {

    public SvgFePointLight() {
        super("fePointLight");
    }

    @Override
    SvgFePointLight create() {
        return new SvgFePointLight();
    }
}
