package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IPositioned;
import com.calpano.vectorshapes.trait.IShape;
import com.calpano.vectorshapes.trait.ISized;
import com.calpano.vectorshapes.value.SvgLength;

/** A rectangle, possibly with round corners. */
public final class SvgRect extends SvgElement<SvgRect>
        implements IShape<SvgRect>, IPositioned<SvgRect>, ISized<SvgRect> {

    public SvgRect() {
        super("rect");
    }

    @Override
    SvgRect create() {
        return new SvgRect();
    }

    /** The horizontal radius of the corners. Without it, {@code ry} counts. Null if not set. */
    public Double rx() {
        return get(SvgAttributes.RX);
    }

    /** The horizontal radius of the corners. Without it, {@code ry} counts. */
    public SvgRect rx(double value) {
        return set(SvgAttributes.RX, value);
    }

    /** The horizontal radius of the corners. Without it, {@code ry} counts. */
    public SvgRect rx(SvgLength value) {
        return length(SvgAttributes.RX, value);
    }

    /** The vertical radius of the corners. Without it, {@code rx} counts. Null if not set. */
    public Double ry() {
        return get(SvgAttributes.RY);
    }

    /** The vertical radius of the corners. Without it, {@code rx} counts. */
    public SvgRect ry(double value) {
        return set(SvgAttributes.RY, value);
    }

    /** The vertical radius of the corners. Without it, {@code rx} counts. */
    public SvgRect ry(SvgLength value) {
        return length(SvgAttributes.RY, value);
    }
}
