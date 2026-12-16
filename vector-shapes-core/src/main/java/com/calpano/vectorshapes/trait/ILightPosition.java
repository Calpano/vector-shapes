package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;

/** A light source at a point. */
public interface ILightPosition<S extends IElement<S>> extends IElement<S> {

    /** The place of the light. 0 if not set. */
    default double x() {
        return number(SvgAttributes.X, 0);
    }

    /** The place of the light. */
    default S x(double value) {
        return set(SvgAttributes.X, value);
    }

    /** The place of the light. 0 if not set. */
    default double y() {
        return number(SvgAttributes.Y, 0);
    }

    /** The place of the light. */
    default S y(double value) {
        return set(SvgAttributes.Y, value);
    }

    /** The place of the light, towards the viewer. 0 if not set. */
    default double z() {
        return number(SvgAttributes.Z, 0);
    }

    /** The place of the light, towards the viewer. */
    default S z(double value) {
        return set(SvgAttributes.Z, value);
    }
}
