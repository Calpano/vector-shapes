package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IGradient;
import com.calpano.vectorshapes.value.SvgLength;

/** A paint that changes from a center outwards. Coordinates are fractions of the painted element's box, unless {@code gradientUnits} says otherwise. */
public final class SvgRadialGradient extends SvgElement<SvgRadialGradient>
        implements IGradient<SvgRadialGradient> {

    public SvgRadialGradient() {
        super("radialGradient");
    }

    @Override
    SvgRadialGradient create() {
        return new SvgRadialGradient();
    }

    /** The center. 0.5 if not set. */
    public double cx() {
        return number(SvgAttributes.CX, 0.5);
    }

    /** The center. */
    public SvgRadialGradient cx(double value) {
        return set(SvgAttributes.CX, value);
    }

    /** The center. */
    public SvgRadialGradient cx(SvgLength value) {
        return length(SvgAttributes.CX, value);
    }

    /** The center. 0.5 if not set. */
    public double cy() {
        return number(SvgAttributes.CY, 0.5);
    }

    /** The center. */
    public SvgRadialGradient cy(double value) {
        return set(SvgAttributes.CY, value);
    }

    /** The center. */
    public SvgRadialGradient cy(SvgLength value) {
        return length(SvgAttributes.CY, value);
    }

    /** The radius. 0.5 if not set. */
    public double r() {
        return number(SvgAttributes.R, 0.5);
    }

    /** The radius. */
    public SvgRadialGradient r(double value) {
        return set(SvgAttributes.R, value);
    }

    /** The radius. */
    public SvgRadialGradient r(SvgLength value) {
        return length(SvgAttributes.R, value);
    }

    /** The focus, where the first color is. Without it, {@code cx} counts. Null if not set. */
    public Double fx() {
        return get(SvgAttributes.FX);
    }

    /** The focus, where the first color is. Without it, {@code cx} counts. */
    public SvgRadialGradient fx(double value) {
        return set(SvgAttributes.FX, value);
    }

    /** The focus, where the first color is. Without it, {@code cx} counts. */
    public SvgRadialGradient fx(SvgLength value) {
        return length(SvgAttributes.FX, value);
    }

    /** The focus, where the first color is. Without it, {@code cy} counts. Null if not set. */
    public Double fy() {
        return get(SvgAttributes.FY);
    }

    /** The focus, where the first color is. Without it, {@code cy} counts. */
    public SvgRadialGradient fy(double value) {
        return set(SvgAttributes.FY, value);
    }

    /** The focus, where the first color is. Without it, {@code cy} counts. */
    public SvgRadialGradient fy(SvgLength value) {
        return length(SvgAttributes.FY, value);
    }

    /** The radius of the first color around the focus, from SVG 2. Without it, 0 counts. Null if not set. */
    public Double fr() {
        return get(SvgAttributes.FR);
    }

    /** The radius of the first color around the focus, from SVG 2. Without it, 0 counts. */
    public SvgRadialGradient fr(double value) {
        return set(SvgAttributes.FR, value);
    }

    /** The radius of the first color around the focus, from SVG 2. Without it, 0 counts. */
    public SvgRadialGradient fr(SvgLength value) {
        return length(SvgAttributes.FR, value);
    }
}
