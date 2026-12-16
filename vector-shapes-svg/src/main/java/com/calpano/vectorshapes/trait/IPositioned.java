package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.SvgLength;

/** An element with a position. */
public interface IPositioned<S extends IElement<S>> extends IElement<S> {

    /** The left side. 0 if not set. */
    default double x() {
        return number(SvgAttributes.X, 0);
    }

    /** The left side. */
    default S x(double value) {
        return set(SvgAttributes.X, value);
    }

    /** The left side. */
    default S x(SvgLength value) {
        return length(SvgAttributes.X, value);
    }

    /** The top side. 0 if not set. */
    default double y() {
        return number(SvgAttributes.Y, 0);
    }

    /** The top side. */
    default S y(double value) {
        return set(SvgAttributes.Y, value);
    }

    /** The top side. */
    default S y(SvgLength value) {
        return length(SvgAttributes.Y, value);
    }
}
