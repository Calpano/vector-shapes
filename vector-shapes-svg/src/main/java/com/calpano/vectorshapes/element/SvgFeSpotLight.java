package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.ILightPosition;

/** Light from a point in a cone. */
public final class SvgFeSpotLight extends SvgElement<SvgFeSpotLight>
        implements ILightPosition<SvgFeSpotLight>, IAttributeAnimatable<SvgFeSpotLight> {

    public SvgFeSpotLight() {
        super("feSpotLight");
    }

    @Override
    SvgFeSpotLight create() {
        return new SvgFeSpotLight();
    }

    /** Where the light points to. 0 if not set. */
    public double pointsAtX() {
        return number(SvgAttributes.POINTS_AT_X, 0);
    }

    /** Where the light points to. */
    public SvgFeSpotLight pointsAtX(double value) {
        return set(SvgAttributes.POINTS_AT_X, value);
    }

    /** Where the light points to. 0 if not set. */
    public double pointsAtY() {
        return number(SvgAttributes.POINTS_AT_Y, 0);
    }

    /** Where the light points to. */
    public SvgFeSpotLight pointsAtY(double value) {
        return set(SvgAttributes.POINTS_AT_Y, value);
    }

    /** Where the light points to. 0 if not set. */
    public double pointsAtZ() {
        return number(SvgAttributes.POINTS_AT_Z, 0);
    }

    /** Where the light points to. */
    public SvgFeSpotLight pointsAtZ(double value) {
        return set(SvgAttributes.POINTS_AT_Z, value);
    }

    /** How focused the light is. 1 if not set. */
    public double specularExponent() {
        return number(SvgAttributes.SPECULAR_EXPONENT, 1);
    }

    /** How focused the light is. */
    public SvgFeSpotLight specularExponent(double value) {
        return set(SvgAttributes.SPECULAR_EXPONENT, value);
    }

    /** The angle between the cone's axis and its side, in degrees. No limit if not set. Null if not set. */
    public Double limitingConeAngle() {
        return get(SvgAttributes.LIMITING_CONE_ANGLE);
    }

    /** The angle between the cone's axis and its side, in degrees. No limit if not set. */
    public SvgFeSpotLight limitingConeAngle(double value) {
        return set(SvgAttributes.LIMITING_CONE_ANGLE, value);
    }
}
