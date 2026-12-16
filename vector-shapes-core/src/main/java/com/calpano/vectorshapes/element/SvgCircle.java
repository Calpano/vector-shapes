package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IShape;
import com.calpano.vectorshapes.value.SvgLength;

/** A circle. */
public final class SvgCircle extends SvgElement<SvgCircle>
        implements IShape<SvgCircle> {

    public SvgCircle() {
        super("circle");
    }

    @Override
    SvgCircle create() {
        return new SvgCircle();
    }

    /** The center. 0 if not set. */
    public double cx() {
        return number(SvgAttributes.CX, 0);
    }

    /** The center. */
    public SvgCircle cx(double value) {
        return set(SvgAttributes.CX, value);
    }

    /** The center. */
    public SvgCircle cx(SvgLength value) {
        return length(SvgAttributes.CX, value);
    }

    /** The center. 0 if not set. */
    public double cy() {
        return number(SvgAttributes.CY, 0);
    }

    /** The center. */
    public SvgCircle cy(double value) {
        return set(SvgAttributes.CY, value);
    }

    /** The center. */
    public SvgCircle cy(SvgLength value) {
        return length(SvgAttributes.CY, value);
    }

    /** The radius. 0 if not set. */
    public double r() {
        return number(SvgAttributes.R, 0);
    }

    /** The radius. */
    public SvgCircle r(double value) {
        return set(SvgAttributes.R, value);
    }

    /** The radius. */
    public SvgCircle r(SvgLength value) {
        return length(SvgAttributes.R, value);
    }
}
