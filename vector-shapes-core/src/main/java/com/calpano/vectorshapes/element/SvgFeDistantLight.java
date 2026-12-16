package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;

/** Light from a direction, like the sun. */
public final class SvgFeDistantLight extends SvgElement<SvgFeDistantLight>
        implements IAttributeAnimatable<SvgFeDistantLight> {

    public SvgFeDistantLight() {
        super("feDistantLight");
    }

    @Override
    SvgFeDistantLight create() {
        return new SvgFeDistantLight();
    }

    /** The direction in the plane, in degrees. 0 if not set. */
    public double azimuth() {
        return number(SvgAttributes.AZIMUTH, 0);
    }

    /** The direction in the plane, in degrees. */
    public SvgFeDistantLight azimuth(double value) {
        return set(SvgAttributes.AZIMUTH, value);
    }

    /** The height above the plane, in degrees. 0 if not set. */
    public double elevation() {
        return number(SvgAttributes.ELEVATION, 0);
    }

    /** The height above the plane, in degrees. */
    public SvgFeDistantLight elevation(double value) {
        return set(SvgAttributes.ELEVATION, value);
    }
}
