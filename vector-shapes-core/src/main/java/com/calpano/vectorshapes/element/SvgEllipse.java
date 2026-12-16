package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IShape;

/** An ellipse. */
public final class SvgEllipse extends SvgElement<SvgEllipse>
        implements IShape<SvgEllipse> {

    public SvgEllipse() {
        super("ellipse");
    }

    @Override
    SvgEllipse create() {
        return new SvgEllipse();
    }

    /** The center. 0 if not set. */
    public double cx() {
        return number(SvgAttributes.CX, 0);
    }

    /** The center. */
    public SvgEllipse cx(double value) {
        return set(SvgAttributes.CX, value);
    }

    /** The center. 0 if not set. */
    public double cy() {
        return number(SvgAttributes.CY, 0);
    }

    /** The center. */
    public SvgEllipse cy(double value) {
        return set(SvgAttributes.CY, value);
    }

    /** The horizontal radius. 0 if not set. */
    public double rx() {
        return number(SvgAttributes.RX, 0);
    }

    /** The horizontal radius. */
    public SvgEllipse rx(double value) {
        return set(SvgAttributes.RX, value);
    }

    /** The vertical radius. 0 if not set. */
    public double ry() {
        return number(SvgAttributes.RY, 0);
    }

    /** The vertical radius. */
    public SvgEllipse ry(double value) {
        return set(SvgAttributes.RY, value);
    }
}
