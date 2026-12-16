package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.ILighting;

/** The highlights of a shiny surface, to be added to the image. */
public final class SvgFeSpecularLighting extends SvgElement<SvgFeSpecularLighting>
        implements ILighting<SvgFeSpecularLighting> {

    public SvgFeSpecularLighting() {
        super("feSpecularLighting");
    }

    @Override
    SvgFeSpecularLighting create() {
        return new SvgFeSpecularLighting();
    }

    /** How much light comes back. 1 if not set. */
    public double specularConstant() {
        return number(SvgAttributes.SPECULAR_CONSTANT, 1);
    }

    /** How much light comes back. */
    public SvgFeSpecularLighting specularConstant(double value) {
        return set(SvgAttributes.SPECULAR_CONSTANT, value);
    }

    /** The shininess, 1 to 128. 1 if not set. */
    public double specularExponent() {
        return number(SvgAttributes.SPECULAR_EXPONENT, 1);
    }

    /** The shininess, 1 to 128. */
    public SvgFeSpecularLighting specularExponent(double value) {
        return set(SvgAttributes.SPECULAR_EXPONENT, value);
    }
}
