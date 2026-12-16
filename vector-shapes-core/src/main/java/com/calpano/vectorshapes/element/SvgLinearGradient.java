package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IGradient;
import com.calpano.vectorshapes.value.SvgLength;

/** A paint that changes along a line. Coordinates are fractions of the painted element's box, unless {@code gradientUnits} says otherwise. */
public final class SvgLinearGradient extends SvgElement<SvgLinearGradient>
        implements IGradient<SvgLinearGradient> {

    public SvgLinearGradient() {
        super("linearGradient");
    }

    @Override
    SvgLinearGradient create() {
        return new SvgLinearGradient();
    }

    /** The start. 0 if not set. */
    public double x1() {
        return number(SvgAttributes.X1, 0);
    }

    /** The start. */
    public SvgLinearGradient x1(double value) {
        return set(SvgAttributes.X1, value);
    }

    /** The start. */
    public SvgLinearGradient x1(SvgLength value) {
        return length(SvgAttributes.X1, value);
    }

    /** The start. 0 if not set. */
    public double y1() {
        return number(SvgAttributes.Y1, 0);
    }

    /** The start. */
    public SvgLinearGradient y1(double value) {
        return set(SvgAttributes.Y1, value);
    }

    /** The start. */
    public SvgLinearGradient y1(SvgLength value) {
        return length(SvgAttributes.Y1, value);
    }

    /** The end. 1 if not set. */
    public double x2() {
        return number(SvgAttributes.X2, 1);
    }

    /** The end. */
    public SvgLinearGradient x2(double value) {
        return set(SvgAttributes.X2, value);
    }

    /** The end. */
    public SvgLinearGradient x2(SvgLength value) {
        return length(SvgAttributes.X2, value);
    }

    /** The end. 0 if not set. */
    public double y2() {
        return number(SvgAttributes.Y2, 0);
    }

    /** The end. */
    public SvgLinearGradient y2(double value) {
        return set(SvgAttributes.Y2, value);
    }

    /** The end. */
    public SvgLinearGradient y2(SvgLength value) {
        return length(SvgAttributes.Y2, value);
    }
}
